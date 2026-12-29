package com.example.farm

import android.content.Context
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class RoleWorkflowRepository(
  private val db: FirebaseFirestore,
  private val context: Context,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
  private val prefs = context.getSharedPreferences("agrici_offline_stocks", Context.MODE_PRIVATE)

  private fun requireUserId(): String =
    auth.currentUser?.uid ?: throw IllegalStateException("Utilisateur non connecté.")

  private fun safeError(err: Throwable, op: OperationType, path: String): Exception {
    val fsErr = generateSequence(err) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && err is CancellationException) throw err
    handleFirestoreError(fsErr ?: err, op, path)
    return if (fsErr?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
      IllegalStateException("Accès refusé. Vérifiez que votre compte est Vérifié.")
    } else {
      IllegalStateException(fsErr?.localizedMessage ?: err.localizedMessage ?: "Erreur réseau.")
    }
  }

  private fun <T> observeList(
    query: Query,
    path: String,
    mapper: (DocumentSnapshot) -> T?,
  ): Flow<List<T>> = flow {
    emitAll(
      query.snapshots().map { snap -> snap.documents.mapNotNull(mapper) },
    )
  }.catch { err ->
    val fsErr = generateSequence(err) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && err is CancellationException) throw err
    handleFirestoreError(fsErr ?: err, OperationType.LIST, path)
    emit(emptyList())
  }

  // ---- Offline cache for Producer Stock Sheets ----
  fun loadPendingOfflineStocks(): List<ProducerStockSheet> {
    val raw = prefs.getString("pending_stocks_json", "[]") ?: "[]"
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            ProducerStockSheet(
              id = o.optString("id"),
              userId = o.optString("userId"),
              ownerName = o.optString("ownerName"),
              isOwnerVerified = o.optBoolean("isOwnerVerified"),
              cropTag = o.optString("cropTag"),
              cropFamily = o.optString("cropFamily", CropFamily.VIVRIERE_CEREALE.key),
              tonnageEstimated = o.optDouble("tonnageEstimated", 0.0),
              availableDateIso = o.optString("availableDateIso"),
              villageCity = o.optString("villageCity"),
              gpsLat = o.optDouble("gpsLat", 0.0),
              gpsLon = o.optDouble("gpsLon", 0.0),
              photoData = o.optString("photoData"),
              priceFcfaPerKg = o.optLong("priceFcfaPerKg", 0L),
              producerPhone = o.optString("producerPhone"),
              status = o.optString("status", "disponible"),
              humidityPct = o.optDouble("humidityPct", 0.0),
              nutCountGraining = o.optInt("nutCountGraining", 0),
              certification = o.optString("certification"),
              coopNumber = o.optString("coopNumber"),
              linkedParcelId = o.optString("linkedParcelId"),
              packagingType = o.optString("packagingType"),
              dryingState = o.optString("dryingState"),
              truckAccess = o.optBoolean("truckAccess", false),
              flashSale = o.optBoolean("flashSale", false),
              freshnessHoursLeft = o.optInt("freshnessHoursLeft", 0),
              caliber = o.optString("caliber"),
              pickupDeadlineIso = o.optString("pickupDeadlineIso"),
              coldChainAvailable = o.optBoolean("coldChainAvailable", false),
              cratesAvailable = o.optBoolean("cratesAvailable", false),
              notes = o.optString("notes"),
              isPendingOfflineSync = true,
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun savePendingOfflineStocks(items: List<ProducerStockSheet>) {
    val arr = JSONArray()
    items.forEach { s ->
      arr.put(
        JSONObject().apply {
          put("id", s.id)
          put("userId", s.userId)
          put("ownerName", s.ownerName)
          put("isOwnerVerified", s.isOwnerVerified)
          put("cropTag", s.cropTag)
          put("cropFamily", s.cropFamily)
          put("tonnageEstimated", s.tonnageEstimated)
          put("availableDateIso", s.availableDateIso)
          put("villageCity", s.villageCity)
          put("gpsLat", s.gpsLat)
          put("gpsLon", s.gpsLon)
          put("photoData", s.photoData)
          put("priceFcfaPerKg", s.priceFcfaPerKg)
          put("producerPhone", s.producerPhone)
          put("status", s.status)
          put("humidityPct", s.humidityPct)
          put("nutCountGraining", s.nutCountGraining)
          put("certification", s.certification)
          put("coopNumber", s.coopNumber)
          put("linkedParcelId", s.linkedParcelId)
          put("packagingType", s.packagingType)
          put("dryingState", s.dryingState)
          put("truckAccess", s.truckAccess)
          put("flashSale", s.flashSale)
          put("freshnessHoursLeft", s.freshnessHoursLeft)
          put("caliber", s.caliber)
          put("pickupDeadlineIso", s.pickupDeadlineIso)
          put("coldChainAvailable", s.coldChainAvailable)
          put("cratesAvailable", s.cratesAvailable)
          put("notes", s.notes)
        },
      )
    }
    prefs.edit().putString("pending_stocks_json", arr.toString()).apply()
  }

  // ---- 1. Producer Stock Sheets ----
  fun observeProducerStocks(): Flow<List<ProducerStockSheet>> =
    observeList(db.collection("producer_stocks"), "producer_stocks") { doc ->
      doc.toObject(ProducerStockSheet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id, isPendingOfflineSync = false)
    }.map { list ->
      list.sortedWith(
        compareByDescending<ProducerStockSheet> { it.isOwnerVerified && it.status == "disponible" }
          .thenByDescending { it.flashSale && it.status == "disponible" }
          .thenByDescending { it.updatedAt?.toDate()?.time ?: 0L },
      )
    }

  suspend fun saveProducerStock(sheet: ProducerStockSheet): Result<Boolean> = runCatching {
    val uid = requireUserId()
    val id = sheet.id.ifBlank { "stk_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val normalized = sheet.copy(id = id, userId = uid)
    val payload = buildMap<String, Any> {
      put("userId", uid)
      put("ownerName", normalized.ownerName.trim().ifBlank { "Producteur AgriCI" }.take(80))
      put("isOwnerVerified", normalized.isOwnerVerified)
      put("cropTag", normalized.cropTag.trim().ifBlank { "Maïs" }.take(60))
      put("cropFamily", CropFamily.fromKey(normalized.cropFamily).key)
      put("tonnageEstimated", normalized.tonnageEstimated.coerceIn(0.0, 50_000.0))
      put("availableDateIso", normalized.availableDateIso.ifBlank { todayIsoDate() }.take(30))
      put("villageCity", normalized.villageCity.trim().take(100))
      put("gpsLat", normalized.gpsLat.coerceIn(-90.0, 90.0))
      put("gpsLon", normalized.gpsLon.coerceIn(-180.0, 180.0))
      put("photoData", normalized.photoData.take(160_000))
      put("priceFcfaPerKg", normalized.priceFcfaPerKg.coerceIn(0L, 10_000_000L))
      put("producerPhone", normalized.producerPhone.trim().take(24))
      put("status", normalized.status.ifBlank { "disponible" })
      put("humidityPct", normalized.humidityPct.coerceIn(0.0, 100.0))
      put("nutCountGraining", normalized.nutCountGraining.coerceIn(0, 1000))
      put("certification", normalized.certification.trim().take(60))
      put("coopNumber", normalized.coopNumber.trim().take(60))
      put("linkedParcelId", normalized.linkedParcelId.trim().take(128))
      put("packagingType", normalized.packagingType.trim().take(40))
      put("dryingState", normalized.dryingState.trim().take(30))
      put("truckAccess", normalized.truckAccess)
      put("flashSale", normalized.flashSale)
      put("freshnessHoursLeft", normalized.freshnessHoursLeft.coerceIn(0, 720))
      put("caliber", normalized.caliber.trim().take(40))
      put("pickupDeadlineIso", normalized.pickupDeadlineIso.trim().take(30))
      put("coldChainAvailable", normalized.coldChainAvailable)
      put("cratesAvailable", normalized.cratesAvailable)
      put("notes", normalized.notes.trim().take(400))
      put("createdAt", normalized.createdAt ?: FieldValue.serverTimestamp())
      put("updatedAt", FieldValue.serverTimestamp())
    }
    try {
      db.collection("producer_stocks").document(id).set(payload).await()
      val remaining = loadPendingOfflineStocks().filterNot { it.id == id }
      savePendingOfflineStocks(remaining)
      true // synced online
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val fsErr = generateSequence<Throwable>(e) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fsErr?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        throw safeError(e, OperationType.WRITE, "producer_stocks/$id")
      }
      // Save offline queue for weak/no internet
      val current = loadPendingOfflineStocks().filterNot { it.id == id }
      savePendingOfflineStocks(current + normalized.copy(isPendingOfflineSync = true))
      false // saved offline pending sync
    }
  }

  suspend fun syncPendingOfflineStocks(): Int {
    val pending = loadPendingOfflineStocks()
    if (pending.isEmpty()) return 0
    var synced = 0
    for (sheet in pending) {
      val res = saveProducerStock(sheet)
      if (res.getOrDefault(false)) synced++
    }
    return synced
  }

  suspend fun deleteProducerStock(stockId: String): Result<Unit> = runCatching {
    requireUserId()
    savePendingOfflineStocks(loadPendingOfflineStocks().filterNot { it.id == stockId })
    try {
      db.collection("producer_stocks").document(stockId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "producer_stocks/$stockId")
    }
  }

  // ---- 2. Buyer Order Calls / Contracts ----
  fun observeBuyerOrderCalls(): Flow<List<BuyerOrderCall>> =
    observeList(db.collection("buyer_order_calls"), "buyer_order_calls") { doc ->
      doc.toObject(BuyerOrderCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L } }

  suspend fun saveBuyerOrderCall(order: BuyerOrderCall): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = order.id.ifBlank { "ord_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val payload = mapOf(
      "buyerId" to uid,
      "buyerName" to order.buyerName.trim().ifBlank { "Acheteur AgriCI" }.take(80),
      "isBuyerVerified" to order.isBuyerVerified,
      "buyerPhone" to order.buyerPhone.trim().take(24),
      "cropTag" to order.cropTag.trim().ifBlank { "Maïs" }.take(60),
      "cropFamily" to CropFamily.fromKey(order.cropFamily).key,
      "quantityTons" to order.quantityTons.coerceIn(0.1, 50_000.0),
      "caliberSpec" to order.caliberSpec.trim().take(80),
      "deadlineDateIso" to order.deadlineDateIso.ifBlank { todayIsoDate() }.take(30),
      "region" to order.region.trim().take(80),
      "offeredPriceFcfaPerKg" to order.offeredPriceFcfaPerKg.coerceIn(0L, 1_000_000L),
      "paymentMode" to if (order.paymentMode == "instantane_livraison") "instantane_livraison" else "a_la_livraison",
      "logisticsVehicle" to order.logisticsVehicle.trim().take(40),
      "estimatedTransportFcfa" to order.estimatedTransportFcfa.coerceAtLeast(0L),
      "carrierRequested" to order.carrierRequested,
      "notes" to order.notes.trim().take(500),
      "status" to order.status.ifBlank { "ouvert" },
      "createdAt" to (order.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("buyer_order_calls").document(id).set(payload).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "buyer_order_calls/$id")
    }
  }

  suspend fun deleteBuyerOrderCall(orderId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("buyer_order_calls").document(orderId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "buyer_order_calls/$orderId")
    }
  }

  // ---- 3. Supplier Input Catalog Offers ----
  fun observeInputCatalog(): Flow<List<InputCatalogOffer>> =
    observeList(db.collection("input_catalog_offers"), "input_catalog_offers") { doc ->
      doc.toObject(InputCatalogOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L } }

  suspend fun saveInputOffer(offer: InputCatalogOffer): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = offer.id.ifBlank { "inp_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val qr = offer.qrVerificationCode.ifBlank {
      generateQrVerificationCode(offer.productName, offer.homologationNumber)
    }
    val payload = mapOf(
      "supplierId" to uid,
      "supplierName" to offer.supplierName.trim().ifBlank { "Fournisseur AgriCI" }.take(80),
      "isSupplierVerified" to offer.isSupplierVerified,
      "supplierPhone" to offer.supplierPhone.trim().take(24),
      "productName" to offer.productName.trim().take(140),
      "inputCategory" to offer.inputCategory.ifBlank { "engrais" },
      "targetCropTags" to offer.targetCropTags.trim().take(200),
      "homologationNumber" to offer.homologationNumber.trim().take(80),
      "qrVerificationCode" to qr.take(80),
      "depotRegion" to offer.depotRegion.trim().take(80),
      "depotCity" to offer.depotCity.trim().take(80),
      "stockUnits" to offer.stockUnits.coerceIn(0, 1_000_000),
      "unitLabel" to offer.unitLabel.trim().ifBlank { "unité" }.take(40),
      "unitPriceFcfa" to offer.unitPriceFcfa.coerceIn(0L, 50_000_000L),
      "creditHarvestAllowed" to offer.creditHarvestAllowed,
      "creditTermsLabel" to offer.creditTermsLabel.trim().take(160),
      "dosageSummary" to offer.dosageSummary.trim().take(400),
      "precautions" to offer.precautions.trim().take(400),
      "tutorialUrl" to offer.tutorialUrl.trim().take(250),
      "shopAddress" to offer.shopAddress.trim().take(160),
      "targetedCrop" to offer.targetedCrop.trim().take(80),
      "targetedRegion" to offer.targetedRegion.trim().take(80),
      "targetedAdActive" to offer.targetedAdActive,
      "createdAt" to (offer.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("input_catalog_offers").document(id).set(payload).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "input_catalog_offers/$id")
    }
  }

  suspend fun deleteInputOffer(offerId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("input_catalog_offers").document(offerId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "input_catalog_offers/$offerId")
    }
  }

  // ---- 4. Agro Tele-Diagnostics ----
  fun observeAgroDiagnostics(): Flow<List<AgroDiagnosticRequest>> =
    observeList(db.collection("agro_diagnostics"), "agro_diagnostics") { doc ->
      doc.toObject(AgroDiagnosticRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L } }

  suspend fun createDiagnosticRequest(req: AgroDiagnosticRequest): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = "dia_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    val payload = mapOf(
      "producerId" to uid,
      "producerName" to req.producerName.trim().ifBlank { "Producteur AgriCI" }.take(80),
      "producerPhone" to req.producerPhone.trim().take(24),
      "cropTag" to req.cropTag.trim().ifBlank { "Tomate" }.take(60),
      "cropFamily" to CropFamily.fromKey(req.cropFamily).key,
      "region" to req.region.trim().take(80),
      "symptomNotes" to req.symptomNotes.trim().take(1500),
      "photoData" to req.photoData.take(160_000),
      "status" to "nouveau",
      "advisorId" to "",
      "advisorName" to "",
      "diagnosisText" to "",
      "solutionCostFcfa" to 0L,
      "expectedGainLabel" to "",
      "neutralAdvice" to "",
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("agro_diagnostics").document(id).set(payload).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.CREATE, "agro_diagnostics/$id")
    }
  }

  suspend fun replyToDiagnostic(
    diagId: String,
    advisorName: String,
    status: String,
    diagnosisText: String,
    solutionCostFcfa: Long,
    expectedGainLabel: String,
    neutralAdvice: String,
  ): Result<Unit> = runCatching {
    val uid = requireUserId()
    val updates = mapOf(
      "status" to status,
      "advisorId" to uid,
      "advisorName" to advisorName.trim().ifBlank { "Conseiller AgriCI" }.take(80),
      "diagnosisText" to diagnosisText.trim().take(1500),
      "solutionCostFcfa" to solutionCostFcfa.coerceAtLeast(0L),
      "expectedGainLabel" to expectedGainLabel.trim().take(160),
      "neutralAdvice" to neutralAdvice.trim().take(600),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("agro_diagnostics").document(diagId).update(updates).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.UPDATE, "agro_diagnostics/$diagId")
    }
  }

  suspend fun deleteDiagnostic(diagId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("agro_diagnostics").document(diagId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "agro_diagnostics/$diagId")
    }
  }
}
