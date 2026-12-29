package com.example.admin

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AdminSection(val routeKey: String, val label: String) {
  HOME("admin_nav_home", "Accueil"),
  USERS("admin_nav_users", "Utilisateurs"),
  CONTENTS("admin_nav_contents", "Contenus"),
  PRICES("admin_nav_prices", "Prix"),
  ADS("admin_nav_ads", "Annonces"),
  SUPPORT("admin_nav_support", "Assistance"),
  WEATHER("admin_nav_weather", "Météo"),
  NOTIFICATIONS("admin_nav_notifications", "Notifications"),
  SHOP("admin_nav_shop", "Boutique"),
  STATS("admin_nav_stats", "Statistiques"),
  SETTINGS("admin_nav_settings", "Paramètres"),
  AUDIT_LOG("admin_nav_log", "Journal"),
}

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
  @DocumentId val id: String = "",
  val actorUid: String = "",
  val actorEmail: String = "",
  val action: String = "",
  val targetType: String = "",
  val targetId: String = "",
  val summary: String = "",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminContentItem(
  @DocumentId val id: String = "",
  val contentType: String = "fiche", // culture, fiche, maladie, calendrier
  val title: String = "",
  val cropTag: String = "",
  val body: String = "",
  val status: String = "brouillon", // brouillon, publie, archive
  val photoDataList: List<String> = emptyList(),
  val seasonNote: String = "",
  val updatedBy: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MarketPriceEntry(
  @DocumentId val id: String = "",
  val cropTag: String = "",
  val market: String = "",
  val region: String = "",
  val priceFcfa: Long = 0L,
  val unit: String = "kg",
  val recordedDateIso: String = "",
  val source: String = "",
  val updatedBy: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
  @DocumentId val id: String = "",
  val userId: String = "",
  val userName: String = "",
  val subject: String = "",
  val message: String = "",
  val photoData: String = "",
  val cropTag: String = "",
  val status: String = "nouvelle", // nouvelle, en_cours, resolue
  val adminReply: String = "",
  val repliedBy: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminScheduledNotification(
  @DocumentId val id: String = "",
  val title: String = "",
  val body: String = "",
  val targetRegion: String = "Toutes",
  val targetCrop: String = "Toutes",
  val scheduledAtIso: String = "",
  val status: String = "programmee", // programmee, envoyee, annulee
  val createdBy: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ShopManual(
  @DocumentId val id: String = "",
  val title: String = "",
  val author: String = "",
  val cropTag: String = "",
  val description: String = "",
  val priceFcfa: Long = 0L,
  val freeGuide: Boolean = false,
  val active: Boolean = true,
  val updatedBy: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminBackupSnapshot(
  @DocumentId val id: String = "",
  val label: String = "",
  val payloadJson: String = "",
  val summaryCounts: String = "",
  val verifiedRestorable: Boolean = false,
  val createdBy: String = "",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminGlobalSettings(
  val stalePriceDays: Int = 7,
  val priceAnomalyPct: Int = 40,
  val backupDailyEnabled: Boolean = true,
  val adminPasscodeHash: String = "",
  val adminPasscodeSalt: String = "",
  val weatherSourceStatus: String = "Open-Meteo opérationnel (recommandation : partenariat SODEXAM)",
  val updatedBy: String = "",
  val updatedAt: Timestamp? = null,
)

data class MarketPriceDraft(
  val cropTag: String,
  val market: String,
  val region: String,
  val priceFcfa: Long,
  val unit: String,
  val recordedDateIso: String,
  val source: String,
)

data class PriceCsvImportResult(
  val validRows: List<MarketPriceDraft>,
  val errors: List<String>,
)

data class MarketPriceAnomaly(
  val priceId: String,
  val isStale: Boolean,
  val isAbnormal: Boolean,
  val reasons: List<String>,
)

data class AdminBackupPayload(
  val version: Int = 1,
  val createdAtIso: String = "",
  val prices: List<MarketPriceDraft> = emptyList(),
  val contentsCount: Int = 0,
  val manualsCount: Int = 0,
  val notificationsCount: Int = 0,
  val stalePriceDays: Int = 7,
  val priceAnomalyPct: Int = 40,
  val backupDailyEnabled: Boolean = true,
)

data class AdminBackupRestorePreview(
  val isValid: Boolean,
  val errorMessage: String = "",
  val payload: AdminBackupPayload? = null,
)
