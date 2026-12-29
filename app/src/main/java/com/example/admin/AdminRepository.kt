package com.example.admin

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.GuideOrder
import com.example.data.model.IvorianConstants
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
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

class AdminRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireSignedIn(): Pair<String, String> {
    val user = auth.currentUser ?: throw IllegalStateException("Utilisateur non connecté.")
    return user.uid to user.email.orEmpty()
  }

  private fun requireVerifiedAdmin(): Pair<String, String> {
    val user = auth.currentUser ?: throw SecurityException("Accès refusé : non connecté.")
    val decision = AdminAccessPolicy.evaluate(user.email, user.isEmailVerified)
    if (decision is AdminAccessDecision.Denied) {
      throw SecurityException(decision.reason)
    }
    return user.uid to user.email.orEmpty()
  }

  private fun safeLogAndRethrow(error: Throwable, op: OperationType, path: String): Nothing {
    val fsErr = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && error is CancellationException) throw error
    val toLog = fsErr ?: (error as? Exception)
    if (toLog != null && auth.currentUser != null) {
      handleFirestoreError(toLog, op, path)
    }
    throw error
  }

  private fun newId(prefix: String): String =
    "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(14)}"

  suspend fun logAction(
    action: String,
    targetType: String,
    targetId: String,
    summary: String,
  ): Result<Unit> = runCatching {
    val (uid, email) = requireVerifiedAdmin()
    val logId = newId("log")
    val payload = buildAuditLogPayload(
      actorUid = uid,
      actorEmail = email,
      action = action,
      targetType = targetType,
      targetId = targetId,
      summary = summary,
    ) + ("createdAt" to FieldValue.serverTimestamp())
    db.collection("admin_audit_logs").document(logId).set(payload).await()
    Unit
  }

  // ---- Real-time streams (attach ONLY when isAdmin == true, except own support tickets) ----

  fun observeAuditLogs(): Flow<List<AdminAuditLog>> = flow {
    val path = "admin_audit_logs"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(AdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeContents(): Flow<List<AdminContentItem>> = flow {
    val path = "admin_contents"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(AdminContentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeMarketPrices(): Flow<List<MarketPriceEntry>> = flow {
    val path = "market_prices"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(MarketPriceEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareByDescending<MarketPriceEntry> { it.recordedDateIso }.thenBy { it.cropTag })
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeAllSupportTickets(): Flow<List<SupportTicket>> = flow {
    val path = "support_tickets"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeMySupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
    val path = "support_tickets"
    emitAll(
      db.collection(path)
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeScheduledNotifications(): Flow<List<AdminScheduledNotification>> = flow {
    val path = "admin_notifications"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(AdminScheduledNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeShopManuals(): Flow<List<ShopManual>> = flow {
    val path = "shop_manuals"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(ShopManual::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeAllGuideOrders(): Flow<List<GuideOrder>> = flow {
    val path = "guide_orders"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(GuideOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeBackups(): Flow<List<AdminBackupSnapshot>> = flow {
    val path = "admin_backups"
    emitAll(
      db.collection(path).snapshots()
        .map { snap ->
          snap.toObjects(AdminBackupSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { safeLogAndRethrow(it, OperationType.LIST, path) }
    )
  }

  fun observeGlobalSettings(): Flow<AdminGlobalSettings> = flow {
    val path = "admin_settings/global"
    emitAll(
      db.collection("admin_settings").document("global").snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(AdminGlobalSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              ?: AdminGlobalSettings()
          } else {
            AdminGlobalSettings()
          }
        }
        .catch { safeLogAndRethrow(it, OperationType.GET, path) }
    )
  }

  // ---- CMS Contents ----

  suspend fun saveContent(
    existingId: String?,
    contentType: String,
    title: String,
    cropTag: String,
    body: String,
    status: String,
    seasonNote: String,
    photoDataList: List<String>,
  ): Result<String> {
    val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("cnt")
    val path = "admin_contents/$docId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val cleanTitle = title.trim().take(160)
      require(cleanTitle.length >= 2) { "Le titre doit contenir au moins 2 caractères." }
      val cleanType = contentType.takeIf { it in listOf("culture", "fiche", "maladie", "calendrier") } ?: "fiche"
      val cleanStatus = status.takeIf { it in listOf("brouillon", "publie", "archive") } ?: "brouillon"
      val payload = mutableMapOf<String, Any>(
        "contentType" to cleanType,
        "title" to cleanTitle,
        "cropTag" to cropTag.trim().ifBlank { "Général" }.take(60),
        "body" to body.trim().take(8000),
        "status" to cleanStatus,
        "photoDataList" to photoDataList.take(5),
        "seasonNote" to seasonNote.trim().take(300),
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (existingId.isNullOrBlank()) {
        payload["createdAt"] = FieldValue.serverTimestamp()
      }
      db.collection("admin_contents").document(docId).set(payload, SetOptions.merge()).await()
      logAction(
        action = if (existingId.isNullOrBlank()) "create_content" else "update_content",
        targetType = "content",
        targetId = docId,
        summary = "Contenu « $cleanTitle » ($cleanType) enregistré avec le statut « $cleanStatus ».",
      )
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteContent(contentId: String, title: String): Result<Unit> {
    val path = "admin_contents/$contentId"
    return try {
      requireVerifiedAdmin()
      db.collection("admin_contents").document(contentId).delete().await()
      logAction("delete_content", "content", contentId, "Suppression du contenu « ${title.take(80)} ».")
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // ---- Market Prices ----

  suspend fun saveMarketPrice(draft: MarketPriceDraft, existingId: String? = null): Result<String> {
    val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("pr")
    val path = "market_prices/$docId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      require(draft.priceFcfa > 0L) { "Le prix doit être supérieur à 0 FCFA." }
      val payload = mutableMapOf<String, Any>(
        "cropTag" to draft.cropTag.trim().take(60),
        "market" to draft.market.trim().take(100),
        "region" to draft.region.trim().take(80),
        "priceFcfa" to draft.priceFcfa,
        "unit" to draft.unit.trim().ifBlank { "kg" }.take(40),
        "recordedDateIso" to draft.recordedDateIso.trim().take(30),
        "source" to draft.source.trim().ifBlank { "Relevé admin" }.take(120),
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (existingId.isNullOrBlank()) {
        payload["createdAt"] = FieldValue.serverTimestamp()
      }
      db.collection("market_prices").document(docId).set(payload, SetOptions.merge()).await()
      logAction(
        action = if (existingId.isNullOrBlank()) "create_price" else "update_price",
        targetType = "market_price",
        targetId = docId,
        summary = "${draft.cropTag} • ${draft.market} (${draft.region}) : ${draft.priceFcfa} FCFA/${draft.unit}.",
      )
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun importMarketPricesBatch(
    rows: List<MarketPriceDraft>,
    deterministicIds: Boolean = false,
    auditAction: String = "import_prices_csv",
    auditSummaryPrefix: String = "Import CSV",
  ): Result<Int> {
    return try {
      val (uid, _) = requireVerifiedAdmin()
      var count = 0
      rows.chunked(150).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { draft ->
          val docId = if (deterministicIds) {
            buildDeterministicMarketPriceId(draft.cropTag, draft.market, draft.unit)
          } else {
            newId("pr")
          }
          val ref = db.collection("market_prices").document(docId)
          batch.set(
            ref,
            mapOf(
              "cropTag" to draft.cropTag.take(60),
              "market" to draft.market.take(100),
              "region" to draft.region.take(80),
              "priceFcfa" to draft.priceFcfa,
              "unit" to draft.unit.take(40),
              "recordedDateIso" to draft.recordedDateIso.take(30),
              "source" to draft.source.take(120),
              "updatedBy" to uid,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          count++
        }
        batch.commit().await()
      }
      logAction(
        action = auditAction,
        targetType = "market_price",
        targetId = "batch_${count}",
        summary = "$auditSummaryPrefix de $count relevé(s) de prix de marché.",
      )
      Result.success(count)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "market_prices")
      Result.failure(e)
    }
  }

  suspend fun deleteMarketPrice(priceId: String, label: String): Result<Unit> {
    val path = "market_prices/$priceId"
    return try {
      requireVerifiedAdmin()
      db.collection("market_prices").document(priceId).delete().await()
      logAction("delete_price", "market_price", priceId, "Suppression du relevé : ${label.take(100)}.")
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // ---- Support Tickets ----

  suspend fun submitSupportTicket(
    userName: String,
    subject: String,
    message: String,
    cropTag: String,
    photoData: String,
  ): Result<Unit> {
    val docId = newId("tk")
    val path = "support_tickets/$docId"
    return try {
      val (uid, _) = requireSignedIn()
      val cleanSubject = subject.trim().take(140)
      val cleanMsg = message.trim().take(2000)
      require(cleanSubject.length >= 2) { "Indiquez un sujet court." }
      require(cleanMsg.length >= 5) { "Décrivez votre question en quelques mots." }
      val payload = mutableMapOf<String, Any>(
        "userId" to uid,
        "userName" to userName.trim().ifBlank { "Membre" }.take(80),
        "subject" to cleanSubject,
        "message" to cleanMsg,
        "status" to "nouvelle",
        "adminReply" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (cropTag.isNotBlank()) payload["cropTag"] = cropTag.trim().take(60)
      if (photoData.isNotBlank()) payload["photoData"] = photoData.take(160000)
      db.collection("support_tickets").document(docId).set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun replySupportTicket(
    ticketId: String,
    status: String,
    adminReply: String,
    subject: String,
  ): Result<Unit> {
    val path = "support_tickets/$ticketId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val cleanStatus = status.takeIf { it in listOf("nouvelle", "en_cours", "resolue") } ?: "en_cours"
      val cleanReply = adminReply.trim().take(2000)
      db.collection("support_tickets").document(ticketId).update(
        mapOf(
          "status" to cleanStatus,
          "adminReply" to cleanReply,
          "repliedBy" to uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      logAction(
        action = "reply_ticket",
        targetType = "support_ticket",
        targetId = ticketId,
        summary = "Réponse au ticket « ${subject.take(60)} » • statut : $cleanStatus.",
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // ---- Scheduled / Targeted Notifications ----

  suspend fun scheduleNotification(
    title: String,
    body: String,
    targetRegion: String,
    targetCrop: String,
    scheduledAtIso: String,
  ): Result<Unit> {
    val docId = newId("nt")
    val path = "admin_notifications/$docId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val cleanTitle = title.trim().take(140)
      val cleanBody = body.trim().take(600)
      require(cleanTitle.length >= 2 && cleanBody.length >= 2) { "Titre et message requis." }
      db.collection("admin_notifications").document(docId).set(
        mapOf(
          "title" to cleanTitle,
          "body" to cleanBody,
          "targetRegion" to targetRegion.ifBlank { "Toutes" }.take(80),
          "targetCrop" to targetCrop.ifBlank { "Toutes" }.take(60),
          "scheduledAtIso" to scheduledAtIso.ifBlank { "Immédiat" }.take(40),
          "status" to "programmee",
          "createdBy" to uid,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      logAction(
        action = "schedule_notification",
        targetType = "notification",
        targetId = docId,
        summary = "Notification programmée « $cleanTitle » ($targetRegion • $targetCrop).",
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateNotificationStatus(notifId: String, title: String, status: String): Result<Unit> {
    val path = "admin_notifications/$notifId"
    return try {
      requireVerifiedAdmin()
      val cleanStatus = status.takeIf { it in listOf("programmee", "envoyee", "annulee") } ?: "envoyee"
      db.collection("admin_notifications").document(notifId).update(
        mapOf(
          "status" to cleanStatus,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      logAction("update_notification", "notification", notifId, "Notification « ${title.take(60)} » → $cleanStatus.")
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // ---- Shop Manuals & Orders ----

  suspend fun saveShopManual(
    existingId: String?,
    title: String,
    author: String,
    cropTag: String,
    description: String,
    priceFcfa: Long,
    freeGuide: Boolean,
    active: Boolean,
  ): Result<Unit> {
    val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("mn")
    val path = "shop_manuals/$docId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val cleanTitle = title.trim().take(160)
      require(cleanTitle.length >= 2) { "Titre du manuel requis." }
      val payload = mutableMapOf<String, Any>(
        "title" to cleanTitle,
        "author" to author.trim().ifBlank { "AgriCI" }.take(100),
        "cropTag" to cropTag.trim().ifBlank { "Général" }.take(60),
        "description" to description.trim().take(1000),
        "priceFcfa" to priceFcfa.coerceIn(0L, 500_000L),
        "freeGuide" to freeGuide,
        "active" to active,
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (existingId.isNullOrBlank()) payload["createdAt"] = FieldValue.serverTimestamp()
      db.collection("shop_manuals").document(docId).set(payload, SetOptions.merge()).await()
      logAction(
        action = if (existingId.isNullOrBlank()) "create_manual" else "update_manual",
        targetType = "shop_manual",
        targetId = docId,
        summary = "Manuel « $cleanTitle » (${if (freeGuide) "Gratuit" else "$priceFcfa FCFA"}).",
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateOrderStatus(
    orderId: String,
    guideTitle: String,
    newStatus: String,
    adminNote: String,
    resendAccess: Boolean = false,
  ): Result<Unit> {
    val path = "guide_orders/$orderId"
    return try {
      requireVerifiedAdmin()
      val cleanStatus = newStatus.takeIf { it in listOf("pending_validation", "validated", "rejected") }
        ?: "pending_validation"
      val updates = mutableMapOf<String, Any>(
        "status" to cleanStatus,
        "adminNote" to adminNote.trim().take(300),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (resendAccess) {
        updates["accessResentAtMillis"] = System.currentTimeMillis()
      }
      db.collection("guide_orders").document(orderId).update(updates).await()
      val actionName = if (resendAccess) "resend_order_access" else "update_order_status"
      logAction(
        action = actionName,
        targetType = "guide_order",
        targetId = orderId,
        summary = if (resendAccess) {
          "Accès renvoyé pour la commande « ${guideTitle.take(60)} »."
        } else {
          "Commande « ${guideTitle.take(60)} » passée au statut « $cleanStatus »."
        },
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // ---- Backups & Global Settings ----

  suspend fun createBackupSnapshot(
    label: String,
    prices: List<MarketPriceEntry>,
    contentsCount: Int,
    manualsCount: Int,
    notificationsCount: Int,
    settings: AdminGlobalSettings,
  ): Result<Unit> {
    val docId = newId("bk")
    val path = "admin_backups/$docId"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val json = AdminBackupSerializer.serialize(
        prices = prices,
        contentsCount = contentsCount,
        manualsCount = manualsCount,
        notificationsCount = notificationsCount,
        settings = settings,
      )
      require(json.length <= 250_000) { "Sauvegarde trop volumineuse." }
      val summary = "${prices.size} prix, $contentsCount contenus, $manualsCount manuels, $notificationsCount notifs"
      db.collection("admin_backups").document(docId).set(
        mapOf(
          "label" to label.trim().ifBlank { "Sauvegarde manuelle" }.take(120),
          "payloadJson" to json,
          "summaryCounts" to summary.take(300),
          "verifiedRestorable" to false,
          "createdBy" to uid,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      logAction("create_backup", "backup", docId, "Sauvegarde créée : $summary.")
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun testAndMarkBackupRestorable(snapshot: AdminBackupSnapshot): Result<AdminBackupRestorePreview> {
    val path = "admin_backups/${snapshot.id}"
    return try {
      requireVerifiedAdmin()
      val preview = AdminBackupSerializer.parseAndVerify(snapshot.payloadJson)
      db.collection("admin_backups").document(snapshot.id).update(
        mapOf("verifiedRestorable" to preview.isValid)
      ).await()
      logAction(
        action = "verify_backup",
        targetType = "backup",
        targetId = snapshot.id,
        summary = if (preview.isValid) {
          "Restauration testée avec succès (${preview.payload?.prices?.size ?: 0} prix vérifiés)."
        } else {
          "Échec vérification sauvegarde : ${preview.errorMessage}"
        },
      )
      Result.success(preview)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun restoreBackup(snapshot: AdminBackupSnapshot): Result<Int> {
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val preview = AdminBackupSerializer.parseAndVerify(snapshot.payloadJson)
      require(preview.isValid && preview.payload != null) { preview.errorMessage.ifBlank { "Sauvegarde invalide." } }
      val payload = preview.payload
      val settingsRef = db.collection("admin_settings").document("global")
      settingsRef.set(
        mapOf(
          "stalePriceDays" to payload.stalePriceDays,
          "priceAnomalyPct" to payload.priceAnomalyPct,
          "backupDailyEnabled" to payload.backupDailyEnabled,
          "updatedBy" to uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        SetOptions.merge(),
      ).await()
      val imported = if (payload.prices.isNotEmpty()) {
        importMarketPricesBatch(payload.prices).getOrThrow()
      } else 0
      logAction(
        action = "restore_backup",
        targetType = "backup",
        targetId = snapshot.id,
        summary = "Sauvegarde restaurée : paramètres + $imported prix.",
      )
      Result.success(imported)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "admin_backups/${snapshot.id}")
      Result.failure(e)
    }
  }

  suspend fun saveGlobalSettings(settings: AdminGlobalSettings): Result<Unit> {
    val path = "admin_settings/global"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val payload = mutableMapOf<String, Any>(
        "stalePriceDays" to settings.stalePriceDays.coerceIn(1, 90),
        "priceAnomalyPct" to settings.priceAnomalyPct.coerceIn(10, 300),
        "backupDailyEnabled" to settings.backupDailyEnabled,
        "weatherSourceStatus" to settings.weatherSourceStatus.take(200),
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (settings.adminPasscodeHash.isNotBlank() && settings.adminPasscodeSalt.isNotBlank()) {
        payload["adminPasscodeHash"] = settings.adminPasscodeHash.take(300)
        payload["adminPasscodeSalt"] = settings.adminPasscodeSalt.take(120)
      }
      db.collection("admin_settings").document("global").set(payload, SetOptions.merge()).await()
      logAction(
        action = "update_settings",
        targetType = "settings",
        targetId = "global",
        summary = "Paramètres mis à jour (prix ancien ${settings.stalePriceDays} j, anomalie ${settings.priceAnomalyPct} %).",
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun setSecondaryPasscode(newPasscode: String): Result<Unit> {
    val path = "admin_settings/global"
    return try {
      val (uid, _) = requireVerifiedAdmin()
      val hashed = AdminPasscodeHasher.hash(newPasscode)
      db.collection("admin_settings").document("global").set(
        mapOf(
          "stalePriceDays" to 7,
          "priceAnomalyPct" to 40,
          "backupDailyEnabled" to true,
          "adminPasscodeHash" to hashed.hashBase64,
          "adminPasscodeSalt" to hashed.saltBase64,
          "updatedBy" to uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        SetOptions.merge(),
      ).await()
      logAction(
        action = "update_admin_lock",
        targetType = "security",
        targetId = "global",
        summary = "Verrou secondaire administrateur mis à jour (empreinte PBKDF2 salée).",
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }
}

fun exportAdminCsvToDownloads(context: Context, fileName: String, csvContent: String): Result<Uri> = runCatching {
  val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    val values = ContentValues().apply {
      put(MediaStore.Downloads.DISPLAY_NAME, safeName)
      put(MediaStore.Downloads.MIME_TYPE, "text/csv")
      put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AgriCI")
    }
    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
      ?: error("Impossible de créer le fichier CSV.")
    context.contentResolver.openOutputStream(uri)?.use { out ->
      out.write(csvContent.toByteArray(Charsets.UTF_8))
    } ?: error("Impossible d'écrire le fichier CSV.")
    uri
  } else {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(dir, safeName)
    file.writeText(csvContent, Charsets.UTF_8)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }
}

fun shareCsvUri(context: Context, uri: Uri, title: String) {
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/csv"
    putExtra(Intent.EXTRA_STREAM, uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(intent, title))
}

val ADMIN_REGIONS_FILTER = listOf("Toutes") + IvorianConstants.REGIONS
val ADMIN_CROPS_FILTER = listOf("Toutes") + IvorianConstants.CROP_OPTIONS
