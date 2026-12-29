package com.example.farm

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class CropFamily(
  val key: String,
  val label: String,
  val shortLabel: String,
  val logisticsLabel: String,
  val paymentLabel: String,
  val sampleCrops: List<String>,
) {
  RENTE_EXPORT(
    key = "rente_export",
    label = "Cultures de rente / export",
    shortLabel = "Rente / Export",
    logisticsLabel = "Camion gros tonnage (10 à 30 t)",
    paymentLabel = "Paiement sécurisé à la livraison",
    sampleCrops = listOf("Cacao", "Café", "Anacarde", "Hévéa", "Palmier à huile"),
  ),
  VIVRIERE_CEREALE(
    key = "vivriere_cereale",
    label = "Cultures vivrières / céréales",
    shortLabel = "Vivrier / Céréales",
    logisticsLabel = "Camion gros tonnage (10 à 30 t)",
    paymentLabel = "Paiement sécurisé à la livraison",
    sampleCrops = listOf("Riz", "Maïs", "Manioc", "Igname", "Plantain"),
  ),
  MARAICHERE_PERISSABLE(
    key = "maraichere_perissable",
    label = "Cultures maraîchères / périssables",
    shortLabel = "Maraîcher / Flash",
    logisticsLabel = "Tricycle ou camionnette rapide",
    paymentLabel = "Paiement instantané à la livraison",
    sampleCrops = listOf(
      "Tomate", "Oignon", "Piment", "Gombo", "Aubergine", "Chou",
      "Laitue", "Concombre", "Courgette", "Persil", "Haricot vert",
    ),
  );

  companion object {
    fun fromKey(key: String?): CropFamily =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: VIVRIERE_CEREALE
  }
}

@Keep
@IgnoreExtraProperties
data class ProducerStockSheet(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerName: String = "",
  val isOwnerVerified: Boolean = false,
  val cropTag: String = "",
  val cropFamily: String = CropFamily.VIVRIERE_CEREALE.key,
  val tonnageEstimated: Double = 0.0,
  val availableDateIso: String = "",
  val villageCity: String = "",
  val gpsLat: Double = 0.0,
  val gpsLon: Double = 0.0,
  val photoData: String = "",
  val priceFcfaPerKg: Long = 0L,
  val producerPhone: String = "",
  val status: String = "disponible", // disponible | reserve | vendu
  // Cultures de rente / export
  val humidityPct: Double = 0.0,
  val nutCountGraining: Int = 0,
  val certification: String = "", // Rainforest | Bio | EUDR | Aucune
  val coopNumber: String = "",
  val linkedParcelId: String = "",
  // Cultures vivrières / céréales
  val packagingType: String = "", // Sac 50 kg | Sac 100 kg | En vrac | En tas
  val dryingState: String = "", // Sec | Frais
  val truckAccess: Boolean = false,
  // Cultures maraîchères / périssables
  val flashSale: Boolean = false,
  val freshnessHoursLeft: Int = 0,
  val caliber: String = "",
  val pickupDeadlineIso: String = "",
  val coldChainAvailable: Boolean = false,
  val cratesAvailable: Boolean = false,
  val notes: String = "",
  val isPendingOfflineSync: Boolean = false,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BuyerOrderCall(
  @DocumentId val id: String = "",
  val buyerId: String = "",
  val buyerName: String = "",
  val isBuyerVerified: Boolean = false,
  val buyerPhone: String = "",
  val cropTag: String = "",
  val cropFamily: String = CropFamily.VIVRIERE_CEREALE.key,
  val quantityTons: Double = 0.0,
  val caliberSpec: String = "",
  val deadlineDateIso: String = "",
  val region: String = "",
  val offeredPriceFcfaPerKg: Long = 0L,
  val paymentMode: String = "a_la_livraison", // a_la_livraison | instantane_livraison
  val logisticsVehicle: String = "Camion 10 t",
  val estimatedTransportFcfa: Long = 0L,
  val carrierRequested: Boolean = false,
  val notes: String = "",
  val status: String = "ouvert", // ouvert | en_negociation | contrat_signe | cloture
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class InputCatalogOffer(
  @DocumentId val id: String = "",
  val supplierId: String = "",
  val supplierName: String = "",
  val isSupplierVerified: Boolean = false,
  val supplierPhone: String = "",
  val productName: String = "",
  val inputCategory: String = "engrais", // engrais | fongicide | insecticide | herbicide | semence | materiel
  val targetCropTags: String = "",
  val homologationNumber: String = "",
  val qrVerificationCode: String = "",
  val depotRegion: String = "",
  val depotCity: String = "",
  val stockUnits: Int = 0,
  val unitLabel: String = "sac 50 kg",
  val unitPriceFcfa: Long = 0L,
  val creditHarvestAllowed: Boolean = false,
  val creditTermsLabel: String = "",
  val dosageSummary: String = "",
  val precautions: String = "",
  val tutorialUrl: String = "",
  val shopAddress: String = "",
  val targetedCrop: String = "",
  val targetedRegion: String = "",
  val targetedAdActive: Boolean = false,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AgroDiagnosticRequest(
  @DocumentId val id: String = "",
  val producerId: String = "",
  val producerName: String = "",
  val producerPhone: String = "",
  val cropTag: String = "",
  val cropFamily: String = CropFamily.MARAICHERE_PERISSABLE.key,
  val region: String = "",
  val symptomNotes: String = "",
  val photoData: String = "",
  val status: String = "nouveau", // nouveau | en_cours | resolu
  val advisorId: String = "",
  val advisorName: String = "",
  val diagnosisText: String = "",
  val solutionCostFcfa: Long = 0L,
  val expectedGainLabel: String = "",
  val neutralAdvice: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

object RoleWorkflowConstants {
  val CERTIFICATIONS = listOf("Aucune", "EUDR / Zéro déforestation", "Rainforest Alliance", "Bio", "Fairtrade")
  val PACKAGING_OPTIONS = listOf("Sac 50 kg", "Sac 100 kg", "En vrac", "En tas", "Caisse 20 kg")
  val DRYING_OPTIONS = listOf("Sec", "Frais", "Semi-sec")
  val INPUT_CATEGORIES = listOf(
    "engrais" to "Engrais",
    "fongicide" to "Fongicide",
    "insecticide" to "Insecticide",
    "herbicide" to "Herbicide",
    "semence" to "Semences certifiées",
    "materiel" to "Matériel / Kit",
  )
  val VEHICLE_TYPES = listOf(
    "Tricycle (0,5 t)",
    "Camionnette (2 t)",
    "Camion (10 t)",
    "Camion (20 t)",
    "Camion (30 t)",
  )
  val STOCK_STATUS_OPTIONS = listOf("disponible", "reserve", "vendu")
  val ORDER_STATUS_OPTIONS = listOf("ouvert", "en_negociation", "contrat_signe", "cloture")
  const val FREE_MAX_STOCKS_PER_MONTH = 2
  const val FREE_MAX_SUPPLIER_PRODUCTS = 2
}
