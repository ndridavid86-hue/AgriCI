package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.weather.AgroWeatherCity
import com.example.weather.AgroWeatherThresholds
import com.example.weather.WeatherPlot
import com.example.weather.defaultCropAdviceNotes
import java.util.UUID

val WEATHER_PLOT_CROPS = IvorianConstants.MARAICHERES_CROPS + listOf(
  "Cacao",
  "Hévéa",
  "Anacarde",
  "Maraîchage",
  "Maïs",
  "Riz",
  "Manioc",
  "Gingembre",
  "Arachide",
  "Igname",
  "Papaye",
  "Banane",
)

@Composable
fun AddWeatherPlotDialog(
  initialCity: AgroWeatherCity,
  defaultCrop: String,
  onOpenCityPicker: () -> Unit,
  onConfirm: (WeatherPlot) -> Unit,
  onDismiss: () -> Unit,
) {
  var plotName by remember { mutableStateOf("") }
  var cropQuery by remember { mutableStateOf("") }
  var selectedCrop by remember {
    mutableStateOf(
      WEATHER_PLOT_CROPS.firstOrNull { it.equals(defaultCrop, ignoreCase = true) }
        ?: WEATHER_PLOT_CROPS.first()
    )
  }
  var nameError by remember { mutableStateOf<String?>(null) }
  val filteredCrops = remember(cropQuery) {
    val q = cropQuery.trim()
    if (q.isEmpty()) WEATHER_PLOT_CROPS
    else WEATHER_PLOT_CROPS.filter { it.contains(q, ignoreCase = true) }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, tint = ForestGreen)
        Spacer(Modifier.width(8.dp))
        Text("Ajouter une parcelle", color = ForestGreen, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = plotName,
          onValueChange = {
            plotName = it
            nameError = null
          },
          label = { Text("Nom de la parcelle") },
          placeholder = { Text("Ex. Champ Nord, Parcelle Cacao") },
          isError = nameError != null,
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_plot_name_input"),
        )
        if (nameError != null) {
          Text(nameError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Surface(
          onClick = onOpenCityPicker,
          color = SageContainer,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Localité : ${initialCity.name}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
              Text("${initialCity.region} • toucher pour changer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }

        Text("Culture principale (${WEATHER_PLOT_CROPS.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        OutlinedTextField(
          value = cropQuery,
          onValueChange = { cropQuery = it },
          placeholder = { Text("Rechercher (ex. gombo, kplala, pak-choï…)") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = if (cropQuery.isNotEmpty()) {
            {
              IconButton(onClick = { cropQuery = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
              }
            }
          } else null,
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_plot_crop_search_input"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(filteredCrops, key = { it }) { crop ->
            val selected = selectedCrop == crop
            FilterChip(
              selected = selected,
              onClick = { selectedCrop = crop },
              label = { Text(crop) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ForestGreen,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val clean = plotName.trim()
          if (clean.length < 2) {
            nameError = "Entrez un nom court (au moins 2 lettres)."
          } else {
            onConfirm(
              WeatherPlot(
                id = "plot_${UUID.randomUUID().toString().take(8)}",
                name = clean.take(40),
                cityName = initialCity.name,
                region = initialCity.region,
                latitude = initialCity.latitude,
                longitude = initialCity.longitude,
                crop = selectedCrop,
              )
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("weather_plot_save_button"),
      ) {
        Text("Enregistrer", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
        Text("Annuler")
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWeatherThresholdsSheet(
  currentThresholds: AgroWeatherThresholds,
  onSave: (AgroWeatherThresholds) -> Unit,
  onResetDefaults: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var rainProb6h by remember { mutableStateOf(currentThresholds.rainProb6hThresholdPct.toString()) }
  var maxSprayWind by remember { mutableStateOf(currentThresholds.maxSprayWindKmh.toInt().toString()) }
  var skipIrrigationMm by remember { mutableStateOf(currentThresholds.skipIrrigationRainMm.toInt().toString()) }
  var cautionFertMm by remember { mutableStateOf(currentThresholds.cautionFertilizerRainMm.toInt().toString()) }
  var heavyRainAlertMm by remember { mutableStateOf(currentThresholds.heavyRainAlertMm.toInt().toString()) }
  var strongWindAlertKmh by remember { mutableStateOf(currentThresholds.strongWindAlertKmh.toInt().toString()) }
  var drySpellDays by remember { mutableStateOf(currentThresholds.drySpellDays.toString()) }

  val notesMap = remember {
    mutableStateMapOf<String, String>().apply {
      putAll(defaultCropAdviceNotes())
      putAll(currentThresholds.cropAdviceNotes)
    }
  }
  var selectedCropForNote by remember { mutableStateOf(WEATHER_PLOT_CROPS.first()) }
  var adminCropQuery by remember { mutableStateOf("") }
  val filteredAdminCrops = remember(adminCropQuery) {
    val q = adminCropQuery.trim()
    if (q.isEmpty()) WEATHER_PLOT_CROPS
    else WEATHER_PLOT_CROPS.filter { it.contains(q, ignoreCase = true) }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Tune, contentDescription = null, tint = ForestGreen)
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Seuils & conseils (Admin)",
            style = MaterialTheme.typography.titleLarge,
            color = ForestGreen,
            fontWeight = FontWeight.Bold,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Fermer")
        }
      }

      Text(
        text = "Modifiez les seuils provisoires de décision et les conseils affichés par culture.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ThresholdNumberField("Pluie 6 h traitement (%)", rainProb6h, { rainProb6h = it }, Modifier.weight(1f))
        ThresholdNumberField("Vent max trait. (km/h)", maxSprayWind, { maxSprayWind = it }, Modifier.weight(1f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ThresholdNumberField("Report arrosage (mm)", skipIrrigationMm, { skipIrrigationMm = it }, Modifier.weight(1f))
        ThresholdNumberField("Prudence engrais (mm)", cautionFertMm, { cautionFertMm = it }, Modifier.weight(1f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ThresholdNumberField("Alerte forte pluie (mm)", heavyRainAlertMm, { heavyRainAlertMm = it }, Modifier.weight(1f))
        ThresholdNumberField("Alerte vent (km/h)", strongWindAlertKmh, { strongWindAlertKmh = it }, Modifier.weight(1f))
      }
      ThresholdNumberField("Alerte période sèche (jours < 2 mm)", drySpellDays, { drySpellDays = it }, Modifier.fillMaxWidth())

      HorizontalDivider()

      Text(
        text = "Conseil par culture (${WEATHER_PLOT_CROPS.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = ForestGreen,
      )
      OutlinedTextField(
        value = adminCropQuery,
        onValueChange = { adminCropQuery = it },
        placeholder = { Text("Filtrer une culture…") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = if (adminCropQuery.isNotEmpty()) {
          {
            IconButton(onClick = { adminCropQuery = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
            }
          }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_weather_crop_search_input"),
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(filteredAdminCrops, key = { it }) { crop ->
          val selected = selectedCropForNote == crop
          FilterChip(
            selected = selected,
            onClick = { selectedCropForNote = crop },
            label = { Text(crop) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TerracottaOrange,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      OutlinedTextField(
        value = notesMap[selectedCropForNote].orEmpty(),
        onValueChange = { notesMap[selectedCropForNote] = it.take(240) },
        label = { Text("Note pour $selectedCropForNote") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_weather_crop_note_input"),
      )

      Spacer(Modifier.height(4.dp))

      Button(
        onClick = {
          val updated = AgroWeatherThresholds(
            rainProb6hThresholdPct = (rainProb6h.toIntOrNull() ?: 50).coerceIn(10, 100),
            maxSprayWindKmh = (maxSprayWind.toDoubleOrNull() ?: 15.0).coerceIn(5.0, 50.0),
            skipIrrigationRainMm = (skipIrrigationMm.toDoubleOrNull() ?: 10.0).coerceIn(1.0, 100.0),
            cautionFertilizerRainMm = (cautionFertMm.toDoubleOrNull() ?: 30.0).coerceIn(5.0, 150.0),
            heavyRainAlertMm = (heavyRainAlertMm.toDoubleOrNull() ?: 30.0).coerceIn(5.0, 150.0),
            strongWindAlertKmh = (strongWindAlertKmh.toDoubleOrNull() ?: 35.0).coerceIn(15.0, 120.0),
            drySpellDays = (drySpellDays.toIntOrNull() ?: 5).coerceIn(2, 7),
            minSowingSoilMoisture = currentThresholds.minSowingSoilMoisture,
            cropAdviceNotes = notesMap.toMap(),
          )
          onSave(updated)
        },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("admin_weather_save_button"),
      ) {
        Text("Enregistrer les seuils", fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = onResetDefaults,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("admin_weather_reset_button"),
      ) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Réinitialiser les valeurs par défaut")
      }

      Spacer(Modifier.height(20.dp))
    }
  }
}

@Composable
private fun ThresholdNumberField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() }.take(3)) },
    label = { Text(label, maxLines = 1) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  )
}
