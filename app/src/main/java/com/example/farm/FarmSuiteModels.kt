package com.example.farm

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FarmFinanceEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val entryType: String = "depense", // depense | revenu
  val category: String = "intrants",
  val amountFcfa: Long = 0L,
  val label: String = "",
  val parcelId: String = "",
  val parcelName: String = "",
  val cropTag: String = "",
  val cycleLabel: String = "",
  val dateIso: String = "",
  val notes: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GeoPointData(
  val lat: Double = 0.0,
  val lon: Double = 0.0,
)

@Keep
@IgnoreExtraProperties
data class CropRotationEntry(
  val crop: String = "",
  val seasonLabel: String = "",
  val year: Int = 2026,
  val yieldKg: Double = 0.0,
  val revenueFcfa: Long = 0L,
  val notes: String = "",
)

@Keep
@IgnoreExtraProperties
data class FarmParcel(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val cropTag: String = "",
  val region: String = "",
  val cityName: String = "",
  val polygonPoints: List<GeoPointData> = emptyList(),
  val areaSqMeters: Double = 0.0,
  val perimeterMeters: Double = 0.0,
  val centerLat: Double = 0.0,
  val centerLon: Double = 0.0,
  val rotationHistory: List<CropRotationEntry> = emptyList(),
  val soilType: String = "",
  val sowingDateIso: String = "",
  val notes: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TraceabilityLog(
  @DocumentId val id: String = "",
  val userId: String = "",
  val parcelId: String = "",
  val parcelName: String = "",
  val cropTag: String = "",
  val activityType: String = "semis",
  val productName: String = "",
  val quantityLabel: String = "",
  val lotNumber: String = "",
  val phiDays: Int = 0, // Délai avant récolte (DAR)
  val operatorName: String = "",
  val dateIso: String = "",
  val notes: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserReview(
  @DocumentId val id: String = "",
  val reviewerId: String = "",
  val reviewerName: String = "",
  val targetUserId: String = "",
  val targetUserName: String = "",
  val contextType: String = "transaction", // transaction | echange | publication | conseil
  val rating: Int = 5,
  val comment: String = "",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ExpertSubscription(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val specialty: String = "",
  val organization: String = "",
  val amountFcfa: Long = 25000L,
  val paymentMethod: String = "wave",
  val payerPhone: String = "",
  val transactionRef: String = "",
  val status: String = "pending_validation", // pending_validation | active | rejected | expired
  val expiresAtMillis: Long = 0L,
  val adminNote: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  fun isCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
    status == "active" && (expiresAtMillis == 0L || expiresAtMillis > nowMillis)
}

@Keep
@IgnoreExtraProperties
data class ExpertPost(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val authorSpecialty: String = "",
  val postType: String = "bonne_pratique", // alerte_epidemie | alerte_meteo | bonne_pratique | discussion | diagnostic | suivi
  val title: String = "",
  val body: String = "",
  val cropTag: String = "Général",
  val region: String = "",
  val photoData: String = "",
  val likedBy: List<String> = emptyList(),
  val likeCount: Long = 0L,
  val commentCount: Long = 0L,
  val visibility: String = "community",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ExpertComment(
  @DocumentId val id: String = "",
  val postId: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val isExpertAuthor: Boolean = false,
  val text: String = "",
  val visibility: String = "community",
  val createdAt: Timestamp? = null,
)

object FarmSuiteConstants {
  val EXPENSE_CATEGORIES = listOf(
    "intrants" to "Intrants / Engrais",
    "semences" to "Semences / Plants",
    "main_doeuvre" to "Main-d'œuvre",
    "phytosanitaires" to "Phytosanitaires",
    "irrigation" to "Eau / Irrigation",
    "transport" to "Transport",
    "location_terre" to "Location de terre",
    "autre_depense" to "Autre dépense",
  )

  val REVENUE_CATEGORIES = listOf(
    "vente_recolte" to "Vente de récolte",
    "vente_plants" to "Vente semences/plants",
    "prestation" to "Prestation / Conseil",
    "subvention" to "Appui / Subvention",
    "autre_revenu" to "Autre revenu",
  )

  val TRACEABILITY_ACTIVITIES = listOf(
    "semis" to "Semis",
    "repiquage" to "Repiquage",
    "fertilisation" to "Fertilisation",
    "traitement_phyto" to "Traitement phyto",
    "irrigation" to "Irrigation",
    "sarclage" to "Sarclage / Binage",
    "recolte" to "Récolte",
    "controle_qualite" to "Contrôle qualité",
    "stockage" to "Stockage / Lot",
    "autre" to "Autre opération",
  )

  val REVIEW_CONTEXTS = listOf(
    "transaction" to "Transaction / Vente",
    "paiement" to "Rapidité de paiement",
    "livraison" to "Qualité de livraison",
    "echange" to "Échange communautaire",
    "publication" to "Publication / Annonce",
    "conseil" to "Conseil / Accompagnement",
  )

  val EXPERT_POST_TYPES = listOf(
    "alerte_epidemie" to "Alerte épidémie",
    "alerte_meteo" to "Alerte météo",
    "diagnostic" to "Diagnostic",
    "bonne_pratique" to "Bonne pratique",
    "discussion" to "Discussion",
    "suivi" to "Suivi terrain",
  )

  val SOIL_TYPES = listOf(
    "Argileux",
    "Sablo-argileux",
    "Limoneux",
    "Sableux",
    "Humifère / Bas-fond",
    "Latéritique",
  )
}
