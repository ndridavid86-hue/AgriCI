package com.example.ai

import android.content.Context
import android.util.Log
import com.example.admin.MarketPriceDraft
import com.example.admin.MarketPriceEntry
import com.example.admin.buildDeterministicMarketPriceId
import com.example.data.model.CommunityPost
import com.example.data.model.IvorianConstants
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val PRICES_AI_TAG = "MarketPricesAiAutoPub"
private const val PREFS_NAME = "agrici_ai_market_prices_v1"
private const val KEY_AUTO_ENABLED = "auto_publish_prices_enabled"
private const val KEY_LAST_PUBLISHED_DATE = "last_published_prices_date"
private const val KEY_CACHED_DATE = "cached_prices_date"
private const val KEY_CACHED_JSON = "cached_prices_json"
private const val KEY_CACHED_SOURCES = "cached_prices_sources"

private const val SEARCH_PRIMARY_TIMEOUT_MS = 25_000L
private const val SEARCH_FALLBACK_TIMEOUT_MS = 25_000L
private const val JSON_PRIMARY_TIMEOUT_MS = 20_000L
private const val JSON_FALLBACK_TIMEOUT_MS = 25_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

data class GroundedPricesResult(
  val items: List<MarketPriceDraft>,
  val sources: List<String>,
  val dateIso: String,
)

private data class GroundedWaveOutput(
  val text: String,
  val sources: List<String>,
)

object MarketPricesAiAutoPublisher {

  private val abidjanTz: TimeZone = TimeZone.getTimeZone("Africa/Abidjan")

  private val pricesSchema = Schema.obj(
    properties = mapOf(
      "items" to Schema.array(
        items = Schema.obj(
          properties = mapOf(
            "cropTag" to Schema.string(description = "Nom exact en français de la denrée agricole (ex. Tomate, Igname, Banane plantain, Cacao, Gombo, Manioc, Oignon, Piment, Riz local, Anacarde)."),
            "market" to Schema.string(description = "Nom réel du marché ou centre de collecte en Côte d'Ivoire (ex. Adjamé, Gouro, Abobo, Bouaké, Korhogo, Daloa, San-Pédro, Yamoussoukro, Bord champ)."),
            "region" to Schema.string(description = "Ville ou région en Côte d'Ivoire (ex. Abidjan, Bouaké, Korhogo, Daloa, San-Pédro, Yamoussoukro, Man, Gagnoa, Abengourou, Soubré)."),
            "priceFcfa" to Schema.integer(description = "Prix réel unitaire en Francs CFA entier positif."),
            "unit" to Schema.string(description = "Unité réelle constatée (ex. kg, tas, sac 50kg, régime, cuvette, boîte, plateau)."),
            "recordedDateIso" to Schema.string(description = "Date du relevé au format AAAA-MM-JJ."),
            "source" to Schema.string(description = "Source réelle et vérifiée du relevé (ex. OCPV CI, Conseil Café-Cacao, Conseil Coton-Anacarde, WFP/FAO, Abidjan.net, Relevé membre vérifié)."),
          ),
        ),
        description = "Liste maximale de denrées agricoles avec leurs prix réels et vérifiables en FCFA.",
      ),
    ),
  )

  private fun createGroundedSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      tools = listOf(Tool.googleSearch()),
      systemInstruction = content {
        text(
          "Tu es un analyste des marchés agricoles en Côte d'Ivoire. " +
            "Utilise Google Search pour rechercher les VRAIS prix actuels et récents des denrées alimentaires et cultures agricoles en Côte d'Ivoire " +
            "(OCPV Côte d'Ivoire / ocpv-ci.org, Conseil du Café-Cacao, Conseil du Coton et de l'Anacarde, APROMAC, ANADER, PAM/WFP VAM, FAO GIEWS, presse économique ivoirienne, Abidjan.net, relevés marchés Adjamé, Gouro, Yopougon, Bouaké, Korhogo, Daloa, Yamoussoukro, San-Pédro, Man, Gagnoa, Bondoukou, Abengourou). " +
            "RÈGLE ABSOLUE : ne rapporte QUE des données réelles trouvées via la recherche ou des relevés explicites. N'invente aucun prix.",
        )
      },
    )

  private fun createStructuredJsonModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = pricesSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      systemInstruction = content {
        text(
          "Tu compiles des relevés réels de prix de denrées agricoles en Côte d'Ivoire en JSON strict. " +
            "Extrais le MAXIMUM de denrées distinctes présentes dans les notes de recherche vérifiées ci-dessous. " +
            "RÈGLE STRICTE : n'inclus que des prix réels chiffrés explicitement présents dans le texte source. N'invente jamais de prix ni de marché. " +
            "Conserve des noms de cultures propres en français et indique toujours la source réelle précise.",
        )
      },
    )

  private val searchPrimaryModel by lazy { createGroundedSearchModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val searchFallbackModel by lazy { createGroundedSearchModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
  private val jsonPrimaryModel by lazy { createStructuredJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val jsonFallbackModel by lazy { createStructuredJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

  fun currentDateIso(nowMillis: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = abidjanTz }.format(Date(nowMillis))

  fun isAutoEnabled(context: Context): Boolean =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getBoolean(KEY_AUTO_ENABLED, true)

  fun setAutoEnabled(context: Context, enabled: Boolean) {
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_AUTO_ENABLED, enabled)
      .apply()
  }

  fun lastPublishedDateIso(context: Context): String? =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_LAST_PUBLISHED_DATE, null)

  fun markPublishedToday(context: Context, dateIso: String = currentDateIso()) {
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_LAST_PUBLISHED_DATE, dateIso)
      .apply()
  }

  fun saveLocalCachedPrices(context: Context, result: GroundedPricesResult) {
    val arr = JSONArray()
    result.items.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("cropTag", item.cropTag)
          put("market", item.market)
          put("region", item.region)
          put("priceFcfa", item.priceFcfa)
          put("unit", item.unit)
          put("recordedDateIso", item.recordedDateIso)
          put("source", item.source)
        },
      )
    }
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_CACHED_DATE, result.dateIso)
      .putString(KEY_CACHED_JSON, arr.toString())
      .putString(KEY_CACHED_SOURCES, result.sources.joinToString(" | "))
      .apply()
  }

  fun loadLocalCachedPrices(context: Context): List<MarketPriceEntry> {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val rawJson = prefs.getString(KEY_CACHED_JSON, null).orEmpty()
    if (rawJson.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val crop = obj.optString("cropTag").trim()
          val market = obj.optString("market").trim()
          val region = obj.optString("region").trim()
          val price = obj.optLong("priceFcfa", 0L)
          val unit = obj.optString("unit").trim().ifBlank { "kg" }
          val dateIso = obj.optString("recordedDateIso").trim()
          val source = obj.optString("source").trim()
          if (crop.isNotBlank() && market.length >= 2 && price > 0L) {
            add(
              MarketPriceEntry(
                id = buildDeterministicMarketPriceId(crop, market, unit),
                cropTag = crop,
                market = market,
                region = region.ifBlank { "Côte d'Ivoire" },
                priceFcfa = price,
                unit = unit,
                recordedDateIso = dateIso,
                source = source.ifBlank { "Source web vérifiée" },
                updatedBy = "ai_market_bot",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
              ),
            )
          }
        }
      }
    }.getOrDefault(emptyList())
  }

  fun loadCachedDateIso(context: Context): String? =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_CACHED_DATE, null)

  private fun isTransientError(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
      return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
    }
    return false
  }

  private suspend fun runSearchWave(prompt: String): GroundedWaveOutput {
    suspend fun attempt(model: GenerativeModel): GroundedWaveOutput {
      val response = model.generateContent(prompt)
      val text = response.text.orEmpty()
      val sources = response.candidates
        .firstOrNull()
        ?.groundingMetadata
        ?.groundingChunks
        ?.mapNotNull { chunk ->
          val web = chunk.web ?: return@mapNotNull null
          web.domain.orEmpty().ifBlank { web.title.orEmpty() }.trim().takeIf { it.isNotBlank() }
        }
        ?.distinct()
        .orEmpty()
      return GroundedWaveOutput(text = text, sources = sources)
    }

    try {
      return withTimeout(SEARCH_PRIMARY_TIMEOUT_MS) { attempt(searchPrimaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(PRICES_AI_TAG, "Search wave primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientError(e)) throw e
      Log.w(PRICES_AI_TAG, "Search wave primary model transient error; falling back", e)
    }
    return withTimeout(SEARCH_FALLBACK_TIMEOUT_MS) { attempt(searchFallbackModel) }
  }

  private suspend fun runJsonCompilation(prompt: String): String {
    suspend fun attempt(model: GenerativeModel): String {
      val sb = StringBuilder()
      model.generateContentStream(prompt).collect { chunk ->
        sb.append(chunk.text.orEmpty())
      }
      return sb.toString()
    }

    try {
      return withTimeout(JSON_PRIMARY_TIMEOUT_MS) { attempt(jsonPrimaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(PRICES_AI_TAG, "JSON compilation primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientError(e)) throw e
      Log.w(PRICES_AI_TAG, "JSON compilation primary model transient error; falling back", e)
    }
    return withTimeout(JSON_FALLBACK_TIMEOUT_MS) { attempt(jsonFallbackModel) }
  }

  suspend fun fetchRealMarketPrices(
    recentPosts: List<CommunityPost> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<GroundedPricesResult> {
    return try {
      val todayIso = currentDateIso(nowMillis)
      val monthYear = SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
        .apply { timeZone = abidjanTz }
        .format(Date(nowMillis))

      val communityPriceReports = recentPosts
        .filter { !it.id.startsWith("seed_") }
        .filter { post ->
          val c = post.content.lowercase(Locale.FRANCE)
          c.contains("fcfa") || c.contains("cfa") || Regex("\\b\\d{3,6}\\s*(f|fr)\\b").containsMatchIn(c)
        }
        .take(15)
        .map { post ->
          val loc = post.location.ifBlank { post.authorRegion }.ifBlank { "Côte d'Ivoire" }
          "- [${post.cropTag} | $loc] ${post.content.replace('\n', ' ').take(180)}"
        }
        .joinToString("\n")

      val wave1Prompt = """
        Nous sommes en $monthYear (date : $todayIso).
        Fais une recherche Google approfondie sur les VRAIS prix actuels et récents en FCFA des légumes, feuilles, fruits et épices sur les marchés de Côte d'Ivoire (OCPV Côte d'Ivoire / ocpv-ci.org, Abidjan Adjamé, Gouro, Yopougon, Abobo, Bouaké, Korhogo, Daloa, Yamoussoukro, San-Pédro, Gagnoa, Man).
        PRIORITÉ ABSOLUE — cherche d'abord les 10 cultures maraîchères suivantes : Tomate, Gombo, Piment, Aubergine africaine (N'drowa), Oignon, Poivron, Chou pommé, Concombre, Carotte, Laitue.
        Cherche ensuite le MAXIMUM d'autres denrées parmi :
        Aubergine violette, Ciboule, Chou chinois (pak-choï), Haricot vert, Pastèque, Melon, Courgette, Courge, Feuilles d'épinard (amarante), Oseille (dah), Corète (kplala), Feuilles de patate douce, Persil, Céleri, Menthe, Navet, Radis, Betterave, Poireau, Basilic africain, Gingembre, Papaye.
        Pour chaque denrée trouvée avec un prix réel, liste : Culture | Marché | Ville/Région | Prix exact en FCFA | Unité (kg, tas, sac, etc.) | Date/Période réelle | Nom de la source officielle/média trouvée.
        N'invente aucun prix : si une denrée n'apparaît pas dans tes résultats de recherche, omets-la.
      """.trimIndent()

      val wave2Prompt = """
        Nous sommes en $monthYear (date : $todayIso).
        Fais une recherche Google approfondie sur les VRAIS prix actuels et récents en FCFA en Côte d'Ivoire des cultures vivrières, tubercules, céréales, protéines et cultures de rente officielles (OCPV CI, Conseil du Café-Cacao, Conseil du Coton et de l'Anacarde, APROMAC, WFP/PAM, FAO, FIRCA, presse ivoirienne).
        Cherche des chiffres réels pour le MAXIMUM de denrées parmi :
        Manioc, Attiéké, Igname (Kponan / Assawa / Bété-bété), Banane plantain, Banane douce, Maïs grain, Riz local / blanchi, Arachide, Patate douce, Taro, Cacao (prix bord champ officiel Côte d'Ivoire), Anacarde / Noix de cajou (prix bord champ officiel Côte d'Ivoire), Café, Hévéa (caoutchouc fond de tasse), Huile de palme / graine de palme, Poulet, Œufs, Poisson tilapia.
        Pour chaque denrée trouvée avec un prix réel, liste : Culture | Marché/Bord champ | Ville/Région | Prix exact en FCFA | Unité (kg, tas, sac 50kg, régime, etc.) | Date/Période réelle | Nom de la source officielle/média trouvée.
        N'invente aucun prix : ne liste que les prix vérifiables trouvés par la recherche.
      """.trimIndent()

      val (wave1, wave2) = coroutineScope {
        val d1 = async { runCatching { runSearchWave(wave1Prompt) } }
        val d2 = async { runCatching { runSearchWave(wave2Prompt) } }
        d1.await() to d2.await()
      }

      val searchErr = wave1.exceptionOrNull() ?: wave2.exceptionOrNull()
      val wave1Out = wave1.getOrNull()
      val wave2Out = wave2.getOrNull()
      if (wave1Out == null && wave2Out == null) {
        return Result.failure(searchErr ?: IllegalStateException("Recherche web des prix indisponible."))
      }

      val allSources = ((wave1Out?.sources.orEmpty()) + (wave2Out?.sources.orEmpty())).distinct().take(12)
      val compilationPrompt = buildString {
        appendLine("Date du jour : $todayIso.")
        appendLine("Sources web vérifiées consultées : ${allSources.joinToString(", ").ifBlank { "Sources publiques Côte d'Ivoire" }}.")
        if (!wave1Out?.text.isNullOrBlank()) {
          appendLine("\n=== RÉSULTATS RECHERCHE 1 (MARAÎCHERS, LÉGUMES, ÉPICES, FRUITS) ===")
          appendLine(wave1Out!!.text.take(6500))
        }
        if (!wave2Out?.text.isNullOrBlank()) {
          appendLine("\n=== RÉSULTATS RECHERCHE 2 (VIVRIERS, CÉRÉALES, RENTE) ===")
          appendLine(wave2Out!!.text.take(6500))
        }
        if (communityPriceReports.isNotBlank()) {
          appendLine("\n=== RELEVÉS CHIFFRÉS PUBLIÉS PAR DES MEMBRES SUR PLACE ===")
          appendLine(communityPriceReports)
        }
        appendLine()
        appendLine("Extrais TOUS les relevés de prix réels distincts en JSON strict (`items`).")
        appendLine("Objectif : couvrir le MAXIMUM de denrées différentes avec des données 100% réelles.")
        appendLine("Contraintes par élément :")
        appendLine("- cropTag : nom exact de la denrée (utilise les noms de référence CI quand applicable : ${IvorianConstants.CROP_OPTIONS.joinToString(", ")}).")
        appendLine("- market : marché précis (ou 'Bord champ' pour cacao/anacarde/hévéa/café).")
        appendLine("- region : ville/région de Côte d'Ivoire.")
        appendLine("- priceFcfa : entier strictement > 0 (si une fourchette est donnée ex. 500-700, prends la valeur médiane ou principale réelle, jamais 0).")
        appendLine("- unit : unité exacte (kg, tas, sac 50kg, régime, cuvette, plateau, etc.).")
        appendLine("- recordedDateIso : '$todayIso' si constaté récemment ou la date ISO connue.")
        appendLine("- source : source réelle (ex. 'OCPV CI', 'Conseil Café-Cacao', 'Conseil Coton-Anacarde', 'WFP/FAO', ou nom/domaine cité dans les résultats).")
      }

      val jsonText = runJsonCompilation(compilationPrompt)
      if (jsonText.isBlank()) {
        return Result.failure(IllegalStateException("Compilation JSON vide pour les prix du marché."))
      }

      val root = JSONObject(jsonText)
      val arr = root.optJSONArray("items") ?: JSONArray()
      val seenKeys = HashSet<String>()
      val parsedItems = mutableListOf<MarketPriceDraft>()

      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val crop = obj.optString("cropTag").trim().take(60)
        val market = obj.optString("market").trim().ifBlank { "Marché central" }.take(100)
        val region = obj.optString("region").trim().ifBlank { "Côte d'Ivoire" }.take(80)
        val price = obj.optLong("priceFcfa", 0L)
        val unit = obj.optString("unit").trim().ifBlank { "kg" }.take(40)
        val rawDate = obj.optString("recordedDateIso").trim()
        val recordedDate = if (rawDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) rawDate else todayIso
        val source = obj.optString("source").trim().ifBlank {
          allSources.firstOrNull() ?: "Source vérifiée IA"
        }.take(120)

        if (crop.length < 2 || market.length < 2 || region.length < 2) continue
        if (price < 25L || price > 50_000_000L) continue

        val dedupKey = "${crop.lowercase(Locale.ROOT)}|${market.lowercase(Locale.ROOT)}|${unit.lowercase(Locale.ROOT)}"
        if (seenKeys.add(dedupKey)) {
          parsedItems.add(
            MarketPriceDraft(
              cropTag = crop,
              market = market,
              region = region,
              priceFcfa = price,
              unit = unit,
              recordedDateIso = recordedDate,
              source = source,
            ),
          )
        }
      }

      if (parsedItems.isEmpty()) {
        return Result.failure(IllegalStateException("Aucun prix réel vérifiable trouvé pour le moment."))
      }

      val result = GroundedPricesResult(
        items = parsedItems,
        sources = allSources,
        dateIso = todayIso,
      )
      Result.success(result)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(PRICES_AI_TAG, "Failed to fetch grounded real market prices", e)
      Result.failure(e)
    }
  }
}
