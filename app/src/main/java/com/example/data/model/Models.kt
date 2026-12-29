package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val gender: String = "",
  val region: String = "",
  val cityCommune: String = "",
  val crops: List<String> = emptyList(),
  val notificationsEnabled: Boolean = true,
  val followedFarmerIds: List<String> = emptyList(),
  val bio: String = "",
  val whatsappNumber: String = "",
  val phoneNumber: String = "",
  val photoUrl: String = "",
  val role: String = "",
  val roles: List<String> = emptyList(),
  val businessName: String = "",
  val farmSize: String = "",
  val productionZone: String = "",
  val inCooperative: Boolean = false,
  val cooperativeName: String = "",
  val purchaseVolume: String = "",
  val targetZones: List<String> = emptyList(),
  val paymentMethods: List<String> = emptyList(),
  val inputCategories: List<String> = emptyList(),
  val deliveryService: String = "",
  val physicalAddress: String = "",
  val businessCatalog: String = "",
  val advisorSpecialties: List<String> = emptyList(),
  val qualificationExperience: String = "",
  val supportModes: List<String> = emptyList(),
  val profileVisible: Boolean = true,
  val showCity: Boolean = true,
  val showWhatsapp: Boolean = true,
  val showPhone: Boolean = true,
  val verifiedMember: Boolean = false,
  @get:PropertyName("isVerified") @PropertyName("isVerified") val verifiedAccount: Boolean = false,
  val verifiedUntilMillis: Long = 0L,
  val verifiedAt: Timestamp? = null,
  val verifiedUntil: Timestamp? = null,
  val dailyDiagnosticsCount: Int = 0,
  val lastDiagnosticDate: String? = null,
  val activeListingsCount: Int = 0,
  val referralCode: String = "",
  val referredByCode: String = "",
  val referredByUserId: String = "",
  val referralRewardGranted: Boolean = false,
  val referralCount: Int = 0,
  @ServerTimestamp val firstLoginAt: Timestamp? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun effectiveCity(): String = cityCommune.ifBlank { region }
  fun effectiveRoles(): List<String> =
    (roles + listOf(role))
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .ifEmpty { listOf(IvorianConstants.USER_ROLES.first()) }
  fun effectiveVerifiedUntilMillis(): Long =
    verifiedUntil?.toDate()?.time ?: verifiedUntilMillis
  fun isCurrentlyVerified(nowMillis: Long = System.currentTimeMillis()): Boolean {
    val flag = verifiedMember || verifiedAccount
    val millisOk = verifiedUntilMillis == 0L || verifiedUntilMillis > nowMillis
    val tsOk = verifiedUntil == null || verifiedUntil.toDate().time > nowMillis
    return flag && millisOk && tsOk
  }
  fun isProducerRole(): Boolean =
    effectiveRoles().any { it.equals("Producteur", ignoreCase = true) || it.equals("Agriculteur", ignoreCase = true) }
}

data class ProfileSetupDetails(
  val businessName: String = "",
  val farmSize: String = "",
  val productionZone: String = "",
  val inCooperative: Boolean = false,
  val cooperativeName: String = "",
  val purchaseVolume: String = "",
  val targetZones: List<String> = emptyList(),
  val paymentMethods: List<String> = emptyList(),
  val inputCategories: List<String> = emptyList(),
  val deliveryService: String = "",
  val physicalAddress: String = "",
  val businessCatalog: String = "",
  val advisorSpecialties: List<String> = emptyList(),
  val qualificationExperience: String = "",
  val supportModes: List<String> = emptyList(),
  val referralCode: String = "",
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
  @DocumentId val id: String = "",
  val referrerUserId: String = "",
  val referrerCode: String = "",
  val referredUserId: String = "",
  val referredName: String = "",
  val status: String = "pending",
  val rewardDays: Long = IvorianConstants.REFERRAL_REWARD_DAYS,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val reviewedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PublicMember(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val role: String = "",
  val photoUrl: String = "",
  val profileVisible: Boolean = true,
  val cityCommune: String = "",
  val whatsappNumber: String = "",
  val phoneNumber: String = "",
  val starsCount: Long = 0L,
  val postsCount: Long = 0L,
  val commentsCount: Long = 0L,
  val likesReceived: Long = 0L,
  val verifiedMember: Boolean = false,
  @get:PropertyName("isVerified") @PropertyName("isVerified") val verifiedAccount: Boolean = false,
  val verifiedUntilMillis: Long = 0L,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun isCurrentlyVerified(nowMillis: Long = System.currentTimeMillis()): Boolean =
    (verifiedMember || verifiedAccount) && (verifiedUntilMillis == 0L || verifiedUntilMillis > nowMillis)
}

@Keep
@IgnoreExtraProperties
data class VideoAttachment(
  val label: String = "",
  val durationSec: Long = 0L,
  val localUri: String = "",
)

@Keep
@IgnoreExtraProperties
data class DocumentAttachment(
  val label: String = "",
  val mimeType: String = "",
  val sizeBytes: Long = 0L,
  val localUri: String = "",
)

data class MemberStarSummary(
  val userId: String,
  val displayName: String,
  val role: String,
  val photoUrl: String,
  val cityCommune: String,
  val postsCount: Int,
  val commentsCount: Int,
  val likesReceived: Int,
  val score: Int,
  val stars: Int,
  val isVerified: Boolean = false,
  val verifiedUntilMillis: Long = 0L,
)

fun computeActivityScore(postsCount: Int, commentsCount: Int, likesReceived: Int): Int =
  (postsCount * 3) + (commentsCount * 2) + likesReceived

fun computeStars(postsCount: Int, commentsCount: Int, likesReceived: Int): Int {
  val score = computeActivityScore(postsCount, commentsCount, likesReceived)
  return when {
    score >= 25 -> 5
    score >= 15 -> 4
    score >= 8 -> 3
    score >= 3 -> 2
    score >= 1 -> 1
    else -> 0
  }
}

@Keep
@IgnoreExtraProperties
data class CommunityPost(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val authorRegion: String = "",
  val authorPhotoUrl: String = "",
  val authorRole: String = "",
  val cropTag: String = "Général",
  val content: String = "",
  val location: String = "",
  val whatsappNumber: String = "",
  val phoneNumber: String = "",
  val postKind: String = "community",
  val listingCategory: String = "",
  val priceFcfa: Long = 0L,
  val quantityLabel: String = "",
  val imageKey: String? = null,
  val photoDataList: List<String> = emptyList(),
  val videoItems: List<VideoAttachment> = emptyList(),
  val likedBy: List<String> = emptyList(),
  val likeCount: Long = 0L,
  val commentCount: Long = 0L,
  val repostCount: Long = 0L,
  val repostedFromPostId: String? = null,
  val repostedFromAuthorName: String? = null,
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val isRepost: Boolean
    get() = !repostedFromPostId.isNullOrBlank()
  val isB2bListing: Boolean
    get() = postKind == "b2b_offer" || postKind == "b2b_request" || priceFcfa > 0L || listingCategory.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class PostComment(
  @DocumentId val id: String = "",
  val postId: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val authorRegion: String = "",
  val text: String = "",
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GuideOrder(
  @DocumentId val id: String = "",
  val userId: String = "",
  val guideId: String = "",
  val guideTitle: String = "",
  val amountFcfa: Long = 0L,
  val paymentMethod: String = "wave",
  val payerPhone: String = "",
  val referenceCode: String = "",
  val transactionRef: String = "",
  val status: String = "pending_validation",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
  @DocumentId val id: String = "",
  val type: String = "member_activity",
  val title: String = "",
  val body: String = "",
  val readState: Boolean = false,
  val relatedPostId: String? = null,
  val actorName: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DailyTip(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val title: String = "",
  val body: String = "",
  val cropTag: String = "Maraîchage",
  val photoDataList: List<String> = emptyList(),
  val videoItems: List<VideoAttachment> = emptyList(),
  val documentItems: List<DocumentAttachment> = emptyList(),
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

fun dailyTipDateKey(millis: Long = System.currentTimeMillis()): String {
  val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
  fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
  return fmt.format(java.util.Date(millis))
}

fun hasDailyTipForToday(
  tips: List<DailyTip>,
  todayKey: String = dailyTipDateKey(),
): Boolean {
  val expectedDocId = "day_$todayKey"
  return tips.any { tip ->
    if (tip.id.startsWith("seed_") || tip.id.startsWith("ai_local_")) return@any false
    tip.id == expectedDocId ||
      (tip.createdAt != null && dailyTipDateKey(tip.createdAt.toDate().time) == todayKey)
  }
}

@Keep
@IgnoreExtraProperties
data class BannedUser(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val reason: String = "",
  val bannedBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PostReport(
  @DocumentId val id: String = "",
  val postId: String = "",
  val postAuthorId: String = "",
  val postAuthorName: String = "",
  val postCropTag: String = "",
  val postSnippet: String = "",
  val reporterId: String = "",
  val reporterName: String = "",
  val reason: String = "",
  val details: String = "",
  val status: String = "pending",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SponsoredAd(
  @DocumentId val id: String = "",
  val createdBy: String = "",
  val title: String = "",
  val description: String = "",
  val priceFcfa: Long = 0L,
  val sellerName: String = "",
  val location: String = "",
  val whatsappNumber: String = "",
  val photoData: String = "",
  val cropTag: String = "Général",
  val durationDays: Long = 1L,
  val active: Boolean = true,
  val startsAtMillis: Long = 0L,
  val expiresAtMillis: Long = 0L,
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun isCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
    active && expiresAtMillis > nowMillis
}

data class GuideChapter(
  val number: Int,
  val title: String,
  val content: String,
)

data class GuideReview(
  val authorName: String,
  val region: String,
  val rating: Int,
  val comment: String,
  val dateLabel: String,
)

data class GuideItem(
  val id: String,
  val title: String,
  val author: String,
  val category: String,
  val format: String,
  val priceFcfa: Int,
  val freeGuide: Boolean,
  val rating: Float,
  val reviewCount: Int,
  val pageCount: Int,
  val shortDescription: String,
  val fullDescription: String,
  val coverKey: String,
  val previewPages: List<String>,
  val chapters: List<GuideChapter>,
  val reviews: List<GuideReview>,
  val assetPdfName: String? = null,
)

enum class MobileMoneyOperator(
  val id: String,
  val displayName: String,
  val merchantNumber: String,
  val ussdCode: String,
  val instructions: String,
) {
  WAVE(
    id = "wave",
    displayName = "Wave",
    merchantNumber = "+225 01 53 31 72 98",
    ussdCode = "Lien Wave officiel",
    instructions = "Veuillez Payer Chez David 500F avec Wave en cliquant sur ce lien https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=500. Envoyez la capture du paiement par Wave au 01 53 31 72 98.",
  ),
}

data class VerificationPlan(
  val id: String,
  val priceFcfa: Int,
  val durationDays: Long,
  val durationLabel: String,
  val priceLabel: String,
)

object IvorianConstants {
  const val ADMIN_EMAIL = "ndridavid86@gmail.com"
  const val STANDARD_MANUAL_PRICE_FCFA = 500
  const val WAVE_PAYMENT_NUMBER = "+225 01 53 31 72 98"
  const val WAVE_PAYMENT_DISPLAY = "225 01 53 31 72 98"
  const val WAVE_PAY_LINK_BASE = "https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/"
  const val WAVE_PAY_LINK_VERIFICATION = "https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=2000"
  const val WAVE_PAY_LINK_DOCUMENT = "https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=500"
  const val WAVE_VERIFICATION_MESSAGE =
    "Veuillez Payer Chez David 2000F avec Wave en cliquant sur ce lien : https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=2000"
  const val WAVE_DOCUMENT_MESSAGE =
    "Veuillez Payer Chez David 500F avec Wave en cliquant sur ce lien https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=500"
  const val WAVE_GENERIC_INSTRUCTION =
    "Cliquez sur le lien Wave officiel ($WAVE_PAY_LINK_BASE), insérez le montant puis envoyez la capture du dépôt par WhatsApp au 01 53 31 72 98."
  const val REFERRAL_REWARD_DAYS = 30L
  const val APP_SHARE_URL = "https://ais-pre-lb46lrckopp4kkxedqbp57-681732687517.europe-west2.run.app"
  const val WHATSAPP_PAYMENT_NUMBER = "+225 01 53 31 72 98"
  const val WHATSAPP_PAYMENT_DISPLAY = "225 01 53 31 72 98"
  const val WHATSAPP_PAYMENT_WA_ID = "2250153317298"
  const val WHATSAPP_ADMIN_SHORT = "01 53 31 72 98"
  const val VERIFICATION_PRICE_FCFA = 2000
  const val VERIFICATION_PRICE_DISPLAY = "2 000 FCFA / mois"
  const val VERIFICATION_WAVE_SHORT = "01 53 31 72 98"
  const val VERIFICATION_DURATION_DAYS = 30L
  const val MAX_FREE_PRODUCER_POSTS_PER_DAY = 5
  const val MAX_FREE_PRODUCER_COMMENTS_PER_DAY = 10
  const val EXPERT_SPACE_PRICE_FCFA = 25000
  const val EXPERT_SPACE_PRICE_DISPLAY = "25 000 FCFA / mois"
  const val EXPERT_SPACE_DURATION_DAYS = 30L
  val VERIFICATION_PLANS = listOf(
    VerificationPlan("1_month", 2000, 30L, "1 mois", "2 000 FCFA / mois"),
  )
  const val MAX_POST_PHOTOS = 5
  const val MAX_POST_VIDEOS = 5
  const val MAX_TIP_PHOTOS = 5
  const val MAX_TIP_VIDEOS = 5
  const val MAX_TIP_DOCUMENTS = 5
  val AD_DURATION_OPTIONS = listOf(1, 7, 30)
  val REPORT_REASONS = listOf(
    "Contenu inapproprié",
    "Arnaque ou fraude",
    "Spam ou publicité abusive",
    "Fausses informations",
    "Hors sujet",
    "Autre",
  )

  fun isVerifiedAdmin(email: String?, emailVerified: Boolean): Boolean =
    emailVerified && email.equals(ADMIN_EMAIL, ignoreCase = true)

  val USER_ROLES = listOf(
    "Producteur",
    "Acheteur / Grossiste",
    "Fournisseur d'intrants",
    "Conseiller agricole",
  )

  val B2B_LISTING_CATEGORIES = listOf(
    "Toutes",
    "Production agricole",
    "Intrants & Semences",
    "Matériel & Équipement",
    "Demande d'achat",
    "Foncier & Services",
  )

  val REGIONS = listOf(
    "Abidjan",
    "Anyama",
    "Bouaké",
    "Daloa",
    "Yamoussoukro",
    "Korhogo",
    "San-Pédro",
    "Man",
    "Gagnoa",
    "Abengourou",
    "Divo",
    "Odienné",
    "Bondoukou",
    "Agboville",
    "Soubré",
  )

  /** Les 30 cultures à insérer dans l'application et dans la météo agricole. */
  val MARAICHERES_CROPS = listOf(
    "Aubergine africaine",
    "Gombo",
    "Piment",
    "Tomate",
    "Feuilles d'épinard (amarante)",
    "Chou pommé",
    "Oseille (dah)",
    "Concombre",
    "Corète (kplala)",
    "Feuilles de patate douce",
    "Laitue",
    "Oignon",
    "Ciboule",
    "Poivron",
    "Aubergine violette",
    "Carotte",
    "Pastèque",
    "Courgette",
    "Haricot vert",
    "Persil",
    "Céleri",
    "Courge",
    "Menthe",
    "Melon",
    "Navet",
    "Radis",
    "Betterave",
    "Poireau",
    "Basilic africain",
    "Chou chinois (pak-choï)",
  )

  val CROP_OPTIONS = listOf(
    "Gingembre",
    "Cacao",
    "Hévéa",
    "Anacarde",
    "Maraîchage",
    "Manioc",
    "Maïs",
    "Arachide",
    "Igname",
    "Papaye",
    "Banane",
    "Café",
    "Riz",
    "Élevage",
  ) + MARAICHERES_CROPS

  val MARKETPLACE_CATEGORIES = listOf("Tous") + CROP_OPTIONS

  val FEED_FILTERS = listOf(
    "Tous",
    "Gingembre",
    "Cacao",
    "Hévéa",
    "Anacarde",
    "Maraîchage",
    "Manioc",
    "Maïs",
    "Arachide",
    "Igname",
    "Papaye",
    "Banane",
    "Élevage",
  ) + MARAICHERES_CROPS
}

fun normalizeWhatsappNumber(raw: String): String {
  val trimmed = raw.trim()
  if (trimmed.isEmpty()) return ""
  val digitsOnly = trimmed.filter { it.isDigit() }
  if (digitsOnly.isEmpty()) return ""
  return when {
    trimmed.startsWith("+") -> "+$digitsOnly"
    digitsOnly.startsWith("00") && digitsOnly.length > 4 -> "+${digitsOnly.drop(2)}"
    digitsOnly.length == 10 -> "+225$digitsOnly"
    else -> "+$digitsOnly"
  }
}

fun isValidWhatsappNumber(raw: String): Boolean {
  val digits = raw.filter { it.isDigit() }
  return digits.length in 8..15
}

fun formatFcfa(amount: Int): String = formatFcfa(amount.toLong())

fun formatFcfa(amount: Long): String {
  val negative = amount < 0L
  val absDigits = if (amount == Long.MIN_VALUE) "9223372036854775808" else kotlin.math.abs(amount).toString()
  val sb = StringBuilder()
  var count = 0
  for (i in absDigits.length - 1 downTo 0) {
    sb.append(absDigits[i])
    count++
    if (count % 3 == 0 && i != 0) sb.append(' ')
  }
  val formatted = sb.reverse().toString()
  return if (negative) "-$formatted FCFA" else "$formatted FCFA"
}

/**
 * Formats the remaining duration until [expiresAtMillis] as a human-readable French countdown
 * (e.g. "29j 14h 05m 12s"), or "Expiré" when the period has elapsed.
 */
fun formatRemainingCountdown(expiresAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
  if (expiresAtMillis <= 0L) return ""
  val remainingMs = expiresAtMillis - nowMillis
  if (remainingMs <= 0L) return "Expiré"
  val totalSeconds = remainingMs / 1000L
  val days = totalSeconds / 86_400L
  val hours = (totalSeconds % 86_400L) / 3_600L
  val minutes = (totalSeconds % 3_600L) / 60L
  val seconds = totalSeconds % 60L
  val h = hours.toString().padStart(2, '0')
  val m = minutes.toString().padStart(2, '0')
  val s = seconds.toString().padStart(2, '0')
  return if (days > 0L) "${days}j ${h}h ${m}m ${s}s" else "${h}h ${m}m ${s}s"
}

/**
 * Generates a deterministic, easy-to-share referral code derived from a user ID.
 * Always uppercase alphanumeric prefixed with "AGRI-".
 */
fun generateReferralCode(userId: String): String {
  val cleaned = userId.uppercase().filter { it.isLetterOrDigit() }
  val suffix = when {
    cleaned.length >= 6 -> cleaned.take(6)
    cleaned.isNotEmpty() -> cleaned.padEnd(6, 'X')
    else -> "000000"
  }
  return "AGRI-$suffix"
}
