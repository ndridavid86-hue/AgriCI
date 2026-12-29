package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.admin.buildDeterministicMarketPriceId
import com.example.ai.AgroAiViewModel
import com.example.ai.AgroChatMessage
import com.example.ai.DailyAgroAutoPublisher
import com.example.ai.MarketPricesAiAutoPublisher
import com.example.ai.PeakHourSlot
import com.example.ai.configureAppCheck
import com.example.auth.authStateFlow
import com.example.auth.signOutFromApp
import com.example.data.local.LocalPreferences
import com.example.data.local.PlanteurDatabase
import com.example.data.model.DailyTip
import com.example.data.model.GuideItem
import com.example.data.model.IvorianConstants
import com.example.data.model.UiState
import com.example.data.model.VerificationLimitReason
import com.example.data.model.remainingFreeDiagnostics
import com.example.data.remote.PlanteurRepository
import com.example.data.remote.createFirestoreInstance
import com.example.data.seed.IvorianSeedData
import com.example.farm.FarmSuiteRepository
import com.example.farm.FarmSuiteViewModel
import com.example.farm.RoleWorkflowRepository
import com.example.farm.RoleWorkflowViewModel
import com.example.notifications.DailyNotificationScheduler
import com.example.notifications.NotificationAlertHelper
import com.example.ui.PlanteurViewModel
import com.example.ui.components.GuideDownloadResult
import com.example.ui.components.VerificationRequiredModal
import com.example.ui.components.VerifiedOnlyGateScreen
import com.example.ui.components.VerifiedShieldBadge
import com.example.ui.components.downloadExpertAnswerPdf
import com.example.ui.components.downloadGuidePdf
import com.example.ui.components.openDownloadedPdf
import com.example.ui.screens.AdviceAndPricesHubScreen
import com.example.ui.screens.AgroAiScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.DavagroLinks
import com.example.ui.screens.DavagroResourcesScreen
import com.example.ui.screens.openDavagroWhatsapp
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GuideDetailScreen
import com.example.ui.screens.GuidesMarketplaceScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MarketplaceB2bAndMembersHub
import com.example.ui.screens.OfflineReaderScreen
import com.example.admin.AdminRepository
import com.example.admin.AdminViewModel
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.screens.admin.AdminConsoleScreen
import com.example.ui.screens.admin.MemberSupportDialog
import com.example.ui.screens.farm.ExpertNetworkScreen
import com.example.ui.screens.farm.FarmFinanceScreen
import com.example.ui.screens.farm.GpsParcelsScreen
import com.example.ui.screens.farm.RoleDashboardActions
import com.example.ui.screens.farm.RoleDashboardData
import com.example.ui.screens.farm.RoleDashboardSection
import com.example.ui.screens.farm.TraceabilityScreen
import com.example.ui.screens.farm.TrustReviewsSheet
import com.example.ui.screens.farm.spaces.AdvisorSpaceScreen
import com.example.ui.screens.farm.spaces.BuyerSpaceScreen
import com.example.ui.screens.farm.spaces.ProducerSpaceScreen
import com.example.ui.screens.farm.spaces.SupplierSpaceScreen
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.PlanteurConnectTheme
import com.example.ui.theme.SageContainer
import com.example.ui.theme.WarmWhiteBg
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class MainTab(
  val routeTag: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  FEED("tab_feed", "Fil", Icons.Rounded.Forum, Icons.Outlined.Forum),
  MEMBERS("tab_members", "Marché", Icons.Rounded.Storefront, Icons.Outlined.Storefront),
  GUIDES("tab_guides", "Guides", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
  WEATHER("tab_weather", "Météo", Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
  PROFILE("tab_profile", "Profil", Icons.Rounded.Person, Icons.Outlined.Person),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      PlanteurConnectTheme {
        PlanteurConnectRoot()
      }
    }
  }
}

@Composable
private fun PlanteurConnectRoot() {
  val auth = remember { Firebase.auth }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser

  if (user == null) {
    AuthWelcomeScreen(onAuthSuccess = {})
  } else {
    val isAdmin = remember(user.email, user.isEmailVerified) {
      IvorianConstants.isVerifiedAdmin(user.email, user.isEmailVerified)
    }
    key(user.uid) {
      AuthenticatedAppShell(
        currentUserId = user.uid,
        userEmail = user.email.orEmpty(),
        defaultDisplayName = user.displayName.orEmpty(),
        defaultPhotoUrl = user.photoUrl?.toString().orEmpty(),
        isAdmin = isAdmin,
      )
    }
  }
}

@Composable
private fun AuthenticatedAppShell(
  currentUserId: String,
  userEmail: String,
  defaultDisplayName: String,
  defaultPhotoUrl: String,
  isAdmin: Boolean,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val vm: PlanteurViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY manquant" }
        val firestore = createFirestoreInstance(app)
        val localDb = PlanteurDatabase.getInstance(app)
        val prefs = LocalPreferences(app)
        PlanteurViewModel(
          repository = PlanteurRepository(firestore, localDb, prefs),
          currentUserId = currentUserId,
          isAdmin = isAdmin,
        )
      }
    },
  )

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(vm) {
    vm.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val profileState by vm.profileState.collectAsStateWithLifecycle()
  val feedPosts by vm.feedPosts.collectAsStateWithLifecycle()
  val b2bListings by vm.b2bListings.collectAsStateWithLifecycle()
  val verifiedUserIds by vm.verifiedUserIds.collectAsStateWithLifecycle()
  val seedLikesMap by vm.seedLikesMap.collectAsStateWithLifecycle()
  val feedSearch by vm.feedSearch.collectAsStateWithLifecycle()
  val feedCategory by vm.feedCategory.collectAsStateWithLifecycle()
  val feedCity by vm.feedCity.collectAsStateWithLifecycle()
  val filteredGuides by vm.filteredGuides.collectAsStateWithLifecycle()
  val guidesSearch by vm.guidesSearch.collectAsStateWithLifecycle()
  val guidesCategory by vm.guidesCategory.collectAsStateWithLifecycle()
  val notifications by vm.notifications.collectAsStateWithLifecycle()
  val dailyTips by vm.dailyTips.collectAsStateWithLifecycle()
  val orders by vm.orders.collectAsStateWithLifecycle()
  val offlineGuides by vm.offlineGuides.collectAsStateWithLifecycle()
  val readingProgress by vm.readingProgress.collectAsStateWithLifecycle()
  val notifEnabledLocal by vm.notificationsEnabledLocal.collectAsStateWithLifecycle()
  val readerFontScale by vm.readerFontScale.collectAsStateWithLifecycle()
  val isBusy by vm.isBusy.collectAsStateWithLifecycle()
  val topActiveMembers by vm.topActiveMembers.collectAsStateWithLifecycle()
  val memberStarsMap by vm.memberStarsMap.collectAsStateWithLifecycle()
  val publicMembers by vm.publicMembers.collectAsStateWithLifecycle()
  val allUsersAdmin by vm.allUsersAdmin.collectAsStateWithLifecycle()
  val isBanned by vm.isCurrentUserBanned.collectAsStateWithLifecycle()
  val bannedUsersAdmin by vm.bannedUsersAdmin.collectAsStateWithLifecycle()
  val postReportsAdmin by vm.postReportsAdmin.collectAsStateWithLifecycle()
  val pendingReferralsAdmin by vm.pendingReferralsAdmin.collectAsStateWithLifecycle()
  val hasLoadedReports by vm.hasLoadedReports.collectAsStateWithLifecycle()
  val allCommunityAds by vm.allCommunityAds.collectAsStateWithLifecycle()
  val activeSponsoredAds by vm.activeSponsoredAds.collectAsStateWithLifecycle()
  val hasLoadedNotifications by vm.hasLoadedNotifications.collectAsStateWithLifecycle()
  val hasLoadedDailyTips by vm.hasLoadedDailyTips.collectAsStateWithLifecycle()
  val hasLoadedCloudPosts by vm.hasLoadedCloudPosts.collectAsStateWithLifecycle()
  val isFeedRefreshing by vm.isFeedRefreshing.collectAsStateWithLifecycle()
  val todayPostCount by vm.todayPostCount.collectAsStateWithLifecycle()
  val todayCommentCount by vm.todayCommentCount.collectAsStateWithLifecycle()

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { _ -> }

  LaunchedEffect(context) {
    NotificationAlertHelper.ensureChannel(context)
    DailyNotificationScheduler.syncAllSchedules(context)
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !NotificationAlertHelper.hasNotificationPermission(context)
    ) {
      notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val activeNotificationsEnabled = (profileState as? UiState.Success)?.data?.notificationsEnabled != false && notifEnabledLocal

  LaunchedEffect(hasLoadedNotifications, notifications, activeNotificationsEnabled) {
    if (!hasLoadedNotifications) return@LaunchedEffect
    val newIds = NotificationAlertHelper.consumeNewAlertIds(
      context = context,
      userId = currentUserId,
      bucket = "notifications",
      currentIds = notifications.map { it.id },
    )
    if (activeNotificationsEnabled && newIds.isNotEmpty()) {
      notifications.filter { it.id in newIds && !it.readState }.forEach { notif ->
        NotificationAlertHelper.notifyWithSound(
          context = context,
          alertKey = "notif_${notif.id}",
          title = notif.title,
          body = notif.body,
        )
      }
    }
  }

  LaunchedEffect(hasLoadedDailyTips, dailyTips, activeNotificationsEnabled) {
    if (!hasLoadedDailyTips) return@LaunchedEffect
    val todayKey = DailyAgroAutoPublisher.currentDateKey()
    val realTips = dailyTips.filter { !it.id.startsWith("seed_") }
    val newIds = NotificationAlertHelper.consumeNewAlertIds(
      context = context,
      userId = currentUserId,
      bucket = "daily_tips",
      currentIds = realTips.map { it.id },
    )
    if (activeNotificationsEnabled) {
      val tipsToNotify = realTips.filter { tip ->
        tip.id in newIds ||
          (tip.createdAt?.toDate()?.let { DailyAgroAutoPublisher.currentDateKey(it.time) } == todayKey)
      }
      tipsToNotify.forEach { tip ->
        NotificationAlertHelper.notifyOnceForKey(
          context = context,
          userId = currentUserId,
          bucket = "daily_tip_push",
          alertKey = tip.id,
          title = tip.title.ifBlank { "Conseil agricole du jour" },
          body = DailyAgroAutoPublisher.buildPushPreview(tip.body, 220)
            .ifBlank { "Nouveau conseil (${tip.cropTag}) disponible." },
        )
      }
    }
  }

  LaunchedEffect(hasLoadedCloudPosts, feedPosts, activeNotificationsEnabled) {
    if (!hasLoadedCloudPosts) return@LaunchedEffect
    val realPosts = feedPosts.filter { !it.id.startsWith("seed_") }
    val newIds = NotificationAlertHelper.consumeNewAlertIds(
      context = context,
      userId = currentUserId,
      bucket = "posts",
      currentIds = realPosts.map { it.id },
    )
    if (activeNotificationsEnabled && newIds.isNotEmpty()) {
      realPosts.filter { it.id in newIds && it.authorId != currentUserId }.forEach { post ->
        NotificationAlertHelper.notifyWithSound(
          context = context,
          alertKey = "post_${post.id}",
          title = "${post.authorName} • ${post.cropTag}",
          body = post.content.take(180),
        )
      }
    }
  }

  LaunchedEffect(isAdmin, hasLoadedReports, postReportsAdmin, activeNotificationsEnabled) {
    if (!isAdmin || !hasLoadedReports) return@LaunchedEffect
    val newIds = NotificationAlertHelper.consumeNewAlertIds(
      context = context,
      userId = currentUserId,
      bucket = "post_reports",
      currentIds = postReportsAdmin.map { it.id },
    )
    if (activeNotificationsEnabled && newIds.isNotEmpty()) {
      postReportsAdmin.filter { it.id in newIds }.forEach { report ->
        NotificationAlertHelper.notifyWithSound(
          context = context,
          alertKey = "report_${report.id}",
          title = "Publication signalée • ${report.reason}",
          body = "Auteur : ${report.postAuthorName}. Signalée par ${report.reporterName}.",
        )
      }
    }
  }

  val agroAiVm: AgroAiViewModel = viewModel(
    key = "agro_ai_$currentUserId",
    factory = viewModelFactory { initializer { AgroAiViewModel() } },
  )
  val aiMessages by agroAiVm.messages.collectAsStateWithLifecycle()
  val aiStatus by agroAiVm.status.collectAsStateWithLifecycle()

  val adminVm: AdminViewModel = viewModel(
    key = "admin_$currentUserId",
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY manquant" }
        AdminViewModel(
          repository = AdminRepository(createFirestoreInstance(app)),
          isAdmin = isAdmin,
          currentUserId = currentUserId,
        )
      }
    },
  )
  val mySupportTickets by adminVm.mySupportTickets.collectAsStateWithLifecycle()

  var currentTab by remember { mutableStateOf(MainTab.FEED) }
  var showAdviceAndPrices by remember { mutableStateOf(false) }
  var showLibrary by remember { mutableStateOf(false) }
  var showAiAssistant by remember { mutableStateOf(false) }
  var showCalculators by remember { mutableStateOf(false) }
  var showDavagroResources by remember { mutableStateOf(false) }
  var showAdminConsole by remember { mutableStateOf(false) }
  var showSupportDialog by remember { mutableStateOf(false) }
  var showGpsParcels by remember { mutableStateOf(false) }
  var showFinance by remember { mutableStateOf(false) }
  var showTraceability by remember { mutableStateOf(false) }
  var showExperts by remember { mutableStateOf(false) }
  var showProducerSpace by remember { mutableStateOf(false) }
  var showBuyerSpace by remember { mutableStateOf(false) }
  var showSupplierSpace by remember { mutableStateOf(false) }
  var showAdvisorSpace by remember { mutableStateOf(false) }
  var verificationModalReason by remember { mutableStateOf<VerificationLimitReason?>(null) }
  var reviewTarget by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }
  var selectedGuide by remember { mutableStateOf<GuideItem?>(null) }
  var readingGuide by remember { mutableStateOf<GuideItem?>(null) }
  var downloadedPdfDialog by remember { mutableStateOf<GuideDownloadResult?>(null) }
  var downloadErrorDialog by remember { mutableStateOf<String?>(null) }
  var exportingPdfMessageId by remember { mutableStateOf<String?>(null) }

  var autoDailyTipEnabled by remember(context) {
    mutableStateOf(DailyAgroAutoPublisher.isAutoEnabled(context))
  }
  var isGeneratingAutoTip by remember { mutableStateOf(false) }
  var aiTipStatusNote by remember { mutableStateOf<String?>(null) }
  var localAiDailyTips by remember(context) {
    mutableStateOf(DailyAgroAutoPublisher.loadCachedLocalTipsForDate(context))
  }
  val latestVerifiedPricesRef = remember(context) {
    mutableStateOf(MarketPricesAiAutoPublisher.loadLocalCachedPrices(context))
  }

  val effectiveDailyTips = remember(dailyTips) {
    dailyTips
      .filterNot { it.id.startsWith("seed_") || it.id.startsWith("ai_local_") }
      .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
  }

  when (val state = profileState) {
    UiState.Loading -> {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(WarmWhiteBg),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(color = ForestGreen)
          Spacer(Modifier.height(12.dp))
          Text(
            text = "Chargement de votre espace planteur…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    is UiState.Error -> {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(WarmWhiteBg)
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "Impossible de charger votre profil",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = state.message,
            style = MaterialTheme.typography.bodyMedium,
          )
          Spacer(Modifier.height(16.dp))
          Button(
            onClick = { signOutFromApp(credentialManager, scope) },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          ) {
            Text("Changer de compte")
          }
        }
      }
    }
    is UiState.Success -> {
      val profile = state.data
      if (isBanned && !isAdmin) {
        BannedAccountScreen(onSignOut = { signOutFromApp(credentialManager, scope) })
      } else if (profile == null) {
        ProfileSetupScreen(
          initialName = defaultDisplayName,
          defaultPhotoUrl = defaultPhotoUrl,
          isBusy = isBusy,
          onSaveProfile = { name, gender, cityCommune, whatsapp, phone, photoUrl, role, crops, bio, details ->
            vm.saveNewProfile(name, gender, cityCommune, whatsapp, phone, photoUrl, role, crops, bio, details)
          },
        )
      } else {
        var verificationNowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(profile.userId, profile.verifiedMember, profile.verifiedAccount, profile.verifiedUntilMillis, isAdmin) {
          if (!isAdmin && (profile.verifiedMember || profile.verifiedAccount) && profile.verifiedUntilMillis > 0L) {
            while (true) {
              val now = System.currentTimeMillis()
              verificationNowMillis = now
              if (now >= profile.verifiedUntilMillis) {
                vm.autoExpireVerificationIfNeeded(profile, now)
                break
              }
              delay(1000L)
            }
          }
        }
        val isCurrentUserVerified = isAdmin || profile.isCurrentlyVerified(verificationNowMillis)
        val farmVm: FarmSuiteViewModel = viewModel(
          key = "farm_${currentUserId}_${isCurrentUserVerified}_${isAdmin}",
          factory = viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY manquant" }
              FarmSuiteViewModel(
                repository = FarmSuiteRepository(createFirestoreInstance(app)),
                currentUserId = currentUserId,
                isVerified = isCurrentUserVerified,
                isAdmin = isAdmin,
              )
            }
          },
        )
        LaunchedEffect(farmVm) {
          farmVm.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
          }
        }
        val marketPrices by farmVm.marketPrices.collectAsStateWithLifecycle()
        val financeEntries by farmVm.financeEntries.collectAsStateWithLifecycle()
        val farmParcels by farmVm.parcels.collectAsStateWithLifecycle()
        val traceabilityLogs by farmVm.traceabilityLogs.collectAsStateWithLifecycle()
        val userReviews by farmVm.reviews.collectAsStateWithLifecycle()
        val ownExpertSub by farmVm.ownExpertSubscription.collectAsStateWithLifecycle()
        val allExpertSubsAdmin by farmVm.allExpertSubscriptionsAdmin.collectAsStateWithLifecycle()
        val expertPosts by farmVm.expertPosts.collectAsStateWithLifecycle()

        val workflowVm: RoleWorkflowViewModel = viewModel(
          key = "workflow_${currentUserId}_${isCurrentUserVerified}_${isAdmin}",
          factory = viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY manquant" }
              RoleWorkflowViewModel(
                repository = RoleWorkflowRepository(createFirestoreInstance(app), app),
                isVerified = isCurrentUserVerified,
                isAdmin = isAdmin,
              )
            }
          },
        )
        LaunchedEffect(workflowVm) {
          workflowVm.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
          }
        }
        val producerStocks by workflowVm.producerStocks.collectAsStateWithLifecycle()
        val pendingOfflineStocks by workflowVm.pendingOfflineStocks.collectAsStateWithLifecycle()
        val buyerOrderCalls by workflowVm.buyerOrderCalls.collectAsStateWithLifecycle()
        val inputCatalogOffers by workflowVm.inputCatalogOffers.collectAsStateWithLifecycle()
        val agroDiagnostics by workflowVm.agroDiagnostics.collectAsStateWithLifecycle()

        LaunchedEffect(producerStocks, activeNotificationsEnabled, currentUserId) {
          val availableLots = producerStocks.filter { it.status == "disponible" && !it.isPendingOfflineSync }
          if (availableLots.isEmpty()) return@LaunchedEffect
          val newStockIds = NotificationAlertHelper.consumeNewAlertIds(
            context = context,
            userId = currentUserId,
            bucket = "producer_stocks",
            currentIds = availableLots.map { it.id },
          )
          if (activeNotificationsEnabled && newStockIds.isNotEmpty()) {
            availableLots
              .filter { it.id in newStockIds && it.userId != currentUserId }
              .take(2)
              .forEach { stock ->
                val place = stock.villageCity.ifBlank { "Côte d'Ivoire" }
                NotificationAlertHelper.notifyOnceForKey(
                  context = context,
                  userId = currentUserId,
                  bucket = "new_harvest_push",
                  alertKey = stock.id,
                  title = "Nouvelle récolte : ${stock.cropTag}",
                  body = "${stock.tonnageEstimated} t dispo à $place — consultez l'Espace Acheteur.",
                )
              }
          }
        }

        var autoAiPricesEnabled by remember(context) {
          mutableStateOf(MarketPricesAiAutoPublisher.isAutoEnabled(context))
        }
        var isGeneratingAiPrices by remember { mutableStateOf(false) }
        var aiPricesStatusNote by remember { mutableStateOf<String?>(null) }
        var localAiPrices by remember(context) {
          mutableStateOf(MarketPricesAiAutoPublisher.loadLocalCachedPrices(context))
        }

        val todayPriceIso = remember { MarketPricesAiAutoPublisher.currentDateIso() }
        val todayCloudPricesCount = remember(marketPrices, todayPriceIso) {
          marketPrices.count { it.recordedDateIso == todayPriceIso }
        }
        val effectiveMarketPrices = remember(marketPrices, localAiPrices, todayCloudPricesCount) {
          if (todayCloudPricesCount >= 12) {
            marketPrices
          } else {
            val existingKeys = marketPrices.map {
              buildDeterministicMarketPriceId(it.cropTag, it.market, it.unit)
            }.toSet()
            marketPrices + localAiPrices.filter {
              buildDeterministicMarketPriceId(it.cropTag, it.market, it.unit) !in existingKeys
            }
          }
        }
        androidx.compose.runtime.SideEffect {
          latestVerifiedPricesRef.value = effectiveMarketPrices
        }

        fun triggerAiMarketPricesSync(forceAdminPublish: Boolean) {
          if (isGeneratingAiPrices) return
          scope.launch {
            isGeneratingAiPrices = true
            aiPricesStatusNote = "Recherche web des prix réels sur les marchés ivoiriens…"
            val res = MarketPricesAiAutoPublisher.fetchRealMarketPrices(recentPosts = feedPosts)
            res.fold(
              onSuccess = { result ->
                MarketPricesAiAutoPublisher.saveLocalCachedPrices(context, result)
                localAiPrices = MarketPricesAiAutoPublisher.loadLocalCachedPrices(context)
                val sourcesSummary = result.sources.take(3).joinToString(", ")
                if (isAdmin && forceAdminPublish) {
                  adminVm.publishAiMarketPrices(result.items, sourcesSummary) { publishedCount ->
                    MarketPricesAiAutoPublisher.markPublishedToday(context, result.dateIso)
                    aiPricesStatusNote = "$publishedCount denrée(s) publiées automatiquement (${sourcesSummary.ifBlank { "Sources vérifiées" }})."
                    if (activeNotificationsEnabled && DailyNotificationScheduler.isMarketPushEnabled(context)) {
                      NotificationAlertHelper.notifyOnceForKey(
                        context = context,
                        userId = currentUserId,
                        bucket = "market_prices_push",
                        alertKey = "ai_prices_${result.dateIso}",
                        title = "Prix réels des marchés actualisés",
                        body = "$publishedCount denrées publiées automatiquement pour aujourd'hui. Ouvrez le bandeau ou l'espace prix.",
                      )
                    }
                  }
                } else {
                  MarketPricesAiAutoPublisher.markPublishedToday(context, result.dateIso)
                  aiPricesStatusNote = "${result.items.size} denrée(s) actualisées (${sourcesSummary.ifBlank { "Sources vérifiées" }})."
                }
              },
              onFailure = { err ->
                aiPricesStatusNote = err.message ?: "Actualisation IA des prix indisponible."
              },
            )
            isGeneratingAiPrices = false
          }
        }

        val handleDownloadGuide: (GuideItem) -> Unit = { guide ->
          if (!guide.freeGuide) {
            openDavagroWhatsapp(context, DavagroLinks.manualInquiryWhatsappUrl(guide.title))
          } else {
            scope.launch {
              android.widget.Toast.makeText(
                context,
                "Téléchargement de « ${guide.title} »…",
                android.widget.Toast.LENGTH_SHORT,
              ).show()
              val res = downloadGuidePdf(context, guide)
              res.fold(
                onSuccess = { dl ->
                  downloadedPdfDialog = dl
                },
                onFailure = { err ->
                  downloadErrorDialog = err.message ?: "Impossible de télécharger la fiche pour le moment."
                },
              )
            }
          }
        }
        val activeReadingGuide = readingGuide
        val activeSelectedGuide = selectedGuide
        // Full-screen secondary views
        when {
          activeReadingGuide != null -> {
            val canReadGuide = activeReadingGuide.freeGuide ||
              isAdmin ||
              orders.any { it.guideId == activeReadingGuide.id && it.status == "validated" }
            if (canReadGuide) {
              val savedChapter = readingProgress[activeReadingGuide.id]?.currentChapterIndex ?: 0
              OfflineReaderScreen(
                guide = activeReadingGuide,
                initialChapterIndex = savedChapter,
                fontScale = readerFontScale,
                onAdjustFontScale = { vm.adjustReaderFontScale(it) },
                onProgressChanged = { idx, total -> vm.saveReadingProgress(activeReadingGuide.id, idx, total) },
                onDownloadGuide = handleDownloadGuide,
                onBack = { readingGuide = null },
              )
            } else {
              LaunchedEffect(activeReadingGuide.id) {
                selectedGuide = activeReadingGuide
                readingGuide = null
              }
            }
          }
          activeSelectedGuide != null -> {
            GuideDetailScreen(
              guide = activeSelectedGuide,
              onBack = { selectedGuide = null },
              onOpenReader = {
                selectedGuide = null
                readingGuide = activeSelectedGuide
              },
            )
          }
          showAdviceAndPrices -> {
            AdviceAndPricesHubScreen(
              dailyTips = effectiveDailyTips,
              notifications = notifications,
              prices = effectiveMarketPrices,
              isVerifiedUser = isCurrentUserVerified,
              isAdmin = isAdmin,
              isBusy = isBusy,
              userName = profile.displayName,
              userEmail = userEmail,
              isAutoDailyTipEnabled = autoDailyTipEnabled,
              isGeneratingAutoTip = isGeneratingAutoTip,
              aiTipStatusNote = aiTipStatusNote,
              isGeneratingAiPrices = isGeneratingAiPrices,
              aiPricesStatusNote = aiPricesStatusNote,
              onToggleAutoDailyTip = {},
              onGenerateAiTipNow = {},
              onRefreshAiPrices = { triggerAiMarketPricesSync(forceAdminPublish = isAdmin) },
              onMarkRead = { vm.markNotificationRead(it) },
              onMarkAllRead = { vm.markAllNotificationsRead(it) },
              onPublishDailyTip = { title, body, cropTag, photos, videos, documents, onDone ->
                vm.publishDailyTip(title, body, cropTag, photos, videos, documents, onDone)
              },
              onDeleteDailyTip = { vm.deleteDailyTip(it) },
              onOpenMembersDirectory = {
                showAdviceAndPrices = false
                currentTab = MainTab.MEMBERS
              },
              onBack = { showAdviceAndPrices = false },
            )
          }
          showDavagroResources -> {
            DavagroResourcesScreen(onBack = { showDavagroResources = false })
          }
          showLibrary -> {
            val guideById = remember(vm.allGuides) { vm.allGuides.associateBy { it.id } }
            val validatedIds = remember(orders) {
              orders.filter { it.status == "validated" }.map { it.guideId }.toSet()
            }
            val libraryGuides = remember(guideById, validatedIds, isAdmin) {
              val validatedGuides = if (isAdmin) {
                vm.allGuides
              } else {
                validatedIds.mapNotNull { guideById[it] }
              }
              (IvorianSeedData.freeTechnicalSheets + validatedGuides).distinctBy { it.id }
            }
            LibraryScreen(
              offlineGuides = libraryGuides,
              orders = orders,
              readingProgress = readingProgress,
              onOpenReader = { readingGuide = it },
              onDownloadGuide = handleDownloadGuide,
              onBrowseMarketplace = {
                showLibrary = false
                currentTab = MainTab.GUIDES
              },
              onCancelPendingOrder = vm::cancelPendingOrder,
              onBack = { showLibrary = false },
            )
          }
          showAiAssistant -> {
            val aiRemaining = if (isCurrentUserVerified) Int.MAX_VALUE else remainingFreeDiagnostics(profile)
            AgroAiScreen(
              messages = aiMessages,
              status = aiStatus,
              onSendMessage = agroAiVm::sendMessage,
              onRetryImage = agroAiVm::retryImageForMessage,
              onGenerateImage = agroAiVm::generateIllustrationForMessage,
              onClearError = agroAiVm::clearError,
              onResetConversation = agroAiVm::resetConversation,
              onBack = { showAiAssistant = false },
              isVerifiedUser = isCurrentUserVerified,
              remainingDiagnostics = aiRemaining,
              onRecordDiagnostic = { vm.recordAiDiagnostic(profile) },
              onLimitReached = { verificationModalReason = VerificationLimitReason.AI_DIAGNOSTIC },
              exportingPdfMessageId = exportingPdfMessageId,
              onDownloadAnswerPdf = { message: AgroChatMessage ->
                if (exportingPdfMessageId == null) {
                  scope.launch {
                    exportingPdfMessageId = message.id
                    val res = downloadExpertAnswerPdf(context, message)
                    exportingPdfMessageId = null
                    res.fold(
                      onSuccess = { dl -> downloadedPdfDialog = dl },
                      onFailure = { err ->
                        downloadErrorDialog = err.message ?: "Impossible de créer le PDF pour le moment."
                      },
                    )
                  }
                }
              },
            )
          }
          showCalculators -> {
            CalculatorsScreen(onBack = { showCalculators = false })
          }
          showAdminConsole -> {
            AdminConsoleScreen(
              isAdmin = isAdmin,
              currentAdminId = currentUserId,
              adminVm = adminVm,
              allUsers = allUsersAdmin,
              bannedUsers = bannedUsersAdmin,
              reports = postReportsAdmin,
              ads = allCommunityAds,
              posts = feedPosts.filterNot { it.id.startsWith("seed_") },
              onVerifyUser = vm::setUserVerified,
              onSuspendUser = vm::banUser,
              onReactivateUser = vm::unbanUser,
              onDeleteUser = vm::deleteUserAsAdmin,
              onDismissReport = vm::dismissPostReport,
              onDeleteReportedPost = vm::deleteReportedPost,
              onUpdateAd = { ad, active ->
                vm.updateSponsoredAd(
                  existingAd = ad,
                  title = ad.title,
                  description = ad.description,
                  priceFcfa = ad.priceFcfa,
                  sellerName = ad.sellerName,
                  location = ad.location,
                  whatsappNumber = ad.whatsappNumber,
                  photoData = ad.photoData,
                  cropTag = ad.cropTag,
                  durationDays = ad.durationDays.toInt(),
                  active = active,
                  restartTimer = false,
                )
              },
              onDeleteAd = vm::deleteSponsoredAd,
              isAutoAiPricesEnabled = autoAiPricesEnabled,
              isGeneratingAiPrices = isGeneratingAiPrices,
              aiPricesStatusNote = aiPricesStatusNote,
              onToggleAutoAiPrices = { enabled ->
                autoAiPricesEnabled = enabled
                MarketPricesAiAutoPublisher.setAutoEnabled(context, enabled)
              },
              onGenerateAiPricesNow = { triggerAiMarketPricesSync(forceAdminPublish = true) },
              onBack = { showAdminConsole = false },
            )
          }
          showGpsParcels -> {
            if (isCurrentUserVerified) {
              GpsParcelsScreen(
                parcels = farmParcels,
                defaultCityHint = profile.effectiveCity(),
                onSaveParcel = farmVm::saveParcel,
                onDeleteParcel = farmVm::deleteParcel,
                onOpenWeather = {
                  showGpsParcels = false
                  currentTab = MainTab.WEATHER
                },
                onBack = { showGpsParcels = false },
              )
            } else {
              VerifiedOnlyGateScreen(
                serviceName = "Cartographie & Parcelles GPS",
                serviceDescription = "La délimitation GPS, le calcul exact de superficie, la rotation des cultures et l'estimation des intrants sont réservés uniquement aux membres vérifiés AgriCI.",
                serviceIcon = Icons.Rounded.Map,
                userName = profile.displayName,
                userEmail = userEmail,
                previewContent = {
                  Text(
                    text = "• Délimitation GPS des parcelles et superficie exacte (ha / m²)\n• Calcul automatique des besoins en semences, engrais, eau et phyto\n• Historique de rotation culturale personnalisé",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                },
                onBack = { showGpsParcels = false },
              )
            }
          }
          showFinance -> {
            if (isCurrentUserVerified) {
              FarmFinanceScreen(
                entries = financeEntries,
                parcels = farmParcels,
                onSaveEntry = farmVm::saveFinanceEntry,
                onDeleteEntry = farmVm::deleteFinanceEntry,
                onExportCsv = farmVm::exportFinanceCsv,
                onBack = { showFinance = false },
              )
            } else {
              VerifiedOnlyGateScreen(
                serviceName = "Gestion financière & Comptabilité",
                serviceDescription = "Le suivi des dépenses, des revenus et la rentabilité réelle par parcelle ou cycle sont réservés uniquement aux membres vérifiés AgriCI.",
                serviceIcon = Icons.Rounded.AccountBalanceWallet,
                userName = profile.displayName,
                userEmail = userEmail,
                previewContent = {
                  Text(
                    text = "• Journal des dépenses (intrants, main-d'œuvre, semences) et ventes\n• Bilan de rentabilité nette par parcelle en FCFA\n• Export comptable CSV en un clic",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                },
                onBack = { showFinance = false },
              )
            }
          }
          showTraceability -> {
            if (isCurrentUserVerified) {
              TraceabilityScreen(
                logs = traceabilityLogs,
                parcels = farmParcels,
                defaultOperatorName = profile.displayName,
                onSaveLog = farmVm::saveTraceabilityLog,
                onDeleteLog = farmVm::deleteTraceabilityLog,
                onExportCsv = farmVm::exportTraceabilityCsv,
                onBack = { showTraceability = false },
              )
            } else {
              VerifiedOnlyGateScreen(
                serviceName = "Traçabilité & Calendrier cultural",
                serviceDescription = "Le calendrier cultural personnalisé et le journal de pratiques certifiable pour l'export sont réservés uniquement aux membres vérifiés AgriCI.",
                serviceIcon = Icons.Rounded.VerifiedUser,
                userName = profile.displayName,
                userEmail = userEmail,
                previewContent = {
                  Text(
                    text = "• Rappels personnalisés des tâches clés selon la culture et la date de semis\n• Registre de traçabilité conforme à l'exportation et aux certifications\n• Export CSV complet des interventions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                },
                onBack = { showTraceability = false },
              )
            }
          }
          showExperts -> {
            if (isCurrentUserVerified) {
              ExpertNetworkScreen(
                currentUserId = currentUserId,
                currentUserName = profile.displayName,
                isAdmin = isAdmin,
                ownSubscription = ownExpertSub,
                allSubscriptionsAdmin = allExpertSubsAdmin,
                posts = expertPosts,
                observeComments = farmVm::observeExpertComments,
                onSubmitSubscription = farmVm::submitExpertSubscription,
                onAdminReviewSub = farmVm::adminReviewSubscription,
                onPublishPost = { authorName, specialty, postType, title, body, cropTag, region, onDone ->
                  farmVm.publishExpertPost(
                    authorName = authorName,
                    authorSpecialty = specialty,
                    postType = postType,
                    title = title,
                    body = body,
                    cropTag = cropTag,
                    region = region,
                    photoData = "",
                    onDone = onDone,
                  )
                },
                onToggleLike = farmVm::toggleExpertPostLike,
                onDeletePost = farmVm::deleteExpertPost,
                onAddComment = { postId, isExpertAuthor, text, onDone ->
                  farmVm.addExpertComment(
                    postId = postId,
                    authorName = profile.displayName,
                    isExpertAuthor = isExpertAuthor,
                    text = text,
                    onDone = onDone,
                  )
                },
                onNotify = farmVm::emitMessage,
                onBack = { showExperts = false },
              )
            } else {
              VerifiedOnlyGateScreen(
                serviceName = "Espace Experts",
                serviceDescription = "Le réseau de conseil, les alertes épidémies, les diagnostics et le suivi des agronomes sont réservés uniquement aux membres vérifiés AgriCI.",
                serviceIcon = Icons.Rounded.School,
                userName = profile.displayName,
                userEmail = userEmail,
                previewContent = {
                  Text(
                    text = "• Alertes phytosanitaires et bulletins d'agronomes vérifiés\n• Diagnostics et réponses commentées sur vos parcelles",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                },
                onBack = { showExperts = false },
              )
            }
          }
          showProducerSpace -> {
            ProducerSpaceScreen(
              profile = profile,
              isVerified = isCurrentUserVerified,
              stocks = producerStocks,
              pendingOfflineCount = pendingOfflineStocks.size,
              parcels = farmParcels,
              traceabilityLogs = traceabilityLogs,
              onSaveStock = workflowVm::saveProducerStock,
              onSyncOffline = workflowVm::syncOfflineStocks,
              onDeleteStock = workflowVm::deleteProducerStock,
              onOpenGpsParcels = { showProducerSpace = false; showGpsParcels = true },
              onOpenTraceability = { showProducerSpace = false; showTraceability = true },
              onBack = { showProducerSpace = false },
              userEmail = userEmail,
              inputOffers = inputCatalogOffers,
              onOpenMarketPrices = { showProducerSpace = false; showAdviceAndPrices = true },
              onOpenWeather = { showProducerSpace = false; currentTab = MainTab.WEATHER },
            )
          }
          showBuyerSpace -> {
            BuyerSpaceScreen(
              profile = profile,
              isVerified = isCurrentUserVerified,
              orderCalls = buyerOrderCalls,
              producerStocks = producerStocks,
              publicMembers = publicMembers,
              allReviews = userReviews,
              onSaveOrderCall = workflowVm::saveBuyerOrderCall,
              onDeleteOrderCall = workflowVm::deleteBuyerOrderCall,
              onOpenReviews = { uid, name, verified -> reviewTarget = Triple(uid, name, verified) },
              onBack = { showBuyerSpace = false },
              userEmail = userEmail,
            )
          }
          showSupplierSpace -> {
            SupplierSpaceScreen(
              profile = profile,
              isVerified = isCurrentUserVerified,
              offers = inputCatalogOffers,
              onSaveOffer = workflowVm::saveInputOffer,
              onDeleteOffer = workflowVm::deleteInputOffer,
              onBack = { showSupplierSpace = false },
              userEmail = userEmail,
            )
          }
          showAdvisorSpace -> {
            AdvisorSpaceScreen(
              profile = profile,
              isVerified = isCurrentUserVerified,
              diagnostics = agroDiagnostics,
              parcels = farmParcels,
              onCreateDiagnostic = workflowVm::createDiagnosticRequest,
              onReplyDiagnostic = { diagId, status, text, cost, gain, neutral, onDone ->
                workflowVm.replyToDiagnostic(
                  diagId = diagId,
                  advisorName = profile.displayName,
                  status = status,
                  diagnosisText = text,
                  solutionCostFcfa = cost,
                  expectedGainLabel = gain,
                  neutralAdvice = neutral,
                  onDone = onDone,
                )
              },
              onDeleteDiagnostic = workflowVm::deleteDiagnostic,
              onOpenWeather = { showAdvisorSpace = false; currentTab = MainTab.WEATHER },
              onBack = { showAdvisorSpace = false },
              publicMembers = publicMembers,
              userEmail = userEmail,
              onOpenForum = { showAdvisorSpace = false; currentTab = MainTab.FEED },
            )
          }
          else -> {
            val unreadCount = notifications.count { !it.readState && it.type != "daily_tip" }
            val dailyTip = effectiveDailyTips.firstOrNull()
            val myPosts = feedPosts.filter { it.authorId == currentUserId }
            val pendingOrdersCount = orders.count { it.status == "pending_validation" }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
              val useNavRail = maxWidth >= 840.dp

              Scaffold(
                containerColor = WarmWhiteBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                  if (!useNavRail) {
                    NavigationBar(
                      containerColor = MaterialTheme.colorScheme.surface,
                      tonalElevation = 3.dp,
                    ) {
                      MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                          selected = selected,
                          onClick = {
                            currentTab = tab
                            if (tab == MainTab.FEED) vm.refreshFeed()
                          },
                          icon = {
                            Icon(
                              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                              contentDescription = tab.label,
                            )
                          },
                          label = {
                            Text(
                              text = tab.label,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                            )
                          },
                          colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ForestGreen,
                            selectedTextColor = ForestGreen,
                            indicatorColor = SageContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          ),
                          modifier = Modifier.testTag(tab.routeTag),
                        )
                      }
                    }
                  }
                },
              ) { innerPadding ->
                Row(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                ) {
                  if (useNavRail) {
                    NavigationRail(
                      containerColor = MaterialTheme.colorScheme.surface,
                      modifier = Modifier
                        .fillMaxHeight()
                        .width(96.dp),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                      ) {
                        MainTab.entries.forEach { tab ->
                          val selected = currentTab == tab
                          NavigationRailItem(
                            selected = selected,
                            onClick = {
                              currentTab = tab
                              if (tab == MainTab.FEED) vm.refreshFeed()
                            },
                            icon = {
                              Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                              )
                            },
                            label = {
                              Text(
                                text = tab.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                              )
                            },
                            colors = NavigationRailItemDefaults.colors(
                              selectedIconColor = ForestGreen,
                              selectedTextColor = ForestGreen,
                              indicatorColor = SageContainer,
                            ),
                            modifier = Modifier.testTag(tab.routeTag),
                          )
                        }
                      }
                    }
                  }

                  val roleDashboardData = remember(
                    profile.role,
                    isCurrentUserVerified,
                    profile.cityCommune,
                    profile.crops,
                    effectiveMarketPrices,
                    farmParcels,
                    financeEntries,
                    traceabilityLogs,
                    expertPosts,
                    effectiveDailyTips,
                    b2bListings,
                    publicMembers.size,
                    verifiedUserIds.size,
                    userReviews,
                    vm.allGuides.size,
                    producerStocks,
                    buyerOrderCalls,
                    inputCatalogOffers,
                    agroDiagnostics,
                  ) {
                    RoleDashboardData(
                      userRole = profile.role,
                      isVerified = isCurrentUserVerified,
                      userCity = profile.effectiveCity(),
                      userCrops = profile.crops,
                      marketPrices = effectiveMarketPrices,
                      parcels = farmParcels,
                      financeEntries = financeEntries,
                      traceabilityLogs = traceabilityLogs,
                      expertPosts = expertPosts,
                      dailyTips = effectiveDailyTips,
                      b2bListings = b2bListings,
                      publicMembersCount = publicMembers.size,
                      verifiedMembersCount = verifiedUserIds.size,
                      reviews = userReviews,
                      guidesCount = vm.allGuides.size,
                      stocksCount = producerStocks.size,
                      flashSalesCount = producerStocks.count { it.flashSale && it.status == "disponible" },
                      orderCallsCount = buyerOrderCalls.count { it.status == "ouvert" },
                      inputOffersCount = inputCatalogOffers.size,
                      openDiagnosticsCount = agroDiagnostics.count { it.status != "resolu" },
                    )
                  }
                  val roleDashboardActions = remember {
                    RoleDashboardActions(
                      onOpenAdviceAndPrices = { showAdviceAndPrices = true },
                      onOpenGpsParcels = { showGpsParcels = true },
                      onOpenFinance = { showFinance = true },
                      onOpenTraceability = { showTraceability = true },
                      onOpenExperts = { showExperts = true },
                      onOpenWeather = { currentTab = MainTab.WEATHER },
                      onOpenMembers = { currentTab = MainTab.MEMBERS },
                      onOpenCalculators = { showCalculators = true },
                      onOpenGuides = { currentTab = MainTab.GUIDES },
                      onOpenProducerSpace = { showProducerSpace = true },
                      onOpenBuyerSpace = { showBuyerSpace = true },
                      onOpenSupplierSpace = { showSupplierSpace = true },
                      onOpenAdvisorSpace = { showAdvisorSpace = true },
                    )
                  }

                  Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                      MainTab.FEED -> FeedScreen(
                        currentUserId = currentUserId,
                        profile = profile,
                        posts = feedPosts,
                        seedLikesMap = seedLikesMap,
                        searchQuery = feedSearch,
                        selectedCategory = feedCategory,
                        selectedCity = feedCity,
                        unreadCount = unreadCount,
                        dailyTip = dailyTip,
                        isBusy = isBusy,
                        isCurrentUserVerified = isCurrentUserVerified,
                        isFeedRefreshing = isFeedRefreshing,
                        todayPostCount = todayPostCount,
                        todayCommentCount = todayCommentCount,
                        maxFreePostsPerDay = IvorianConstants.MAX_FREE_PRODUCER_POSTS_PER_DAY,
                        maxFreeCommentsPerDay = IvorianConstants.MAX_FREE_PRODUCER_COMMENTS_PER_DAY,
                        isNonVerifiedProducer = !isAdmin && !isCurrentUserVerified,
                        onRequestVerification = { verificationModalReason = VerificationLimitReason.PROFILE_REQUEST },
                        scrollToTopEvents = vm.feedScrollToTopEvents,
                        roleDashboardSlot = null,
                        topActiveMembers = topActiveMembers,
                        memberStarsMap = memberStarsMap,
                        sponsoredAds = activeSponsoredAds,
                        marketPrices = effectiveMarketPrices,
                        isAdmin = isAdmin,
                        onSearchChange = vm::setFeedSearch,
                        onCategoryChange = vm::setFeedCategory,
                        onCityChange = vm::setFeedCity,
                        onOpenAlerts = { showAdviceAndPrices = true },
                        onOpenAiAssistant = { showAiAssistant = true },
                        onOpenCalculators = { showCalculators = true },
                        onOpenMarketPrices = { showAdviceAndPrices = true },
                        onCreatePost = { tag, content, img, photos, videos, location, whatsapp ->
                          vm.createPost(profile, tag, content, img, photos, videos, location, whatsapp)
                        },
                        onRepostPost = { post, note, onDone ->
                          vm.repostToFeed(post, profile, note, onDone)
                        },
                        onUpdatePost = vm::updatePost,
                        onToggleLike = vm::toggleLike,
                        onDeletePost = vm::deleteOwnPost,
                        onReportPost = { post, reason, details, onDone ->
                          vm.reportPost(post, profile, reason, details, onDone)
                        },
                        onCreateAd = vm::createSponsoredAd,
                        observeComments = vm::observeCommentsForPost,
                        onAddComment = { post, text, clear ->
                          vm.addComment(post, profile, text, clear)
                        },
                      )
                      MainTab.MEMBERS -> {
                        MarketplaceB2bAndMembersHub(
                          currentUserId = currentUserId,
                          profile = profile,
                          b2bListings = b2bListings,
                          verifiedUserIds = verifiedUserIds,
                          publicMembers = publicMembers,
                          allUsersAdmin = allUsersAdmin,
                          memberStarsMap = memberStarsMap,
                          isAdmin = isAdmin,
                          isBusy = isBusy,
                          isVerifiedUser = isCurrentUserVerified,
                          reviews = userReviews,
                          onRequestVerification = { verificationModalReason = VerificationLimitReason.MARKETPLACE_B2B },
                          onCreateB2bListing = { postKind, listingCategory, cropTag, priceFcfa, quantityLabel, location, whatsappNumber, phoneNumber, content, photoDataList ->
                            vm.createPost(
                              profile = profile,
                              cropTag = cropTag,
                              content = content,
                              imageKey = null,
                              photoDataList = photoDataList,
                              location = location,
                              whatsappNumber = whatsappNumber,
                              phoneNumber = phoneNumber,
                              postKind = postKind,
                              listingCategory = listingCategory,
                              priceFcfa = priceFcfa,
                              quantityLabel = quantityLabel,
                            )
                          },
                          onDeletePost = vm::deleteOwnPost,
                          onOpenReviews = { uid, name, verified ->
                            reviewTarget = Triple(uid, name, verified)
                          },
                        )
                      }
                      MainTab.GUIDES -> {
                        val offlineGuidesCount = remember(orders, isAdmin) {
                          val freeIds = IvorianSeedData.freeTechnicalSheets.map { it.id }
                          val extraIds = if (isAdmin) {
                            vm.allGuides.map { it.id }
                          } else {
                            orders.filter { it.status == "validated" }.map { it.guideId }
                          }
                          (freeIds + extraIds).distinct().size
                        }
                        GuidesMarketplaceScreen(
                          freeSheets = IvorianSeedData.freeTechnicalSheets,
                          showcaseManuals = IvorianSeedData.davagroShowcaseManuals,
                          guides = filteredGuides,
                          searchQuery = guidesSearch,
                          selectedCategory = guidesCategory,
                          offlineGuidesCount = offlineGuidesCount,
                          onSearchChange = vm::setGuidesSearch,
                          onCategoryChange = vm::setGuidesCategory,
                          onReadFreeSheet = { readingGuide = it },
                          onSelectGuide = { selectedGuide = it },
                          onOpenLibrary = { showLibrary = true },
                          onOpenDavagroResources = { showDavagroResources = true },
                        )
                      }
                      MainTab.WEATHER -> {
                        WeatherScreen(
                          defaultLocationHint = profile.effectiveCity(),
                          isAdmin = isAdmin,
                          userCrops = profile.crops,
                          isVerifiedUser = isCurrentUserVerified,
                          onRequestVerification = { verificationModalReason = VerificationLimitReason.WEATHER_FORECAST },
                        )
                      }
                      MainTab.PROFILE -> {
                        val validatedIds = remember(orders) {
                          orders.filter { it.status == "validated" }.map { it.guideId }.toSet()
                        }
                        val totalAccessibleGuides = remember(validatedIds, isAdmin) {
                          val freeIds = IvorianSeedData.freeTechnicalSheets.map { it.id }
                          val extraIds = if (isAdmin) vm.allGuides.map { it.id } else validatedIds
                          (freeIds + extraIds).distinct().size
                        }
                        ProfileScreen(
                          profile = profile,
                          myPosts = myPosts,
                          offlineGuidesCount = totalAccessibleGuides,
                          pendingOrdersCount = pendingOrdersCount,
                          notificationsEnabled = profile.notificationsEnabled && notifEnabledLocal,
                          isBusy = isBusy,
                          memberStars = memberStarsMap[currentUserId],
                          isAdmin = isAdmin,
                          isVerifiedMember = isCurrentUserVerified,
                          onVerificationExpired = {
                            vm.autoExpireVerificationIfNeeded(profile, System.currentTimeMillis())
                          },
                          userEmail = userEmail,
                          mySupportTickets = mySupportTickets,
                          myNotifications = notifications,
                          allUsersAdmin = allUsersAdmin,
                          bannedUsersAdmin = bannedUsersAdmin,
                          postReportsAdmin = postReportsAdmin,
                          pendingReferralsAdmin = pendingReferralsAdmin,
                          allAdsAdmin = allCommunityAds,
                          totalPostsCount = feedPosts.count { !it.id.startsWith("seed_") },
                          onToggleNotifications = vm::setNotificationsEnabled,
                          onUpdateProfile = { name, gender, city, wa, phone, photo, role, crops, bio ->
                            vm.updateProfile(profile, name, gender, city, wa, phone, photo, role, crops, bio)
                          },
                          onUpdateVisibility = { visible, showCity, showWa, showPhone ->
                            vm.updateVisibilitySettings(profile, visible, showCity, showWa, showPhone)
                          },
                          onBanUser = vm::banUser,
                          onUnbanUser = vm::unbanUser,
                          onDeleteUser = vm::deleteUserAsAdmin,
                          onToggleUserVerified = vm::setUserVerified,
                          onDismissReport = vm::dismissPostReport,
                          onDeleteReportedPost = vm::deleteReportedPost,
                          onEnsureReferralCode = vm::ensureReferralCode,
                          onSubmitReferralCode = { code -> vm.submitReferralCode(profile, code) },
                          onReviewReferral = vm::reviewReferral,
                          onCreateAd = vm::createSponsoredAd,
                          onUpdateAd = vm::updateSponsoredAd,
                          onDeleteAd = vm::deleteSponsoredAd,
                          onDeletePost = vm::deleteOwnPost,
                          onUpdatePost = vm::updatePost,
                          onOpenLibrary = { showLibrary = true },
                          onOpenDavagroResources = { showDavagroResources = true },
                          onOpenAdminConsole = { showAdminConsole = true },
                          onOpenSupportDialog = { showSupportDialog = true },
                          onSwitchRoleSpace = { targetRole -> vm.switchActiveRoleSpace(profile, targetRole) },
                          onUpdateRoleSpaces = { roles, activeRole -> vm.updateRoleSpaces(profile, roles, activeRole) },
                          roleDashboardSlot = {
                            RoleDashboardSection(
                              data = roleDashboardData,
                              actions = roleDashboardActions,
                              modifier = Modifier.padding(horizontal = 16.dp),
                            )
                          },
                          onSignOut = { signOutFromApp(credentialManager, scope) },
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
        if (showSupportDialog) {
          MemberSupportDialog(
            defaultCrop = profile.crops.firstOrNull().orEmpty(),
            onSubmit = { subject, message, cropTag, photoData, onDone ->
              adminVm.submitSupportTicket(
                userName = profile.displayName,
                subject = subject,
                message = message,
                cropTag = cropTag,
                photoData = photoData,
                onDone = {
                  onDone()
                  vm.emitMessage("Question envoyée à l'assistance AgriCI.")
                },
              )
            },
            onDismiss = { showSupportDialog = false },
          )
        }
        val activeReview = reviewTarget
        if (activeReview != null && isCurrentUserVerified) {
          TrustReviewsSheet(
            targetUserId = activeReview.first,
            targetUserName = activeReview.second,
            targetIsVerified = activeReview.third,
            currentUserId = currentUserId,
            isAdmin = isAdmin,
            allReviews = userReviews,
            onSubmitReview = { contextType, rating, comment, onDone ->
              farmVm.submitReview(
                reviewerName = profile.displayName,
                targetUserId = activeReview.first,
                targetUserName = activeReview.second,
                contextType = contextType,
                rating = rating,
                comment = comment,
                onDone = onDone,
              )
            },
            onDeleteReview = farmVm::deleteReview,
            onDismiss = { reviewTarget = null },
          )
        }
        val activeVerificationReason = verificationModalReason
        if (activeVerificationReason != null) {
          VerificationRequiredModal(
            reason = activeVerificationReason,
            fullName = profile.displayName,
            role = profile.role,
            email = userEmail,
            city = profile.effectiveCity(),
            onDismiss = { verificationModalReason = null },
          )
        }
      }
    }
  }

  val dlResult = downloadedPdfDialog
  if (dlResult != null) {
    AlertDialog(
      onDismissRequest = { downloadedPdfDialog = null },
      title = {
        Text(
          text = "Guide PDF téléchargé",
          color = ForestGreen,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = if (dlResult.savedToPublicDownloads) {
            "Le fichier a été enregistré gratuitement dans :\nTéléchargements/AgriCI/${dlResult.fileName}"
          } else {
            "Le fichier « ${dlResult.fileName} » est prêt à être ouvert."
          },
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            downloadedPdfDialog = null
            openDownloadedPdf(context, dlResult.contentUri)
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.testTag("download_dialog_open_button"),
        ) {
          Text("Ouvrir le PDF")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { downloadedPdfDialog = null },
          modifier = Modifier.testTag("download_dialog_close_button"),
        ) {
          Text("Fermer")
        }
      },
    )
  }

  val dlError = downloadErrorDialog
  if (dlError != null) {
    AlertDialog(
      onDismissRequest = { downloadErrorDialog = null },
      title = {
        Text(
          text = "Téléchargement",
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text = dlError,
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(
          onClick = { downloadErrorDialog = null },
          modifier = Modifier.testTag("download_error_close_button"),
        ) {
          Text("Fermer")
        }
      },
    )
  }
}

@Composable
private fun BannedAccountScreen(
  onSignOut: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)),
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(AlertRed.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Block,
            contentDescription = stringResource(R.string.banned_screen_title),
            tint = AlertRed,
            modifier = Modifier.size(34.dp),
          )
        }
        Text(
          text = stringResource(R.string.banned_screen_title),
          style = MaterialTheme.typography.headlineSmall,
          color = AlertRed,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.banned_screen_body),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
          onClick = onSignOut,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("banned_sign_out_button"),
        ) {
          Text(
            text = stringResource(R.string.profile_sign_out),
            color = AlertRed,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
