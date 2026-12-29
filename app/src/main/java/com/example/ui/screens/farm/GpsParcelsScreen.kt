package com.example.ui.screens.farm

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.IvorianConstants
import com.example.farm.CropRotationEntry
import com.example.farm.FarmParcel
import com.example.farm.FarmSuiteConstants
import com.example.farm.GeoPointData
import com.example.farm.computePolygonAreaSqMeters
import com.example.farm.computePolygonPerimeterMeters
import com.example.farm.estimateParcelInputs
import com.example.farm.formatAreaLabel
import com.example.farm.polygonCentroid
import com.example.farm.recommendRotations
import com.example.farm.todayIsoDate
import com.example.notifications.DailyNotificationScheduler
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.weather.WeatherPlot
import com.example.weather.WeatherPreferencesStore
import com.example.weather.findMatchingIvorianCity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GpsParcelsScreen(
  parcels: List<FarmParcel>,
  defaultCityHint: String,
  onSaveParcel: (FarmParcel, () -> Unit) -> Unit,
  onDeleteParcel: (String) -> Unit,
  onOpenWeather: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var showCreateDialog by remember { mutableStateOf(false) }
  var selectedParcel by remember { mutableStateOf<FarmParcel?>(null) }
  var rotationDialogParcel by remember { mutableStateOf<FarmParcel?>(null) }
  var dailyPush by remember { mutableStateOf(DailyNotificationScheduler.isParcelPushEnabled(context)) }

  val totalAreaSqM = remember(parcels) { parcels.sumOf { it.areaSqMeters } }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Parcelles GPS & rotation", fontWeight = FontWeight.Bold, color = ForestGreen)
            Text("Cartographie, superficies & doses", style = MaterialTheme.typography.labelSmall)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("parcels_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { showCreateDialog = true },
        containerColor = ForestGreen,
        contentColor = Color.White,
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Nouvelle parcelle") },
        modifier = Modifier.testTag("parcels_add_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Surface(
            color = SageContainer,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("${parcels.size} parcelle(s) cartographiée(s)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                Text("Superficie totale : ${formatAreaLabel(totalAreaSqM)}", style = MaterialTheme.typography.bodySmall)
              }
              Icon(Icons.Rounded.Map, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(34.dp))
            }
          }
        }

        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = if (dailyPush) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Rappels journaliers parcelles", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text("Notification chaque matin à 8 h pour le suivi & calendrier", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = dailyPush,
                onCheckedChange = {
                  dailyPush = it
                  DailyNotificationScheduler.setParcelPushEnabled(context, it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
              )
            }
          }
        }

        if (parcels.isEmpty()) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(44.dp))
                Text("Aucune parcelle délimitée", fontWeight = FontWeight.Bold, color = ForestGreen)
                Text(
                  "Marchez aux bornes de votre champ pour enregistrer les points GPS. AgriCI calcule automatiquement la superficie, les besoins exacts en intrants et les rotations rentables.",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        } else {
          items(parcels, key = { it.id }) { parcel ->
            val inputs = remember(parcel.cropTag, parcel.areaSqMeters) {
              estimateParcelInputs(parcel.cropTag, parcel.areaSqMeters)
            }
            val recommendations = remember(parcel.cropTag, parcel.centerLat) {
              recommendRotations(parcel.cropTag, if (parcel.centerLat == 0.0) 6.8 else parcel.centerLat)
            }
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(Modifier.weight(1f)) {
                    Text(parcel.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text("${parcel.cropTag} • ${parcel.cityName.ifBlank { parcel.region }} • Sol ${parcel.soilType.ifBlank { "non précisé" }}", style = MaterialTheme.typography.bodySmall)
                  }
                  IconButton(onClick = { onDeleteParcel(parcel.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer la parcelle")
                  }
                }

                // Live Canvas Polygon Preview
                ParcelPolygonCanvas(points = parcel.polygonPoints, modifier = Modifier.fillMaxWidth().height(120.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Surface : ${formatAreaLabel(parcel.areaSqMeters)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                  Text("Périmètre : ${parcel.perimeterMeters.toInt()} m", style = MaterialTheme.typography.bodySmall)
                }

                // Estimated exact inputs
                Surface(color = SageContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                  Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.Science, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Besoins estimés pour cette surface", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                    }
                    Text("• Semences : ${inputs.seedSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("• NPK : ${String.format(Locale.FRENCH, "%.1f kg (%.1f sac(s) 50 kg)", inputs.npkKg, inputs.npkBags50kg)}", style = MaterialTheme.typography.bodySmall)
                    if (inputs.ureaKg > 0) {
                      Text("• Urée : ${String.format(Locale.FRENCH, "%.1f kg (%.1f sac(s) 50 kg)", inputs.ureaKg, inputs.ureaBags50kg)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("• Phytosanitaires : ${String.format(Locale.FRENCH, "%.0f L", inputs.phytoSolutionLiters)} (${inputs.sprayers15L} pulvérisateur(s) de 15 L)", style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(14.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Eau : ${String.format(Locale.FRENCH, "%.0f L/jour (%.1f m³/sem)", inputs.waterLitersPerDay, inputs.waterM3PerWeek)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(inputs.milkTinsPerPlantHint, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                  }
                }

                // Profitable rotation suggestion
                Surface(color = ApricotContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                  Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Rotation rentable conseillée après ${parcel.cropTag} :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF6D2B04))
                    recommendations.take(2).forEach { rec ->
                      Text("• ${rec.crop} (${rec.profitabilityLabel}) — ${rec.reason}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4E2308))
                    }
                  }
                }

                if (parcel.rotationHistory.isNotEmpty()) {
                  Text("Historique des cultures : ${parcel.rotationHistory.joinToString(" → ") { "${it.crop} (${it.year})" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedButton(
                    onClick = { rotationDialogParcel = parcel },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rotation")
                  }
                  Button(
                    onClick = {
                      // Sync to Weather plots for instant hyper-local weather
                      val plot = WeatherPlot(
                        id = parcel.id,
                        name = parcel.name,
                        cityName = parcel.cityName.ifBlank { defaultCityHint },
                        region = parcel.region,
                        latitude = parcel.centerLat,
                        longitude = parcel.centerLon,
                        crop = parcel.cropTag,
                      )
                      val current = WeatherPreferencesStore.loadPlots(context).filterNot { it.id == parcel.id }
                      WeatherPreferencesStore.savePlots(context, (current + plot).takeLast(10))
                      WeatherPreferencesStore.saveActivePlotId(context, plot.id)
                      onOpenWeather()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("Météo parcelle")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateGpsParcelDialog(
      defaultCityHint = defaultCityHint,
      onSave = { parcel ->
        onSaveParcel(parcel) { showCreateDialog = false }
      },
      onDismiss = { showCreateDialog = false },
    )
  }

  rotationDialogParcel?.let { p ->
    AddRotationHistoryDialog(
      parcel = p,
      onSave = { entry ->
        val updated = p.copy(rotationHistory = p.rotationHistory + entry)
        onSaveParcel(updated) { rotationDialogParcel = null }
      },
      onDismiss = { rotationDialogParcel = null },
    )
  }
}

@Composable
private fun ParcelPolygonCanvas(
  points: List<GeoPointData>,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color(0xFFEFF5EF),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
      if (points.isEmpty()) return@Canvas
      val minLat = points.minOf { it.lat }
      val maxLat = points.maxOf { it.lat }
      val minLon = points.minOf { it.lon }
      val maxLon = points.maxOf { it.lon }
      val latSpan = (maxLat - minLat).takeIf { it > 1e-7 } ?: 0.001
      val lonSpan = (maxLon - minLon).takeIf { it > 1e-7 } ?: 0.001

      val screenPts = points.map { p ->
        val x = ((p.lon - minLon) / lonSpan).toFloat() * size.width
        val y = size.height - ((p.lat - minLat) / latSpan).toFloat() * size.height
        Offset(x, y)
      }

      if (screenPts.size >= 3) {
        val path = Path().apply {
          moveTo(screenPts.first().x, screenPts.first().y)
          screenPts.drop(1).forEach { lineTo(it.x, it.y) }
          close()
        }
        drawPath(path, color = Color(0xFF2E7D32).copy(alpha = 0.22f))
        drawPath(path, color = Color(0xFF1F5B3B), style = Stroke(width = 4f))
      } else if (screenPts.size == 2) {
        drawLine(Color(0xFF1F5B3B), screenPts[0], screenPts[1], strokeWidth = 4f)
      }

      screenPts.forEach { pt ->
        drawCircle(color = Color(0xFFD96B27), radius = 9f, center = pt)
        drawCircle(color = Color.White, radius = 4f, center = pt)
      }
    }
  }
}

@Composable
private fun CreateGpsParcelDialog(
  defaultCityHint: String,
  onSave: (FarmParcel) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val fallbackCity = remember(defaultCityHint) { findMatchingIvorianCity(defaultCityHint) }

  var name by remember { mutableStateOf("") }
  var crop by remember { mutableStateOf(IvorianConstants.MARAICHERES_CROPS.first()) }
  var soilType by remember { mutableStateOf(FarmSuiteConstants.SOIL_TYPES.first()) }
  var cityName by remember { mutableStateOf(fallbackCity.name) }
  var gpsNote by remember { mutableStateOf("Placez-vous à chaque coin de la parcelle et appuyez sur « Capturer GPS ».") }
  var isLocating by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  var manualLat by remember { mutableStateOf("") }
  var manualLon by remember { mutableStateOf("") }
  val points = remember { mutableStateListOf<GeoPointData>() }

  @SuppressLint("MissingPermission")
  fun captureGpsPoint() {
    isLocating = true
    scope.launch {
      val loc = withTimeoutOrNull(7_000L) {
        runCatching {
          val client = LocationServices.getFusedLocationProviderClient(context)
          val cts = CancellationTokenSource()
          client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
            ?: client.lastLocation.await()
        }.getOrNull()
      }
      isLocating = false
      if (loc != null) {
        points.add(GeoPointData(loc.latitude, loc.longitude))
        gpsNote = "Borne #${points.size} enregistrée (${String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)})."
      } else {
        gpsNote = "Signal GPS indisponible : ajoutez les coordonnées manuellement ou réessayez dehors."
      }
    }
  }

  val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
    val ok = res[Manifest.permission.ACCESS_FINE_LOCATION] == true || res[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (ok) captureGpsPoint() else gpsNote = "Autorisation GPS refusée."
  }

  val liveArea = computePolygonAreaSqMeters(points)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Cartographier une parcelle GPS", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de la parcelle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = cityName, onValueChange = { cityName = it }, label = { Text("Localité") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Culture principale", style = MaterialTheme.typography.labelMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(IvorianConstants.CROP_OPTIONS) { c ->
            FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
          }
        }
        Text("Type de sol", style = MaterialTheme.typography.labelMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(FarmSuiteConstants.SOIL_TYPES) { s ->
            FilterChip(selected = soilType == s, onClick = { soilType = s }, label = { Text(s) })
          }
        }

        ParcelPolygonCanvas(points = points, modifier = Modifier.fillMaxWidth().height(110.dp))
        Text(
          text = if (points.size >= 3) "Surface estimée : ${formatAreaLabel(liveArea)} (${points.size} bornes)" else "Bornes capturées : ${points.size} (min. 3 pour la surface)",
          style = MaterialTheme.typography.labelLarge,
          color = ForestGreen,
          fontWeight = FontWeight.Bold,
        )
        Text(gpsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = {
              val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
              if (hasPerm) captureGpsPoint() else permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            },
            enabled = !isLocating,
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isLocating) "GPS…" else "Capturer GPS")
          }
          OutlinedButton(
            onClick = { if (points.isNotEmpty()) points.removeAt(points.lastIndex) },
            enabled = points.isNotEmpty(),
          ) {
            Icon(Icons.Rounded.Undo, contentDescription = "Annuler dernier point")
          }
        }

        Text("Ou ajouter une borne (Lat / Lon)", style = MaterialTheme.typography.labelSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = manualLat, onValueChange = { manualLat = it }, label = { Text("Lat") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
          OutlinedTextField(value = manualLon, onValueChange = { manualLon = it }, label = { Text("Lon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
          TextButton(onClick = {
            val la = manualLat.replace(',', '.').toDoubleOrNull()
            val lo = manualLon.replace(',', '.').toDoubleOrNull()
            if (la != null && lo != null && la in -90.0..90.0 && lo in -180.0..180.0) {
              points.add(GeoPointData(la, lo))
              manualLat = ""
              manualLon = ""
            }
          }) { Text("Ajouter") }
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.trim().length < 2) { error = "Entrez un nom de parcelle."; return@Button }
          val pts = if (points.isNotEmpty()) points.toList() else listOf(GeoPointData(fallbackCity.latitude, fallbackCity.longitude))
          val center = polygonCentroid(pts)
          onSave(
            FarmParcel(
              name = name.trim(),
              cropTag = crop,
              region = fallbackCity.region,
              cityName = cityName.trim().ifBlank { fallbackCity.name },
              polygonPoints = pts,
              areaSqMeters = computePolygonAreaSqMeters(pts),
              perimeterMeters = computePolygonPerimeterMeters(pts),
              centerLat = center.lat,
              centerLon = center.lon,
              soilType = soilType,
              sowingDateIso = todayIsoDate(),
            )
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      ) { Text("Enregistrer") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}

@Composable
private fun AddRotationHistoryDialog(
  parcel: FarmParcel,
  onSave: (CropRotationEntry) -> Unit,
  onDismiss: () -> Unit,
) {
  var crop by remember { mutableStateOf(parcel.cropTag) }
  var season by remember { mutableStateOf("Grande saison des pluies") }
  var yearText by remember { mutableStateOf("2026") }
  var yieldText by remember { mutableStateOf("") }
  var revText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Ajouter à l'historique", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(IvorianConstants.CROP_OPTIONS.take(18)) { c ->
            FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Saison") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = yearText, onValueChange = { yearText = it.filter { c -> c.isDigit() } }, label = { Text("Année") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = yieldText, onValueChange = { yieldText = it }, label = { Text("Rendement (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = revText, onValueChange = { revText = it.filter { c -> c.isDigit() } }, label = { Text("Chiffre d'affaires (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            CropRotationEntry(
              crop = crop,
              seasonLabel = season.trim(),
              year = yearText.toIntOrNull() ?: 2026,
              yieldKg = yieldText.replace(',', '.').toDoubleOrNull() ?: 0.0,
              revenueFcfa = revText.toLongOrNull() ?: 0L,
            )
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      ) { Text("Ajouter") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}
