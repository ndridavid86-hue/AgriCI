package com.example.ui.screens.farm

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.admin.MarketPriceEntry
import com.example.data.model.IvorianConstants
import com.example.data.model.formatFcfa
import com.example.notifications.DailyNotificationScheduler
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg

@Composable
fun MarketPricesContent(
  prices: List<MarketPriceEntry>,
  isAdmin: Boolean = false,
  isGeneratingAiPrices: Boolean = false,
  aiPricesStatusNote: String? = null,
  onRefreshAiPrices: (() -> Unit)? = null,
  onOpenMembersDirectory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  var selectedRegion by remember { mutableStateOf("Toutes") }
  var dailyPush by remember { mutableStateOf(DailyNotificationScheduler.isMarketPushEnabled(context)) }

  val regions = remember(prices) {
    listOf("Toutes") + (IvorianConstants.REGIONS + prices.map { it.region }).filter { it.isNotBlank() }.distinct().sorted()
  }

  val filtered = remember(prices, query, selectedRegion) {
    val q = query.trim().lowercase()
    prices.filter { p ->
      val regionOk = selectedRegion == "Toutes" || p.region.equals(selectedRegion, ignoreCase = true)
      val qOk = q.isEmpty() ||
        p.cropTag.lowercase().contains(q) ||
        p.market.lowercase().contains(q) ||
        p.region.lowercase().contains(q)
      regionOk && qOk
    }.sortedByDescending { it.recordedDateIso }
  }

  val avgPrice = remember(filtered) {
    if (filtered.isEmpty()) 0 else filtered.map { it.priceFcfa }.average().toInt()
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(Brush.linearGradient(listOf(ForestGreenDark, ForestGreen)))
              .padding(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = Color(0xFFFFE082))
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Négociez au juste prix chaque jour",
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                  Column(Modifier.padding(12.dp)) {
                    Text("Cotations affichées", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text("${filtered.size}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                  Column(Modifier.padding(12.dp)) {
                    Text("Prix moyen filtré", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text(
                      if (avgPrice > 0) formatFcfa(avgPrice) else "—",
                      style = MaterialTheme.typography.titleMedium,
                      color = Color(0xFFFFE082),
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
              Button(
                onClick = onOpenMembersDirectory,
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("market_connect_members_button"),
              ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Contacter acheteurs & producteurs")
              }
              if (isAdmin && onRefreshAiPrices != null) {
                Button(
                  onClick = onRefreshAiPrices,
                  enabled = !isGeneratingAiPrices,
                  colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth().testTag("market_refresh_ai_button"),
                ) {
                  if (isGeneratingAiPrices) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Collecte IA des prix réels…")
                  } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Actualiser les prix réels par IA")
                  }
                }
              }
              if (!aiPricesStatusNote.isNullOrBlank()) {
                Text(
                  text = aiPricesStatusNote,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.9f),
                )
              }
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
                Text("Notifications prix journalières", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text("Rappel quotidien à 7 h 30 pour consulter les cours du jour", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = dailyPush,
                onCheckedChange = {
                  dailyPush = it
                  DailyNotificationScheduler.setMarketPushEnabled(context, it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
                modifier = Modifier.testTag("market_daily_push_switch"),
              )
            }
          }
        }

        item {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Rechercher culture, marché, ville…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("market_search_input"),
          )
        }

        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(regions) { region ->
              FilterChip(
                selected = selectedRegion == region,
                onClick = { selectedRegion = region },
                label = { Text(region) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ForestGreen,
                  selectedLabelColor = Color.White,
                ),
              )
            }
          }
        }

        if (filtered.isEmpty()) {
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
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(40.dp))
                Text(
                  text = if (isGeneratingAiPrices) "Collecte des prix réels en cours…" else "Aucun prix enregistré pour ce filtre",
                  fontWeight = FontWeight.Bold,
                  color = ForestGreen,
                )
                Text(
                  "L'IA publie automatiquement chaque jour les relevés réels et vérifiés des marchés de Côte d'Ivoire.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(filtered, key = { it.id }) { entry ->
            MarketPriceEntryCard(entry = entry)
          }
        }
        item {
          Surface(color = ApricotContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
              "Astuce négociation : comparez toujours au moins deux marchés régionaux et vérifiez le poids/unité avant de conclure une vente.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF5C2808),
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketPricesScreen(
  prices: List<MarketPriceEntry>,
  isAdmin: Boolean = false,
  isGeneratingAiPrices: Boolean = false,
  aiPricesStatusNote: String? = null,
  onRefreshAiPrices: (() -> Unit)? = null,
  onOpenMembersDirectory: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Conseils Agricoles et Prix du Marché", fontWeight = FontWeight.Bold, color = ForestGreen)
            Text("Cours réels gérés par IA • ${prices.size} denrée(s)", style = MaterialTheme.typography.labelSmall)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("market_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    MarketPricesContent(
      prices = prices,
      isAdmin = isAdmin,
      isGeneratingAiPrices = isGeneratingAiPrices,
      aiPricesStatusNote = aiPricesStatusNote,
      onRefreshAiPrices = onRefreshAiPrices,
      onOpenMembersDirectory = onOpenMembersDirectory,
      modifier = Modifier.padding(innerPadding),
    )
  }
}

@Composable
fun MarketPriceEntryCard(
  entry: MarketPriceEntry,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(entry.cropTag, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("${entry.market} (${entry.region})", style = MaterialTheme.typography.bodySmall)
        }
        Text(
          "Relevé : ${entry.recordedDateIso} • Source : ${entry.source.ifBlank { "Marché local" }}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Surface(color = SageContainer, shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.End) {
          Text(formatFcfa(entry.priceFcfa), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
          Text("/ ${entry.unit}", style = MaterialTheme.typography.labelSmall, color = ForestGreenDark)
        }
      }
    }
  }
}
