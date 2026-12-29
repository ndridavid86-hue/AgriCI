package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.CachedGuideEntity
import com.example.data.local.LocalPreferences
import com.example.data.local.PlanteurDatabase
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SeedCommentEntity
import com.example.data.local.SeedLikeEntity
import com.example.data.model.BannedUser
import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
import com.example.data.model.DocumentAttachment
import com.example.data.model.GuideChapter
import com.example.data.model.GuideItem
import com.example.data.model.GuideOrder
import com.example.data.model.IvorianConstants
import com.example.data.model.MobileMoneyOperator
import com.example.data.model.PostComment
import com.example.data.model.PostReport
import com.example.data.model.PublicMember
import com.example.data.model.ReferralRecord
import com.example.data.model.SponsoredAd
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VideoAttachment
import com.example.data.model.computeStars
import com.example.data.model.dailyTipDateKey
import com.example.data.model.generateReferralCode
import com.example.data.model.normalizeWhatsappNumber
import com.example.data.model.todayIsoDate
import com.example.data.seed.IvorianSeedData
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

private const val CHAPTER_DELIMITER = "\n<<<CH_SEP>>>\n"
private const val TITLE_DELIMITER = "<<<TITLE_SEP>>>"

fun createFirestoreInstance(context: Context): FirebaseFirestore {
  return FirebaseFirestore.getInstance(
    context.applicationContext.getString(R.string.firestore_database_id)
  )
}

class PlanteurRepository(
  private val db: FirebaseFirestore,
  private val localDb: PlanteurDatabase,
  private val prefs: LocalPreferences,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private val dao = localDb.dao()

  val notificationsPrefFlow: Flow<Boolean> = prefs.notificationsEnabled
  val readerFontScaleFlow: Flow<Float> = prefs.readerFontScale
  val pendingWhatsappPrefFlow: Flow<String> = prefs.pendingWhatsappNumber

  suspend fun setPendingWhatsappNumber(number: String) {
    prefs.setPendingWhatsappNumber(normalizeWhatsappNumber(number))
  }

  private fun todayUtcKey(): String =
    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
      timeZone = java.util.TimeZone.getTimeZone("UTC")
    }.format(java.util.Date())

  fun observeDailyPostCount(userId: String): Flow<Int> =
    prefs.observeDailyPostCount(userId, todayUtcKey())

  fun observeDailyCommentCount(userId: String): Flow<Int> =
    prefs.observeDailyCommentCount(userId, todayUtcKey())

  suspend fun incrementDailyPostCount(userId: String) {
    prefs.incrementDailyPostCount(userId, todayUtcKey())
  }

  suspend fun incrementDailyCommentCount(userId: String) {
    prefs.incrementDailyCommentCount(userId, todayUtcKey())
  }

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Utilisateur non connecté.")
  }

  private fun <T> safeLogAndRethrow(
    error: Throwable,
    op: OperationType,
    path: String,
    expectedUid: String,
  ): Nothing {
    val fsErr = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && error is CancellationException) throw error
    val toLog = fsErr ?: (error as? Exception)
    if (toLog != null && auth.currentUser?.uid == expectedUid) {
      handleFirestoreError(toLog, op, path)
    }
    throw error
  }

  // ---- User Profile ----

  fun observeProfile(userId: String): Flow<UserProfile?> = flow {
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error -> safeLogAndRethrow<UserProfile?>(error, OperationType.GET, path, userId) }
    )
  }

  fun observePublicMembers(userId: String): Flow<List<PublicMember>> = flow {
    val path = "public_members"
    emitAll(
      db.collection("public_members")
        .snapshots()
        .map { snap ->
          snap.toObjects(PublicMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.starsCount }
        }
        .catch { error -> safeLogAndRethrow<List<PublicMember>>(error, OperationType.LIST, path, userId) }
    )
  }

  fun observeAllUsersForAdmin(adminUid: String): Flow<List<UserProfile>> = flow {
    val path = "users"
    emitAll(
      db.collection("users")
        .snapshots()
        .map { snap ->
          snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.displayName.lowercase() }
        }
        .catch { error -> safeLogAndRethrow<List<UserProfile>>(error, OperationType.LIST, path, adminUid) }
    )
  }

  fun observeIsUserBanned(userId: String): Flow<Boolean> = flow {
    val path = "banned_users/$userId"
    emitAll(
      db.collection("banned_users").document(userId)
        .snapshots()
        .map { snap -> snap.exists() }
        .catch { error -> safeLogAndRethrow<Boolean>(error, OperationType.GET, path, userId) }
    )
  }

  fun observeBannedUsersForAdmin(adminUid: String): Flow<List<BannedUser>> = flow {
    val path = "banned_users"
    emitAll(
      db.collection("banned_users")
        .snapshots()
        .map { snap ->
          snap.toObjects(BannedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<BannedUser>>(error, OperationType.LIST, path, adminUid) }
    )
  }

  suspend fun banUser(target: UserProfile, reason: String): Result<Unit> {
    var path = "banned_users/unknown"
    return try {
      val adminUid = requireUserId()
      val targetUid = target.userId.trim()
      require(targetUid.isNotEmpty() && targetUid != adminUid) { "Impossible de bannir ce compte." }
      val cleanReason = reason.trim().ifBlank { "Non-respect de la charte AgriCI" }.take(300)
      path = "banned_users/$targetUid"
      val payload = mapOf<String, Any>(
        "userId" to targetUid,
        "displayName" to target.displayName.trim().ifBlank { "Membre" }.take(80),
        "reason" to cleanReason,
        "bannedBy" to adminUid,
        "createdAt" to FieldValue.serverTimestamp(),
      )
      db.collection("banned_users").document(targetUid).set(payload).await()
      try {
        db.collection("public_members").document(targetUid).delete().await()
      } catch (_: Exception) {
        // Best-effort cleanup if public_members doc is absent.
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun unbanUser(targetUserId: String): Result<Unit> {
    var path = "banned_users/$targetUserId"
    return try {
      val adminUid = requireUserId()
      val targetUid = targetUserId.trim()
      require(targetUid.isNotEmpty() && targetUid != adminUid) { "Action invalide." }
      path = "banned_users/$targetUid"
      db.collection("banned_users").document(targetUid).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteUserAsAdmin(targetUserId: String): Result<Unit> {
    var path = "users/$targetUserId"
    return try {
      val adminUid = requireUserId()
      val targetUid = targetUserId.trim()
      require(targetUid.isNotEmpty() && targetUid != adminUid) { "Impossible de supprimer ce compte." }
      // Best-effort delete of the user's community posts.
      try {
        val postsSnap = db.collection("posts")
          .whereEqualTo("authorId", targetUid)
          .whereEqualTo("visibility", "community")
          .get()
          .await()
        postsSnap.documents.forEach { doc ->
          try {
            doc.reference.delete().await()
          } catch (_: Exception) {
          }
        }
      } catch (_: Exception) {
      }
      try {
        db.collection("public_members").document(targetUid).delete().await()
      } catch (_: Exception) {
      }
      try {
        db.collection("banned_users").document(targetUid).delete().await()
      } catch (_: Exception) {
      }
      path = "users/$targetUid"
      db.collection("users").document(targetUid).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private suspend fun syncPublicMember(
    uid: String,
    profile: UserProfile,
    postsCount: Int = 0,
    commentsCount: Int = 0,
    likesReceived: Int = 0,
  ) {
    val visible = profile.profileVisible
    val cityOut = if (visible && profile.showCity) profile.effectiveCity().take(120) else ""
    val waOut = if (visible && profile.showWhatsapp) profile.whatsappNumber.take(24) else ""
    val phoneOut = if (visible && profile.showPhone) profile.phoneNumber.take(24) else ""
    val stars = computeStars(postsCount, commentsCount, likesReceived)
    val payload = mapOf<String, Any>(
      "userId" to uid,
      "displayName" to profile.displayName.trim().take(80),
      "role" to profile.role.trim().take(120),
      "photoUrl" to profile.photoUrl.take(160000),
      "profileVisible" to visible,
      "cityCommune" to cityOut,
      "whatsappNumber" to waOut,
      "phoneNumber" to phoneOut,
      "starsCount" to stars.toLong(),
      "postsCount" to postsCount.coerceAtLeast(0).toLong(),
      "commentsCount" to commentsCount.coerceAtLeast(0).toLong(),
      "likesReceived" to likesReceived.coerceAtLeast(0).toLong(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    // Use merge so admin-managed verifiedMember / verifiedUntilMillis fields are never overwritten.
    db.collection("public_members").document(uid).set(payload, SetOptions.merge()).await()
  }

  suspend fun setUserVerified(
    target: UserProfile,
    verified: Boolean,
    durationDays: Long = IvorianConstants.VERIFICATION_DURATION_DAYS,
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      requireUserId()
      val targetUid = target.userId.ifBlank { target.id }.trim()
      require(targetUid.isNotEmpty()) { "Utilisateur invalide." }
      val expiresMillis = if (verified) {
        System.currentTimeMillis() + durationDays.coerceAtLeast(1L) * 86_400_000L
      } else {
        0L
      }
      path = "users/$targetUid"
      db.collection("users").document(targetUid).update(
        mapOf(
          "verifiedMember" to verified,
          "isVerified" to verified,
          "verifiedUntilMillis" to expiresMillis,
          "verifiedAt" to if (verified) FieldValue.serverTimestamp() else FieldValue.delete(),
          "verifiedUntil" to if (verified) Timestamp(Date(expiresMillis)) else FieldValue.delete(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      path = "public_members/$targetUid"
      val pubRef = db.collection("public_members").document(targetUid)
      val pubSnap = try {
        pubRef.get().await()
      } catch (_: Exception) {
        null
      }
      if (pubSnap != null && pubSnap.exists()) {
        pubRef.update(
          mapOf(
            "verifiedMember" to verified,
            "isVerified" to verified,
            "verifiedUntilMillis" to expiresMillis,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        val visible = target.profileVisible
        pubRef.set(
          mapOf<String, Any>(
            "userId" to targetUid,
            "displayName" to target.displayName.trim().ifBlank { "Membre AgriCI" }.take(80),
            "role" to target.role.trim().take(90),
            "photoUrl" to target.photoUrl.take(160000),
            "profileVisible" to visible,
            "cityCommune" to if (visible && target.showCity) target.effectiveCity().take(80) else "",
            "whatsappNumber" to if (visible && target.showWhatsapp) target.whatsappNumber.take(24) else "",
            "phoneNumber" to if (visible && target.showPhone) target.phoneNumber.take(24) else "",
            "starsCount" to 0L,
            "postsCount" to 0L,
            "commentsCount" to 0L,
            "likesReceived" to 0L,
            "verifiedMember" to verified,
            "isVerified" to verified,
            "verifiedUntilMillis" to expiresMillis,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun autoExpireVerification(userId: String): Result<Unit> {
    var path = "users/$userId"
    return try {
      requireUserId()
      val cleanUid = userId.trim()
      require(cleanUid.isNotEmpty()) { "Utilisateur invalide." }
      val payload = mapOf(
        "verifiedMember" to false,
        "isVerified" to false,
        "verifiedUntilMillis" to 0L,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      path = "users/$cleanUid"
      db.collection("users").document(cleanUid).update(
        mapOf(
          "verifiedMember" to false,
          "isVerified" to false,
          "verifiedUntilMillis" to 0L,
          "verifiedUntil" to FieldValue.delete(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      path = "public_members/$cleanUid"
      val pubRef = db.collection("public_members").document(cleanUid)
      val pubSnap = try {
        pubRef.get().await()
      } catch (_: Exception) {
        null
      }
      if (pubSnap != null && pubSnap.exists()) {
        pubRef.update(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun recordAiDiagnostic(userId: String, currentProfile: UserProfile): Result<Int> {
    var path = "users/$userId"
    return try {
      val uid = requireUserId()
      val targetUid = userId.ifBlank { uid }.trim()
      path = "users/$targetUid"
      val today = todayIsoDate()
      val nextCount = if (currentProfile.lastDiagnosticDate == today) {
        currentProfile.dailyDiagnosticsCount.coerceAtLeast(0) + 1
      } else {
        1
      }
      db.collection("users").document(targetUid).update(
        mapOf(
          "dailyDiagnosticsCount" to nextCount.toLong(),
          "lastDiagnosticDate" to today,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(nextCount)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun syncActiveListingsCount(userId: String): Result<Int> {
    var path = "users/$userId"
    return try {
      val uid = requireUserId()
      val targetUid = userId.ifBlank { uid }.trim()
      val snap = db.collection("posts")
        .whereEqualTo("authorId", targetUid)
        .whereEqualTo("visibility", "community")
        .get()
        .await()
      val count = snap.documents.count { doc ->
        val kind = doc.getString("postKind") ?: "community"
        kind == "b2b_offer" || kind == "b2b_request"
      }
      path = "users/$targetUid"
      db.collection("users").document(targetUid).update(
        mapOf(
          "activeListingsCount" to count.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(count)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveNewProfile(
    displayName: String,
    gender: String,
    cityCommune: String,
    whatsappNumber: String,
    phoneNumber: String,
    photoUrl: String,
    role: String,
    crops: List<String>,
    bio: String,
    details: com.example.data.model.ProfileSetupDetails = com.example.data.model.ProfileSetupDetails(),
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      val cleanName = displayName.trim().take(80)
      val cleanGender = gender.trim()
      val cleanCity = cityCommune.trim().ifEmpty { "Côte d'Ivoire" }.take(120)
      val cleanWhatsapp = if (whatsappNumber.isNotBlank()) normalizeWhatsappNumber(whatsappNumber).take(24) else ""
      val cleanPhone = if (phoneNumber.isNotBlank()) normalizeWhatsappNumber(phoneNumber).take(24) else cleanWhatsapp
      val cleanPhoto = photoUrl.trim().take(160000)
      val cleanRole = role.trim().take(120)
      val cleanBio = bio.trim().take(300)
      require(cleanName.length >= 2) { "Les nom et prénoms doivent contenir au moins 2 caractères." }
      require(cleanGender.isEmpty() || cleanGender == "Masculin" || cleanGender == "Féminin") {
        "Veuillez sélectionner un sexe valide (Masculin ou Féminin)."
      }
      require(cleanWhatsapp.length >= 8) { "Un numéro WhatsApp valide (+225) est obligatoire." }
      require(cleanPhone.isEmpty() || cleanPhone.length >= 8) { "Veuillez renseigner un numéro de téléphone valide." }
      require(cleanRole in IvorianConstants.USER_ROLES) { "Veuillez sélectionner votre profil." }
      path = "users/$uid"
      val myReferralCode = generateReferralCode(uid)
      val payload = mutableMapOf<String, Any?>(
        "userId" to uid,
        "displayName" to cleanName,
        "gender" to cleanGender,
        "region" to cleanCity.take(80),
        "cityCommune" to cleanCity,
        "whatsappNumber" to cleanWhatsapp,
        "phoneNumber" to cleanPhone,
        "photoUrl" to cleanPhoto,
        "role" to cleanRole,
        "roles" to listOf(cleanRole),
        "crops" to crops.take(40),
        "notificationsEnabled" to true,
        "profileVisible" to true,
        "showCity" to true,
        "showWhatsapp" to true,
        "showPhone" to true,
        "dailyDiagnosticsCount" to 0L,
        "activeListingsCount" to 0L,
        "referralCode" to myReferralCode,
        "referralRewardGranted" to false,
        "referralCount" to 0L,
        "followedFarmerIds" to emptyList<String>(),
        "bio" to cleanBio.ifEmpty { null },
        "businessName" to details.businessName.trim().take(120).ifEmpty { null },
        "farmSize" to details.farmSize.trim().take(60).ifEmpty { null },
        "productionZone" to details.productionZone.trim().take(120).ifEmpty { null },
        "inCooperative" to details.inCooperative,
        "cooperativeName" to details.cooperativeName.trim().take(120).ifEmpty { null },
        "purchaseVolume" to details.purchaseVolume.trim().take(80).ifEmpty { null },
        "targetZones" to details.targetZones.take(20).ifEmpty { null },
        "paymentMethods" to details.paymentMethods.take(10).ifEmpty { null },
        "inputCategories" to details.inputCategories.take(10).ifEmpty { null },
        "deliveryService" to details.deliveryService.trim().take(80).ifEmpty { null },
        "physicalAddress" to details.physicalAddress.trim().take(160).ifEmpty { null },
        "businessCatalog" to details.businessCatalog.trim().take(160).ifEmpty { null },
        "advisorSpecialties" to details.advisorSpecialties.take(12).ifEmpty { null },
        "qualificationExperience" to details.qualificationExperience.trim().take(160).ifEmpty { null },
        "supportModes" to details.supportModes.take(10).ifEmpty { null },
        "firstLoginAt" to FieldValue.serverTimestamp(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      db.collection("users").document(uid).set(payload).await()
      try {
        db.collection("referral_codes").document(myReferralCode).set(
          mapOf(
            "code" to myReferralCode,
            "userId" to uid,
            "displayName" to cleanName,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } catch (_: Exception) {
        // Non-fatal: code can be registered lazily on share.
      }
      if (details.referralCode.isNotBlank()) {
        try {
          submitReferralCode(uid, cleanName, details.referralCode)
        } catch (_: Exception) {
          // Non-fatal: signup should succeed even if an optional referral code is invalid.
        }
      }
      syncPublicMember(
        uid = uid,
        profile = UserProfile(
          userId = uid,
          displayName = cleanName,
          gender = cleanGender,
          region = cleanCity.take(80),
          cityCommune = cleanCity,
          whatsappNumber = cleanWhatsapp,
          phoneNumber = cleanPhone,
          photoUrl = cleanPhoto,
          role = cleanRole,
          roles = listOf(cleanRole),
          profileVisible = true,
          showCity = true,
          showWhatsapp = true,
          showPhone = true,
        ),
      )
      prefs.setPendingWhatsappNumber("")
      ensureStarterGuideCachedOffline()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateProfile(
    currentProfile: UserProfile,
    displayName: String,
    gender: String,
    cityCommune: String,
    whatsappNumber: String,
    phoneNumber: String,
    photoUrl: String,
    role: String,
    crops: List<String>,
    bio: String,
    roles: List<String> = currentProfile.effectiveRoles(),
    postsCount: Int = 0,
    commentsCount: Int = 0,
    likesReceived: Int = 0,
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      val cleanName = displayName.trim().take(80)
      val cleanGender = gender.trim()
      val cleanCity = cityCommune.trim().ifEmpty { "Côte d'Ivoire" }.take(120)
      val cleanWhatsapp = if (whatsappNumber.isNotBlank()) normalizeWhatsappNumber(whatsappNumber).take(24) else ""
      val cleanPhone = if (phoneNumber.isNotBlank()) normalizeWhatsappNumber(phoneNumber).take(24) else ""
      val cleanPhoto = photoUrl.trim().take(160000)
      val cleanRole = role.trim().take(120)
      val cleanRoles = (roles + cleanRole)
        .map { it.trim().take(90) }
        .filter { it in IvorianConstants.USER_ROLES || it == currentProfile.role }
        .distinct()
        .take(IvorianConstants.USER_ROLES.size)
        .ifEmpty { listOf(cleanRole) }
      val cleanBio = bio.trim().take(300)
      require(cleanName.length >= 2) { "Les nom et prénoms doivent contenir au moins 2 caractères." }
      require(cleanGender.isEmpty() || cleanGender == "Masculin" || cleanGender == "Féminin") {
        "Veuillez sélectionner un sexe valide (Masculin ou Féminin)."
      }
      require(cleanWhatsapp.isEmpty() || cleanWhatsapp.length >= 8) { "Veuillez renseigner un numéro WhatsApp valide." }
      require(cleanPhone.isEmpty() || cleanPhone.length >= 8) { "Veuillez renseigner un numéro de téléphone valide." }
      require(cleanRole in IvorianConstants.USER_ROLES || cleanRole == currentProfile.role) { "Veuillez sélectionner votre profil." }
      path = "users/$uid"
      val updates = mutableMapOf<String, Any>(
        "displayName" to cleanName,
        "gender" to cleanGender,
        "region" to cleanCity.take(80),
        "cityCommune" to cleanCity,
        "whatsappNumber" to cleanWhatsapp,
        "phoneNumber" to cleanPhone,
        "photoUrl" to cleanPhoto,
        "role" to cleanRole,
        "roles" to cleanRoles,
        "crops" to crops.take(40),
        "bio" to cleanBio,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (currentProfile.firstLoginAt == null) {
        updates["firstLoginAt"] = FieldValue.serverTimestamp()
      }
      db.collection("users").document(uid).update(updates).await()
      syncPublicMember(
        uid = uid,
        profile = currentProfile.copy(
          userId = uid,
          displayName = cleanName,
          gender = cleanGender,
          region = cleanCity.take(80),
          cityCommune = cleanCity,
          whatsappNumber = cleanWhatsapp,
          phoneNumber = cleanPhone,
          photoUrl = cleanPhoto,
          role = cleanRole,
          roles = cleanRoles,
        ),
        postsCount = postsCount,
        commentsCount = commentsCount,
        likesReceived = likesReceived,
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun switchActiveRoleSpace(
    currentProfile: UserProfile,
    targetRole: String,
    postsCount: Int = 0,
    commentsCount: Int = 0,
    likesReceived: Int = 0,
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      val cleanTarget = targetRole.trim().take(90)
      require(cleanTarget in IvorianConstants.USER_ROLES || cleanTarget in currentProfile.effectiveRoles()) {
        "Espace de profil invalide."
      }
      val updatedRoles = (currentProfile.effectiveRoles() + cleanTarget)
        .map { it.trim().take(90) }
        .filter { it.isNotBlank() }
        .distinct()
        .take(IvorianConstants.USER_ROLES.size)
      path = "users/$uid"
      val updates = mutableMapOf<String, Any>(
        "role" to cleanTarget,
        "roles" to updatedRoles,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (currentProfile.firstLoginAt == null) {
        updates["firstLoginAt"] = FieldValue.serverTimestamp()
      }
      db.collection("users").document(uid).update(updates).await()
      syncPublicMember(
        uid = uid,
        profile = currentProfile.copy(
          userId = uid,
          role = cleanTarget,
          roles = updatedRoles,
        ),
        postsCount = postsCount,
        commentsCount = commentsCount,
        likesReceived = likesReceived,
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateProfileSpaces(
    currentProfile: UserProfile,
    selectedRoles: List<String>,
    activeRole: String,
    postsCount: Int = 0,
    commentsCount: Int = 0,
    likesReceived: Int = 0,
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      val cleanRoles = selectedRoles
        .map { it.trim().take(90) }
        .filter { it in IvorianConstants.USER_ROLES }
        .distinct()
        .take(IvorianConstants.USER_ROLES.size)
      require(cleanRoles.isNotEmpty()) { "Sélectionnez au moins un espace de profil." }
      val resolvedActive = if (activeRole in cleanRoles) activeRole else cleanRoles.first()
      path = "users/$uid"
      val updates = mutableMapOf<String, Any>(
        "role" to resolvedActive,
        "roles" to cleanRoles,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (currentProfile.firstLoginAt == null) {
        updates["firstLoginAt"] = FieldValue.serverTimestamp()
      }
      db.collection("users").document(uid).update(updates).await()
      syncPublicMember(
        uid = uid,
        profile = currentProfile.copy(
          userId = uid,
          role = resolvedActive,
          roles = cleanRoles,
        ),
        postsCount = postsCount,
        commentsCount = commentsCount,
        likesReceived = likesReceived,
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateVisibilitySettings(
    profile: UserProfile,
    profileVisible: Boolean,
    showCity: Boolean,
    showWhatsapp: Boolean,
    showPhone: Boolean,
    postsCount: Int = 0,
    commentsCount: Int = 0,
    likesReceived: Int = 0,
  ): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      path = "users/$uid"
      val updates = mapOf<String, Any>(
        "profileVisible" to profileVisible,
        "showCity" to showCity,
        "showWhatsapp" to showWhatsapp,
        "showPhone" to showPhone,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("users").document(uid).update(updates).await()
      syncPublicMember(
        uid = uid,
        profile = profile.copy(
          userId = uid,
          profileVisible = profileVisible,
          showCity = showCity,
          showWhatsapp = showWhatsapp,
          showPhone = showPhone,
        ),
        postsCount = postsCount,
        commentsCount = commentsCount,
        likesReceived = likesReceived,
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean): Result<Unit> {
    prefs.setNotificationsEnabled(enabled)
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      path = "users/$uid"
      db.collection("users").document(uid).update(
        mapOf(
          "notificationsEnabled" to enabled,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun setReaderFontScale(scale: Float) {
    prefs.setReaderFontScale(scale)
  }

  // ---- Social Feed ----

  fun observeCommunityPosts(userId: String): Flow<List<CommunityPost>> = flow {
    val path = "posts"
    emitAll(
      db.collection("posts")
        .whereEqualTo("visibility", "community")
        .snapshots()
        .map { snap ->
          snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .filterNot { it.id.startsWith("seed_") }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<CommunityPost>>(error, OperationType.LIST, path, userId) }
    )
  }

  fun observeSeedLikes() = dao.observeSeedLikes()
  fun observeSeedCommentCounts() = dao.observeSeedCommentCounts()
  fun observeSeedComments(postId: String) = dao.observeSeedComments(postId)

  suspend fun createPost(
    profile: UserProfile,
    cropTag: String,
    content: String,
    imageKey: String?,
    photoDataList: List<String> = emptyList(),
    videoItems: List<VideoAttachment> = emptyList(),
    location: String = "",
    whatsappNumber: String = "",
    phoneNumber: String = "",
    postKind: String = "community",
    listingCategory: String = "",
    priceFcfa: Long = 0L,
    quantityLabel: String = "",
  ): Result<Unit> {
    var path = "posts"
    return try {
      val uid = requireUserId()
      val cleanContent = content.trim().take(2000)
      val cleanLocation = location.trim().take(120)
      val cleanWhatsapp = normalizeWhatsappNumber(whatsappNumber).take(24)
      val cleanPhone = normalizeWhatsappNumber(phoneNumber).take(24)
      val cleanKind = if (postKind in listOf("community", "b2b_offer", "b2b_request")) postKind else "community"
      val cleanListingCat = listingCategory.trim().take(80)
      val cleanPrice = priceFcfa.coerceIn(0L, 500_000_000L)
      val cleanQuantity = quantityLabel.trim().take(80)
      require(cleanContent.isNotEmpty() || photoDataList.isNotEmpty() || videoItems.isNotEmpty()) {
        "Ajoutez un texte, une photo ou une vidéo."
      }
      val docRef = db.collection("posts").document()
      path = docRef.path
      val safeImageKey = imageKey?.trim()?.take(500)?.ifEmpty { null }
      val safePhotos = photoDataList
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.length <= 160000 }
        .take(IvorianConstants.MAX_POST_PHOTOS)
      val safeVideos = videoItems
        .take(IvorianConstants.MAX_POST_VIDEOS)
        .map { v ->
          mapOf<String, Any>(
            "label" to v.label.ifBlank { "Vidéo" }.take(120),
            "durationSec" to v.durationSec.coerceAtLeast(0L),
            "localUri" to v.localUri.take(1000),
          )
        }
      val payload = mutableMapOf<String, Any?>(
        "authorId" to uid,
        "authorName" to profile.displayName.ifBlank { "Planteur" }.take(80),
        "authorRegion" to profile.effectiveCity().ifBlank { "Côte d'Ivoire" }.take(80),
        "authorPhotoUrl" to profile.photoUrl.take(160000).ifEmpty { null },
        "authorRole" to profile.role.take(90).ifEmpty { null },
        "cropTag" to cropTag.ifBlank { "Général" }.take(40),
        "content" to cleanContent.ifEmpty { "Partage média depuis la parcelle" },
        "location" to cleanLocation.ifEmpty { null },
        "whatsappNumber" to cleanWhatsapp.ifEmpty { null },
        "phoneNumber" to cleanPhone.ifEmpty { null },
        "postKind" to cleanKind,
        "listingCategory" to cleanListingCat.ifEmpty { null },
        "priceFcfa" to (if (cleanPrice > 0L) cleanPrice else null),
        "quantityLabel" to cleanQuantity.ifEmpty { null },
        "imageKey" to safeImageKey,
        "photoDataList" to safePhotos.ifEmpty { null },
        "videoItems" to safeVideos.ifEmpty { null },
        "likedBy" to emptyList<String>(),
        "likeCount" to 0L,
        "commentCount" to 0L,
        "visibility" to "community",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun repostToFeed(
    originalPost: CommunityPost,
    profile: UserProfile,
    note: String,
  ): Result<Unit> {
    var path = "posts"
    return try {
      val uid = requireUserId()
      val cleanNote = note.trim()
      val combinedContent = buildString {
        if (cleanNote.isNotEmpty()) {
          append(cleanNote)
          append("\n\n")
        }
        append(originalPost.content.trim())
      }.take(2000).ifEmpty { "Publication repartagée sur AgriCI" }
      val safePhotos = originalPost.photoDataList
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.length <= 160000 }
        .take(IvorianConstants.MAX_POST_PHOTOS)
      val safeVideos = originalPost.videoItems
        .take(IvorianConstants.MAX_POST_VIDEOS)
        .map { v ->
          mapOf<String, Any>(
            "label" to v.label.ifBlank { "Vidéo" }.take(120),
            "durationSec" to v.durationSec.coerceAtLeast(0L),
            "localUri" to v.localUri.take(1000),
          )
        }
      val origId = originalPost.repostedFromPostId?.ifBlank { null } ?: originalPost.id
      val origAuthor = originalPost.repostedFromAuthorName?.ifBlank { null } ?: originalPost.authorName.ifBlank { "Membre AgriCI" }

      val docRef = db.collection("posts").document()
      path = docRef.path
      val payload = mutableMapOf<String, Any?>(
        "authorId" to uid,
        "authorName" to profile.displayName.ifBlank { "Planteur" }.take(80),
        "authorRegion" to profile.effectiveCity().ifBlank { "Côte d'Ivoire" }.take(80),
        "authorPhotoUrl" to profile.photoUrl.take(160000).ifEmpty { null },
        "authorRole" to profile.role.take(90).ifEmpty { null },
        "cropTag" to originalPost.cropTag.ifBlank { "Général" }.take(40),
        "content" to combinedContent,
        "location" to originalPost.location.trim().take(120).ifEmpty { null },
        "whatsappNumber" to originalPost.whatsappNumber.trim().take(24).ifEmpty { null },
        "phoneNumber" to originalPost.phoneNumber.trim().take(24).ifEmpty { null },
        "postKind" to (if (originalPost.postKind in listOf("community", "b2b_offer", "b2b_request")) originalPost.postKind else "community"),
        "listingCategory" to originalPost.listingCategory.trim().take(80).ifEmpty { null },
        "priceFcfa" to (if (originalPost.priceFcfa > 0L) originalPost.priceFcfa.coerceIn(0L, 500_000_000L) else null),
        "quantityLabel" to originalPost.quantityLabel.trim().take(80).ifEmpty { null },
        "imageKey" to originalPost.imageKey?.trim()?.take(500)?.ifEmpty { null },
        "photoDataList" to safePhotos.ifEmpty { null },
        "videoItems" to safeVideos.ifEmpty { null },
        "likedBy" to emptyList<String>(),
        "likeCount" to 0L,
        "commentCount" to 0L,
        "repostCount" to 0L,
        "repostedFromPostId" to origId.take(128),
        "repostedFromAuthorName" to origAuthor.take(80),
        "visibility" to "community",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()

      if (!originalPost.id.startsWith("seed_")) {
        try {
          db.collection("posts").document(originalPost.id).update(
            mapOf(
              "repostCount" to FieldValue.increment(1L),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        } catch (_: Exception) {
          // Best-effort counter update; repost itself already succeeded.
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun refreshFeedFromServer() {
    try {
      db.collection("posts").whereEqualTo("visibility", "community").get(Source.SERVER).await()
    } catch (_: Exception) {
    }
    try {
      db.collection("daily_tips").whereEqualTo("visibility", "community").get(Source.SERVER).await()
    } catch (_: Exception) {
    }
    try {
      db.collection("ads").whereEqualTo("visibility", "community").get(Source.SERVER).await()
    } catch (_: Exception) {
    }
    try {
      db.collection("public_members").get(Source.SERVER).await()
    } catch (_: Exception) {
    }
  }

  suspend fun toggleLikeOnPost(post: CommunityPost, currentlySeedLiked: Boolean): Result<Unit> {
    if (post.id.startsWith("seed_")) {
      dao.upsertSeedLike(SeedLikeEntity(postId = post.id, liked = !currentlySeedLiked))
      return Result.success(Unit)
    }
    var path = "posts/${post.id}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("posts").document(post.id)
      path = docRef.path
      val alreadyLiked = post.likedBy.contains(uid)
      val nextLikedBy = if (alreadyLiked) {
        post.likedBy.filterNot { it == uid }
      } else {
        (post.likedBy + uid).distinct().take(200)
      }
      val nextCount = if (alreadyLiked) {
        (post.likeCount - 1L).coerceAtLeast(0L)
      } else {
        post.likeCount + 1L
      }
      docRef.update(
        mapOf(
          "likedBy" to nextLikedBy,
          "likeCount" to nextCount,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updatePost(
    postId: String,
    cropTag: String,
    content: String,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    location: String = "",
    whatsappNumber: String = "",
    phoneNumber: String = "",
    postKind: String = "community",
    listingCategory: String = "",
    priceFcfa: Long = 0L,
    quantityLabel: String = "",
  ): Result<Unit> {
    if (postId.startsWith("seed_")) return Result.success(Unit)
    var path = "posts/$postId"
    return try {
      requireUserId()
      val cleanContent = content.trim().take(2000)
      val cleanLocation = location.trim().take(120)
      val cleanWhatsapp = normalizeWhatsappNumber(whatsappNumber).take(24)
      val cleanPhone = normalizeWhatsappNumber(phoneNumber).take(24)
      val cleanKind = if (postKind in listOf("community", "b2b_offer", "b2b_request")) postKind else "community"
      val cleanListingCat = listingCategory.trim().take(80)
      val cleanPrice = priceFcfa.coerceIn(0L, 500_000_000L)
      val cleanQuantity = quantityLabel.trim().take(80)
      val safePhotos = photoDataList
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.length <= 160000 }
        .take(IvorianConstants.MAX_POST_PHOTOS)
      val safeVideos = videoItems
        .take(IvorianConstants.MAX_POST_VIDEOS)
        .map { v ->
          mapOf<String, Any>(
            "label" to v.label.ifBlank { "Vidéo" }.take(120),
            "durationSec" to v.durationSec.coerceAtLeast(0L),
            "localUri" to v.localUri.take(1000),
          )
        }
      if (cleanContent.isEmpty() && safePhotos.isEmpty() && safeVideos.isEmpty()) {
        return Result.failure(IllegalArgumentException("Écrivez un message ou ajoutez au moins une photo ou vidéo."))
      }
      val updates = mapOf<String, Any>(
        "cropTag" to cropTag.ifBlank { "Général" }.take(40),
        "content" to cleanContent.ifEmpty { "Partage média depuis la parcelle" },
        "location" to cleanLocation,
        "whatsappNumber" to cleanWhatsapp,
        "phoneNumber" to cleanPhone,
        "postKind" to cleanKind,
        "listingCategory" to cleanListingCat,
        "priceFcfa" to cleanPrice,
        "quantityLabel" to cleanQuantity,
        "photoDataList" to safePhotos,
        "videoItems" to safeVideos,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("posts").document(postId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteOwnPost(postId: String): Result<Unit> {
    if (postId.startsWith("seed_")) return Result.success(Unit)
    var path = "posts/$postId"
    return try {
      requireUserId()
      db.collection("posts").document(postId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  fun observeCloudComments(userId: String, postId: String): Flow<List<PostComment>> = flow {
    val path = "posts/$postId/comments"
    emitAll(
      db.collection("posts").document(postId).collection("comments")
        .whereEqualTo("visibility", "community")
        .snapshots()
        .map { snap ->
          snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<PostComment>>(error, OperationType.LIST, path, userId) }
    )
  }

  suspend fun addComment(
    post: CommunityPost,
    profile: UserProfile,
    text: String,
  ): Result<Unit> {
    val cleanText = text.trim().take(600)
    if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Commentaire vide."))
    if (post.id.startsWith("seed_")) {
      dao.insertSeedComment(
        SeedCommentEntity(
          postId = post.id,
          authorName = profile.displayName.ifBlank { "Planteur" },
          authorRegion = profile.region.ifBlank { "Côte d'Ivoire" },
          text = cleanText,
          createdAtMillis = System.currentTimeMillis(),
        )
      )
      return Result.success(Unit)
    }
    var path = "posts/${post.id}/comments"
    return try {
      val uid = requireUserId()
      val postRef = db.collection("posts").document(post.id)
      val commentRef = postRef.collection("comments").document()
      path = commentRef.path
      val commentPayload = mapOf(
        "postId" to post.id,
        "authorId" to uid,
        "authorName" to profile.displayName.ifBlank { "Planteur" }.take(80),
        "authorRegion" to profile.region.ifBlank { "Côte d'Ivoire" }.take(80),
        "text" to cleanText,
        "visibility" to "community",
        "createdAt" to FieldValue.serverTimestamp(),
      )
      commentRef.set(commentPayload).await()
      postRef.update(
        mapOf(
          "commentCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  // ---- Notifications ----

  fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
    val path = "users/$userId/notifications"
    emitAll(
      db.collection("users").document(userId).collection("notifications")
        .snapshots()
        .map { snap ->
          snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .filterNot { it.id.startsWith("starter_notif_") }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<UserNotification>>(error, OperationType.LIST, path, userId) }
    )
  }

  // ---- Daily Agricultural Tips (Admin-only write, community read) ----

  fun observeDailyTips(userId: String): Flow<List<DailyTip>> = flow {
    val path = "daily_tips"
    emitAll(
      db.collection("daily_tips")
        .whereEqualTo("visibility", "community")
        .snapshots()
        .map { snap ->
          snap.toObjects(DailyTip::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .filterNot { it.id.startsWith("seed_") }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<DailyTip>>(error, OperationType.LIST, path, userId) }
    )
  }

  suspend fun publishDailyTip(
    title: String,
    body: String,
    cropTag: String,
    photoDataList: List<String> = emptyList(),
    videoItems: List<VideoAttachment> = emptyList(),
    documentItems: List<DocumentAttachment> = emptyList(),
  ): Result<Unit> {
    var path = "daily_tips"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim().take(120)
      val cleanBody = body.trim().take(3900)
      val cleanCrop = cropTag.trim().ifBlank { "Maraîchage" }.take(40)
      val cleanPhotos = photoDataList.filter { it.isNotBlank() }.take(IvorianConstants.MAX_TIP_PHOTOS)
      val cleanVideos = videoItems.filter { it.localUri.isNotBlank() || it.label.isNotBlank() }
        .take(IvorianConstants.MAX_TIP_VIDEOS)
      val cleanDocs = documentItems.filter { it.localUri.isNotBlank() || it.label.isNotBlank() }
        .take(IvorianConstants.MAX_TIP_DOCUMENTS)
      val hasMedia = cleanPhotos.isNotEmpty() || cleanVideos.isNotEmpty() || cleanDocs.isNotEmpty()
      require(cleanTitle.length >= 3) { "Le titre doit contenir au moins 3 caractères." }
      require(cleanBody.length >= 5 || hasMedia) {
        "Ajoutez un texte d'au moins 5 caractères ou un média (photo, vidéo ou document)."
      }
      val todayKey = dailyTipDateKey()
      val docRef = db.collection("daily_tips").document("day_$todayKey")
      path = docRef.path
      val existingToday = docRef.get().await()
      if (existingToday.exists()) {
        return Result.failure(
          IllegalStateException(
            "Un conseil agricole a déjà été publié aujourd'hui. Supprimez-le si vous souhaitez en publier un nouveau."
          )
        )
      }
      val payload = mutableMapOf<String, Any>(
        "authorId" to uid,
        "title" to cleanTitle,
        "body" to cleanBody,
        "cropTag" to cleanCrop,
        "visibility" to "community",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (cleanPhotos.isNotEmpty()) {
        payload["photoDataList"] = cleanPhotos
      }
      if (cleanVideos.isNotEmpty()) {
        payload["videoItems"] = cleanVideos.map { v ->
          mapOf(
            "label" to v.label.take(120),
            "durationSec" to v.durationSec.coerceAtLeast(0),
            "localUri" to v.localUri.take(500),
          )
        }
      }
      if (cleanDocs.isNotEmpty()) {
        payload["documentItems"] = cleanDocs.map { d ->
          mapOf(
            "label" to d.label.take(160),
            "mimeType" to d.mimeType.take(120),
            "sizeBytes" to d.sizeBytes.coerceAtLeast(0L),
            "localUri" to d.localUri.take(500),
          )
        }
      }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteDailyTip(tipId: String): Result<Unit> {
    if (tipId.startsWith("seed_")) return Result.success(Unit)
    val path = "daily_tips/$tipId"
    return try {
      requireUserId()
      db.collection("daily_tips").document(tipId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private suspend fun seedStarterNotificationsIfEmpty(uid: String) {
    try {
      val col = db.collection("users").document(uid).collection("notifications")
      val existing = col.limit(1).get().await()
      if (!existing.isEmpty) return
      IvorianSeedData.starterMemberNotifications.forEachIndexed { idx, (title, body) ->
        col.document("starter_notif_${idx + 1}").set(
          mapOf(
            "type" to "member_activity",
            "title" to title,
            "body" to body,
            "readState" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, "users/$uid/notifications")
    }
  }

  suspend fun markNotificationRead(notifId: String): Result<Unit> {
    var path = "users/unknown/notifications/$notifId"
    return try {
      val uid = requireUserId()
      path = "users/$uid/notifications/$notifId"
      db.collection("users").document(uid).collection("notifications").document(notifId)
        .update(
          mapOf(
            "readState" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun markAllNotificationsRead(notifications: List<UserNotification>): Result<Unit> {
    return try {
      val uid = requireUserId()
      val batch = db.batch()
      notifications.filter { !it.readState && it.id.isNotBlank() }.forEach { notif ->
        val ref = db.collection("users").document(uid).collection("notifications").document(notif.id)
        batch.update(ref, mapOf("readState" to true, "updatedAt" to FieldValue.serverTimestamp()))
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "users/$uidOrUnknown/notifications")
      Result.failure(e)
    }
  }

  private val uidOrUnknown: String
    get() = auth.currentUser?.uid ?: "unknown"

  // ---- Manual Mobile Money Guide Orders ----

  fun observeOrders(userId: String): Flow<List<GuideOrder>> = flow {
    val path = "guide_orders"
    emitAll(
      db.collection("guide_orders")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(GuideOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<GuideOrder>>(error, OperationType.LIST, path, userId) }
    )
  }

  suspend fun submitManualOrder(
    guide: GuideItem,
    operator: MobileMoneyOperator,
    payerPhone: String,
    referenceCode: String,
    transactionRef: String,
  ): Result<String> {
    var path = "guide_orders"
    return try {
      val uid = requireUserId()
      val cleanPhone = payerPhone.trim().take(20)
      val cleanRef = transactionRef.trim().take(60)
      val cleanCode = referenceCode.trim().take(40)
      require(cleanPhone.length >= 8) { "Veuillez saisir un numéro Wave valide." }
      require(cleanRef.length >= 3) { "Veuillez saisir la référence Wave reçue par SMS." }
      val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(16)}"
      val docRef = db.collection("guide_orders").document(orderId)
      path = docRef.path
      val payload = mapOf(
        "userId" to uid,
        "guideId" to guide.id,
        "guideTitle" to guide.title.take(160),
        "amountFcfa" to guide.priceFcfa.toLong(),
        "paymentMethod" to MobileMoneyOperator.WAVE.id,
        "payerPhone" to cleanPhone,
        "referenceCode" to cleanCode,
        "transactionRef" to cleanRef,
        // Strictly pending_validation — clients can never self-approve!
        "status" to "pending_validation",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(orderId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
    var path = "guide_orders/$orderId"
    return try {
      requireUserId()
      db.collection("guide_orders").document(orderId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // ---- Post Reports (members report; admin moderates) ----

  fun observePostReportsForAdmin(adminUid: String): Flow<List<PostReport>> = flow {
    val path = "post_reports"
    emitAll(
      db.collection("post_reports")
        .snapshots()
        .map { snap ->
          snap.toObjects(PostReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<PostReport>>(error, OperationType.LIST, path, adminUid) }
    )
  }

  suspend fun reportPost(
    post: CommunityPost,
    reporter: UserProfile,
    reason: String,
    details: String,
  ): Result<Unit> {
    if (post.id.startsWith("seed_")) {
      return Result.failure(IllegalArgumentException("Cette publication d'exemple ne peut pas être signalée."))
    }
    var path = "post_reports"
    return try {
      val uid = requireUserId()
      val cleanReason = reason.trim().take(100)
      require(cleanReason.length >= 2) { "Veuillez choisir un motif de signalement." }
      val cleanDetails = details.trim().take(400)
      val safePostId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(60)
      val safeUid = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(60)
      val reportId = "${safePostId}_${safeUid}".take(128)
      val docRef = db.collection("post_reports").document(reportId)
      path = docRef.path
      val payload = mutableMapOf<String, Any?>(
        "postId" to post.id,
        "postAuthorId" to post.authorId.ifBlank { "unknown" }.take(128),
        "postAuthorName" to post.authorName.ifBlank { "Membre" }.take(80),
        "postCropTag" to post.cropTag.ifBlank { "Général" }.take(40),
        "postSnippet" to post.content.trim().take(300),
        "reporterId" to uid,
        "reporterName" to reporter.displayName.ifBlank { "Membre" }.take(80),
        "reason" to cleanReason,
        "details" to cleanDetails.ifEmpty { null },
        "status" to "pending",
        "createdAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun dismissPostReport(reportId: String): Result<Unit> {
    val path = "post_reports/$reportId"
    return try {
      requireUserId()
      db.collection("post_reports").document(reportId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteReportedPostAndClearReport(postId: String, reportId: String): Result<Unit> {
    var path = "posts/$postId"
    return try {
      requireUserId()
      try {
        db.collection("posts").document(postId).delete().await()
      } catch (_: Exception) {
        // Post may already have been deleted; continue cleaning up reports.
      }
      path = "post_reports/$reportId"
      db.collection("post_reports").document(reportId).delete().await()
      // Best-effort cleanup of other reports referencing the same deleted post.
      try {
        val dupes = db.collection("post_reports").whereEqualTo("postId", postId).get().await()
        dupes.documents.forEach { doc ->
          try {
            doc.reference.delete().await()
          } catch (_: Exception) {
          }
        }
      } catch (_: Exception) {
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // ---- Sponsored User Article Ads (1, 7, or 30 days — admin-only write) ----

  fun observeCommunityAds(userId: String): Flow<List<SponsoredAd>> = flow {
    val path = "ads"
    emitAll(
      db.collection("ads")
        .whereEqualTo("visibility", "community")
        .snapshots()
        .map { snap ->
          snap.toObjects(SponsoredAd::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.startsAtMillis }
        }
        .catch { error -> safeLogAndRethrow<List<SponsoredAd>>(error, OperationType.LIST, path, userId) }
    )
  }

  suspend fun createSponsoredAd(
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
  ): Result<Unit> {
    var path = "ads"
    return try {
      val adminUid = requireUserId()
      val cleanTitle = title.trim().take(100)
      val cleanDesc = description.trim().take(400)
      val cleanSeller = sellerName.trim().take(80)
      val cleanLocation = location.trim().take(100)
      val cleanWhatsapp = normalizeWhatsappNumber(whatsappNumber).take(24)
      val cleanPhoto = photoData.trim().take(160000)
      val cleanCrop = cropTag.trim().ifBlank { "Général" }.take(40)
      val validDuration = if (durationDays in IvorianConstants.AD_DURATION_OPTIONS) durationDays else 1
      require(cleanTitle.length >= 2) { "Le nom de l'article doit contenir au moins 2 caractères." }
      require(cleanDesc.length >= 2) { "Ajoutez une courte description." }
      require(cleanSeller.length >= 2) { "Indiquez le nom du vendeur." }
      val now = System.currentTimeMillis()
      val expires = now + validDuration.toLong() * 86_400_000L
      val docRef = db.collection("ads").document()
      path = docRef.path
      val payload = mutableMapOf<String, Any?>(
        "createdBy" to adminUid,
        "title" to cleanTitle,
        "description" to cleanDesc,
        "priceFcfa" to priceFcfa.coerceIn(0L, 100_000_000L),
        "sellerName" to cleanSeller,
        "location" to cleanLocation.ifEmpty { null },
        "whatsappNumber" to cleanWhatsapp.ifEmpty { null },
        "photoData" to cleanPhoto.ifEmpty { null },
        "cropTag" to cleanCrop,
        "durationDays" to validDuration.toLong(),
        "active" to true,
        "startsAtMillis" to now,
        "expiresAtMillis" to expires,
        "visibility" to "community",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateSponsoredAd(
    existingAd: SponsoredAd,
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
    active: Boolean,
    restartTimer: Boolean,
  ): Result<Unit> {
    val path = "ads/${existingAd.id}"
    return try {
      requireUserId()
      val cleanTitle = title.trim().take(100)
      val cleanDesc = description.trim().take(400)
      val cleanSeller = sellerName.trim().take(80)
      val cleanLocation = location.trim().take(100)
      val cleanWhatsapp = normalizeWhatsappNumber(whatsappNumber).take(24)
      val cleanPhoto = photoData.trim().take(160000)
      val cleanCrop = cropTag.trim().ifBlank { "Général" }.take(40)
      val validDuration = if (durationDays in IvorianConstants.AD_DURATION_OPTIONS) durationDays else 1
      require(cleanTitle.length >= 2) { "Le nom de l'article doit contenir au moins 2 caractères." }
      require(cleanDesc.length >= 2) { "Ajoutez une courte description." }
      require(cleanSeller.length >= 2) { "Indiquez le nom du vendeur." }
      val now = System.currentTimeMillis()
      val startsAt = if (restartTimer || existingAd.startsAtMillis <= 0L) now else existingAd.startsAtMillis
      val expiresAt = startsAt + validDuration.toLong() * 86_400_000L
      val updates = mapOf<String, Any>(
        "title" to cleanTitle,
        "description" to cleanDesc,
        "priceFcfa" to priceFcfa.coerceIn(0L, 100_000_000L),
        "sellerName" to cleanSeller,
        "location" to cleanLocation,
        "whatsappNumber" to cleanWhatsapp,
        "photoData" to cleanPhoto,
        "cropTag" to cleanCrop,
        "durationDays" to validDuration.toLong(),
        "active" to active,
        "startsAtMillis" to startsAt,
        "expiresAtMillis" to expiresAt,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("ads").document(existingAd.id).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteSponsoredAd(adId: String): Result<Unit> {
    val path = "ads/$adId"
    return try {
      requireUserId()
      db.collection("ads").document(adId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // ---- Offline Library Cache (Room) ----

  fun observeCachedGuides(): Flow<List<GuideItem>> =
    dao.observeCachedGuides().map { rows ->
      rows.map { row ->
        val chapters = row.chaptersSerialized
          .split(CHAPTER_DELIMITER)
          .filter { it.isNotBlank() }
          .mapIndexed { idx, raw ->
            val parts = raw.split(TITLE_DELIMITER, limit = 2)
            GuideChapter(
              number = idx + 1,
              title = parts.getOrElse(0) { "Chapitre ${idx + 1}" },
              content = parts.getOrElse(1) { "" },
            )
          }
        GuideItem(
          id = row.guideId,
          title = row.title,
          author = row.author,
          category = row.category,
          format = row.format,
          priceFcfa = IvorianConstants.STANDARD_MANUAL_PRICE_FCFA,
          freeGuide = false,
          rating = 4.9f,
          reviewCount = 0,
          pageCount = row.pageCount,
          shortDescription = row.shortDescription,
          fullDescription = row.shortDescription,
          coverKey = row.coverKey,
          previewPages = emptyList(),
          chapters = chapters,
          reviews = emptyList(),
          assetPdfName = IvorianSeedData.guides.find { it.id == row.guideId }?.assetPdfName,
        )
      }
    }

  fun observeReadingProgress(): Flow<Map<String, ReadingProgressEntity>> =
    dao.observeAllProgress().map { list -> list.associateBy { it.guideId } }

  suspend fun ensureStarterGuideCachedOffline() {
    val validIds = IvorianSeedData.guides.map { it.id }
    if (validIds.isEmpty()) {
      dao.clearCachedGuides()
    } else {
      dao.deleteGuidesNotIn(validIds)
    }
    IvorianSeedData.guides.filter { it.freeGuide }.forEach { guide ->
      cacheGuideOffline(guide)
    }
  }

  suspend fun cacheGuideOffline(guide: GuideItem) {
    val serialized = guide.chapters.joinToString(CHAPTER_DELIMITER) {
      "${it.title}$TITLE_DELIMITER${it.content}"
    }
    dao.upsertCachedGuide(
      CachedGuideEntity(
        guideId = guide.id,
        title = guide.title,
        author = guide.author,
        category = guide.category,
        format = guide.format,
        coverKey = guide.coverKey,
        pageCount = guide.pageCount,
        shortDescription = guide.shortDescription,
        chaptersSerialized = serialized,
        savedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun saveReadingProgress(guideId: String, chapterIndex: Int, totalChapters: Int) {
    dao.upsertProgress(
      ReadingProgressEntity(
        guideId = guideId,
        currentChapterIndex = chapterIndex.coerceAtLeast(0),
        totalChapters = totalChapters.coerceAtLeast(1),
        lastReadAtMillis = System.currentTimeMillis(),
      )
    )
  }

  // ---- Referrals (Share & 1 Free Month for Both) ----

  suspend fun ensureReferralCode(profile: UserProfile): Result<String> {
    var path = "referral_codes/unknown"
    return try {
      val uid = requireUserId()
      val code = profile.referralCode.trim().uppercase().ifBlank { generateReferralCode(uid) }
      path = "referral_codes/$code"
      val codeRef = db.collection("referral_codes").document(code)
      val snap = codeRef.get().await()
      if (!snap.exists()) {
        codeRef.set(
          mapOf(
            "code" to code,
            "userId" to uid,
            "displayName" to profile.displayName.trim().ifBlank { "Membre AgriCI" }.take(80),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      if (profile.referralCode.isBlank()) {
        path = "users/$uid"
        db.collection("users").document(uid).update(
          mapOf(
            "referralCode" to code,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(code)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun submitReferralCode(
    referredUid: String,
    referredName: String,
    rawCode: String,
  ): Result<Unit> {
    var path = "referral_codes/unknown"
    return try {
      val uid = requireUserId()
      require(uid == referredUid.trim()) { "Action non autorisée." }
      val code = rawCode.trim().uppercase().take(32)
      require(code.matches(Regex("^[A-Z0-9\\-]{4,32}$"))) {
        "Format du code de parrainage invalide (ex. AGRI-ABC123)."
      }
      val myCode = generateReferralCode(uid)
      require(code != myCode) { "Vous ne pouvez pas utiliser votre propre code de parrainage." }

      path = "referral_codes/$code"
      val codeSnap = db.collection("referral_codes").document(code).get().await()
      require(codeSnap.exists()) { "Code de parrainage introuvable." }
      val referrerUid = codeSnap.getString("userId").orEmpty().trim()
      require(referrerUid.isNotEmpty() && referrerUid != uid) {
        "Vous ne pouvez pas utiliser votre propre code de parrainage."
      }

      path = "referrals/$uid"
      val existingRef = db.collection("referrals").document(uid).get().await()
      require(!existingRef.exists()) { "Un code de parrainage a déjà été enregistré pour votre compte." }

      db.collection("referrals").document(uid).set(
        mapOf(
          "referrerUserId" to referrerUid,
          "referrerCode" to code,
          "referredUserId" to uid,
          "referredName" to referredName.trim().ifBlank { "Membre AgriCI" }.take(80),
          "status" to "pending",
          "rewardDays" to IvorianConstants.REFERRAL_REWARD_DAYS,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      path = "users/$uid"
      db.collection("users").document(uid).update(
        mapOf(
          "referredByCode" to code,
          "referredByUserId" to referrerUid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  fun observePendingReferralsAdmin(adminUid: String): Flow<List<ReferralRecord>> = flow {
    val path = "referrals"
    emitAll(
      db.collection("referrals")
        .whereEqualTo("status", "pending")
        .snapshots()
        .map { snap ->
          snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error -> safeLogAndRethrow<List<ReferralRecord>>(error, OperationType.LIST, path, adminUid) }
    )
  }

  suspend fun adminReviewReferral(record: ReferralRecord, approve: Boolean): Result<Unit> {
    var path = "referrals/${record.id}"
    return try {
      requireUserId()
      val refId = record.id.trim().ifBlank { record.referredUserId.trim() }
      require(refId.isNotEmpty()) { "Parrainage invalide." }
      path = "referrals/$refId"
      val refDoc = db.collection("referrals").document(refId)

      if (!approve) {
        refDoc.update(
          mapOf(
            "status" to "rejected",
            "reviewedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        return Result.success(Unit)
      }

      val now = System.currentTimeMillis()
      val bonusMs = record.rewardDays.coerceAtLeast(1L) * 86_400_000L

      suspend fun grantOneMonth(targetUid: String, extraUpdates: Map<String, Any>) {
        if (targetUid.isBlank()) return
        path = "users/$targetUid"
        val userRef = db.collection("users").document(targetUid)
        val snap = userRef.get().await()
        if (!snap.exists()) return
        val existingUntilMs = snap.getTimestamp("verifiedUntil")?.toDate()?.time
          ?: snap.getLong("verifiedUntilMillis")
          ?: 0L
        val baseMs = maxOf(now, existingUntilMs)
        val newExpiresMs = baseMs + bonusMs
        val updates = mutableMapOf<String, Any>(
          "verifiedMember" to true,
          "isVerified" to true,
          "verifiedUntilMillis" to newExpiresMs,
          "verifiedAt" to FieldValue.serverTimestamp(),
          "verifiedUntil" to Timestamp(Date(newExpiresMs)),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        updates.putAll(extraUpdates)
        userRef.update(updates).await()

        path = "public_members/$targetUid"
        val pubRef = db.collection("public_members").document(targetUid)
        val pubSnap = try {
          pubRef.get().await()
        } catch (_: Exception) {
          null
        }
        if (pubSnap != null && pubSnap.exists()) {
          pubRef.update(
            mapOf(
              "verifiedMember" to true,
              "isVerified" to true,
              "verifiedUntilMillis" to newExpiresMs,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      }

      grantOneMonth(
        targetUid = record.referrerUserId.trim(),
        extraUpdates = mapOf("referralCount" to FieldValue.increment(1L)),
      )
      grantOneMonth(
        targetUid = record.referredUserId.trim(),
        extraUpdates = mapOf("referralRewardGranted" to true),
      )

      path = "referrals/$refId"
      refDoc.update(
        mapOf(
          "status" to "validated",
          "reviewedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }
}
