package com.example.ai

import android.content.Context
import android.util.Log
import com.example.admin.MarketPriceEntry
import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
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
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val DAILY_AI_TAG = "DailyAgroAutoPublisher"
private const val PREFS_NAME = "agrici_ai_daily_tips"
private const val KEY_AUTO_ENABLED = "auto_publish_enabled"
private const val KEY_LAST_PUBLISHED_SLOT = "last_published_slot_key"
private const val KEY_LOCAL_TIP_SLOT = "local_tip_slot_key"
private const val KEY_LOCAL_TIP_TITLE = "local_tip_title"
private const val KEY_LOCAL_TIP_BODY = "local_tip_body"
private const val KEY_LOCAL_TIP_CROP = "local_tip_crop"
private const val KEY_LOCAL_TIP_TIME = "local_tip_time"
private const val KEY_LOCAL_TIPS_HISTORY_DATE = "local_tips_history_date"
private const val KEY_LOCAL_TIPS_HISTORY_JSON = "local_tips_history_json"

private const val SEARCH_PRIMARY_TIMEOUT_MS = 30_000L
private const val SEARCH_FALLBACK_TIMEOUT_MS = 35_000L
private const val JSON_PRIMARY_TIMEOUT_MS = 25_000L
private const val JSON_FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_TIP_BODY_LEN = 3850

/** Température basse optimale (plage 0.2 – 0.4) pour maximiser rigueur agronomique et zéro hallucination. */
const val DAILY_AGRO_TEMPERATURE: Float = 0.25f

const val ADVICE_SECTION_TRAINING_HEADER = "Formation pratique :"
const val ADVICE_SECTION_PRICES_HEADER = "Prix vérifiés du marché (10 cultures maraîchères) :"
const val ADVICE_SECTION_SOURCES_HEADER = "Sources :"
const val UNAVAILABLE_PRICE_LABEL = "prix vérifié non disponible aujourd'hui"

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
private val UNRELIABLE_SOURCE_MARKERS = listOf(
  "exemple",
  "fictif",
  "estimation",
  "estime",
  "simulation",
  "simule",
  "mock",
  "inconnu",
  "n/a",
)

private const val SENIOR_AGRONOMIST_IDENTITY = """
RÔLE ET IDENTITÉ :
Tu es un expert agronome tropical et technicien supérieur agricole de terrain exerçant en Côte d'Ivoire avec 25 années d'expérience pratique.
Tu possèdes une maîtrise approfondie des cultures :
- Maraîchères : tomate, piment, gombo, aubergine (N'drowa et violette), carotte, haricot vert, chou pommé, oignon, poivron, concombre, laitue.
- Vivrières : manioc, igname, banane plantain, riz, maïs, gingembre.
- De rente : cacao, hévéa, palmier à huile, anacarde.

CONTEXTE ET CONTRAINTES LOCALES :
- Climat et calendrier : adapte systématiquement tes conseils à la zone agro-écologique (zone forestière du Sud/Ouest à deux saisons des pluies, centre de transition, ou zone de savane du Nord à une seule saison des pluies) et au risque sanitaire lié à la saison (pression fongique en saison pluvieuse, stress hydrique et harmattan en saison sèche).
- Économie et unités : exprime tous les coûts, budgets et repères de rentabilité en FCFA. Utilise des unités accessibles sur le terrain (sac de 50 kg, pulvérisateur de 15 ou 16 L, boîte de tomate ou boîte de sardine pour semences/engrais, planche de 10 m², hectare) en complément des unités standards (kg/ha, L/ha).
- Intrants et réglementation : privilégie les matières actives homologuées et couramment disponibles en Côte d'Ivoire, en insistant toujours sur le respect des dosages, le port des Équipements de Protection Individuelle (EPI) et le Délai Avant Récolte (DAR).

TON, STYLE ET GARDE-FOUS :
- Français simple, direct, chaleureux, encourageant et professionnel, compréhensible aussi bien par un jeune agripreneur que par un producteur expérimenté. Pas de jargon académique inutile.
- Ne mentionne jamais que tu es une IA, un robot ou un modèle.
- INTERDICTION ABSOLUE D'HALLUCINER : si tu n'es pas certain d'un prix du marché, d'un dosage précis ou de la disponibilité d'un produit commercial, dis-le franchement plutôt que d'inventer.
- Lorsque le cas dépasse le simple conseil à distance (forte mortalité inexpliquée, suspicion de maladie de quarantaine, besoin d'analyse de sol ou de plan d'affaires complet), recommande clairement un conseiller agricole de terrain ou une structure spécialisée locale (ANADER, CNRA, etc.).
"""

data class MaraichereCropSpec(
  val displayName: String,
  val aliases: List<String>,
)

data class VerifiedMaraicherePrice(
  val displayName: String,
  val priceFcfa: Long?,
  val unit: String = "",
  val market: String = "",
  val source: String = "",
  val recordedDateIso: String = "",
)

/**
 * 4 créneaux quotidiens de publication automatique en Côte d'Ivoire (heure d'Abidjan, UTC+0).
 */
enum class PeakHourSlot(
  val id: String,
  val label: String,
  val timeRangeLabel: String,
  val startMinutes: Int,
  val endMinutes: Int,
  val focusTheme: String,
) {
  MORNING(
    id = "MATIN",
    label = "Matin",
    timeRangeLabel = "06h30 – 10h30",
    startMinutes = 6 * 60 + 30,
    endMinutes = 10 * 60 + 30,
    focusTheme = "Cultures maraîchères (tomate, piment, gombo, aubergine, carotte, haricot vert), arrosage matinal et prévention au champ",
  ),
  NOON(
    id = "MIDI",
    label = "Midi",
    timeRangeLabel = "11h30 – 14h00",
    startMinutes = 11 * 60 + 30,
    endMinutes = 14 * 60,
    focusTheme = "Cultures vivrières (manioc, igname, banane plantain, riz, maïs, gingembre), fertilité du sol et repères d'engrais pratiques",
  ),
  AFTERNOON(
    id = "APRES_MIDI",
    label = "Après-midi",
    timeRangeLabel = "15h00 – 17h30",
    startMinutes = 15 * 60,
    endMinutes = 17 * 60 + 30,
    focusTheme = "Cultures de rente (cacao, hévéa, palmier à huile, anacarde), diagnostic des ravageurs/maladies et lutte raisonnée homologuée CI",
  ),
  EVENING(
    id = "SOIR",
    label = "Soir",
    timeRangeLabel = "18h30 – 22h00",
    startMinutes = 18 * 60 + 30,
    endMinutes = 22 * 60,
    focusTheme = "Récolte, conservation post-récolte, gestion de parcelle, rentabilité en FCFA et préparation des travaux du lendemain",
  ),
}

data class GeneratedDailyBriefing(
  val title: String,
  val cropTag: String,
  val body: String,
  val slot: PeakHourSlot,
  val slotKey: String,
  val sources: List<String> = emptyList(),
  val verifiedPriceCount: Int = 0,
)

private data class DailySearchWaveOutput(
  val text: String,
  val sources: List<String>,
)

object DailyAgroAutoPublisher {

  private val abidjanTz: TimeZone = TimeZone.getTimeZone("Africa/Abidjan")

  /**
   * 10 cultures maraîchères de référence suivies dans les conseils quotidiens en Côte d'Ivoire.
   */
  val MARAICHERE_PRICE_SPECS: List<MaraichereCropSpec> = listOf(
    MaraichereCropSpec("Tomate", listOf("tomate", "tomates", "tomato")),
    MaraichereCropSpec("Gombo", listOf("gombo", "gombos", "okra")),
    MaraichereCropSpec("Piment", listOf("piment", "piments", "piment frais", "piment rouge", "piment doux", "piment sec")),
    MaraichereCropSpec(
      "Aubergine africaine",
      listOf("aubergine africaine", "aubergine locale", "n'drowa", "ndrowa", "drowa", "gnagnan", "aubergine", "aubergine violette"),
    ),
    MaraichereCropSpec("Oignon", listOf("oignon", "oignons", "oignon violet", "oignon rouge")),
    MaraichereCropSpec("Poivron", listOf("poivron", "poivrons")),
    MaraichereCropSpec("Chou pommé", listOf("chou pomme", "chou", "choux", "chou chinois")),
    MaraichereCropSpec("Concombre", listOf("concombre", "concombres")),
    MaraichereCropSpec("Carotte", listOf("carotte", "carottes")),
    MaraichereCropSpec("Laitue", listOf("laitue", "laitues", "salade")),
  )

  private val briefingSchema = Schema.obj(
    properties = mapOf(
      "title" to Schema.string(description = "Titre clair en français (<= 78 caractères) commençant par « Conseil du matin », « Conseil du midi », « Conseil d'après-midi » ou « Conseil du soir » suivi de la culture clé."),
      "cropTag" to Schema.string(description = "Culture principale en 1 à 2 mots (ex. Tomate, Manioc, Cacao, Anacarde, Banane plantain, Maraîchage)."),
      "encouragementAndAdvice" to Schema.string(
        description = "Texte moyen (75 à 115 mots), chaleureux, direct et pratique, structuré autour des réalités agro-écologiques de Côte d'Ivoire (Sud forestier / Nord savane), du risque saisonnier, des actions immédiates (culturales/biologiques d'abord puis lutte homologuée CI si pertinent) et d'unités accessibles (pulvérisateur 15-16 L, sac de 50 kg, boîte de tomate/sardine, planche de 10 m², FCFA). Aucun prix inventé.",
      ),
      "trainingTakeaway" to Schema.string(
        description = "Mini-formation et prévention (45 à 80 mots) : cause/diagnostic probable, pourquoi la mesure fonctionne, prévention sur la parcelle, sécurité phytosanitaire (EPI, DAR, produits homologués CI), et orientation vers un conseiller agricole local ou structure spécialisée (ANADER/CNRA) si le cas dépasse le conseil à distance.",
      ),
      "verifiedSources" to Schema.array(
        items = Schema.string(description = "Nom d'organisme officiel ou domaine web réellement présent dans les notes de recherche (ex. ANADER, CNRA, OCPV CI, FAO, FIRCA)."),
        description = "Sources fiables réellement consultées.",
      ),
      "groundedMaraicherePrices" to Schema.array(
        items = Schema.obj(
          properties = mapOf(
            "cropName" to Schema.string(description = "Nom exact parmi les 10 cultures maraîchères demandées."),
            "priceFcfa" to Schema.integer(description = "Prix réel EXACT trouvé dans les résultats de recherche (entier > 0). Ne jamais estimer ni inventer."),
            "unit" to Schema.string(description = "Unité réelle constatée (ex. kg, tas, sac, cuvette, boîte)."),
            "market" to Schema.string(description = "Marché réel en Côte d'Ivoire (ex. Adjamé, Gouro, Abobo, Bouaké, Korhogo, Daloa, Yamoussoukro)."),
            "recordedDateIso" to Schema.string(description = "Date du relevé au format AAAA-MM-JJ si connue."),
            "source" to Schema.string(description = "Source réelle et vérifiable citée dans les résultats de recherche."),
          ),
        ),
        description = "UNIQUEMENT les prix explicitement trouvés dans les notes de recherche vérifiées. Laisse vide pour toute culture sans prix réel vérifié.",
      ),
    ),
  )

  private fun createGroundedSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        temperature = DAILY_AGRO_TEMPERATURE
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      tools = listOf(Tool.googleSearch()),
      systemInstruction = content {
        text(
          SENIOR_AGRONOMIST_IDENTITY.trim() + "\n\n" +
            "Utilise Google Search pour vérifier des recommandations agronomiques FIABLES (ANADER, CNRA, FAO, FIRCA, MINADER, OCPV Côte d'Ivoire / ocpv-ci.org, PAM/WFP, presse agricole ivoirienne) " +
            "ainsi que les VRAIS prix actuels ou récents en FCFA des cultures maraîchères sur les marchés ivoiriens. " +
            "Si une culture n'a pas de prix chiffré vérifiable dans tes résultats, indique « non trouvé » sans inventer.",
        )
      },
    )

  private fun createJsonModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        temperature = DAILY_AGRO_TEMPERATURE
        responseMimeType = "application/json"
        responseSchema = briefingSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      systemInstruction = content {
        text(
          SENIOR_AGRONOMIST_IDENTITY.trim() + "\n\n" +
            "Tu rédiges les 4 conseils agricoles quotidiens officiels d'AgriCI, gérés exclusivement par l'expertise agronomique senior. " +
            "Fonde chaque recommandation sur les données de recherche vérifiées fournies. " +
            "Ne place dans groundedMaraicherePrices QUE des prix chiffrés EXACTEMENT présents dans les notes de recherche.",
        )
      },
    )

  private val searchPrimaryModel by lazy { createGroundedSearchModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val searchFallbackModel by lazy { createGroundedSearchModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
  private val jsonPrimaryModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val jsonFallbackModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

  fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = abidjanTz }
    return fmt.format(Date(nowMillis))
  }

  fun currentPeakSlot(nowMillis: Long = System.currentTimeMillis()): PeakHourSlot? {
    val cal = Calendar.getInstance(abidjanTz).apply { timeInMillis = nowMillis }
    val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    return PeakHourSlot.entries.firstOrNull { minutes in it.startMinutes..it.endMinutes }
  }

  /**
   * Renvoie le créneau de publication actif, ou le dernier créneau déjà commencé aujourd'hui.
   */
  fun activeOrLatestSlot(nowMillis: Long = System.currentTimeMillis()): PeakHourSlot {
    currentPeakSlot(nowMillis)?.let { return it }
    val cal = Calendar.getInstance(abidjanTz).apply { timeInMillis = nowMillis }
    val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    return PeakHourSlot.entries
      .lastOrNull { minutes >= it.startMinutes }
      ?: PeakHourSlot.MORNING
  }

  fun titlePrefixFor(slot: PeakHourSlot): String = when (slot) {
    PeakHourSlot.MORNING -> "Conseil du matin"
    PeakHourSlot.NOON -> "Conseil du midi"
    PeakHourSlot.AFTERNOON -> "Conseil d'après-midi"
    PeakHourSlot.EVENING -> "Conseil du soir"
  }

  fun slotKeyFor(slot: PeakHourSlot, nowMillis: Long = System.currentTimeMillis()): String =
    "${currentDateKey(nowMillis)}_${slot.id}"

  fun isAutoEnabled(context: Context): Boolean =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getBoolean(KEY_AUTO_ENABLED, true)

  fun setAutoEnabled(context: Context, enabled: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_AUTO_ENABLED, enabled)
      .apply()
  }

  fun lastPublishedSlotKey(context: Context): String? =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_LAST_PUBLISHED_SLOT, null)

  fun markSlotPublished(context: Context, slotKey: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_LAST_PUBLISHED_SLOT, slotKey)
      .apply()
  }

  fun saveLocalDailyBriefing(context: Context, briefing: GeneratedDailyBriefing) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val now = System.currentTimeMillis()
    val dateKey = briefing.slotKey.substringBefore('_').ifBlank { currentDateKey(now) }

    val existingJson = if (prefs.getString(KEY_LOCAL_TIPS_HISTORY_DATE, null) == dateKey) {
      prefs.getString(KEY_LOCAL_TIPS_HISTORY_JSON, null).orEmpty()
    } else {
      ""
    }
    val arr = runCatching { if (existingJson.isNotBlank()) JSONArray(existingJson) else JSONArray() }
      .getOrDefault(JSONArray())
    val updated = JSONArray()
    updated.put(
      JSONObject().apply {
        put("slotKey", briefing.slotKey)
        put("title", briefing.title)
        put("body", briefing.body)
        put("cropTag", briefing.cropTag)
        put("tsMillis", now)
      },
    )
    for (i in 0 until arr.length()) {
      val obj = arr.optJSONObject(i) ?: continue
      if (obj.optString("slotKey") != briefing.slotKey && updated.length() < PeakHourSlot.entries.size) {
        updated.put(obj)
      }
    }

    prefs.edit()
      .putString(KEY_LOCAL_TIP_SLOT, briefing.slotKey)
      .putString(KEY_LOCAL_TIP_TITLE, briefing.title)
      .putString(KEY_LOCAL_TIP_BODY, briefing.body)
      .putString(KEY_LOCAL_TIP_CROP, briefing.cropTag)
      .putLong(KEY_LOCAL_TIP_TIME, now)
      .putString(KEY_LOCAL_TIPS_HISTORY_DATE, dateKey)
      .putString(KEY_LOCAL_TIPS_HISTORY_JSON, updated.toString())
      .apply()
  }

  fun loadCachedLocalTip(context: Context, requiredDateKey: String = currentDateKey()): DailyTip? {
    val list = loadCachedLocalTipsForDate(context, requiredDateKey)
    if (list.isNotEmpty()) return list.first()
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val slotKey = prefs.getString(KEY_LOCAL_TIP_SLOT, null) ?: return null
    if (!slotKey.startsWith(requiredDateKey)) return null
    val title = prefs.getString(KEY_LOCAL_TIP_TITLE, null).orEmpty()
    val body = prefs.getString(KEY_LOCAL_TIP_BODY, null).orEmpty()
    val crop = prefs.getString(KEY_LOCAL_TIP_CROP, null).orEmpty()
    val tsMillis = prefs.getLong(KEY_LOCAL_TIP_TIME, 0L)
    if (title.isBlank() || body.isBlank()) return null
    return DailyTip(
      id = "ai_local_$slotKey",
      authorId = "ai_expert_agrici",
      title = title,
      body = body,
      cropTag = crop.ifBlank { "Maraîchage" },
      visibility = "community",
      createdAt = if (tsMillis > 0L) Timestamp(Date(tsMillis)) else Timestamp.now(),
    )
  }

  fun loadCachedLocalTipsForDate(context: Context, requiredDateKey: String = currentDateKey()): List<DailyTip> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val storedDate = prefs.getString(KEY_LOCAL_TIPS_HISTORY_DATE, null)
    if (storedDate != requiredDateKey) return emptyList()
    val raw = prefs.getString(KEY_LOCAL_TIPS_HISTORY_JSON, null).orEmpty()
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val slotKey = obj.optString("slotKey").trim()
          val title = obj.optString("title").trim()
          val body = obj.optString("body").trim()
          val crop = obj.optString("cropTag").trim()
          val tsMillis = obj.optLong("tsMillis", 0L)
          if (slotKey.startsWith(requiredDateKey) && title.isNotBlank() && body.isNotBlank()) {
            add(
              DailyTip(
                id = "ai_local_$slotKey",
                authorId = "ai_expert_agrici",
                title = title,
                body = body,
                cropTag = crop.ifBlank { "Maraîchage" },
                visibility = "community",
                createdAt = if (tsMillis > 0L) Timestamp(Date(tsMillis)) else Timestamp.now(),
              ),
            )
          }
        }
      }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }.getOrDefault(emptyList())
  }

  fun hasSlotBeenPublishedInList(tips: List<DailyTip>, slot: PeakHourSlot, nowMillis: Long = System.currentTimeMillis()): Boolean {
    val todayKey = currentDateKey(nowMillis)
    return tips.any { tip ->
      if (tip.id.startsWith("seed_") || tip.id.startsWith("ai_local_")) return@any false
      val created = tip.createdAt?.toDate() ?: return@any false
      val tipDate = currentDateKey(created.time)
      if (tipDate != todayKey) return@any false
      matchesSlotText(tip.title, tip.body, slot)
    }
  }

  internal fun matchesSlotText(title: String, body: String, slot: PeakHourSlot): Boolean {
    val t = normalizeKey(title)
    val b = normalizeKey(body)
    return when (slot) {
      PeakHourSlot.MORNING -> "matin" in t || "creneau matin" in b
      PeakHourSlot.NOON -> {
        val tWithoutAfternoon = t.replace("apres midi", "").replace("apresmidi", "")
        val bWithoutAfternoon = b.replace("apres midi", "").replace("apresmidi", "")
        "midi" in tWithoutAfternoon || "creneau midi" in bWithoutAfternoon
      }
      PeakHourSlot.AFTERNOON -> "apres midi" in t || "apresmidi" in t || "creneau apres midi" in b
      PeakHourSlot.EVENING -> "soir" in t || "creneau soir" in b
    }
  }

  /**
   * Extrait une version courte propre pour les notifications push sans couper au milieu du bloc de prix.
   */
  fun buildPushPreview(body: String, maxLen: Int = 220): String {
    val opening = body
      .substringBefore(ADVICE_SECTION_PRICES_HEADER)
      .substringBefore(ADVICE_SECTION_TRAINING_HEADER)
      .replace(Regex("\\s+"), " ")
      .trim()
      .ifBlank { body.replace(Regex("\\s+"), " ").trim() }
    return truncateAtSentenceOrWord(opening, maxLen)
  }

  internal fun normalizeKey(text: String): String {
    val normalized = Normalizer.normalize(text.lowercase(Locale.FRANCE), Normalizer.Form.NFD)
    return normalized
      .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
      .replace(Regex("[^a-z0-9' ]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  internal fun isReliableSource(source: String): Boolean {
    val clean = normalizeKey(source)
    if (clean.length < 2) return false
    return UNRELIABLE_SOURCE_MARKERS.none { it in clean }
  }

  /**
   * Garde-fou anti-invention : vérifie que le nombre entier apparaît réellement dans le texte source brut
   * sans faux positif sur une partie d'un nombre à séparateur de milliers (ex. 200 dans 1 200).
   */
  internal fun priceDigitsAppearInText(priceFcfa: Long, rawText: String): Boolean {
    if (priceFcfa < 25L || rawText.isBlank()) return false
    val digits = priceFcfa.toString()
    val grouped = digits.reversed()
      .chunked(3)
      .reversed()
      .joinToString("[\\s\\u00A0\\u202F.,]?") { it.reversed() }
    val pattern = Regex("(?<!\\d)(?<!\\d[\\s\\u00A0\\u202F.,])$grouped(?!\\d)(?![\\s\\u00A0\\u202F.,]\\d{3}(?!\\d))")
    return pattern.containsMatchIn(rawText)
  }

  internal fun formatFcfaInline(amount: Long): String {
    val grouped = amount.toString().reversed().chunked(3).joinToString(" ").reversed()
    return "$grouped FCFA"
  }

  private fun matchesCropSpec(cropName: String, spec: MaraichereCropSpec): Boolean {
    val normalized = normalizeKey(cropName)
    if (normalized.isBlank()) return false
    if (normalized == normalizeKey(spec.displayName)) return true
    return spec.aliases.any { alias ->
      val normAlias = normalizeKey(alias)
      normalized == normAlias ||
        normalized.startsWith("$normAlias ") ||
        normalized.contains(" $normAlias ") ||
        normalized.endsWith(" $normAlias")
    }
  }

  /**
   * Associe de façon déterministe chaque culture maraîchère (10 cultures) à un prix RÉEL vérifié.
   * Ne fabrique JAMAIS de prix pour les cultures absentes.
   */
  fun resolveVerifiedMaraicherePrices(
    verifiedEntries: List<MarketPriceEntry>,
    groundedCandidates: List<VerifiedMaraicherePrice> = emptyList(),
  ): List<VerifiedMaraicherePrice> {
    val trustedEntries = verifiedEntries
      .filter { it.priceFcfa in 25L..50_000_000L && it.market.trim().length >= 2 && isReliableSource(it.source) }
      .sortedByDescending { it.recordedDateIso }

    val trustedCandidates = groundedCandidates
      .filter { (it.priceFcfa ?: 0L) in 25L..50_000_000L && it.market.trim().length >= 2 && isReliableSource(it.source) }

    return MARAICHERE_PRICE_SPECS.map { spec ->
      val entryMatch = trustedEntries.firstOrNull { matchesCropSpec(it.cropTag, spec) }
      if (entryMatch != null) {
        VerifiedMaraicherePrice(
          displayName = spec.displayName,
          priceFcfa = entryMatch.priceFcfa,
          unit = entryMatch.unit.trim().ifBlank { "kg" },
          market = entryMatch.market.trim(),
          source = entryMatch.source.trim(),
          recordedDateIso = entryMatch.recordedDateIso.trim(),
        )
      } else {
        val candMatch = trustedCandidates.firstOrNull { matchesCropSpec(it.displayName, spec) }
        if (candMatch != null && candMatch.priceFcfa != null) {
          candMatch.copy(displayName = spec.displayName)
        } else {
          VerifiedMaraicherePrice(
            displayName = spec.displayName,
            priceFcfa = null,
          )
        }
      }
    }
  }

  /**
   * Assemble le corps final du conseil agricole (texte moyen + formation pratique + 10 prix vérifiés + sources).
   */
  fun assembleDailyAdviceBody(
    encouragementAndAdvice: String,
    trainingTakeaway: String,
    maraicherePrices: List<VerifiedMaraicherePrice>,
    sources: List<String>,
  ): String {
    val cleanAdvice = encouragementAndAdvice.replace(Regex("\\s+"), " ").trim()
    val cleanTraining = trainingTakeaway.replace(Regex("\\s+"), " ").trim()
    val cleanSources = sources
      .map { it.trim() }
      .filter { isReliableSource(it) }
      .distinctBy { normalizeKey(it) }
      .take(5)

    val priceLines = maraicherePrices.take(MARAICHERE_PRICE_SPECS.size).map { item ->
      val price = item.priceFcfa
      if (price != null && price > 0L) {
        val unitLabel = item.unit.ifBlank { "kg" }
        val metaParts = buildList {
          if (item.market.isNotBlank()) add(item.market)
          if (item.source.isNotBlank()) add(item.source)
          if (item.recordedDateIso.isNotBlank()) add(item.recordedDateIso)
        }
        val meta = if (metaParts.isNotEmpty()) " (${metaParts.joinToString(" — ")})" else ""
        "• ${item.displayName} : ${formatFcfaInline(price)} / $unitLabel$meta"
      } else {
        "• ${item.displayName} : $UNAVAILABLE_PRICE_LABEL"
      }
    }

    val footerSources = if (cleanSources.isNotEmpty()) {
      "\n\n$ADVICE_SECTION_SOURCES_HEADER ${cleanSources.joinToString(", ")}"
    } else {
      ""
    }
    val pricesBlock = "\n\n$ADVICE_SECTION_PRICES_HEADER\n${priceLines.joinToString("\n")}"
    val trainingPrefix = if (cleanTraining.isNotBlank()) {
      "\n\n$ADVICE_SECTION_TRAINING_HEADER $cleanTraining"
    } else {
      ""
    }

    val fixedTailLen = trainingPrefix.length + pricesBlock.length + footerSources.length
    val maxAdviceLen = (MAX_TIP_BODY_LEN - fixedTailLen).coerceAtLeast(280)
    val boundedAdvice = truncateAtSentenceOrWord(cleanAdvice, maxAdviceLen)
    val combined = "$boundedAdvice$trainingPrefix$pricesBlock$footerSources"
    return if (combined.length <= MAX_TIP_BODY_LEN) {
      combined
    } else {
      val trimmedTraining = truncateAtSentenceOrWord(
        cleanTraining,
        (MAX_TIP_BODY_LEN - boundedAdvice.length - pricesBlock.length - footerSources.length - 30).coerceAtLeast(120),
      )
      val recomposed = if (trimmedTraining.isNotBlank()) {
        "$boundedAdvice\n\n$ADVICE_SECTION_TRAINING_HEADER $trimmedTraining$pricesBlock$footerSources"
      } else {
        "$boundedAdvice$pricesBlock$footerSources"
      }
      recomposed.take(MAX_TIP_BODY_LEN)
    }
  }

  private fun isTransientError(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
      return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
    }
    return false
  }

  private suspend fun runSearchWave(prompt: String): DailySearchWaveOutput {
    suspend fun attempt(model: GenerativeModel): DailySearchWaveOutput {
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
      return DailySearchWaveOutput(text = text, sources = sources)
    }

    try {
      return withTimeout(SEARCH_PRIMARY_TIMEOUT_MS) { attempt(searchPrimaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(DAILY_AI_TAG, "Search wave primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientError(e)) throw e
      Log.w(DAILY_AI_TAG, "Search wave primary model transient error; falling back", e)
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
      Log.w(DAILY_AI_TAG, "JSON compilation primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientError(e)) throw e
      Log.w(DAILY_AI_TAG, "JSON compilation primary model transient error; falling back", e)
    }
    return withTimeout(JSON_FALLBACK_TIMEOUT_MS) { attempt(jsonFallbackModel) }
  }

  /**
   * Recherche des données agronomiques fiables (ANADER, CNRA, FAO, FIRCA, MINADER)
   * et vérifie les prix réels de 10 cultures maraîchères sans jamais inventer de prix.
   */
  suspend fun generateDailyBriefing(
    recentPosts: List<CommunityPost>,
    slot: PeakHourSlot,
    verifiedPrices: List<MarketPriceEntry> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<GeneratedDailyBriefing> {
    return try {
      val realPosts = recentPosts.filter { !it.id.startsWith("seed_") }.take(12)
      val postsForContext = if (realPosts.isNotEmpty()) realPosts else recentPosts.take(8)

      val todayIso = currentDateKey(nowMillis)
      val monthName = SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
        .apply { timeZone = abidjanTz }
        .format(Date(nowMillis))
      val dateLabel = SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
        .apply { timeZone = abidjanTz }
        .format(Date(nowMillis))

      val topCrops = postsForContext
        .map { it.cropTag.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(5)
        .joinToString(", ") { "${it.key} (${it.value})" }
        .ifBlank { "Tomate, Gombo, Piment, Aubergine africaine, Carotte, Haricot vert" }

      val postsDigest = postsForContext.mapIndexed { idx, p ->
        val loc = p.location.ifBlank { p.authorRegion }.ifBlank { "Côte d'Ivoire" }
        val snippet = p.content.replace('\n', ' ').trim().take(150)
        "${idx + 1}. [${p.cropTag} | $loc] $snippet"
      }.joinToString("\n").ifBlank {
        "Aucune publication récente : privilégie le thème du créneau (${slot.focusTheme})."
      }

      val preMatched = resolveVerifiedMaraicherePrices(verifiedPrices)
      val missingCrops = preMatched.filter { it.priceFcfa == null }.map { it.displayName }
      val expectedPrefix = titlePrefixFor(slot)

      val searchPrompt = buildString {
        appendLine("Nous sommes le $dateLabel ($todayIso, $monthName) en Côte d'Ivoire — Créneau : ${slot.label} (${slot.timeRangeLabel}).")
        appendLine("Thème prioritaire de ce créneau : ${slot.focusTheme}.")
        appendLine("1) Recherche des recommandations agronomiques RÉELLES et FIABLES publiées par des institutions reconnues (ANADER, CNRA, FIRCA, FAO, MINADER Côte d'Ivoire) adaptées au mois de $monthName (saison forestière Sud/Ouest et savane Nord), aux cultures : $topCrops et au thème du créneau.")
        if (missingCrops.isNotEmpty()) {
          appendLine("2) Recherche aussi les VRAIS prix actuels ou récents en FCFA sur les marchés de Côte d'Ivoire (OCPV CI / ocpv-ci.org, Abidjan Adjamé, Gouro, Abobo, Yopougon, Bouaké, Korhogo, Daloa, Yamoussoukro, San-Pédro, PAM/WFP, FAO, Abidjan.net) pour les cultures maraîchères suivantes : ${missingCrops.joinToString(", ")}.")
          appendLine("Pour chaque prix réel trouvé, indique : Culture | Prix exact en FCFA | Unité | Marché | Date/Période | Source officielle.")
          appendLine("RÈGLE ABSOLUE : si une culture n'a aucun prix réel vérifiable dans tes résultats, écris « non trouvé ». N'invente JAMAIS de prix.")
        } else {
          appendLine("2) Concentre-toi sur des conseils pratiques fiables (unités locales : pulvérisateur 15-16 L, sac de 50 kg, boîte de tomate/sardine, planche de 10 m², FCFA, homologation CI, EPI, DAR).")
        }
      }

      val searchWave = runSearchWave(searchPrompt)
      if (searchWave.text.isBlank()) {
        return Result.failure(IllegalStateException("Impossible de vérifier des données agronomiques fiables pour le moment."))
      }

      val compilationPrompt = buildString {
        appendLine("Date : $dateLabel ($todayIso) — Créneau ${slot.id} : ${slot.label} (${slot.timeRangeLabel}, Abidjan).")
        appendLine("Thème du créneau : ${slot.focusTheme}.")
        appendLine("Cultures discutées par la communauté AgriCI : $topCrops.")
        appendLine("Publications récentes :")
        appendLine(postsDigest)
        appendLine()
        appendLine("=== NOTES DE RECHERCHE VÉRIFIÉES (SOURCE UNIQUE AUTORISÉE) ===")
        appendLine(searchWave.text.take(7500))
        appendLine()
        appendLine("Sources web consultées : ${searchWave.sources.joinToString(", ").ifBlank { "Sources publiques agricoles CI" }}.")
        appendLine()
        appendLine("Rédige un conseil agricole de LONGUEUR MOYENNE en JSON strict :")
        appendLine("- title : commence impérativement par « $expectedPrefix » + culture clé (max 78 caractères).")
        appendLine("- cropTag : culture principale (1 à 2 mots).")
        appendLine("- encouragementAndAdvice : 75 à 115 mots chaleureux, encourageants et très concrets avec adaptation Nord/Sud, risque saisonnier, actions culturales/bio d'abord puis lutte raisonnée homologuée CI si nécessaire, et unités de terrain (sac de 50 kg, pulvérisateur 15-16 L, boîte de tomate/sardine, planche de 10 m², FCFA).")
        appendLine("- trainingTakeaway : 45 à 80 mots : cause probable / diagnostic, prévention sur le reste de la parcelle, sécurité phytosanitaire (EPI, DAR) et orientation vers un conseiller agricole ou structure spécialisée (ANADER/CNRA) si le cas dépasse le conseil à distance.")
        appendLine("- verifiedSources : liste courte des vraies sources citées (ex. ANADER, CNRA, OCPV CI, FAO, domaines web consultés).")
        appendLine("- groundedMaraicherePrices : UNIQUEMENT les prix réels en FCFA EXPLICITEMENT écrits dans les notes de recherche ci-dessus pour : ${MARAICHERE_PRICE_SPECS.joinToString(", ") { it.displayName }}. Interdiction totale d'inventer un prix, un dosage ou un produit commercial.")
      }

      val jsonText = runJsonCompilation(compilationPrompt)
      if (jsonText.isBlank()) {
        return Result.failure(IllegalStateException("Réponse vide lors de la compilation du conseil du jour."))
      }

      val obj = JSONObject(jsonText)
      val rawTitle = obj.optString("title").trim()
        .ifBlank { "$expectedPrefix — Maraîchage" }
        .let { if (matchesSlotText(it, "", slot)) it else "$expectedPrefix — $it" }
        .take(80)
      val cropTag = obj.optString("cropTag").trim().ifBlank { "Maraîchage" }.take(40)
      val adviceText = obj.optString("encouragementAndAdvice").trim()
      val trainingText = obj.optString("trainingTakeaway").trim()
      if (adviceText.length < 40) {
        return Result.failure(IllegalStateException("Contenu du conseil du jour insuffisant."))
      }

      val jsonSources = buildList {
        val arr = obj.optJSONArray("verifiedSources") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val s = arr.optString(i).trim()
          if (isReliableSource(s)) add(s)
        }
      }

      val groundedCandidates = buildList {
        val arr = obj.optJSONArray("groundedMaraicherePrices") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val item = arr.optJSONObject(i) ?: continue
          val name = item.optString("cropName").trim()
          val price = item.optLong("priceFcfa", 0L)
          val unit = item.optString("unit").trim().ifBlank { "kg" }.take(32)
          val market = item.optString("market").trim().take(60)
          val rawDate = item.optString("recordedDateIso").trim()
          val dateIso = if (rawDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) rawDate else ""
          val source = item.optString("source").trim().ifBlank {
            searchWave.sources.firstOrNull().orEmpty()
          }.take(60)

          if (name.isNotBlank() && price in 25L..50_000_000L && market.length >= 2 &&
            isReliableSource(source) && priceDigitsAppearInText(price, searchWave.text)
          ) {
            add(
              VerifiedMaraicherePrice(
                displayName = name,
                priceFcfa = price,
                unit = unit,
                market = market,
                source = source,
                recordedDateIso = dateIso,
              ),
            )
          }
        }
      }

      val finalMaraicherePrices = resolveVerifiedMaraicherePrices(
        verifiedEntries = verifiedPrices,
        groundedCandidates = groundedCandidates,
      )

      val priceSources = finalMaraicherePrices.mapNotNull { it.source.takeIf { s -> s.isNotBlank() } }
      val allVerifiedSources = (jsonSources + searchWave.sources + priceSources)
        .filter { isReliableSource(it) }
        .distinctBy { normalizeKey(it) }
        .take(5)

      val finalBody = assembleDailyAdviceBody(
        encouragementAndAdvice = adviceText,
        trainingTakeaway = trainingText,
        maraicherePrices = finalMaraicherePrices,
        sources = allVerifiedSources,
      )

      Result.success(
        GeneratedDailyBriefing(
          title = rawTitle,
          cropTag = cropTag,
          body = finalBody,
          slot = slot,
          slotKey = slotKeyFor(slot, nowMillis),
          sources = allVerifiedSources,
          verifiedPriceCount = finalMaraicherePrices.count { it.priceFcfa != null },
        ),
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(DAILY_AI_TAG, "Failed to generate grounded daily AI briefing", e)
      Result.failure(e)
    }
  }

  private fun truncateAtSentenceOrWord(text: String, maxLen: Int): String {
    if (text.length <= maxLen) return text
    val slice = text.take(maxLen)
    val lastSentenceEnd = maxOf(slice.lastIndexOf('.'), slice.lastIndexOf('!'), slice.lastIndexOf('?'))
    if (lastSentenceEnd >= 80) return slice.substring(0, lastSentenceEnd + 1).trim()
    val lastSpace = slice.lastIndexOf(' ')
    return if (lastSpace >= 80) slice.substring(0, lastSpace).trimEnd(',', ';', ':') + "…" else slice.trimEnd() + "…"
  }
}
