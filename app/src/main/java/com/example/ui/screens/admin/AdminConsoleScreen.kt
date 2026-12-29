package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.admin.AdminPasscodeHasher
import com.example.admin.AdminSection
import com.example.admin.AdminViewModel
import com.example.data.model.BannedUser
import com.example.data.model.CommunityPost
import com.example.data.model.PostReport
import com.example.data.model.SponsoredAd
import com.example.data.model.UserProfile
import com.example.ui.screens.AdminWeatherThresholdsSheet
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.WarmWhiteBg
import com.example.weather.AgroWeatherThresholds
import com.example.weather.WeatherPreferencesStore

private fun iconForSection(section: AdminSection): ImageVector = when (section) {
  AdminSection.HOME -> Icons.Rounded.Dashboard
  AdminSection.USERS -> Icons.Rounded.Group
  AdminSection.CONTENTS -> Icons.Rounded.LibraryBooks
  AdminSection.PRICES -> Icons.Rounded.PriceChange
  AdminSection.ADS -> Icons.Rounded.Campaign
  AdminSection.SUPPORT -> Icons.Rounded.SupportAgent
  AdminSection.WEATHER -> Icons.Rounded.WbSunny
  AdminSection.NOTIFICATIONS -> Icons.Rounded.Notifications
  AdminSection.SHOP -> Icons.Rounded.Storefront
  AdminSection.STATS -> Icons.Rounded.Assessment
  AdminSection.SETTINGS -> Icons.Rounded.Settings
  AdminSection.AUDIT_LOG -> Icons.Rounded.History
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
  isAdmin: Boolean,
  currentAdminId: String,
  adminVm: AdminViewModel,
  allUsers: List<UserProfile>,
  bannedUsers: List<BannedUser>,
  reports: List<PostReport>,
  ads: List<SponsoredAd>,
  posts: List<CommunityPost>,
  onVerifyUser: (UserProfile, Boolean, Long) -> Unit,
  onSuspendUser: (UserProfile, String) -> Unit,
  onReactivateUser: (String) -> Unit,
  onDeleteUser: (String) -> Unit,
  onDismissReport: (String) -> Unit,
  onDeleteReportedPost: (String, String) -> Unit,
  onUpdateAd: (SponsoredAd, Boolean) -> Unit,
  onDeleteAd: (String) -> Unit,
  isAutoAiPricesEnabled: Boolean = true,
  isGeneratingAiPrices: Boolean = false,
  aiPricesStatusNote: String? = null,
  onToggleAutoAiPrices: (Boolean) -> Unit = {},
  onGenerateAiPricesNow: () -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  // Strict hard gate: ordinary users ALWAYS receive Access Denied
  if (!isAdmin) {
    AdminDeniedScreen(onBack = onBack)
    return
  }

  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(adminVm) {
    adminVm.messages.collect { snackbarHostState.showSnackbar(it) }
  }

  val settings by adminVm.settings.collectAsStateWithLifecycle()
  val contents by adminVm.contents.collectAsStateWithLifecycle()
  val prices by adminVm.marketPrices.collectAsStateWithLifecycle()
  val anomalies by adminVm.priceAnomalies.collectAsStateWithLifecycle()
  val tickets by adminVm.supportTickets.collectAsStateWithLifecycle()
  val notifications by adminVm.scheduledNotifications.collectAsStateWithLifecycle()
  val manuals by adminVm.shopManuals.collectAsStateWithLifecycle()
  val allOrders by adminVm.allOrders.collectAsStateWithLifecycle()
  val backups by adminVm.backups.collectAsStateWithLifecycle()
  val auditLogs by adminVm.auditLogs.collectAsStateWithLifecycle()

  // Optional secondary PBKDF2 console lock (only when configured by admin)
  var isUnlocked by remember { mutableStateOf(false) }
  var unlockError by remember { mutableStateOf<String?>(null) }
  val hasSecondaryLock = settings.adminPasscodeHash.isNotBlank() && settings.adminPasscodeSalt.isNotBlank()
  if (hasSecondaryLock && !isUnlocked) {
    AdminPasscodeUnlockScreen(
      errorText = unlockError,
      onVerify = { input ->
        val ok = AdminPasscodeHasher.verify(input, settings.adminPasscodeSalt, settings.adminPasscodeHash)
        if (ok) {
          isUnlocked = true
          unlockError = null
        } else {
          unlockError = "Mot de passe secondaire incorrect."
        }
      },
      onBack = onBack,
    )
    return
  }

  var activeSection by remember { mutableStateOf(AdminSection.HOME) }
  var showWeatherThresholds by remember { mutableStateOf(false) }
  var weatherThresholds by remember { mutableStateOf(WeatherPreferencesStore.loadThresholds(context)) }

  Scaffold(
    containerColor = WarmWhiteBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ForestGreen)
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Console Admin • ${activeSection.label}",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_console_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour", tint = ForestGreen)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      val isWide = maxWidth >= 840.dp

      Row(modifier = Modifier.fillMaxSize()) {
        if (isWide) {
          // Tablet / Desktop sidebar navigation
          Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .width(220.dp)
              .fillMaxHeight(),
          ) {
            Column(
              modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              AdminSection.entries.forEach { section ->
                val selected = activeSection == section
                Surface(
                  onClick = { activeSection = section },
                  color = if (selected) SageContainer else Color.Transparent,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(section.routeKey),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      iconForSection(section),
                      contentDescription = null,
                      tint = if (selected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                      text = section.label,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color = if (selected) ForestGreen else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (!isWide) {
            // Compact phone horizontal navigation bar covering all 12 modules
            LazyRow(
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface),
            ) {
              items(AdminSection.entries, key = { it.name }) { section ->
                val selected = activeSection == section
                FilterChip(
                  selected = selected,
                  onClick = { activeSection = section },
                  leadingIcon = {
                    Icon(iconForSection(section), contentDescription = null, modifier = Modifier.size(16.dp))
                  },
                  label = { Text(section.label, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ForestGreen,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                  ),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(section.routeKey),
                )
              }
            }
          }

          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = activeSection.name) {
              when (activeSection) {
                AdminSection.HOME -> AdminHomeSection(
                  allUsers = allUsers,
                  orders = allOrders,
                  tickets = tickets,
                  reports = reports,
                  onNavigate = { activeSection = it },
                )
                AdminSection.USERS -> AdminUsersSection(
                  allUsers = allUsers,
                  bannedUsers = bannedUsers,
                  currentAdminId = currentAdminId,
                  onVerifyUser = { user, verified, days ->
                    onVerifyUser(user, verified, days)
                    adminVm.logExternalAdminAction(
                      if (verified) "verify_user" else "unverify_user",
                      "user",
                      user.userId,
                      if (verified) "Vérification accordée à ${user.displayName} ($days j)." else "Vérification retirée pour ${user.displayName}.",
                    )
                  },
                  onSuspendUser = { user, reason ->
                    onSuspendUser(user, reason)
                    adminVm.logExternalAdminAction("suspend_user", "user", user.userId, "Suspension de ${user.displayName} : $reason")
                  },
                  onReactivateUser = { uid ->
                    onReactivateUser(uid)
                    adminVm.logExternalAdminAction("reactivate_user", "user", uid, "Compte réactivé ($uid).")
                  },
                  onDeleteUser = { uid ->
                    onDeleteUser(uid)
                    adminVm.logExternalAdminAction("delete_user", "user", uid, "Suppression sur demande ($uid).")
                  },
                )
                AdminSection.CONTENTS -> AdminContentsSection(
                  contents = contents,
                  onSaveContent = adminVm::saveContent,
                  onDeleteContent = adminVm::deleteContent,
                )
                AdminSection.PRICES -> AdminPricesSection(
                  prices = prices,
                  anomalies = anomalies,
                  onSavePrice = adminVm::saveMarketPrice,
                  onImportCsv = adminVm::importPricesCsv,
                  onDeletePrice = adminVm::deleteMarketPrice,
                  isAutoAiPricesEnabled = isAutoAiPricesEnabled,
                  isGeneratingAiPrices = isGeneratingAiPrices,
                  aiPricesStatusNote = aiPricesStatusNote,
                  onToggleAutoAiPrices = onToggleAutoAiPrices,
                  onGenerateAiPricesNow = onGenerateAiPricesNow,
                )
                AdminSection.ADS -> AdminAdsAndReportsSection(
                  ads = ads,
                  reports = reports,
                  onSetAdActive = { ad, active, reason ->
                    onUpdateAd(ad, active)
                    adminVm.logExternalAdminAction(
                      if (active) "approve_ad" else "hide_ad",
                      "ad",
                      ad.id,
                      "${if (active) "Validation" else "Refus/masquage"} de l'annonce « ${ad.title} » : $reason",
                    )
                  },
                  onDeleteAd = { adId ->
                    onDeleteAd(adId)
                    adminVm.logExternalAdminAction("delete_ad", "ad", adId, "Annonce supprimée ($adId).")
                  },
                  onDismissReport = { reportId ->
                    onDismissReport(reportId)
                    adminVm.logExternalAdminAction("dismiss_report", "report", reportId, "Signalement classé sans suite.")
                  },
                  onDeleteReportedPost = { postId, reportId ->
                    onDeleteReportedPost(postId, reportId)
                    adminVm.logExternalAdminAction("delete_reported_post", "post", postId, "Publication signalée supprimée (signalement $reportId).")
                  },
                )
                AdminSection.SUPPORT -> AdminSupportSection(
                  tickets = tickets,
                  onReplyTicket = adminVm::replySupportTicket,
                )
                AdminSection.WEATHER -> AdminWeatherSection(
                  weatherSourceStatus = settings.weatherSourceStatus,
                  onOpenThresholdsEditor = {
                    weatherThresholds = WeatherPreferencesStore.loadThresholds(context)
                    showWeatherThresholds = true
                  },
                )
                AdminSection.NOTIFICATIONS -> AdminNotificationsSection(
                  notifications = notifications,
                  onSchedule = adminVm::scheduleNotification,
                  onUpdateStatus = adminVm::markNotificationStatus,
                )
                AdminSection.SHOP -> AdminShopSection(
                  manuals = manuals,
                  orders = allOrders,
                  onSaveManual = adminVm::saveShopManual,
                  onUpdateOrder = adminVm::updateOrderStatus,
                )
                AdminSection.STATS -> AdminStatsSection(
                  allUsers = allUsers,
                  posts = posts,
                  orders = allOrders,
                  onExportMessage = { msg ->
                    adminVm.logExternalAdminAction("export_stats_csv", "stats", "csv", msg)
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                  },
                )
                AdminSection.SETTINGS -> AdminSettingsAndBackupsSection(
                  settings = settings,
                  backups = backups,
                  onSaveSettings = adminVm::saveSettings,
                  onUpdatePasscode = adminVm::updateSecondaryPasscode,
                  onCreateBackup = adminVm::createBackup,
                  onTestBackup = { bk -> adminVm.testBackup(bk) {} },
                  onRestoreBackup = adminVm::restoreBackup,
                )
                AdminSection.AUDIT_LOG -> AdminAuditLogSection(logs = auditLogs)
              }
            }
          }
        }
      }
    }
  }

  if (showWeatherThresholds) {
    AdminWeatherThresholdsSheet(
      currentThresholds = weatherThresholds,
      onSave = { updated ->
        WeatherPreferencesStore.saveThresholds(context, updated)
        weatherThresholds = updated
        showWeatherThresholds = false
        adminVm.logExternalAdminAction(
          "update_weather_thresholds",
          "weather",
          "thresholds",
          "Seuils météo modifiés (vent trait. ${updated.maxSprayWindKmh.toInt()} km/h, pluie arrosage ${updated.skipIrrigationRainMm.toInt()} mm).",
        )
      },
      onResetDefaults = {
        val defaults = AgroWeatherThresholds()
        WeatherPreferencesStore.saveThresholds(context, defaults)
        weatherThresholds = defaults
        showWeatherThresholds = false
        adminVm.logExternalAdminAction("reset_weather_thresholds", "weather", "thresholds", "Seuils météo réinitialisés par défaut.")
      },
      onDismiss = { showWeatherThresholds = false },
    )
  }
}
