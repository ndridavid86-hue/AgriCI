package com.example.admin

import com.example.data.model.IvorianConstants
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.math.abs

sealed interface AdminAccessDecision {
  data object Allowed : AdminAccessDecision
  data class Denied(val reason: String) : AdminAccessDecision
}

object AdminAccessPolicy {
  const val DENIED_MESSAGE =
    "Accès refusé. Cet espace est réservé uniquement au compte administrateur vérifié."

  fun evaluate(email: String?, emailVerified: Boolean): AdminAccessDecision =
    if (IvorianConstants.isVerifiedAdmin(email, emailVerified)) {
      AdminAccessDecision.Allowed
    } else {
      AdminAccessDecision.Denied(DENIED_MESSAGE)
    }
}

/**
 * Salted PBKDF2-HMAC-SHA256 helper for the optional secondary Admin Console passcode lock.
 * Passcodes are never stored in plaintext or displayed in the UI.
 */
object AdminPasscodeHasher {
  private const val ITERATIONS = 120_000
  private const val KEY_BITS = 256
  private const val SALT_BYTES = 16

  data class HashedPasscode(val saltBase64: String, val hashBase64: String)

  fun hash(passcode: String): HashedPasscode {
    require(passcode.length >= 8) { "Le mot de passe admin doit contenir au moins 8 caractères." }
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val derived = derive(passcode.toCharArray(), salt)
    return HashedPasscode(
      saltBase64 = Base64.getEncoder().encodeToString(salt),
      hashBase64 = Base64.getEncoder().encodeToString(derived),
    )
  }

  fun verify(passcode: String, saltBase64: String, expectedHashBase64: String): Boolean {
    if (passcode.isEmpty() || saltBase64.isBlank() || expectedHashBase64.isBlank()) return false
    return try {
      val salt = Base64.getDecoder().decode(saltBase64)
      val expected = Base64.getDecoder().decode(expectedHashBase64)
      val actual = derive(passcode.toCharArray(), salt)
      MessageDigest.isEqual(actual, expected)
    } catch (_: Exception) {
      false
    }
  }

  private fun derive(chars: CharArray, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_BITS)
    return try {
      SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }
}

object MarketPriceCsvParser {
  /**
   * Expected CSV columns (header optional):
   * culture,marche,region,prix_fcfa,unite,date_iso,source
   * Accepts comma `,` or semicolon `;`.
   */
  fun parse(rawCsv: String): PriceCsvImportResult {
    val validRows = mutableListOf<MarketPriceDraft>()
    val errors = mutableListOf<String>()
    val lines = rawCsv.lines().map { it.trim() }.filter { it.isNotEmpty() }

    if (lines.isEmpty()) {
      return PriceCsvImportResult(emptyList(), listOf("Le CSV est vide."))
    }

    lines.forEachIndexed { index, line ->
      val lineNumber = index + 1
      val delimiter = if (line.count { it == ';' } >= line.count { it == ',' }) ';' else ','
      val parts = line.split(delimiter).map { it.trim().removeSurrounding("\"") }

      // Skip header line
      if (index == 0 && (parts.firstOrNull()?.equals("culture", ignoreCase = true) == true ||
          parts.getOrNull(3)?.contains("prix", ignoreCase = true) == true)
      ) {
        return@forEachIndexed
      }

      if (parts.size < 7) {
        errors.add("Ligne $lineNumber : 7 colonnes attendues (culture, marché, région, prix, unité, date, source).")
        return@forEachIndexed
      }

      val crop = parts[0]
      val market = parts[1]
      val region = parts[2]
      val price = parts[3].replace(" ", "").toLongOrNull()
      val unit = parts[4]
      val dateIso = parts[5]
      val source = parts[6]

      when {
        crop.length < 2 -> errors.add("Ligne $lineNumber : culture manquante.")
        market.length < 2 -> errors.add("Ligne $lineNumber : marché manquant.")
        region.length < 2 -> errors.add("Ligne $lineNumber : région manquante.")
        price == null || price <= 0L || price > 50_000_000L ->
          errors.add("Ligne $lineNumber : prix FCFA invalide (« ${parts[3]} »).")
        unit.isBlank() -> errors.add("Ligne $lineNumber : unité manquante.")
        !dateIso.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) ->
          errors.add("Ligne $lineNumber : date attendue au format AAAA-MM-JJ (« $dateIso »).")
        source.length < 2 -> errors.add("Ligne $lineNumber : source manquante.")
        else -> validRows.add(
          MarketPriceDraft(
            cropTag = crop.take(60),
            market = market.take(100),
            region = region.take(80),
            priceFcfa = price,
            unit = unit.take(40),
            recordedDateIso = dateIso,
            source = source.take(120),
          )
        )
      }
    }

    return PriceCsvImportResult(validRows, errors)
  }

  fun detectAnomalies(
    prices: List<MarketPriceEntry>,
    stalePriceDays: Int,
    anomalyPct: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): Map<String, MarketPriceAnomaly> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val staleMs = stalePriceDays.coerceAtLeast(1) * 86_400_000L

    // Compute median price per (crop + unit)
    val medians = prices.groupBy { "${it.cropTag.lowercase()}|${it.unit.lowercase()}" }
      .mapValues { (_, list) ->
        val sorted = list.map { it.priceFcfa }.sorted()
        val mid = sorted.size / 2
        if (sorted.size % 2 == 1) sorted[mid].toDouble()
        else (sorted[mid - 1] + sorted[mid]) / 2.0
      }

    val result = mutableMapOf<String, MarketPriceAnomaly>()
    prices.forEach { entry ->
      val reasons = mutableListOf<String>()
      var isStale = false
      var isAbnormal = false

      val parsedDate = runCatching { sdf.parse(entry.recordedDateIso) }.getOrNull()
      if (parsedDate != null && (nowMillis - parsedDate.time) > staleMs) {
        isStale = true
        val ageDays = ((nowMillis - parsedDate.time) / 86_400_000L).coerceAtLeast(1)
        reasons.add("Prix ancien ($ageDays j)")
      }

      val key = "${entry.cropTag.lowercase()}|${entry.unit.lowercase()}"
      val median = medians[key]
      val groupSize = prices.count { "${it.cropTag.lowercase()}|${it.unit.lowercase()}" == key }
      if (groupSize >= 2 && median != null && median > 0.0) {
        val diffPct = abs(entry.priceFcfa - median) / median * 100.0
        if (diffPct >= anomalyPct) {
          isAbnormal = true
          reasons.add("Écart anormal (${diffPct.toInt()} % vs médiane ${median.toLong()} FCFA)")
        }
      }

      if (isStale || isAbnormal) {
        result[entry.id] = MarketPriceAnomaly(
          priceId = entry.id,
          isStale = isStale,
          isAbnormal = isAbnormal,
          reasons = reasons,
        )
      }
    }
    return result
  }
}

object AdminCsvExporter {
  /** Guards spreadsheet readers against CSV formula injection. */
  fun escapeCell(raw: String): String {
    val safe = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
      "'$raw"
    } else {
      raw
    }
    val escaped = safe.replace("\"", "\"\"")
    return if (escaped.contains(',') || escaped.contains(';') || escaped.contains('"') || escaped.contains('\n')) {
      "\"$escaped\""
    } else {
      escaped
    }
  }

  fun buildStatsCsv(
    totalUsers: Int,
    activeUsers: Int,
    newUsers30d: Int,
    validatedSalesFcfa: Long,
    topCrops: List<Pair<String, Int>>,
  ): String = buildString {
    appendLine("section,indicateur,valeur")
    appendLine("resume,utilisateurs_inscrits,$totalUsers")
    appendLine("resume,utilisateurs_actifs,$activeUsers")
    appendLine("resume,nouveaux_comptes_30j,$newUsers30d")
    appendLine("resume,ventes_validees_fcfa,$validatedSalesFcfa")
    topCrops.forEach { (crop, count) ->
      appendLine("culture_consultee,${escapeCell(crop)},$count")
    }
  }
}

object AdminBackupSerializer {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val payloadAdapter = moshi.adapter(AdminBackupPayload::class.java)

  fun serialize(
    prices: List<MarketPriceEntry>,
    contentsCount: Int,
    manualsCount: Int,
    notificationsCount: Int,
    settings: AdminGlobalSettings,
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    val payload = AdminBackupPayload(
      version = 1,
      createdAtIso = sdf.format(Date(nowMillis)),
      prices = prices.take(150).map { p ->
        MarketPriceDraft(
          cropTag = p.cropTag,
          market = p.market,
          region = p.region,
          priceFcfa = p.priceFcfa,
          unit = p.unit,
          recordedDateIso = p.recordedDateIso,
          source = p.source,
        )
      },
      contentsCount = contentsCount,
      manualsCount = manualsCount,
      notificationsCount = notificationsCount,
      stalePriceDays = settings.stalePriceDays,
      priceAnomalyPct = settings.priceAnomalyPct,
      backupDailyEnabled = settings.backupDailyEnabled,
    )
    return payloadAdapter.toJson(payload)
  }

  fun parseAndVerify(payloadJson: String): AdminBackupRestorePreview {
    if (payloadJson.isBlank()) {
      return AdminBackupRestorePreview(false, "Sauvegarde vide.")
    }
    return try {
      val parsed = payloadAdapter.fromJson(payloadJson)
        ?: return AdminBackupRestorePreview(false, "Contenu de sauvegarde illisible.")
      if (parsed.version != 1) {
        return AdminBackupRestorePreview(false, "Version de sauvegarde non reconnue (${parsed.version}).")
      }
      val sanitized = parsed.copy(
        prices = parsed.prices.filter { it.priceFcfa > 0L && it.cropTag.isNotBlank() && it.market.isNotBlank() },
        stalePriceDays = parsed.stalePriceDays.coerceIn(1, 90),
        priceAnomalyPct = parsed.priceAnomalyPct.coerceIn(10, 300),
      )
      AdminBackupRestorePreview(isValid = true, payload = sanitized)
    } catch (e: Exception) {
      AdminBackupRestorePreview(false, "JSON corrompu : ${e.message ?: "format invalide"}")
    }
  }
}

fun buildAuditLogPayload(
  actorUid: String,
  actorEmail: String,
  action: String,
  targetType: String,
  targetId: String,
  summary: String,
): Map<String, Any> = mapOf(
  "actorUid" to actorUid.take(128),
  "actorEmail" to actorEmail.take(120),
  "action" to action.take(80),
  "targetType" to targetType.take(60),
  "targetId" to targetId.ifBlank { "global" }.take(128),
  "summary" to summary.ifBlank { action }.take(400),
)

/**
 * Generates a deterministic, Firestore-rules-compliant document ID (`^[a-zA-Z0-9_-]+$`, 1..120 chars)
 * so daily AI market price publications update cleanly per (crop, market, unit) without duplicating docs.
 */
fun buildDeterministicMarketPriceId(cropTag: String, market: String, unit: String): String {
  fun slug(raw: String): String {
    val decomposed = java.text.Normalizer.normalize(raw.lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
    val ascii = decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return ascii.replace(Regex("[^a-z0-9]+"), "_").trim('_')
  }
  val cropSlug = slug(cropTag).ifBlank { "denree" }.take(40)
  val marketSlug = slug(market).ifBlank { "marche" }.take(40)
  val unitSlug = slug(unit).ifBlank { "kg" }.take(20)
  return "ai_${cropSlug}_${marketSlug}_${unitSlug}".take(120)
}

