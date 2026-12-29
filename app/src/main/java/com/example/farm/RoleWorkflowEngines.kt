package com.example.farm

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToLong

fun classifyCropFamily(cropTag: String): CropFamily {
  val c = cropTag.lowercase(Locale.FRENCH)
  return when {
    listOf("cacao", "café", "cafe", "anacarde", "cajou", "hévéa", "hevea", "palmier", "coton", "kola").any { it in c } ->
      CropFamily.RENTE_EXPORT
    listOf(
      "tomate", "oignon", "piment", "gombo", "aubergine", "chou",
      "laitue", "concombre", "courgette", "persil", "haricot", "carotte", "maraîch", "maraich",
    ).any { it in c } ->
      CropFamily.MARAICHERE_PERISSABLE
    else -> CropFamily.VIVRIERE_CEREALE
  }
}

data class LogisticsEstimate(
  val recommendedVehicle: String,
  val tripsNeeded: Int,
  val baseCostFcfa: Long,
  val coldChainSurchargeFcfa: Long,
  val totalCostFcfa: Long,
  val paymentRecommendation: String,
  val urgencyHint: String,
)

fun estimateTransportCost(
  family: CropFamily,
  tonnage: Double,
  distanceKm: Double,
  vehicleOverride: String? = null,
  coldChainNeeded: Boolean = false,
): LogisticsEstimate {
  val tons = tonnage.coerceAtLeast(0.1)
  val dist = distanceKm.coerceAtLeast(1.0)
  val vehicle = vehicleOverride?.takeIf { it.isNotBlank() } ?: when {
    family == CropFamily.MARAICHERE_PERISSABLE && tons <= 0.7 -> "Tricycle (0,5 t)"
    family == CropFamily.MARAICHERE_PERISSABLE -> "Camionnette (2 t)"
    tons <= 12.0 -> "Camion (10 t)"
    tons <= 22.0 -> "Camion (20 t)"
    else -> "Camion (30 t)"
  }
  val (capacityTons, ratePerKm, fixedLoadFee) = when (vehicle) {
    "Tricycle (0,5 t)" -> Triple(0.5, 220.0, 2_500L)
    "Camionnette (2 t)" -> Triple(2.0, 420.0, 10_000L)
    "Camion (10 t)" -> Triple(10.0, 950.0, 35_000L)
    "Camion (20 t)" -> Triple(20.0, 1_450.0, 55_000L)
    else -> Triple(30.0, 1_900.0, 75_000L)
  }
  val trips = ceil(tons / capacityTons).toInt().coerceAtLeast(1)
  val base = (trips * (fixedLoadFee + (dist * ratePerKm).roundToLong()))
  val coldFee = if (coldChainNeeded || (family == CropFamily.MARAICHERE_PERISSABLE && dist >= 100.0)) {
    (base * 0.18).roundToLong()
  } else 0L
  return LogisticsEstimate(
    recommendedVehicle = vehicle,
    tripsNeeded = trips,
    baseCostFcfa = base,
    coldChainSurchargeFcfa = coldFee,
    totalCostFcfa = base + coldFee,
    paymentRecommendation = if (family == CropFamily.MARAICHERE_PERISSABLE) {
      "Paiement instantané à la livraison (périssable)"
    } else {
      "Paiement sécurisé à la livraison après pesée"
    },
    urgencyHint = if (family == CropFamily.MARAICHERE_PERISSABLE) {
      "Enlèvement rapide recommandé (< 24 h) pour préserver la fraîcheur."
    } else {
      "Planifiez l'accès piste pour gros tonnage (10 à 30 t)."
    },
  )
}

data class PayerScoreResult(
  val targetUserId: String,
  val averageRating: Double,
  val paymentReviewsCount: Int,
  val badgeLabel: String,
  val isTrusted: Boolean,
)

fun computeBuyerPayerScore(
  targetUserId: String,
  allReviews: List<UserReview>,
  isVerified: Boolean,
): PayerScoreResult {
  val relevant = allReviews.filter {
    it.targetUserId == targetUserId && it.contextType in listOf("paiement", "transaction")
  }
  val avg = if (relevant.isNotEmpty()) relevant.map { it.rating }.average() else 0.0
  val badge = when {
    relevant.size >= 2 && avg >= 4.5 -> "Payeur Express"
    relevant.isNotEmpty() && avg >= 3.8 -> "Payeur Fiable"
    relevant.isNotEmpty() && avg < 3.0 -> "Vigilance paiement"
    else -> "En évaluation"
  }
  return PayerScoreResult(
    targetUserId = targetUserId,
    averageRating = avg,
    paymentReviewsCount = relevant.size,
    badgeLabel = badge,
    isTrusted = relevant.isNotEmpty() && avg >= 3.8,
  )
}

data class CropRecommendationBundle(
  val cropTag: String,
  val family: CropFamily,
  val homologatedInputs: List<String>,
  val diseasesToWatch: List<String>,
  val specialistLabel: String,
  val calendarAlerts: List<String>,
)

fun getCropSpecificRecommendations(crops: List<String>): List<CropRecommendationBundle> {
  val clean = crops.map { it.trim() }.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("Cacao", "Tomate") }
  return clean.take(6).map { crop ->
    val c = crop.lowercase(Locale.FRENCH)
    when {
      "cacao" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.RENTE_EXPORT,
        homologatedInputs = listOf(
          "Engrais cacao NPK 0-23-19 + MgO (2 applications/an)",
          "Fongicide cuprique homologué contre pourriture brune",
          "Insecticide homologué anti-mirides (doses étiquette)",
        ),
        diseasesToWatch = listOf("Swollen Shoot (CSSVD)", "Pourriture brune des cabosses", "Mirides"),
        specialistLabel = "Conseiller cacao & lutte Swollen Shoot",
        calendarAlerts = listOf("Taille d'entretien", "Traitement anti-mirides", "Récolte & fermentation 6 j"),
      )
      "anacarde" in c || "cajou" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.RENTE_EXPORT,
        homologatedInputs = listOf(
          "Fumure organique bien décomposée",
          "Fongicide soufré homologué (anthracnose)",
          "Sacs jute propres pour stockage noix sèches",
        ),
        diseasesToWatch = listOf("Anthracnose", "Punaises des noix", "Incendies de saison sèche"),
        specialistLabel = "Spécialiste anacarde & qualité KOR / grainage",
        calendarAlerts = listOf("Désherbage pare-feu", "Taille éclaircie", "Ramassage & séchage < 10 %"),
      )
      "hévéa" in c || "hevea" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.RENTE_EXPORT,
        homologatedInputs = listOf(
          "Engrais NPK + urée jeunes plantations",
          "Ethrel homologué (selon âge saignée)",
          "Matériel de saignée désinfecté",
        ),
        diseasesToWatch = listOf("Fomes (pourridié blanc)", "Sécheresse d'encoche"),
        specialistLabel = "Conseiller hévéa & gestion de saignée",
        calendarAlerts = listOf("Contrôle encoche", "Fertilisation début pluies", "Repos végétatif"),
      )
      "tomate" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.MARAICHERE_PERISSABLE,
        homologatedInputs = listOf(
          "Fongicides homologués mildiou / alternariose (ex. mancozèbe / cuivre)",
          "Engrais NPK 12-11-18 + nitrate de calcium (cul noir)",
          "Paillage + kit goutte-à-goutte",
        ),
        diseasesToWatch = listOf("Mildiou", "Flétrissement bactérien", "Tuta absoluta", "Nécrose apicale"),
        specialistLabel = "Spécialiste maraîchage & protection tomate",
        calendarAlerts = listOf("Repiquage + tuteurage", "Alerte fongicide après pluie", "Récolte vente flash"),
      )
      "piment" in c || "gombo" in c || "aubergine" in c || "oignon" in c || "chou" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.MARAICHERE_PERISSABLE,
        homologatedInputs = listOf(
          "Engrais de fond organique + NPK adapté maraîchage",
          "Insecticide homologué à DAR court",
          "Caisses plastiques aérées pour transport frais",
        ),
        diseasesToWatch = listOf("Pucerons & thrips", "Virose / mosaïque", "Fonte des semis"),
        specialistLabel = "Conseiller maraîchage & logistique fraîcheur",
        calendarAlerts = listOf("Sarclage / buttage", "Contrôle insectes hebdomadaire", "Récolte tôt le matin"),
      )
      "maïs" in c || "mais" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.VIVRIERE_CEREALE,
        homologatedInputs = listOf(
          "Semences certifiées maïs hybride / composite",
          "NPK 15-15-15 au semis + Urée 46 % à J21–J35",
          "Traitement homologué chenille légionnaire d'automne",
        ),
        diseasesToWatch = listOf("Chenille légionnaire d'automne", "Charbon du maïs", "Striure"),
        specialistLabel = "Conseiller céréales & stockage sec",
        calendarAlerts = listOf("Sarclage + buttage J21", "Apport urée J30", "Séchage < 13 % humidité"),
      )
      "riz" in c -> CropRecommendationBundle(
        cropTag = crop,
        family = CropFamily.VIVRIERE_CEREALE,
        homologatedInputs = listOf(
          "Semences certifiées NERICA / WITA",
          "Herbicide sélectif riz homologué",
          "NPK + Urée fractionnée au tallage et montaison",
        ),
        diseasesToWatch = listOf("Pyriculariose", "Foreurs de tige", "Enherbement"),
        specialistLabel = "Spécialiste riziculture bas-fond / pluvial",
        calendarAlerts = listOf("Repiquage en ligne", "Apport urée tallage", "Récolte grains dorés"),
      )
      else -> {
        val fam = classifyCropFamily(crop)
        CropRecommendationBundle(
          cropTag = crop,
          family = fam,
          homologatedInputs = listOf(
            "Semences/plants sains et certifiés",
            "Fertilisation NPK adaptée à l'analyse du sol",
            "Produits phytosanitaires homologués uniquement",
          ),
          diseasesToWatch = listOf("Ravageurs foliaires", "Pourritures fongiques en saison des pluies"),
          specialistLabel = if (fam == CropFamily.MARAICHERE_PERISSABLE) {
            "Conseiller maraîchage"
          } else {
            "Conseiller agronomique polyvalent"
          },
          calendarAlerts = listOf("Sarclage régulier", "Suivi météo traitement", "Planification récolte"),
        )
      }
    }
  }
}

data class TraceabilityPassportSummary(
  val passportCode: String,
  val parcelName: String,
  val cropTag: String,
  val cropFamily: CropFamily,
  val areaHa: Double,
  val sowingDateIso: String,
  val totalSteps: Int,
  val phytoSteps: Int,
  val maxPhiDays: Int,
  val hasHarvestRecorded: Boolean,
  val readinessPct: Int,
  val statusLabel: String,
  val shareableText: String,
)

fun buildTraceabilityPassport(
  ownerName: String,
  isVerified: Boolean,
  parcel: FarmParcel?,
  logs: List<TraceabilityLog>,
): TraceabilityPassportSummary {
  val crop = parcel?.cropTag?.ifBlank { logs.firstOrNull()?.cropTag.orEmpty() } ?: "Culture"
  val fam = classifyCropFamily(crop)
  val relevantLogs = if (parcel != null) {
    logs.filter { it.parcelId == parcel.id || it.cropTag.equals(crop, ignoreCase = true) }
  } else logs
  val areaHa = (parcel?.areaSqMeters ?: 0.0) / 10_000.0
  val phytoCount = relevantLogs.count { it.activityType == "traitement_phyto" }
  val maxPhi = relevantLogs.maxOfOrNull { it.phiDays } ?: 0
  val hasSowing = relevantLogs.any { it.activityType == "semis" || it.activityType == "repiquage" } ||
    !parcel?.sowingDateIso.isNullOrBlank()
  val hasFert = relevantLogs.any { it.activityType == "fertilisation" }
  val hasHarvest = relevantLogs.any { it.activityType == "recolte" }
  val hasGps = (parcel?.polygonPoints?.size ?: 0) >= 3

  var score = 0
  if (hasGps) score += 30
  if (hasSowing) score += 25
  if (hasFert || phytoCount > 0) score += 20
  if (hasHarvest) score += 25
  val status = when {
    score >= 80 -> "Prêt pour acheteurs & export"
    score >= 50 -> "En cours de traçabilité"
    else -> "À compléter"
  }
  val code = "AGCI-${(parcel?.id?.takeLast(4) ?: "0000").uppercase(Locale.US)}-${crop.take(3).uppercase(Locale.FRENCH)}"
  val shareText = buildString {
    appendLine("PASSEPORT DE TRAÇABILITÉ AGRICI")
    appendLine("Code : $code")
    appendLine("Producteur : $ownerName")
    appendLine("Parcelle : ${parcel?.name ?: "Exploitation"} • $crop (${fam.shortLabel})")
    appendLine("Surface GPS : ${String.format(Locale.FRENCH, "%.2f", areaHa)} ha")
    appendLine("Étapes tracées : ${relevantLogs.size} (dont $phytoCount phyto, DAR max $maxPhi j)")
    appendLine("Statut : $status ($score %)")
  }
  return TraceabilityPassportSummary(
    passportCode = code,
    parcelName = parcel?.name ?: "Exploitation générale",
    cropTag = crop,
    cropFamily = fam,
    areaHa = areaHa,
    sowingDateIso = parcel?.sowingDateIso.orEmpty(),
    totalSteps = relevantLogs.size,
    phytoSteps = phytoCount,
    maxPhiDays = maxPhi,
    hasHarvestRecorded = hasHarvest,
    readinessPct = score,
    statusLabel = status,
    shareableText = shareText,
  )
}

fun buildSmartCalendarReminders(parcel: FarmParcel): List<Pair<String, String>> {
  val fam = classifyCropFamily(parcel.cropTag)
  return when (fam) {
    CropFamily.MARAICHERE_PERISSABLE -> listOf(
      "J+7 à J+14" to "Premier sarclage & contrôle pucerons/thrips",
      "J+21" to "Apport engrais croissance & paillage conservation eau",
      "Après pluie" to "Inspection mildiou / traitement homologué (respecter DAR)",
      "J+60 à J+75" to "Récolte matinale & activation « Vente flash »",
    )
    CropFamily.RENTE_EXPORT -> listOf(
      "Début pluies" to "Désherbage sélectif & fertilisation de fond",
      "Mi-saison" to "Taille sanitaire & surveillance ravageurs (mirides/anthracnose)",
      "Récolte" to "Contrôle humidité / grainage & enregistrement lot coopérative",
      "Stockage" to "Mise à jour passeport traçabilité EUDR / certification",
    )
    CropFamily.VIVRIERE_CEREALE -> listOf(
      "J+15 à J+21" to "Sarclage / buttage & suivi ravageurs",
      "J+30 à J+35" to "Apport urée fractionné (sol humide)",
      "Maturité" to "Récolte à maturité physiologique",
      "Post-récolte" to "Séchage sec, mise en sacs 50/100 kg & fiche stock",
    )
  }
}

fun generateQrVerificationCode(productName: String, homologation: String): String {
  val base = "${productName.take(3).uppercase(Locale.US)}-${homologation.replace(Regex("[^A-Za-z0-9]"), "").take(8).uppercase(Locale.US)}"
  val checksum = ((productName + homologation).fold(7) { acc, ch -> (acc * 31 + ch.code) and 0x7FFFFFFF } % 999)
    .toString().padStart(3, '0')
  return "AGCI-INP-$base-$checksum"
}

fun formatHoursRemainingLabel(hours: Int): String =
  when {
    hours <= 0 -> "Urgent (< 1 h)"
    hours < 24 -> "$hours h restantes"
    else -> "${hours / 24} j ${hours % 24} h"
  }

fun roleVerifiedBadgeLabel(role: String): String {
  val r = role.lowercase(Locale.FRENCH)
  return when {
    "acheteur" in r || "grossiste" in r -> "Acheteur"
    "fournisseur" in r || "intrant" in r -> "Fournisseur"
    "conseiller" in r || "agronome" in r || "expert" in r -> "Conseiller"
    else -> "Producteur"
  }
}

fun isAdvisorRole(role: String): Boolean {
  val r = role.lowercase(Locale.FRENCH)
  return "conseiller" in r || "agronome" in r || "expert" in r || "technicien" in r
}

fun isSupplierRole(role: String): Boolean {
  val r = role.lowercase(Locale.FRENCH)
  return "fournisseur" in r || "intrant" in r || "vendeur" in r
}

fun currentYearMonthPrefix(): String {
  val cal = java.util.Calendar.getInstance()
  val y = cal.get(java.util.Calendar.YEAR)
  val m = cal.get(java.util.Calendar.MONTH) + 1
  return String.format(Locale.US, "%04d-%02d", y, m)
}

fun countStocksThisMonth(stocks: List<ProducerStockSheet>, userId: String): Int {
  val ym = currentYearMonthPrefix()
  return stocks.count { s ->
    s.userId == userId && (
      s.createdAt?.toDate()?.let { date ->
        val cal = java.util.Calendar.getInstance().apply { time = date }
        String.format(Locale.US, "%04d-%02d", cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1) == ym
      } ?: s.availableDateIso.startsWith(ym)
      )
  }
}

