package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.notifications.DailyNotificationScheduler
import com.example.notifications.NotificationAlertHelper
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.weather.AgroDecision
import com.example.weather.AgroTask
import com.example.weather.AgroVerdict
import com.example.weather.AgroWeatherCity
import com.example.weather.AgroWeatherThresholds
import com.example.weather.DailyForecastItem
import com.example.weather.WeatherAlertItem
import com.example.weather.WeatherConditionKind
import com.example.weather.WeatherPlot
import com.example.weather.WeatherPreferencesStore
import com.example.weather.WeatherReport
import com.example.weather.WeatherRepository
import com.example.weather.buildAgroDecisions
import com.example.weather.buildOverallVerdict
import com.example.weather.buildWeatherAlerts
import com.example.weather.findMatchingIvorianCity
import com.example.weather.isForecastFreshForAdvice
import com.example.weather.resolveAgroZone
import com.example.weather.windDirectionToFrench
import com.example.weather.wmoCodeToFrenchLabel
import com.example.weather.wmoCodeToKind
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.math.roundToInt

private sealed interface WeatherUiState {
  data object Loading : WeatherUiState
  data class Success(val report: WeatherReport) : WeatherUiState
  data class Error(val message: String) : WeatherUiState
}

@Composable
fun WeatherScreen(
  defaultLocationHint: String = "",
  isAdmin: Boolean = false,
  userCrops: List<String> = emptyList(),
  isVerifiedUser: Boolean = true,
  onRequestVerification: () -> Unit = {},
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val repository = remember { WeatherRepository() }
  val initialCity = remember(defaultLocationHint) { findMatchingIvorianCity(defaultLocationHint) }
  val defaultCrop = remember(userCrops) {
    userCrops.firstOrNull { it.isNotBlank() } ?: "Cacao"
  }

  var plots by remember { mutableStateOf(WeatherPreferencesStore.loadPlots(context)) }
  var activePlotId by remember { mutableStateOf(WeatherPreferencesStore.loadActivePlotId(context)) }
  var thresholds by remember { mutableStateOf(WeatherPreferencesStore.loadThresholds(context)) }
  var alertsOptIn by remember { mutableStateOf(WeatherPreferencesStore.isAlertsEnabled(context)) }

  var selectedCity by remember { mutableStateOf<AgroWeatherCity?>(initialCity) }
  var selectedCrop by remember { mutableStateOf(defaultCrop) }
  var usingGps by remember { mutableStateOf(false) }
  var statusNote by remember { mutableStateOf<String?>(null) }

  var showCityPicker by remember { mutableStateOf(false) }
  var cityPickerForNewPlot by remember { mutableStateOf(false) }
  var pendingPlotCity by remember { mutableStateOf<AgroWeatherCity?>(null) }
  var showAddPlotDialog by remember { mutableStateOf(false) }
  var showAdminSheet by remember { mutableStateOf(false) }
  var uiState by remember { mutableStateOf<WeatherUiState>(WeatherUiState.Loading) }

  val activePlot = remember(plots, activePlotId) {
    plots.firstOrNull { it.id == activePlotId }
  }

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  fun isLocationEnabled(): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
  }

  fun maybeNotifyWeatherAlerts(report: WeatherReport) {
    if (!alertsOptIn) return
    if (!isForecastFreshForAdvice(report.fetchedAtMillis)) return
    val severe = buildWeatherAlerts(report, thresholds).firstOrNull { it.isSevere } ?: return
    val alertKey = "${report.locationName}_${severe.kind.name}_${report.daily.firstOrNull()?.dateIso.orEmpty()}"
    if (WeatherPreferencesStore.lastNotifiedAlertKey(context) == alertKey) return
    WeatherPreferencesStore.markAlertNotified(context, alertKey)
    NotificationAlertHelper.notifyWithSound(
      context = context,
      alertKey = alertKey,
      title = "${severe.title} — ${report.locationName}",
      body = severe.message,
    )
  }

  fun loadCoordinatesWeather(
    latitude: Double,
    longitude: Double,
    locationLabel: String?,
    note: String? = null,
    isGps: Boolean = false,
  ) {
    usingGps = isGps
    statusNote = note
    uiState = WeatherUiState.Loading
    scope.launch {
      val result = repository.fetchWeather(
        context = context,
        latitude = latitude,
        longitude = longitude,
        fallbackLocationName = locationLabel,
      )
      uiState = result.fold(
        onSuccess = { report ->
          maybeNotifyWeatherAlerts(report)
          WeatherUiState.Success(report)
        },
        onFailure = {
          WeatherUiState.Error(
            it.message ?: "Impossible de récupérer la météo. Vérifiez votre connexion Internet."
          )
        },
      )
    }
  }

  fun loadCityWeather(city: AgroWeatherCity, note: String? = null) {
    selectedCity = city
    activePlotId = null
    WeatherPreferencesStore.saveActivePlotId(context, null)
    loadCoordinatesWeather(
      latitude = city.latitude,
      longitude = city.longitude,
      locationLabel = "${city.name}, Côte d'Ivoire",
      note = note,
      isGps = false,
    )
  }

  fun loadPlotWeather(plot: WeatherPlot) {
    activePlotId = plot.id
    WeatherPreferencesStore.saveActivePlotId(context, plot.id)
    selectedCrop = plot.crop
    selectedCity = AgroWeatherCity(plot.cityName, plot.region, plot.latitude, plot.longitude)
    loadCoordinatesWeather(
      latitude = plot.latitude,
      longitude = plot.longitude,
      locationLabel = "${plot.name} (${plot.cityName})",
      note = null,
      isGps = false,
    )
  }

  fun loadLiveGpsOrFallback(fallbackCity: AgroWeatherCity = selectedCity ?: initialCity) {
    if (!hasLocationPermission()) {
      loadCityWeather(fallbackCity, note = "Autorisation GPS non accordée — prévisions affichées pour ${fallbackCity.name}.")
      return
    }
    if (!isLocationEnabled()) {
      loadCityWeather(fallbackCity, note = "GPS désactivé — prévisions affichées pour ${fallbackCity.name}.")
      return
    }
    activePlotId = null
    WeatherPreferencesStore.saveActivePlotId(context, null)
    usingGps = true
    statusNote = null
    uiState = WeatherUiState.Loading
    scope.launch {
      val loc = withTimeoutOrNull(7_000L) { fetchDeviceLocation(context) }
      if (loc == null) {
        loadCityWeather(fallbackCity, note = "Signal GPS indisponible — prévisions affichées pour ${fallbackCity.name}.")
        return@launch
      }
      val result = repository.fetchWeather(context, loc.latitude, loc.longitude)
      uiState = result.fold(
        onSuccess = {
          selectedCity = null
          maybeNotifyWeatherAlerts(it)
          WeatherUiState.Success(it)
        },
        onFailure = {
          WeatherUiState.Error(it.message ?: "Impossible de récupérer la météo en direct.")
        },
      )
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { results ->
    val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      loadLiveGpsOrFallback(selectedCity ?: initialCity)
    } else {
      loadCityWeather(selectedCity ?: initialCity, note = "GPS refusé. Choisissez votre ville ou ajoutez une parcelle.")
    }
  }

  LaunchedEffect(Unit) {
    val savedPlot = plots.firstOrNull { it.id == activePlotId }
    when {
      savedPlot != null -> loadPlotWeather(savedPlot)
      hasLocationPermission() && isLocationEnabled() -> loadLiveGpsOrFallback(initialCity)
      else -> loadCityWeather(initialCity)
    }
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Header Row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(ForestGreen),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.WbSunny,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = stringResource(R.string.weather_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = activePlot?.let { "${it.name} • ${it.crop}" }
                    ?: selectedCity?.name
                    ?: "Position GPS",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isAdmin) {
                IconButton(
                  onClick = { showAdminSheet = true },
                  modifier = Modifier.testTag("weather_admin_settings_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Modifier les seuils météo (Admin)",
                    tint = TerracottaOrange,
                  )
                }
              }
              IconButton(
                onClick = {
                  if (hasLocationPermission() && isLocationEnabled()) {
                    loadLiveGpsOrFallback(selectedCity ?: initialCity)
                  } else if (!hasLocationPermission()) {
                    permissionLauncher.launch(
                      arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                      )
                    )
                  } else {
                    try {
                      context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    } catch (_: Exception) {
                      loadCityWeather(selectedCity ?: initialCity)
                    }
                  }
                },
                modifier = Modifier.testTag("weather_gps_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.GpsFixed,
                  contentDescription = "Utiliser ma position GPS",
                  tint = if (usingGps) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(
                onClick = {
                  val p = activePlot
                  when {
                    p != null -> loadPlotWeather(p)
                    usingGps -> loadLiveGpsOrFallback(selectedCity ?: initialCity)
                    else -> loadCityWeather(selectedCity ?: initialCity)
                  }
                },
                modifier = Modifier.testTag("weather_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = "Actualiser la météo",
                  tint = ForestGreen,
                )
              }
            }
          }

          // Locality + Plots switcher bar
          LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            item {
              Surface(
                onClick = {
                  cityPickerForNewPlot = false
                  showCityPicker = true
                },
                color = SageContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("weather_choose_city_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Choisir une localité", style = MaterialTheme.typography.labelLarge, color = ForestGreen, fontWeight = FontWeight.Bold)
                }
              }
            }
            items(plots, key = { it.id }) { plot ->
              val isSelected = activePlotId == plot.id
              FilterChip(
                selected = isSelected,
                onClick = { loadPlotWeather(plot) },
                label = { Text("${plot.name} (${plot.crop})") },
                leadingIcon = {
                  Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                trailingIcon = if (isSelected) {
                  {
                    IconButton(
                      onClick = {
                        val updated = plots.filterNot { it.id == plot.id }
                        plots = updated
                        WeatherPreferencesStore.savePlots(context, updated)
                        if (activePlotId == plot.id) {
                          activePlotId = null
                          WeatherPreferencesStore.saveActivePlotId(context, null)
                          loadCityWeather(selectedCity ?: initialCity)
                        }
                      },
                      modifier = Modifier.size(32.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Supprimer cette parcelle",
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ForestGreen,
                  selectedLabelColor = Color.White,
                  selectedLeadingIconColor = Color.White,
                  selectedTrailingIconColor = Color.White,
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("weather_plot_chip_${plot.id}"),
              )
            }
            item {
              OutlinedButton(
                onClick = {
                  if (isVerifiedUser) {
                    pendingPlotCity = selectedCity ?: initialCity
                    showAddPlotDialog = true
                  } else {
                    onRequestVerification()
                  }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("weather_add_plot_button"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Parcelle")
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (val state = uiState) {
        WeatherUiState.Loading -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            CircularProgressIndicator(color = ForestGreen)
            Spacer(Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.weather_loading),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
        is WeatherUiState.Error -> {
          WeatherErrorPanel(
            message = state.message,
            onRetry = {
              val p = activePlot
              when {
                p != null -> loadPlotWeather(p)
                usingGps -> loadLiveGpsOrFallback()
                else -> loadCityWeather(selectedCity ?: initialCity)
              }
            },
          )
        }
        is WeatherUiState.Success -> {
          WeatherContentList(
            report = state.report,
            crop = selectedCrop,
            thresholds = thresholds,
            alertsOptIn = alertsOptIn,
            statusNote = statusNote,
            isVerifiedUser = isVerifiedUser,
            onRequestVerification = onRequestVerification,
            onToggleAlerts = { enabled ->
              if (isVerifiedUser) {
                alertsOptIn = enabled
                WeatherPreferencesStore.setAlertsEnabled(context, enabled)
                DailyNotificationScheduler.setWeatherPushEnabled(context, enabled)
                if (enabled) maybeNotifyWeatherAlerts(state.report)
              } else {
                onRequestVerification()
              }
            },
            onSelectCrop = { selectedCrop = it },
          )
        }
      }
    }
  }

  if (showCityPicker) {
    WeatherCityPickerSheet(
      selectedCity = if (cityPickerForNewPlot) (pendingPlotCity ?: initialCity) else selectedCity,
      repository = repository,
      onSelectCity = { city ->
        showCityPicker = false
        if (cityPickerForNewPlot) {
          pendingPlotCity = city
          showAddPlotDialog = true
        } else {
          loadCityWeather(city)
        }
      },
      onDismiss = {
        showCityPicker = false
        if (cityPickerForNewPlot) showAddPlotDialog = true
      },
    )
  }

  if (showAddPlotDialog) {
    AddWeatherPlotDialog(
      initialCity = pendingPlotCity ?: selectedCity ?: initialCity,
      defaultCrop = selectedCrop,
      onOpenCityPicker = {
        showAddPlotDialog = false
        cityPickerForNewPlot = true
        showCityPicker = true
      },
      onConfirm = { newPlot ->
        val updated = (plots + newPlot).takeLast(10)
        plots = updated
        WeatherPreferencesStore.savePlots(context, updated)
        showAddPlotDialog = false
        loadPlotWeather(newPlot)
      },
      onDismiss = { showAddPlotDialog = false },
    )
  }

  if (showAdminSheet) {
    AdminWeatherThresholdsSheet(
      currentThresholds = thresholds,
      onSave = { updated ->
        thresholds = updated
        WeatherPreferencesStore.saveThresholds(context, updated)
        showAdminSheet = false
      },
      onResetDefaults = {
        WeatherPreferencesStore.resetThresholds(context)
        thresholds = AgroWeatherThresholds()
        showAdminSheet = false
      },
      onDismiss = { showAdminSheet = false },
    )
  }
}

@Composable
private fun WeatherErrorPanel(
  message: String,
  onRetry: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 480.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(48.dp))
        Text(
          text = "Météo indisponible hors ligne",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = ForestGreen,
          textAlign = TextAlign.Center,
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Button(
          onClick = onRetry,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("weather_retry_button"),
        ) {
          Text("Réessayer", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun WeatherContentList(
  report: WeatherReport,
  crop: String,
  thresholds: AgroWeatherThresholds,
  alertsOptIn: Boolean,
  statusNote: String?,
  isVerifiedUser: Boolean,
  onRequestVerification: () -> Unit,
  onToggleAlerts: (Boolean) -> Unit,
  onSelectCrop: (String) -> Unit,
) {
  val today = report.daily.firstOrNull()
  val isFresh = remember(report.fetchedAtMillis) {
    isForecastFreshForAdvice(report.fetchedAtMillis)
  }
  val agroZone = remember(report.latitude) { resolveAgroZone(report.latitude) }
  val decisions = remember(report, crop, thresholds, isFresh) {
    if (isFresh) buildAgroDecisions(report, crop, thresholds) else emptyList()
  }
  val overallVerdict = remember(decisions) {
    if (decisions.isNotEmpty()) buildOverallVerdict(decisions) else null
  }
  val alerts = remember(report, thresholds, isFresh) {
    if (isFresh) buildWeatherAlerts(report, thresholds) else emptyList()
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .widthIn(max = 700.dp),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Offline / status banners
    if (report.isFromCache) {
      item {
        Surface(
          color = ApricotContainer,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_offline_banner"),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
              text = "Mode hors ligne • Prévision enregistrée le ${report.fetchedDateTimeLabel}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF5C2808),
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    if (!statusNote.isNullOrBlank()) {
      item {
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(statusNote, style = MaterialTheme.typography.labelMedium, color = ForestGreen)
          }
        }
      }
    }

    // Hero Today Card (Temp, Rain prob & mm, Wind, Humidity, Last updated)
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.linearGradient(listOf(ForestGreenDark, ForestGreen, Color(0xFF2E7D32))))
          .padding(20.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                text = report.locationName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = "Mis à jour : ${report.fetchedDateTimeLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.88f),
            )
          }

          Spacer(Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "${report.currentTempC.roundToInt()}°C",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = wmoCodeToFrenchLabel(report.weatherCode),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.95f),
              )
              Text(
                text = "Zone : $agroZone",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFE082),
              )
            }
            Icon(
              imageVector = weatherConditionIcon(wmoCodeToKind(report.weatherCode, report.isDay)),
              contentDescription = wmoCodeToFrenchLabel(report.weatherCode),
              tint = Color(0xFFFFE082),
              modifier = Modifier.size(72.dp),
            )
          }

          Spacer(Modifier.height(14.dp))

          // Today core 4 metrics: Rain prob & mm, Wind, Humidity
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HeroMetricPill(
              icon = Icons.Rounded.Umbrella,
              label = "Pluie",
              value = "${report.todayRainProbMaxPct}% • ${formatMm(report.todayRainSumMm)}",
              modifier = Modifier.weight(1.25f),
            )
            HeroMetricPill(
              icon = Icons.Rounded.Air,
              label = "Vent",
              value = "${report.windKmh.roundToInt()} km/h",
              modifier = Modifier.weight(1f),
            )
            HeroMetricPill(
              icon = Icons.Rounded.WaterDrop,
              label = "Humidité",
              value = "${report.humidityPct}%",
              modifier = Modifier.weight(0.95f),
            )
          }
        }
      }
    }

    if (isVerifiedUser) {
      // Active Severe Alerts (Forte pluie, Vent violent, Période sèche)
      if (alerts.isNotEmpty()) {
        items(alerts, key = { it.kind.name }) { alert ->
          WeatherAlertCard(alert)
        }
      }

      // Advice Section — STRICTLY hidden when forecast > 24 h old
      item {
        if (!isFresh) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("weather_stale_warning"),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AlertRed, modifier = Modifier.size(32.dp))
              Spacer(Modifier.width(12.dp))
              Column {
                Text(
                  text = "Prévision trop ancienne (+24 h)",
                  style = MaterialTheme.typography.titleSmall,
                  color = AlertRed,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Par sécurité, aucun conseil agricole n'est affiché sur une prévision de plus de 24 h (dernière date : ${report.fetchedDateTimeLabel}). Actualisez dès que le réseau revient.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF5C1515),
                )
              }
            }
          }
        } else if (overallVerdict != null) {
          val (verdict, reason) = overallVerdict
          val palette = verdictPalette(verdict)
          Surface(
            color = palette.bgColor,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, palette.fgColor.copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("weather_overall_verdict"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(palette.icon, contentDescription = verdict.label, tint = palette.fgColor, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Conseil du jour : ${verdict.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.fgColor,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1F2421),
                  )
                }
              }
            }
          }
        }
      }

      // Crop selector + 5 Task Decision Cards (only if fresh <= 24h)
      if (isFresh && decisions.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Décisions pour votre culture : $crop",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(WEATHER_PLOT_CROPS) { option ->
                FilterChip(
                  selected = crop.equals(option, ignoreCase = true),
                  onClick = { onSelectCrop(option) },
                  label = { Text(option) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ForestGreen,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
        }

        items(decisions, key = { it.task.name }) { decision ->
          DecisionRowCard(decision)
        }
      }

      // Notification opt-in toggle
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = if (alertsOptIn) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Alertes météo (au choix)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Forte pluie, vent violent et période sèche",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = alertsOptIn,
              onCheckedChange = onToggleAlerts,
              colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
              modifier = Modifier.testTag("weather_alerts_switch"),
            )
          }
        }
      }

      // 7-day Forecast with big icons
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Prévisions sur 7 jours",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            report.daily.forEachIndexed { idx, day ->
              DailyForecastRow(day)
              if (idx < report.daily.lastIndex) {
                HorizontalDivider(
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                  modifier = Modifier.padding(vertical = 8.dp),
                )
              }
            }
          }
        }
      }
    } else {
      // Standard account: Today's weather only; alerts & days 2–7 locked behind verification
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Prévisions du jour",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            val todayForecast = report.daily.firstOrNull()
            if (todayForecast != null) {
              DailyForecastRow(todayForecast)
            }
            if (report.daily.size > 1) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 10.dp),
              )
              Surface(
                color = DavagroOrangeContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DavagroOrange.copy(alpha = 0.45f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(onClick = onRequestVerification)
                  .testTag("weather_forecast_locked_card"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(DavagroGreenContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Lock,
                      contentDescription = "Prévisions 7 jours réservées aux profils vérifiés",
                      tint = DavagroGreen,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Jours 2 à 7 verrouillés",
                      style = MaterialTheme.typography.titleSmall,
                      color = ForestGreenDark,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "Touchez pour débloquer les prévisions à 7 jours avec un profil vérifié.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      item {
        Surface(
          color = DavagroGreenContainer.copy(alpha = 0.6f),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onRequestVerification)
            .testTag("weather_alerts_locked_card"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(DavagroOrangeContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Alertes d'intervention verrouillées",
                tint = DavagroOrange,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Alertes de pulvérisation et conseils culture",
                style = MaterialTheme.typography.titleSmall,
                color = ForestGreenDark,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Alertes pluie/vent, fenêtre optimale de traitement et décisions par culture réservées aux profils vérifiés.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    // Sunrise / Soil summary
    if (today != null) {
      item {
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(22.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Humidité sol : ${report.soilMoistureM3?.let { "${(it * 100).roundToInt()} %" } ?: "—"}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ForestGreen,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text(
                text = "${today.sunriseLabel} / ${today.sunsetLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = ForestGreenDark,
              )
            }
          }
        }
      }
    }

    // Mandatory disclaimer + Data source transparency
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Prévision indicative, observez aussi le terrain.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            modifier = Modifier.testTag("weather_disclaimer_text"),
          )
          Text(
            text = "Source actuelle : ${report.sourceLabel}. Vérifiez la licence commerciale et la précision locale avant déploiement élargi. Un partenariat avec la SODEXAM est recommandé pour les données officielles en Côte d'Ivoire.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private data class VerdictPalette(
  val bgColor: Color,
  val fgColor: Color,
  val icon: ImageVector,
)

private fun verdictPalette(verdict: AgroVerdict): VerdictPalette = when (verdict) {
  AgroVerdict.FAVORABLE -> VerdictPalette(Color(0xFFE5F4E7), Color(0xFF1B5E20), Icons.Rounded.CheckCircle)
  AgroVerdict.PRUDENCE -> VerdictPalette(Color(0xFFFFF1DC), Color(0xFF9A4D00), Icons.Rounded.WarningAmber)
  AgroVerdict.DECONSEILLE -> VerdictPalette(Color(0xFFFCE8E6), Color(0xFFB3261E), Icons.Rounded.Cancel)
}

private fun taskIcon(task: AgroTask): ImageVector = when (task) {
  AgroTask.SEMER -> Icons.Rounded.Grass
  AgroTask.REPIQUER -> Icons.Rounded.Spa
  AgroTask.TRAITER -> Icons.Rounded.Sanitizer
  AgroTask.ARROSER -> Icons.Rounded.WaterDrop
  AgroTask.FERTILISER -> Icons.Rounded.Science
  AgroTask.RECOLTER -> Icons.Rounded.Agriculture
}

@Composable
private fun DecisionRowCard(decision: AgroDecision) {
  val palette = verdictPalette(decision.verdict)
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, palette.fgColor.copy(alpha = 0.35f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("weather_decision_${decision.task.name.lowercase()}"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(palette.bgColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = taskIcon(decision.task),
          contentDescription = decision.task.label,
          tint = palette.fgColor,
          modifier = Modifier.size(26.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = decision.task.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            color = palette.bgColor,
            shape = RoundedCornerShape(20.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(palette.icon, contentDescription = null, tint = palette.fgColor, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(
                text = decision.verdict.label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.fgColor,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
        Text(
          text = decision.reason,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun WeatherAlertCard(alert: WeatherAlertItem) {
  val bg = if (alert.isSevere) Color(0xFFFCE8E6) else ApricotContainer
  val fg = if (alert.isSevere) AlertRed else Color(0xFF9A4D00)
  Surface(
    color = bg,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.5.dp, fg.copy(alpha = 0.5f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("weather_alert_${alert.kind.name.lowercase()}"),
  ) {
    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.WarningAmber, contentDescription = alert.title, tint = fg, modifier = Modifier.size(30.dp))
      Spacer(Modifier.width(12.dp))
      Column {
        Text(alert.title, style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
        Text(alert.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF2B1A16))
      }
    }
  }
}

@Composable
private fun HeroMetricPill(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color.White.copy(alpha = 0.16f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(icon, contentDescription = null, tint = Color(0xFFFFE082), modifier = Modifier.size(20.dp))
      Spacer(Modifier.height(2.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun DailyForecastRow(day: DailyForecastItem) {
  val kind = wmoCodeToKind(day.weatherCode, isDay = true)
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = weatherConditionIcon(kind),
      contentDescription = wmoCodeToFrenchLabel(day.weatherCode),
      tint = when (kind) {
        WeatherConditionKind.CLEAR_DAY -> Color(0xFFF59E0B)
        WeatherConditionKind.STORM -> AlertRed
        WeatherConditionKind.RAIN, WeatherConditionKind.HEAVY_RAIN -> Color(0xFF1D6FA5)
        else -> ForestGreen
      },
      modifier = Modifier.size(36.dp),
    )
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(day.dayLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(
        text = "${day.rainProbMaxPct}% • ${formatMm(day.precipSumMm)} • Vent ${day.windMaxKmh.roundToInt()} km/h",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Text(
      text = "${day.tempMinC.roundToInt()}° / ${day.tempMaxC.roundToInt()}°",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = ForestGreen,
    )
  }
}

private fun weatherConditionIcon(kind: WeatherConditionKind): ImageVector = when (kind) {
  WeatherConditionKind.CLEAR_DAY -> Icons.Rounded.WbSunny
  WeatherConditionKind.CLEAR_NIGHT -> Icons.Rounded.NightsStay
  WeatherConditionKind.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
  WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
  WeatherConditionKind.FOG -> Icons.Rounded.Cloud
  WeatherConditionKind.RAIN -> Icons.Rounded.Umbrella
  WeatherConditionKind.HEAVY_RAIN -> Icons.Rounded.Umbrella
  WeatherConditionKind.STORM -> Icons.Rounded.Thunderstorm
}

private fun formatMm(value: Double): String =
  String.format(Locale.FRENCH, "%.1f mm", value)

@SuppressLint("MissingPermission")
private suspend fun fetchDeviceLocation(context: Context): Location? {
  val client = LocationServices.getFusedLocationProviderClient(context)
  return try {
    val cts = CancellationTokenSource()
    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
      ?: client.lastLocation.await()
  } catch (_: Exception) {
    try {
      client.lastLocation.await()
    } catch (_: Exception) {
      null
    }
  }
}
