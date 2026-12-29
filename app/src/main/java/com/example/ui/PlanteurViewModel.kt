package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ReadingProgressEntity
import com.example.data.model.BannedUser
import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
import com.example.data.model.DocumentAttachment
import com.example.data.model.GuideItem
import com.example.data.model.GuideOrder
import com.example.data.model.IvorianConstants
import com.example.data.model.MemberStarSummary
import com.example.data.model.MobileMoneyOperator
import com.example.data.model.PostComment
import com.example.data.model.PostReport
import com.example.data.model.PublicMember
import com.example.data.model.ReferralRecord
import com.example.data.model.SponsoredAd
import com.example.data.model.UiState
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VideoAttachment
import com.example.data.model.computeActivityScore
import com.example.data.model.computeStars
import com.example.data.remote.PlanteurRepository
import com.example.data.seed.IvorianSeedData
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanteurViewModel(
  private val repository: PlanteurRepository,
  val currentUserId: String,
  val isAdmin: Boolean = false,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages = _messages.asSharedFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _isFeedRefreshing = MutableStateFlow(false)
  val isFeedRefreshing: StateFlow<Boolean> = _isFeedRefreshing.asStateFlow()

  private val _feedScrollToTopEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
  val feedScrollToTopEvents = _feedScrollToTopEvents.asSharedFlow()

  private val _feedSearch = MutableStateFlow("")
  val feedSearch: StateFlow<String> = _feedSearch.asStateFlow()

  private val _feedCategory = MutableStateFlow("Tous")
  val feedCategory: StateFlow<String> = _feedCategory.asStateFlow()

  private val _feedCity = MutableStateFlow("Toutes")
  val feedCity: StateFlow<String> = _feedCity.asStateFlow()

  private val _guidesSearch = MutableStateFlow("")
  val guidesSearch: StateFlow<String> = _guidesSearch.asStateFlow()

  private val _guidesCategory = MutableStateFlow("Tous")
  val guidesCategory: StateFlow<String> = _guidesCategory.asStateFlow()

  val allGuides: List<GuideItem> = IvorianSeedData.guides

  val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
    .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur profil", fsErr)
      emit(UiState.Error(fsErr.message ?: "Impossible de charger votre profil."))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = UiState.Loading,
    )

  private val _hasLoadedCloudPosts = MutableStateFlow(false)
  val hasLoadedCloudPosts: StateFlow<Boolean> = _hasLoadedCloudPosts.asStateFlow()

  private val _hasLoadedNotifications = MutableStateFlow(false)
  val hasLoadedNotifications: StateFlow<Boolean> = _hasLoadedNotifications.asStateFlow()

  private val _hasLoadedDailyTips = MutableStateFlow(false)
  val hasLoadedDailyTips: StateFlow<Boolean> = _hasLoadedDailyTips.asStateFlow()

  private val cloudPostsState: StateFlow<List<CommunityPost>> = repository.observeCommunityPosts(currentUserId)
    .onEach { _hasLoadedCloudPosts.value = true }
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur fil communautaire", fsErr)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = emptyList(),
    )

  val seedLikesMap: StateFlow<Map<String, Boolean>> = repository.observeSeedLikes()
    .map { list -> list.associate { it.postId to it.liked } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

  private val seedCommentCounts: StateFlow<Map<String, Int>> = repository.observeSeedCommentCounts()
    .map { list -> list.associate { it.postId to it.cnt } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

  val publicMembers: StateFlow<List<PublicMember>> = repository.observePublicMembers(currentUserId)
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur membres publics", fsErr)
      emit(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val allUsersAdmin: StateFlow<List<UserProfile>> = if (isAdmin) {
    repository.observeAllUsersForAdmin(currentUserId)
      .catch { error ->
        val fsErr = unwrapFirestoreError(error)
        Log.w(TAG, "Erreur annuaire admin", fsErr)
        emit(emptyList())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else {
    MutableStateFlow(emptyList<UserProfile>()).asStateFlow()
  }

  val isCurrentUserBanned: StateFlow<Boolean> = if (isAdmin) {
    MutableStateFlow(false).asStateFlow()
  } else {
    repository.observeIsUserBanned(currentUserId)
      .catch { error ->
        val fsErr = unwrapFirestoreError(error)
        Log.w(TAG, "Erreur vérification bannissement", fsErr)
        emit(false)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)
  }

  val bannedUsersAdmin: StateFlow<List<BannedUser>> = if (isAdmin) {
    repository.observeBannedUsersForAdmin(currentUserId)
      .catch { error ->
        val fsErr = unwrapFirestoreError(error)
        Log.w(TAG, "Erreur liste bannis admin", fsErr)
        emit(emptyList())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else {
    MutableStateFlow(emptyList<BannedUser>()).asStateFlow()
  }

  private val _hasLoadedReports = MutableStateFlow(false)
  val hasLoadedReports: StateFlow<Boolean> = _hasLoadedReports.asStateFlow()

  val postReportsAdmin: StateFlow<List<PostReport>> = if (isAdmin) {
    repository.observePostReportsForAdmin(currentUserId)
      .onEach { _hasLoadedReports.value = true }
      .catch { error ->
        val fsErr = unwrapFirestoreError(error)
        Log.w(TAG, "Erreur signalements admin", fsErr)
        emit(emptyList())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else {
    MutableStateFlow(emptyList<PostReport>()).asStateFlow()
  }

  val pendingReferralsAdmin: StateFlow<List<ReferralRecord>> = if (isAdmin) {
    repository.observePendingReferralsAdmin(currentUserId)
      .catch { error ->
        val fsErr = unwrapFirestoreError(error)
        Log.w(TAG, "Erreur parrainages admin", fsErr)
        emit(emptyList())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else {
    MutableStateFlow(emptyList<ReferralRecord>()).asStateFlow()
  }

  val allCommunityAds: StateFlow<List<SponsoredAd>> = repository.observeCommunityAds(currentUserId)
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur publicités", fsErr)
      emit(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val activeSponsoredAds: StateFlow<List<SponsoredAd>> = allCommunityAds
    .map { ads ->
      val now = System.currentTimeMillis()
      ads.filter { it.isCurrentlyActive(now) }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val todayPostCount: StateFlow<Int> = repository.observeDailyPostCount(currentUserId)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

  val todayCommentCount: StateFlow<Int> = repository.observeDailyCommentCount(currentUserId)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

  private val expiredHandled = mutableSetOf<String>()

  fun autoExpireVerificationIfNeeded(profile: UserProfile, nowMillis: Long = System.currentTimeMillis()) {
    if (isAdmin) return
    val expiresAt = profile.effectiveVerifiedUntilMillis()
    val hasExpiredFlag = (profile.verifiedMember || profile.verifiedAccount) &&
      expiresAt > 0L &&
      nowMillis >= expiresAt
    if (!hasExpiredFlag) return
    val key = "${profile.userId}_$expiresAt"
    if (!expiredHandled.add(key)) return
    viewModelScope.launch {
      val res = repository.autoExpireVerification(profile.userId)
      if (res.isSuccess) {
        _messages.emit("Votre badge Profil Vérifié a expiré. Vous pouvez demander son renouvellement via WhatsApp depuis votre onglet Profil.")
      } else {
        expiredHandled.remove(key)
      }
    }
  }

  fun recordAiDiagnostic(profile: UserProfile) {
    if (isAdmin || profile.isCurrentlyVerified()) return
    viewModelScope.launch {
      repository.recordAiDiagnostic(currentUserId, profile)
    }
  }

  val verifiedUserIds: StateFlow<Set<String>> = combine(
    publicMembers,
    allUsersAdmin,
    profileState,
  ) { members, adminUsers, pState ->
    val now = System.currentTimeMillis()
    val ids = mutableSetOf<String>()
    members.forEach { m ->
      if (m.isCurrentlyVerified(now)) ids.add(m.userId.ifBlank { m.id })
    }
    adminUsers.forEach { u ->
      if (u.isCurrentlyVerified(now)) ids.add(u.userId.ifBlank { u.id })
    }
    val myProfile = (pState as? UiState.Success)?.data
    if (myProfile != null && (isAdmin || myProfile.isCurrentlyVerified(now))) {
      ids.add(currentUserId)
    }
    ids.toSet()
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

  val b2bListings: StateFlow<List<CommunityPost>> = combine(
    cloudPostsState,
    verifiedUserIds,
  ) { cloudPosts, verifiedIds ->
    cloudPosts
      .filter { !it.id.startsWith("seed_") && it.isB2bListing }
      .sortedWith(
        compareByDescending<CommunityPost> { it.authorId in verifiedIds }
          .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
      )
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    emptyList(),
  )

  private data class FeedFilterCriteria(
    val query: String,
    val category: String,
    val city: String,
  )

  val feedPosts: StateFlow<List<CommunityPost>> = combine(
    cloudPostsState,
    combine(_feedSearch, _feedCategory, _feedCity) { q, c, city -> FeedFilterCriteria(q, c, city) },
    verifiedUserIds,
  ) { cloudPosts, filters, verifiedIds ->
    val realPosts = cloudPosts
      .filterNot { it.id.startsWith("seed_") }
      .sortedWith(
        compareByDescending<CommunityPost> { it.authorId in verifiedIds }
          .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
      )
    realPosts.filter { post ->
      val matchesCat = filters.category == "Tous" || post.cropTag.equals(filters.category, ignoreCase = true)
      val matchesCity = filters.city == "Toutes" ||
        post.authorRegion.contains(filters.city, ignoreCase = true) ||
        post.location.contains(filters.city, ignoreCase = true)
      val q = filters.query.trim().lowercase()
      val matchesQ = q.isEmpty() ||
        post.content.lowercase().contains(q) ||
        post.authorName.lowercase().contains(q) ||
        post.authorRegion.lowercase().contains(q) ||
        post.authorRole.lowercase().contains(q) ||
        post.location.lowercase().contains(q) ||
        post.cropTag.lowercase().contains(q) ||
        post.listingCategory.lowercase().contains(q) ||
        post.quantityLabel.lowercase().contains(q)
      matchesCat && matchesCity && matchesQ
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val memberStarsMap: StateFlow<Map<String, MemberStarSummary>> = combine(
    cloudPostsState,
    publicMembers,
    allUsersAdmin,
    profileState,
  ) { cloudPosts, members, adminUsers, pState ->
    val now = System.currentTimeMillis()
    val membersById = members.associateBy { it.userId.ifBlank { it.id } }
    val adminUsersById = adminUsers.associateBy { it.userId.ifBlank { it.id } }
    val myProfile = (pState as? UiState.Success)?.data
    val allIds = (
      cloudPosts.map { it.authorId } +
        members.map { it.userId.ifBlank { it.id } } +
        adminUsers.map { it.userId.ifBlank { it.id } }
      ).filter { it.isNotBlank() }.toSet()
    val result = mutableMapOf<String, MemberStarSummary>()
    allIds.forEach { uid ->
      val userPosts = cloudPosts.filter { it.authorId == uid }
      val postCount = userPosts.size
      val commentCount = userPosts.sumOf { it.commentCount.toInt() }
      val likesReceived = userPosts.sumOf { it.likeCount.toInt() }
      val member = membersById[uid]
      val adminUser = adminUsersById[uid]
      val samplePost = userPosts.firstOrNull()
      val score = computeActivityScore(postCount, commentCount, likesReceived)
      val stars = computeStars(postCount, commentCount, likesReceived)
      val displayName = member?.displayName?.ifBlank { null }
        ?: adminUser?.displayName?.ifBlank { null }
        ?: samplePost?.authorName?.ifBlank { null }
        ?: "Membre"
      val role = member?.role?.ifBlank { null }
        ?: adminUser?.role?.ifBlank { null }
        ?: samplePost?.authorRole.orEmpty()
      val photoUrl = member?.photoUrl?.ifBlank { null }
        ?: adminUser?.photoUrl?.ifBlank { null }
        ?: samplePost?.authorPhotoUrl.orEmpty()
      val city = member?.cityCommune?.ifBlank { null } ?: adminUser?.effectiveCity().orEmpty()
      val isVer = (uid == currentUserId && (isAdmin || myProfile?.isCurrentlyVerified(now) == true)) ||
        (member?.isCurrentlyVerified(now) == true) ||
        (adminUser?.isCurrentlyVerified(now) == true)
      val verUntil = when {
        adminUser != null && adminUser.verifiedUntilMillis > 0L -> adminUser.verifiedUntilMillis
        member != null && member.verifiedUntilMillis > 0L -> member.verifiedUntilMillis
        uid == currentUserId && myProfile != null -> myProfile.verifiedUntilMillis
        else -> 0L
      }
      result[uid] = MemberStarSummary(
        userId = uid,
        displayName = displayName,
        role = role,
        photoUrl = photoUrl,
        cityCommune = city,
        postsCount = postCount,
        commentsCount = commentCount,
        likesReceived = likesReceived,
        score = score,
        stars = stars,
        isVerified = isVer,
        verifiedUntilMillis = verUntil,
      )
    }
    result
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

  val topActiveMembers: StateFlow<List<MemberStarSummary>> = memberStarsMap
    .map { map ->
      map.values
        .filter { it.isVerified }
        .sortedWith(compareByDescending<MemberStarSummary> { it.score }.thenBy { it.displayName.lowercase() })
        .take(12)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val notifications: StateFlow<List<UserNotification>> = repository.observeNotifications(currentUserId)
    .onEach { _hasLoadedNotifications.value = true }
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur notifications", fsErr)
      emit(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val dailyTips: StateFlow<List<DailyTip>> = repository.observeDailyTips(currentUserId)
    .onEach { _hasLoadedDailyTips.value = true }
    .map { cloudTips ->
      cloudTips
        .filterNot { it.id.startsWith("seed_") }
        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur conseils du jour", fsErr)
      emit(emptyList())
    }
    .stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      emptyList(),
    )

  val orders: StateFlow<List<GuideOrder>> = repository.observeOrders(currentUserId)
    .catch { error ->
      val fsErr = unwrapFirestoreError(error)
      Log.w(TAG, "Erreur commandes", fsErr)
      emit(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val offlineGuides: StateFlow<List<GuideItem>> = repository.observeCachedGuides()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val readingProgress: StateFlow<Map<String, ReadingProgressEntity>> = repository.observeReadingProgress()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

  val notificationsEnabledLocal: StateFlow<Boolean> = repository.notificationsPrefFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

  val readerFontScale: StateFlow<Float> = repository.readerFontScaleFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 1.0f)

  val filteredGuides: StateFlow<List<GuideItem>> = combine(
    _guidesSearch,
    _guidesCategory,
  ) { query, category ->
    allGuides.filter { guide ->
      val isMaraichFilter = category.equals("Cultures maraîchères", ignoreCase = true) ||
        category.equals("Maraîchage", ignoreCase = true)
      val isGuideMaraich = guide.category.equals("Cultures maraîchères", ignoreCase = true) ||
        guide.category.equals("Maraîchage", ignoreCase = true)
      val matchesCat = category == "Tous" ||
        guide.category.equals(category, ignoreCase = true) ||
        (isMaraichFilter && isGuideMaraich)
      val q = query.trim().lowercase()
      val matchesQ = q.isEmpty() ||
        guide.title.lowercase().contains(q) ||
        guide.author.lowercase().contains(q) ||
        guide.shortDescription.lowercase().contains(q) ||
        guide.category.lowercase().contains(q)
      matchesCat && matchesQ
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), allGuides)

  init {
    viewModelScope.launch {
      repository.ensureStarterGuideCachedOffline()
    }
  }

  private fun unwrapFirestoreError(error: Throwable): Throwable {
    val fsErr = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && error is CancellationException) throw error
    return fsErr ?: error
  }

  fun setFeedSearch(q: String) {
    _feedSearch.value = q
  }

  fun setFeedCategory(category: String) {
    _feedCategory.value = category
  }

  fun setFeedCity(city: String) {
    _feedCity.value = city
  }

  fun setGuidesSearch(q: String) {
    _guidesSearch.value = q
  }

  fun setGuidesCategory(category: String) {
    _guidesCategory.value = category
  }

  fun saveNewProfile(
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
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.saveNewProfile(
        displayName = displayName,
        gender = gender,
        cityCommune = cityCommune,
        whatsappNumber = whatsappNumber,
        phoneNumber = phoneNumber,
        photoUrl = photoUrl,
        role = role,
        crops = crops,
        bio = bio,
        details = details,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Bienvenue sur AgriCI !")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible d'enregistrer votre profil. Vérifiez votre saisie.")
      }
    }
  }

  fun updateProfile(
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
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val stats = memberStarsMap.value[currentUserId]
      val res = repository.updateProfile(
        currentProfile = currentProfile,
        displayName = displayName,
        gender = gender,
        cityCommune = cityCommune,
        whatsappNumber = whatsappNumber,
        phoneNumber = phoneNumber,
        photoUrl = photoUrl,
        role = role,
        crops = crops,
        bio = bio,
        roles = roles,
        postsCount = stats?.postsCount ?: 0,
        commentsCount = stats?.commentsCount ?: 0,
        likesReceived = stats?.likesReceived ?: 0,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Profil mis à jour.")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Échec de la mise à jour du profil.")
      }
    }
  }

  fun switchActiveRoleSpace(
    profile: UserProfile,
    targetRole: String,
  ) {
    if (targetRole == profile.role) return
    viewModelScope.launch {
      _isBusy.value = true
      val stats = memberStarsMap.value[currentUserId]
      val res = repository.switchActiveRoleSpace(
        currentProfile = profile,
        targetRole = targetRole,
        postsCount = stats?.postsCount ?: 0,
        commentsCount = stats?.commentsCount ?: 0,
        likesReceived = stats?.likesReceived ?: 0,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Espace actif : $targetRole")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de changer d'espace de profil.")
      }
    }
  }

  fun updateRoleSpaces(
    profile: UserProfile,
    selectedRoles: List<String>,
    activeRole: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val stats = memberStarsMap.value[currentUserId]
      val res = repository.updateProfileSpaces(
        currentProfile = profile,
        selectedRoles = selectedRoles,
        activeRole = activeRole,
        postsCount = stats?.postsCount ?: 0,
        commentsCount = stats?.commentsCount ?: 0,
        likesReceived = stats?.likesReceived ?: 0,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        val label = if (activeRole in selectedRoles) activeRole else selectedRoles.firstOrNull().orEmpty()
        _messages.emit("Espaces mis à jour • Espace actif : $label")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de mettre à jour vos espaces de profil.")
      }
    }
  }

  fun updateVisibilitySettings(
    profile: UserProfile,
    profileVisible: Boolean,
    showCity: Boolean,
    showWhatsapp: Boolean,
    showPhone: Boolean,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val stats = memberStarsMap.value[currentUserId]
      val res = repository.updateVisibilitySettings(
        profile = profile,
        profileVisible = profileVisible,
        showCity = showCity,
        showWhatsapp = showWhatsapp,
        showPhone = showPhone,
        postsCount = stats?.postsCount ?: 0,
        commentsCount = stats?.commentsCount ?: 0,
        likesReceived = stats?.likesReceived ?: 0,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit(
          if (profileVisible) "Visibilité du profil mise à jour."
          else "Profil verrouillé (accessible uniquement à l'administrateur)."
        )
      } else {
        _messages.emit("Impossible de mettre à jour la confidentialité.")
      }
    }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      val res = repository.setNotificationsEnabled(enabled)
      if (res.isSuccess) {
        _messages.emit(if (enabled) "Alertes activées." else "Alertes désactivées.")
      }
    }
  }

  fun createPost(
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
  ) {
    viewModelScope.launch {
      val isB2bPost = postKind == "b2b_offer" || postKind == "b2b_request"
      val isNonVerifiedMember = !isAdmin && !profile.isCurrentlyVerified()
      if (isNonVerifiedMember && isB2bPost) {
        val currentActive = maxOf(
          profile.activeListingsCount,
          b2bListings.value.count { it.authorId == currentUserId },
        )
        if (!com.example.data.model.canCreateB2bListing(profile, isAdmin, currentActive)) {
          _messages.emit(
            "Limite atteinte : 2 annonces actives maximum pour un compte standard. Vérifiez votre profil via WhatsApp pour publier sans limite."
          )
          return@launch
        }
      }
      _isBusy.value = true
      val res = repository.createPost(
        profile = profile,
        cropTag = cropTag,
        content = content,
        imageKey = imageKey,
        photoDataList = photoDataList,
        videoItems = videoItems,
        location = location,
        whatsappNumber = whatsappNumber,
        phoneNumber = phoneNumber,
        postKind = postKind,
        listingCategory = listingCategory,
        priceFcfa = priceFcfa,
        quantityLabel = quantityLabel,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        if (isB2bPost) {
          repository.syncActiveListingsCount(currentUserId)
        } else if (postKind == "community") {
          repository.incrementDailyPostCount(currentUserId)
        }
        _messages.emit(
          if (isB2bPost) "Annonce B2B publiée sur la Marketplace !"
          else "Publication ajoutée au fil d'actualité."
        )
      } else {
        _messages.emit("Impossible de publier pour le moment.")
      }
    }
  }

  fun refreshFeed() {
    if (_isFeedRefreshing.value) return
    viewModelScope.launch {
      _isFeedRefreshing.value = true
      _feedScrollToTopEvents.tryEmit(Unit)
      repository.refreshFeedFromServer()
      _isFeedRefreshing.value = false
      _messages.emit("Fil d'actualité actualisé.")
    }
  }

  fun repostToFeed(
    originalPost: CommunityPost,
    profile: UserProfile,
    note: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.repostToFeed(originalPost, profile, note)
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _feedScrollToTopEvents.tryEmit(Unit)
        _messages.emit("Publication repartagée dans le fil d'actualité !")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de repartager cette publication.")
      }
    }
  }

  fun setUserVerified(
    target: UserProfile,
    verified: Boolean,
    durationDays: Long = IvorianConstants.VERIFICATION_DURATION_DAYS,
  ) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Action réservée à l'administrateur.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.setUserVerified(target, verified, durationDays)
      _isBusy.value = false
      if (res.isSuccess) {
        val durationLabel = IvorianConstants.VERIFICATION_PLANS
          .firstOrNull { it.durationDays == durationDays }?.durationLabel
          ?: "$durationDays jours"
        _messages.emit(
          if (verified) "${target.displayName} est maintenant membre Vérifié ($durationLabel)."
          else "Statut Vérifié retiré pour ${target.displayName}."
        )
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de mettre à jour le statut Vérifié.")
      }
    }
  }

  fun ensureReferralCode(profile: UserProfile) {
    viewModelScope.launch {
      repository.ensureReferralCode(profile)
    }
  }

  fun submitReferralCode(profile: UserProfile, rawCode: String) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitReferralCode(
        referredUid = profile.userId.ifBlank { currentUserId },
        referredName = profile.displayName,
        rawCode = rawCode,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Code de parrainage enregistré ! L'administrateur validera vos 1 mois gratuits chacun.")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Code de parrainage invalide.")
      }
    }
  }

  fun reviewReferral(record: ReferralRecord, approve: Boolean) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Action réservée à l'administrateur.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.adminReviewReferral(record, approve)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit(
          if (approve) "Parrainage validé ! +1 mois de Compte Vérifié accordé aux deux membres."
          else "Demande de parrainage refusée."
        )
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de traiter ce parrainage.")
      }
    }
  }

  fun toggleLike(post: CommunityPost) {
    viewModelScope.launch {
      val seedLiked = seedLikesMap.value[post.id] ?: false
      val res = repository.toggleLikeOnPost(post, seedLiked)
      if (res.isFailure) {
        _messages.emit("Impossible de mettre à jour la mention J'aime.")
      }
    }
  }

  fun updatePost(
    postId: String,
    cropTag: String,
    content: String,
    photoDataList: List<String> = emptyList(),
    videoItems: List<VideoAttachment> = emptyList(),
    location: String = "",
    whatsappNumber: String = "",
    phoneNumber: String = "",
    postKind: String = "community",
    listingCategory: String = "",
    priceFcfa: Long = 0L,
    quantityLabel: String = "",
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.updatePost(
        postId = postId,
        cropTag = cropTag,
        content = content,
        photoDataList = photoDataList,
        videoItems = videoItems,
        location = location,
        whatsappNumber = whatsappNumber,
        phoneNumber = phoneNumber,
        postKind = postKind,
        listingCategory = listingCategory,
        priceFcfa = priceFcfa,
        quantityLabel = quantityLabel,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Publication modifiée.")
      } else {
        _messages.emit("Impossible de modifier cette publication.")
      }
    }
  }

  fun deleteOwnPost(postId: String) {
    viewModelScope.launch {
      val wasB2b = b2bListings.value.any { it.id == postId }
      val res = repository.deleteOwnPost(postId)
      if (res.isSuccess) {
        if (wasB2b) {
          repository.syncActiveListingsCount(currentUserId)
        }
        _messages.emit("Publication supprimée.")
      } else {
        _messages.emit("Impossible de supprimer la publication.")
      }
    }
  }

  fun observeCommentsForPost(post: CommunityPost) =
    repository.observeCloudComments(currentUserId, post.id).catch { error ->
      unwrapFirestoreError(error)
      emit(emptyList())
    }

  fun addComment(post: CommunityPost, profile: UserProfile, text: String, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      val res = repository.addComment(post, profile, text)
      if (res.isSuccess) {
        repository.incrementDailyCommentCount(currentUserId)
        onDone()
        _messages.emit("Commentaire publié.")
      } else {
        _messages.emit("Impossible d'envoyer le commentaire.")
      }
    }
  }

  fun markNotificationRead(notifId: String) {
    viewModelScope.launch {
      repository.markNotificationRead(notifId)
    }
  }

  fun markAllNotificationsRead(list: List<UserNotification>) {
    viewModelScope.launch {
      val res = repository.markAllNotificationsRead(list)
      if (res.isSuccess) {
        _messages.emit("Toutes les alertes sont marquées comme lues.")
      }
    }
  }

  fun publishDailyTip(
    title: String,
    body: String,
    cropTag: String,
    photoDataList: List<String> = emptyList(),
    videoItems: List<VideoAttachment> = emptyList(),
    documentItems: List<DocumentAttachment> = emptyList(),
    onDone: () -> Unit = {},
  ) {
    if (!isAdmin) {
      viewModelScope.launch {
        _messages.emit("Action réservée à l'administrateur.")
      }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.publishDailyTip(
        title = title,
        body = body,
        cropTag = cropTag,
        photoDataList = photoDataList,
        videoItems = videoItems,
        documentItems = documentItems,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _messages.emit("Conseil agricole du jour publié.")
      } else {
        val reason = res.exceptionOrNull()?.message
          ?.takeIf { it.isNotBlank() && !it.contains("PERMISSION_DENIED", ignoreCase = true) }
        _messages.emit(
          reason ?: "Impossible de publier le conseil. Vérifiez les champs ou les médias joints."
        )
      }
    }
  }

  fun deleteDailyTip(tipId: String) {
    if (!isAdmin) {
      viewModelScope.launch {
        _messages.emit("Action réservée à l'administrateur.")
      }
      return
    }
    viewModelScope.launch {
      val res = repository.deleteDailyTip(tipId)
      if (res.isSuccess) {
        _messages.emit("Conseil agricole supprimé.")
      } else {
        _messages.emit("Impossible de supprimer ce conseil.")
      }
    }
  }

  fun banUser(target: UserProfile, reason: String) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Action réservée à l'administrateur.") }
      return
    }
    if (target.userId == currentUserId) {
      viewModelScope.launch { _messages.emit("Impossible de bannir votre propre compte administrateur.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.banUser(target, reason)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("${target.displayName.ifBlank { "Ce membre" }} a été banni.")
      } else {
        _messages.emit("Impossible de bannir ce compte pour le moment.")
      }
    }
  }

  fun unbanUser(targetUserId: String) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Action réservée à l'administrateur.") }
      return
    }
    if (targetUserId == currentUserId) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.unbanUser(targetUserId)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Utilisateur débanni avec succès.")
      } else {
        _messages.emit("Impossible de débannir ce compte pour le moment.")
      }
    }
  }

  fun deleteUserAsAdmin(targetUserId: String) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Action réservée à l'administrateur.") }
      return
    }
    if (targetUserId == currentUserId) {
      viewModelScope.launch { _messages.emit("Impossible de supprimer votre propre compte administrateur.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.deleteUserAsAdmin(targetUserId)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Compte et publications supprimés.")
      } else {
        _messages.emit("Impossible de supprimer ce compte pour le moment.")
      }
    }
  }

  fun reportPost(
    post: CommunityPost,
    reporter: UserProfile,
    reason: String,
    details: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.reportPost(post, reporter, reason, details)
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _messages.emit("Signalement envoyé à l'administrateur. Merci !")
      } else {
        val err = res.exceptionOrNull()
        val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
          "Vous avez déjà signalé cette publication."
        } else {
          err?.message ?: "Impossible d'envoyer le signalement."
        }
        _messages.emit(msg)
      }
    }
  }

  fun dismissPostReport(reportId: String) {
    if (!isAdmin) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.dismissPostReport(reportId)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Signalement classé sans suite.")
      } else {
        _messages.emit("Impossible de classer ce signalement.")
      }
    }
  }

  fun deleteReportedPost(postId: String, reportId: String) {
    if (!isAdmin) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.deleteReportedPostAndClearReport(postId, reportId)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Publication signalée supprimée.")
      } else {
        _messages.emit("Impossible de supprimer la publication.")
      }
    }
  }

  fun createSponsoredAd(
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
    onDone: () -> Unit = {},
  ) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Seul l'administrateur peut publier une publicité.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.createSponsoredAd(
        title = title,
        description = description,
        priceFcfa = priceFcfa,
        sellerName = sellerName,
        location = location,
        whatsappNumber = whatsappNumber,
        photoData = photoData,
        cropTag = cropTag,
        durationDays = durationDays,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _messages.emit("Publicité publiée pour $durationDays jour(s).")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de publier cette publicité.")
      }
    }
  }

  fun updateSponsoredAd(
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
    onDone: () -> Unit = {},
  ) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit("Seul l'administrateur peut modifier une publicité.") }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.updateSponsoredAd(
        existingAd = existingAd,
        title = title,
        description = description,
        priceFcfa = priceFcfa,
        sellerName = sellerName,
        location = location,
        whatsappNumber = whatsappNumber,
        photoData = photoData,
        cropTag = cropTag,
        durationDays = durationDays,
        active = active,
        restartTimer = restartTimer,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _messages.emit("Publicité mise à jour.")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de modifier cette publicité.")
      }
    }
  }

  fun deleteSponsoredAd(adId: String) {
    if (!isAdmin) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.deleteSponsoredAd(adId)
      _isBusy.value = false
      if (res.isSuccess) {
        _messages.emit("Publicité supprimée.")
      } else {
        _messages.emit("Impossible de supprimer cette publicité.")
      }
    }
  }

  fun submitManualOrder(
    guide: GuideItem,
    payerPhone: String,
    referenceCode: String,
    transactionRef: String,
    onSubmitted: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitManualOrder(
        guide = guide,
        operator = MobileMoneyOperator.WAVE,
        payerPhone = payerPhone,
        referenceCode = referenceCode,
        transactionRef = transactionRef,
      )
      _isBusy.value = false
      if (res.isSuccess) {
        onSubmitted()
        _messages.emit("Référence Wave soumise. Écrivez sur WhatsApp au 225 01 53 31 72 98.")
      } else {
        _messages.emit("Vérifiez votre numéro Wave et la référence de transaction.")
      }
    }
  }

  fun cancelPendingOrder(orderId: String) {
    viewModelScope.launch {
      val res = repository.cancelPendingOrder(orderId)
      if (res.isSuccess) {
        _messages.emit("Demande de commande annulée.")
      } else {
        _messages.emit("Impossible d'annuler cette commande.")
      }
    }
  }

  fun saveReadingProgress(guideId: String, chapterIndex: Int, totalChapters: Int) {
    viewModelScope.launch {
      repository.saveReadingProgress(guideId, chapterIndex, totalChapters)
    }
  }

  fun adjustReaderFontScale(delta: Float) {
    viewModelScope.launch {
      repository.setReaderFontScale(readerFontScale.value + delta)
    }
  }

  fun emitMessage(text: String) {
    viewModelScope.launch { _messages.emit(text) }
  }

  private companion object {
    const val TAG = "PlanteurVM"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
