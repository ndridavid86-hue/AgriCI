package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.weather.ALL_IVORIAN_CITIES
import com.example.weather.AgroWeatherCity
import com.example.weather.IVORIAN_CITY_REGIONS
import com.example.weather.WeatherRepository
import com.example.weather.normalizeCityText
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherCityPickerSheet(
  selectedCity: AgroWeatherCity?,
  repository: WeatherRepository,
  onSelectCity: (AgroWeatherCity) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }
  var selectedRegion by remember { mutableStateOf<String?>(null) }
  var onlineResults by remember { mutableStateOf<List<AgroWeatherCity>>(emptyList()) }
  var isSearchingOnline by remember { mutableStateOf(false) }

  LaunchedEffect(query) {
    val clean = query.trim()
    if (clean.length < 2) {
      onlineResults = emptyList()
      isSearchingOnline = false
      return@LaunchedEffect
    }
    delay(350L)
    isSearchingOnline = true
    onlineResults = repository.searchIvorianCitiesOnline(clean)
    isSearchingOnline = false
  }

  val localMatches = remember(query, selectedRegion) {
    val normQ = normalizeCityText(query)
    ALL_IVORIAN_CITIES.filter { city ->
      val regionOk = selectedRegion == null || city.region == selectedRegion
      val queryOk = normQ.isEmpty() ||
        normalizeCityText(city.name).contains(normQ) ||
        normalizeCityText(city.region).contains(normQ)
      regionOk && queryOk
    }.sortedBy { normalizeCityText(it.name) }
  }

  val extraOnlineMatches = remember(onlineResults, localMatches, selectedRegion) {
    if (selectedRegion != null) return@remember emptyList()
    val existingKeys = localMatches.map { normalizeCityText(it.name) }.toSet()
    onlineResults.filterNot { normalizeCityText(it.name) in existingKeys }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.88f),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = Icons.Rounded.LocationCity,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(24.dp),
          )
          Spacer(Modifier.width(10.dp))
          Column {
            Text(
              text = "Villes de Côte d'Ivoire (${ALL_IVORIAN_CITIES.size}+)",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Recherchez n'importe quelle ville, commune ou sous-préfecture",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
            )
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Fermer")
        }
      }

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Ex. Daloa, Man, Toumodi, Abobo, Soubré…") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
        trailingIcon = {
          when {
            isSearchingOnline -> CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = ForestGreen,
            )
            query.isNotEmpty() -> IconButton(onClick = { query = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .testTag("weather_city_search_input"),
      )

      Spacer(Modifier.height(8.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          RegionFilterChip(
            label = "Toutes les régions",
            selected = selectedRegion == null,
            onClick = { selectedRegion = null },
          )
        }
        items(IVORIAN_CITY_REGIONS, key = { it }) { region ->
          RegionFilterChip(
            label = region,
            selected = selectedRegion == region,
            onClick = { selectedRegion = if (selectedRegion == region) null else region },
          )
        }
      }

      Spacer(Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentPadding = PaddingValues(bottom = 28.dp),
      ) {
        if (localMatches.isEmpty() && extraOnlineMatches.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isSearchingOnline) {
                  "Recherche en direct en Côte d'Ivoire…"
                } else {
                  "Aucune localité trouvée pour « $query ». Essayez l'orthographe ou une ville voisine."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          items(localMatches, key = { "ci_${normalizeCityText(it.name)}_${it.region}" }) { city ->
            val isSelected = selectedCity != null &&
              normalizeCityText(selectedCity.name) == normalizeCityText(city.name)
            CityPickerRow(
              city = city,
              isSelected = isSelected,
              isOnlineExtra = false,
              onClick = { onSelectCity(city) },
            )
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }

          if (extraOnlineMatches.isNotEmpty()) {
            item {
              Text(
                text = "Autres localités trouvées en Côte d'Ivoire",
                style = MaterialTheme.typography.labelMedium,
                color = TerracottaOrange,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
            items(extraOnlineMatches, key = { "online_${normalizeCityText(it.name)}_${it.latitude}" }) { city ->
              CityPickerRow(
                city = city,
                isSelected = false,
                isOnlineExtra = true,
                onClick = { onSelectCity(city) },
              )
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RegionFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = if (selected) ForestGreen else SageContainer.copy(alpha = 0.55f),
    modifier = Modifier
      .height(48.dp)
      .padding(vertical = 4.dp),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 14.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) Color.White else ForestGreen,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun CityPickerRow(
  city: AgroWeatherCity,
  isSelected: Boolean,
  isOnlineExtra: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (isSelected) SageContainer.copy(alpha = 0.55f) else Color.Transparent,
    border = if (isSelected) BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)) else null,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("weather_picker_city_${normalizeCityText(city.name).replace(' ', '_')}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.LocationOn,
        contentDescription = null,
        tint = if (isOnlineExtra) TerracottaOrange else ForestGreen,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = city.name,
          style = MaterialTheme.typography.titleSmall,
          color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurface,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isOnlineExtra) "${city.region} • Recherche en direct" else city.region,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (isSelected) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = "Ville sélectionnée",
          tint = ForestGreen,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
