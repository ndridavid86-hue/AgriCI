package com.example.farm

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.admin.MarketPriceEntry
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
import java.io.File
import java.util.UUID

class FarmSuiteRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid ?: throw IllegalStateException("Utilisateur non connecté.")

  private fun safeError(err: Throwable, op: OperationType, path: String): Exception {
    val fsErr = generateSequence(err) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && err is CancellationException) throw err
    handleFirestoreError(fsErr ?: err, op, path)
    return if (fsErr?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
      IllegalStateException("Accès refusé. Vérifiez votre statut de membre vérifié ou d'abonné expert.")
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
      query.snapshots().map { snap ->
        snap.documents.mapNotNull(mapper)
      }
    )
  }.catch { err ->
    val fsErr = generateSequence(err) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && err is CancellationException) throw err
    handleFirestoreError(fsErr ?: err, OperationType.LIST, path)
    emit(emptyList())
  }

  private fun mapDoc(doc: DocumentSnapshot): Map<String, Any?> =
    doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: emptyMap()

  // ---- Market Prices (read for all signed-in members) ----
  fun observeMarketPrices(): Flow<List<MarketPriceEntry>> =
    observeList(db.collection("market_prices"), "market_prices") { doc ->
      doc.toObject(MarketPriceEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.recordedDateIso } }

  // ---- Farm Finance (verified owner only) ----
  fun observeFinanceEntries(userId: String): Flow<List<FarmFinanceEntry>> =
    observeList(
      db.collection("farm_finance_entries").whereEqualTo("userId", userId),
      "farm_finance_entries",
    ) { doc ->
      doc.toObject(FarmFinanceEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.dateIso } }

  suspend fun saveFinanceEntry(entry: FarmFinanceEntry): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = entry.id.ifBlank { "fin_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val cleanAmount = entry.amountFcfa.coerceAtLeast(1L)
    val data = mutableMapOf<String, Any?>(
      "userId" to uid,
      "entryType" to if (entry.entryType == "revenu") "revenu" else "depense",
      "category" to entry.category.ifBlank { "autre_depense" }.take(60),
      "amountFcfa" to cleanAmount,
      "label" to entry.label.trim().take(160),
      "parcelId" to entry.parcelId.trim().take(128),
      "parcelName" to entry.parcelName.trim().take(100),
      "cropTag" to entry.cropTag.trim().take(60),
      "cycleLabel" to entry.cycleLabel.trim().take(80),
      "dateIso" to entry.dateIso.ifBlank { todayIsoDate() }.take(30),
      "notes" to entry.notes.trim().take(400),
      "createdAt" to (entry.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }
    try {
      db.collection("farm_finance_entries").document(id).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "farm_finance_entries/$id")
    }
  }

  suspend fun deleteFinanceEntry(entryId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("farm_finance_entries").document(entryId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "farm_finance_entries/$entryId")
    }
  }

  // ---- GPS Farm Parcels (verified owner only) ----
  fun observeParcels(userId: String): Flow<List<FarmParcel>> =
    observeList(
      db.collection("farm_parcels").whereEqualTo("userId", userId),
      "farm_parcels",
    ) { doc ->
      doc.toObject(FarmParcel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedBy { it.name.lowercase() } }

  suspend fun saveParcel(parcel: FarmParcel): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = parcel.id.ifBlank { "pcl_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val points = parcel.polygonPoints.take(50)
    val area = if (points.size >= 3) computePolygonAreaSqMeters(points) else parcel.areaSqMeters.coerceAtLeast(0.0)
    val perimeter = if (points.size >= 2) computePolygonPerimeterMeters(points) else parcel.perimeterMeters.coerceAtLeast(0.0)
    val center = if (points.isNotEmpty()) polygonCentroid(points) else GeoPointData(parcel.centerLat, parcel.centerLon)
    val data = mutableMapOf<String, Any?>(
      "userId" to uid,
      "name" to parcel.name.trim().take(100),
      "cropTag" to parcel.cropTag.trim().ifBlank { "Maraîchage" }.take(60),
      "region" to parcel.region.trim().take(80),
      "cityName" to parcel.cityName.trim().take(80),
      "polygonPoints" to points.map { mapOf("lat" to it.lat, "lon" to it.lon) },
      "areaSqMeters" to area,
      "perimeterMeters" to perimeter,
      "centerLat" to center.lat.coerceIn(-90.0, 90.0),
      "centerLon" to center.lon.coerceIn(-180.0, 180.0),
      "rotationHistory" to parcel.rotationHistory.take(30).map {
        mapOf(
          "crop" to it.crop.trim().take(60),
          "seasonLabel" to it.seasonLabel.trim().take(40),
          "year" to it.year,
          "yieldKg" to it.yieldKg.coerceAtLeast(0.0),
          "revenueFcfa" to it.revenueFcfa.coerceAtLeast(0L),
          "notes" to it.notes.trim().take(200),
        )
      },
      "soilType" to parcel.soilType.trim().take(80),
      "sowingDateIso" to parcel.sowingDateIso.trim().take(30),
      "notes" to parcel.notes.trim().take(500),
      "createdAt" to (parcel.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }
    try {
      db.collection("farm_parcels").document(id).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "farm_parcels/$id")
    }
  }

  suspend fun deleteParcel(parcelId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("farm_parcels").document(parcelId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "farm_parcels/$parcelId")
    }
  }

  // ---- Traceability Logs (verified owner only) ----
  fun observeTraceabilityLogs(userId: String): Flow<List<TraceabilityLog>> =
    observeList(
      db.collection("traceability_logs").whereEqualTo("userId", userId),
      "traceability_logs",
    ) { doc ->
      doc.toObject(TraceabilityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.dateIso } }

  suspend fun saveTraceabilityLog(log: TraceabilityLog): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = log.id.ifBlank { "trc_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    val data = mutableMapOf<String, Any?>(
      "userId" to uid,
      "parcelId" to log.parcelId.trim().take(128),
      "parcelName" to log.parcelName.trim().take(100),
      "cropTag" to log.cropTag.trim().ifBlank { "Général" }.take(60),
      "activityType" to log.activityType.ifBlank { "autre" },
      "productName" to log.productName.trim().take(120),
      "quantityLabel" to log.quantityLabel.trim().take(80),
      "lotNumber" to log.lotNumber.trim().take(80),
      "phiDays" to log.phiDays.coerceIn(0, 180),
      "operatorName" to log.operatorName.trim().take(80),
      "dateIso" to log.dateIso.ifBlank { todayIsoDate() }.take(30),
      "notes" to log.notes.trim().take(600),
      "createdAt" to (log.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }
    try {
      db.collection("traceability_logs").document(id).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "traceability_logs/$id")
    }
  }

  suspend fun deleteTraceabilityLog(logId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("traceability_logs").document(logId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "traceability_logs/$logId")
    }
  }

  // ---- Trust Reviews & Anti-Scam Ratings ----
  fun observeAllReviews(): Flow<List<UserReview>> =
    observeList(db.collection("user_reviews"), "user_reviews") { doc ->
      doc.toObject(UserReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L } }

  suspend fun submitReview(
    reviewerName: String,
    targetUserId: String,
    targetUserName: String,
    contextType: String,
    rating: Int,
    comment: String,
  ): Result<Unit> = runCatching {
    val uid = requireUserId()
    if (targetUserId == uid) throw IllegalArgumentException("Impossible de vous noter vous-même.")
    val id = "rev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    val data = mapOf(
      "reviewerId" to uid,
      "reviewerName" to reviewerName.trim().ifBlank { "Membre AgriCI" }.take(80),
      "targetUserId" to targetUserId.trim().take(128),
      "targetUserName" to targetUserName.trim().ifBlank { "Membre" }.take(80),
      "contextType" to contextType,
      "rating" to rating.coerceIn(1, 5),
      "comment" to comment.trim().take(500),
      "createdAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("user_reviews").document(id).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.CREATE, "user_reviews/$id")
    }
  }

  suspend fun deleteReview(reviewId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("user_reviews").document(reviewId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "user_reviews/$reviewId")
    }
  }

  // ---- Paid Expert Network Subscriptions (Wave ONLY 25 000 FCFA / mois) ----
  fun observeOwnExpertSubscription(userId: String): Flow<ExpertSubscription?> = flow {
    emitAll(
      db.collection("expert_subscriptions").document(userId).snapshots().map { doc ->
        if (!doc.exists()) null
        else doc.toObject(ExpertSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      }
    )
  }.catch { err ->
    val fsErr = generateSequence(err) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && err is CancellationException) throw err
    emit(null)
  }

  fun observeAllExpertSubscriptions(): Flow<List<ExpertSubscription>> =
    observeList(db.collection("expert_subscriptions"), "expert_subscriptions") { doc ->
      doc.toObject(ExpertSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L } }

  suspend fun submitExpertSubscriptionRequest(
    displayName: String,
    specialty: String,
    organization: String,
    payerPhone: String,
    transactionRef: String,
  ): Result<Unit> = runCatching {
    val uid = requireUserId()
    val data = mapOf(
      "userId" to uid,
      "displayName" to displayName.trim().take(100),
      "specialty" to specialty.trim().take(120),
      "organization" to organization.trim().take(120),
      "amountFcfa" to 25000L,
      "paymentMethod" to "wave",
      "payerPhone" to payerPhone.trim().take(24),
      "transactionRef" to transactionRef.trim().take(60),
      "status" to "pending_validation",
      "expiresAtMillis" to 0L,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("expert_subscriptions").document(uid).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.WRITE, "expert_subscriptions/$uid")
    }
  }

  suspend fun adminReviewExpertSubscription(
    userId: String,
    approve: Boolean,
    adminNote: String,
  ): Result<Unit> = runCatching {
    requireUserId()
    val newStatus = if (approve) "active" else "rejected"
    val expiry = if (approve) System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L else 0L
    val updates = mapOf(
      "status" to newStatus,
      "expiresAtMillis" to expiry,
      "adminNote" to adminNote.trim().take(300),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("expert_subscriptions").document(userId).update(updates).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.UPDATE, "expert_subscriptions/$userId")
    }
  }

  // ---- Expert Network Posts & Discussions ----
  fun observeExpertPosts(): Flow<List<ExpertPost>> =
    observeList(
      db.collection("expert_posts").whereEqualTo("visibility", "community"),
      "expert_posts",
    ) { doc ->
      doc.toObject(ExpertPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L } }

  suspend fun publishExpertPost(
    authorName: String,
    authorSpecialty: String,
    postType: String,
    title: String,
    body: String,
    cropTag: String,
    region: String,
    photoData: String,
  ): Result<Unit> = runCatching {
    val uid = requireUserId()
    val id = "exp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    val data = mutableMapOf<String, Any?>(
      "authorId" to uid,
      "authorName" to authorName.trim().ifBlank { "Expert AgriCI" }.take(100),
      "authorSpecialty" to authorSpecialty.trim().ifBlank { "Agronome" }.take(120),
      "postType" to postType,
      "title" to title.trim().take(140),
      "body" to body.trim().take(3000),
      "cropTag" to cropTag.trim().ifBlank { "Général" }.take(60),
      "region" to region.trim().take(80),
      "photoData" to photoData.take(160000),
      "likedBy" to emptyList<String>(),
      "likeCount" to 0L,
      "commentCount" to 0L,
      "visibility" to "community",
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }
    try {
      db.collection("expert_posts").document(id).set(data).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.CREATE, "expert_posts/$id")
    }
  }

  suspend fun deleteExpertPost(postId: String): Result<Unit> = runCatching {
    requireUserId()
    try {
      db.collection("expert_posts").document(postId).delete().await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.DELETE, "expert_posts/$postId")
    }
  }

  suspend fun toggleExpertPostLike(post: ExpertPost): Result<Unit> = runCatching {
    val uid = requireUserId()
    val hasLiked = uid in post.likedBy
    val newLikedBy = if (hasLiked) post.likedBy - uid else (post.likedBy + uid).distinct().take(200)
    val newCount = if (hasLiked) (post.likeCount - 1L).coerceAtLeast(0L) else post.likeCount + 1L
    try {
      db.collection("expert_posts").document(post.id).update(
        mapOf(
          "likedBy" to newLikedBy,
          "likeCount" to newCount,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.UPDATE, "expert_posts/${post.id}")
    }
  }

  fun observeExpertComments(postId: String): Flow<List<ExpertComment>> =
    observeList(
      db.collection("expert_posts").document(postId).collection("comments")
        .whereEqualTo("visibility", "community"),
      "expert_posts/$postId/comments",
    ) { doc ->
      doc.toObject(ExpertComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(id = doc.id)
    }.map { list -> list.sortedBy { it.createdAt?.toDate()?.time ?: 0L } }

  suspend fun addExpertComment(
    postId: String,
    authorName: String,
    isExpertAuthor: Boolean,
    text: String,
  ): Result<Unit> = runCatching {
    val uid = requireUserId()
    val cid = "ec_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    val commentData = mapOf(
      "postId" to postId,
      "authorId" to uid,
      "authorName" to authorName.trim().ifBlank { "Membre AgriCI" }.take(80),
      "isExpertAuthor" to isExpertAuthor,
      "text" to text.trim().take(800),
      "visibility" to "community",
      "createdAt" to FieldValue.serverTimestamp(),
    )
    try {
      db.collection("expert_posts").document(postId).collection("comments").document(cid).set(commentData).await()
      db.collection("expert_posts").document(postId).update(
        mapOf(
          "commentCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    } catch (e: Exception) {
      throw safeError(e, OperationType.CREATE, "expert_posts/$postId/comments/$cid")
    }
  }

  // ---- Safe CSV Export (Formula-Injection Protected) ----
  fun shareCsvExport(context: Context, fileName: String, csvContent: String): Result<Uri> = runCatching {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    val file = File(dir, safeName)
    file.writeText(csvContent, Charsets.UTF_8)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/csv"
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Exporter $safeName"))
    uri
  }
}

fun csvSafeCell(raw: String): String {
  val trimmed = raw.replace("\"", "\"\"")
  val neutralized = if (trimmed.isNotEmpty() && trimmed.first() in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
    "'$trimmed"
  } else trimmed
  return "\"$neutralized\""
}
