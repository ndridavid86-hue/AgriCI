package com.example.ui.screens.farm.spaces

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CreditScore
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.data.model.UserProfile
import com.example.data.model.formatFcfa
import com.example.farm.CropFamily
import com.example.farm.FarmParcel
import com.example.farm.InputCatalogOffer
import com.example.farm.ProducerStockSheet
import com.example.farm.RoleWorkflowConstants
import com.example.farm.TraceabilityLog
import com.example.farm.buildSmartCalendarReminders
import com.example.farm.buildTraceabilityPassport
import com.example.farm.classifyCropFamily
import com.example.farm.countStocksThisMonth
import com.example.farm.formatHoursRemainingLabel
import com.example.farm.getCropSpecificRecommendations
import com.example.farm.todayIsoDate
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.compressImageToDataUri
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun ProducerSpaceScreen(
  profile: UserProfile,
  isVerified: Boolean,
  stocks: List<ProducerStockSheet>,
  pendingOfflineCount: Int,
  parcels: List<FarmParcel>,
  traceabilityLogs: List<TraceabilityLog>,
  onSaveStock: (ProducerStockSheet, () -> Unit) -> Unit,
  onSyncOffline: () -> Unit,
  onDeleteStock: (String) -> Unit,
  onOpenGpsParcels: () -> Unit,
  onOpenTraceability: () -> Unit,
  onBack: () -> Unit,
  userEmail: String = "",
  inputOffers: List<InputCatalogOffer> = emptyList(),
  onOpenMarketPrices: () -> Unit = {},
  onOpenWeather: () -> Unit = {},
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showStockForm by remember { mutableStateOf(false) }
  var showVerificationSheet by remember { mutableStateOf(false) }
  var filterFamily by remember { mutableStateOf<CropFamily?>(null) }

  val usedThisMonth = remember(stocks, profile.userId) {
    countStocksThisMonth(stocks, profile.userId)
  }
  val filteredStocks = remember(stocks, filterFamily) {
    val prioritized = stocks.sortedWith(
      compareByDescending<ProducerStockSheet> { it.flashSale && it.status == "disponible" }
        .thenByDescending { it.userId == profile.userId },
    )
    if (filterFamily == null) prioritized else prioritized.filter { CropFamily.fromKey(it.cropFamily) == filterFamily }
  }
  val recommendations = remember(profile.crops, parcels) {
    val cropList = (profile.crops + parcels.map { it.cropTag }).filter { it.isNotBlank() }.distinct()
    getCropSpecificRecommendations(cropList)
  }

  Scaffold(
    topBar = {
      SpaceTopBar(
        title = "Espace Producteurs",
        subtitle = "Accès gratuit • Fiches de stock illimitées",
        containerColor = ForestGreenDark,
        onBack = onBack,
        actions = {
          IconButton(
            onClick = onSyncOffline,
            modifier = Modifier.testTag("producer_sync_offline_button"),
          ) {
            Icon(
              imageVector = if (pendingOfflineCount > 0) Icons.Rounded.CloudSync else Icons.Rounded.VerifiedUser,
              contentDescription = "Synchroniser stocks hors-ligne",
              tint = if (pendingOfflineCount > 0) Color(0xFFFFE082) else Color.White,
            )
          }
        },
      )
    },
    floatingActionButton = {
      if (selectedTab == 0) {
        FloatingActionButton(
          onClick = { showStockForm = true },
          containerColor = ForestGreen,
          contentColor = Color.White,
          modifier = Modifier.testTag("producer_add_stock_fab"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Publier une fiche de stock",
          )
        }
      }
    },
    containerColor = WarmWhiteBg,
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
    ) {
      if (pendingOfflineCount > 0) {
        Surface(
          color = ApricotContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = TerracottaDark, modifier = Modifier.size(18.dp))
            Text(
              text = "$pendingOfflineCount fiche(s) en attente de synchronisation",
              style = MaterialTheme.typography.labelMedium,
              color = TerracottaDark,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = onSyncOffline,
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Synchroniser")
            }
          }
        }
      }

      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 12.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = ForestGreen,
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Récoltes", maxLines = 1) },
          modifier = Modifier.testTag("producer_tab_stocks"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Intrants & WhatsApp", maxLines = 1) },
          modifier = Modifier.testTag("producer_tab_inputs"),
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Passeport", maxLines = 1) },
          modifier = Modifier.testTag("producer_tab_passport"),
        )
        Tab(
          selected = selectedTab == 3,
          onClick = { selectedTab = 3 },
          text = { Text("Pour mes cultures", maxLines = 1) },
          modifier = Modifier.testTag("producer_tab_recs"),
        )
      }

      when (selectedTab) {
        0 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!isVerified) {
            item {
              QuotaStatusBanner(
                used = usedThisMonth,
                max = RoleWorkflowConstants.FREE_MAX_STOCKS_PER_MONTH,
                unitLabel = "récoltes ce mois",
                badgeLabel = "Producteur Vérifié",
                onUnlock = { showVerificationSheet = true },
              )
            }
          } else {
            item {
              Surface(
                color = SageContainer.copy(alpha = 0.72f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.CreditScore, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(20.dp))
                  Text(
                    text = "Accès gratuit : publications illimitées, passeport de traçabilité et contact direct avec les fournisseurs d'intrants.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreenDark,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onOpenMarketPrices,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("producer_open_prices_button"),
              ) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Prix du marché", maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = onOpenWeather,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("producer_open_weather_button"),
              ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Météo", maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
          item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                FilterChip(
                  selected = filterFamily == null,
                  onClick = { filterFamily = null },
                  label = { Text("Toutes") },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
              items(CropFamily.entries) { fam ->
                FilterChip(
                  selected = filterFamily == fam,
                  onClick = { filterFamily = fam },
                  label = { Text(fam.shortLabel) },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
          if (filteredStocks.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.Eco,
                title = "Aucune fiche de stock publiée",
                body = "Publiez votre récolte en 3 clics (culture, tonnage, prix, date, village/GPS, photo) pour attirer les acheteurs.",
              )
            }
          } else {
            items(filteredStocks, key = { it.id }) { stock ->
              ProducerStockCard(
                stock = stock,
                isOwner = stock.userId == profile.userId,
                onDelete = { onDeleteStock(stock.id) },
              )
            }
          }
        }

        1 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Text(
              text = "Fournisseurs d'engrais, semences & produits",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ForestGreenDark,
            )
            Text(
              text = "Consultez gratuitement les boutiques d'intrants, échangez sur WhatsApp et demandez un crédit-intrant.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (inputOffers.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.Inventory2,
                title = "Aucun vendeur d'intrants enregistré",
                body = "Les fournisseurs d'engrais et de semences publiant dans l'espace Fournisseurs apparaîtront ici.",
              )
            }
          } else {
            val sortedOffers = inputOffers.sortedByDescending { it.isSupplierVerified }
            items(sortedOffers, key = { "inp_${it.id}" }) { offer ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (offer.isSupplierVerified) ForestGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(offer.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreenDark)
                      Text("${offer.supplierName} • ${offer.depotCity.ifBlank { offer.depotRegion }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    VerifiedStatusPill(
                      label = if (offer.isSupplierVerified) "Vendeur Officiel" else "Boutique",
                      verified = offer.isSupplierVerified,
                    )
                  }
                  if (offer.shopAddress.isNotBlank()) {
                    Text("Adresse : ${offer.shopAddress}", style = MaterialTheme.typography.bodySmall)
                  }
                  Text(
                    text = if (offer.unitPriceFcfa > 0L) {
                      "${formatFcfa(offer.unitPriceFcfa)} / ${offer.unitLabel} • ${offer.stockUnits} dispo"
                    } else {
                      "${offer.stockUnits} ${offer.unitLabel} en stock"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreenDark,
                    fontWeight = FontWeight.SemiBold,
                  )
                  if (offer.creditHarvestAllowed) {
                    Surface(color = ApricotContainer, shape = RoundedCornerShape(999.dp)) {
                      Text(
                        text = "Crédit récolte possible",
                        style = MaterialTheme.typography.labelSmall,
                        color = TerracottaDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Button(
                    onClick = {
                      openWhatsAppDirect(
                        context,
                        offer.supplierPhone,
                        "Bonjour ${offer.supplierName}, je suis producteur sur AgriCI et je souhaite des infos sur ${offer.productName}.",
                      )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("producer_whatsapp_supplier_${offer.id}"),
                  ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Écrire au vendeur sur WhatsApp", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        2 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!isVerified) {
            item {
              VerifiedPerkBanner(
                badgeLabel = "Producteur Vérifié",
                title = "Passeport officiel d'origine & crédit facilité",
                description = "Voici un aperçu de votre passeport de traçabilité. Activez le badge Producteur Vérifié pour obtenir le certificat officiel à partager aux acheteurs et faciliter vos crédits-intrants.",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onOpenGpsParcels,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Parcelles GPS")
              }
              Button(
                onClick = onOpenTraceability,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) {
                Icon(Icons.Rounded.EventNote, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Journal cultural")
              }
            }
          }
          val targets = parcels.ifEmpty { listOf<FarmParcel?>(null) }
          items(targets) { parcel ->
            val passport = remember(parcel, traceabilityLogs, isVerified, profile.displayName) {
              buildTraceabilityPassport(profile.displayName, isVerified, parcel, traceabilityLogs)
            }
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.28f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(Modifier.weight(1f)) {
                    Text(
                      text = "Passeport • ${passport.parcelName}",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = ForestGreenDark,
                    )
                    Text(
                      text = "${if (isVerified) passport.passportCode else "Aperçu non certifié"} • ${passport.cropTag}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  VerifiedStatusPill(
                    label = if (isVerified) "Producteur Vérifié" else "Aperçu",
                    verified = isVerified,
                  )
                }
                CropFamilyBadge(family = passport.cropFamily, showLogisticsHint = true)
                LinearProgressIndicator(
                  progress = { (passport.readinessPct / 100f).coerceIn(0f, 1f) },
                  color = ForestGreen,
                  trackColor = SageContainer,
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                )
                Text(
                  text = "${passport.statusLabel} (${passport.readinessPct} %) • ${String.format(Locale.FRENCH, "%.2f", passport.areaHa)} ha • ${passport.totalSteps} étapes (dont ${passport.phytoSteps} phyto, DAR max ${passport.maxPhiDays} j)",
                  style = MaterialTheme.typography.bodySmall,
                )
                if (parcel != null) {
                  Text("Calendrier cultural intelligent :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ForestGreenDark)
                  buildSmartCalendarReminders(parcel).forEach { (whenLabel, task) ->
                    Text("• $whenLabel : $task", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
                if (isVerified) {
                  OutlinedButton(
                    onClick = { sharePlainText(context, "Passeport de traçabilité AgriCI", passport.shareableText) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("share_passport_button"),
                  ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Partager le passeport officiel")
                  }
                } else {
                  Button(
                    onClick = { showVerificationSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unlock_passport_button"),
                  ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Débloquer le passeport officiel", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        3 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Text(
              text = "Recommandations dynamiques personnalisées",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ForestGreenDark,
            )
            Text(
              text = "Intrants homologués, maladies à surveiller, spécialistes et rappels calculés automatiquement selon vos cultures.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          items(recommendations, key = { it.cropTag }) { rec ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.24f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text(rec.cropTag, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreenDark)
                  CropFamilyBadge(family = rec.family)
                }
                Text("Spécialiste recommandé : ${rec.specialistLabel}", style = MaterialTheme.typography.labelMedium, color = TerracottaDark, fontWeight = FontWeight.SemiBold)
                Text("Intrants homologués :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                rec.homologatedInputs.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                Text("Maladies & ravageurs clés :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AlertRed)
                Text(rec.diseasesToWatch.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = AlertRed)
                Text("Rappels calendrier :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                Text(rec.calendarAlerts.joinToString(" → "), style = MaterialTheme.typography.bodySmall, color = ForestGreenDark)
              }
            }
          }
        }
      }
    }
  }

  if (showStockForm) {
    ProducerStockFormSheet(
      profile = profile,
      isVerified = isVerified,
      parcels = parcels,
      onUnlockRequest = {
        showStockForm = false
        showVerificationSheet = true
      },
      onDismiss = { showStockForm = false },
      onSave = { sheet ->
        onSaveStock(sheet) { showStockForm = false }
      },
    )
  }

  SpaceVerificationSheetHost(
    visible = showVerificationSheet,
    userName = profile.displayName,
    userEmail = userEmail,
    isVerified = isVerified,
    verifiedUntilMillis = profile.verifiedUntilMillis,
    onDismiss = { showVerificationSheet = false },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProducerStockCard(
  stock: ProducerStockSheet,
  isOwner: Boolean,
  onDelete: () -> Unit,
) {
  val family = CropFamily.fromKey(stock.cropFamily)
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      1.dp,
      if (stock.flashSale) AlertRed.copy(alpha = 0.45f) else ForestGreen.copy(alpha = 0.2f),
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
          Text(
            text = "${stock.cropTag} • ${String.format(Locale.FRENCH, "%.1f", stock.tonnageEstimated)} t",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreenDark,
          )
          Text(
            text = "${stock.ownerName} • ${stock.villageCity.ifBlank { "Côte d'Ivoire" }} • Dispo ${stock.availableDateIso}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (isOwner) {
          IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer stock", tint = AlertRed)
          }
        }
      }
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CropFamilyBadge(family = family)
        VerifiedStatusPill(label = if (stock.isOwnerVerified) "Producteur Vérifié" else "Standard", verified = stock.isOwnerVerified)
        if (stock.priceFcfaPerKg > 0L) {
          Surface(color = SageContainer, shape = RoundedCornerShape(999.dp)) {
            Text(
              text = "${formatFcfa(stock.priceFcfaPerKg)} / kg",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreenDark,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        if (stock.flashSale) {
          Surface(color = AlertRedContainer, shape = RoundedCornerShape(999.dp)) {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AlertRed, modifier = Modifier.size(13.dp))
              Text(
                text = "Vente flash • ${formatHoursRemainingLabel(stock.freshnessHoursLeft)}",
                style = MaterialTheme.typography.labelSmall,
                color = AlertRed,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
        if (stock.isPendingOfflineSync) {
          Surface(color = ApricotContainer, shape = RoundedCornerShape(999.dp)) {
            Text(
              "Hors-ligne",
              style = MaterialTheme.typography.labelSmall,
              color = TerracottaDark,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
      if (stock.photoData.isNotBlank()) {
        PlanteurPhoto(
          source = stock.photoData,
          contentDescription = "Photo du stock ${stock.cropTag}",
          modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
        )
      }
      val details = buildList {
        when (family) {
          CropFamily.RENTE_EXPORT -> {
            if (stock.humidityPct > 0) add("Humidité : ${stock.humidityPct} %")
            if (stock.nutCountGraining > 0) add("Grainage : ${stock.nutCountGraining}")
            if (stock.certification.isNotBlank() && stock.certification != "Aucune") add("Certif : ${stock.certification}")
            if (stock.coopNumber.isNotBlank()) add("Coop : ${stock.coopNumber}")
          }
          CropFamily.VIVRIERE_CEREALE -> {
            if (stock.packagingType.isNotBlank()) add("Condit. : ${stock.packagingType}")
            if (stock.dryingState.isNotBlank()) add("Séchage : ${stock.dryingState}")
            add(if (stock.truckAccess) "Accès gros camion OK" else "Accès petit véhicule")
          }
          CropFamily.MARAICHERE_PERISSABLE -> {
            if (stock.caliber.isNotBlank()) add("Calibre : ${stock.caliber}")
            if (stock.pickupDeadlineIso.isNotBlank()) add("Enlèvement avant : ${stock.pickupDeadlineIso}")
            if (stock.coldChainAvailable) add("Chaîne de froid")
            if (stock.cratesAvailable) add("Caisses dispo")
          }
        }
      }
      if (details.isNotEmpty()) {
        Text(
          text = details.joinToString(" • "),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = "${family.logisticsLabel} • ${family.paymentLabel}",
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreen,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProducerStockFormSheet(
  profile: UserProfile,
  isVerified: Boolean,
  parcels: List<FarmParcel>,
  onUnlockRequest: () -> Unit,
  onDismiss: () -> Unit,
  onSave: (ProducerStockSheet) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var cropTag by remember { mutableStateOf(profile.crops.firstOrNull().orEmpty().ifBlank { "Cacao" }) }
  var family by remember { mutableStateOf(classifyCropFamily(cropTag)) }
  var tonnage by remember { mutableStateOf("2") }
  var pricePerKg by remember { mutableStateOf("") }
  var producerPhone by remember { mutableStateOf(profile.whatsappNumber.ifBlank { profile.phoneNumber }) }
  var availableDate by remember { mutableStateOf(todayIsoDate()) }
  var villageCity by remember { mutableStateOf(profile.effectiveCity()) }
  var photoData by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var selectedParcelId by remember { mutableStateOf(parcels.firstOrNull()?.id.orEmpty()) }
  // Rente/export
  var humidityPct by remember { mutableStateOf("") }
  var graining by remember { mutableStateOf("") }
  var certification by remember { mutableStateOf(RoleWorkflowConstants.CERTIFICATIONS.first()) }
  var coopNumber by remember { mutableStateOf("") }
  // Vivrier
  var packaging by remember { mutableStateOf(RoleWorkflowConstants.PACKAGING_OPTIONS.first()) }
  var drying by remember { mutableStateOf(RoleWorkflowConstants.DRYING_OPTIONS.first()) }
  var truckAccess by remember { mutableStateOf(true) }
  // Maraîcher
  var flashSale by remember { mutableStateOf(isVerified && family == CropFamily.MARAICHERE_PERISSABLE) }
  var freshnessHours by remember { mutableStateOf("36") }
  var caliber by remember { mutableStateOf("") }
  var pickupDeadline by remember { mutableStateOf(todayIsoDate()) }
  var coldChain by remember { mutableStateOf(false) }
  var crates by remember { mutableStateOf(true) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      val data = withContext(Dispatchers.IO) { compressImageToDataUri(context, uri, 360, 68) }
      if (!data.isNullOrBlank()) photoData = data
    }
  }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("Nouvelle fiche de stock (3 clics)", style = MaterialTheme.typography.titleLarge, color = ForestGreenDark, fontWeight = FontWeight.Bold)
      Text("Formulaire adapté automatiquement à la famille de culture sélectionnée.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

      CropFamilySelectorRow(
        selectedFamily = family,
        onSelect = {
          family = it
          cropTag = it.sampleCrops.first()
          flashSale = isVerified && it == CropFamily.MARAICHERE_PERISSABLE
        },
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        family.sampleCrops.take(6).forEach { c ->
          FilterChip(
            selected = cropTag.equals(c, ignoreCase = true),
            onClick = { cropTag = c },
            label = { Text(c) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      OutlinedTextField(
        value = cropTag,
        onValueChange = { cropTag = it },
        label = { Text("Culture") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = tonnage,
          onValueChange = { tonnage = it },
          label = { Text("Tonnage estimé (t)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = pricePerKg,
          onValueChange = { pricePerKg = it },
          label = { Text("Prix / kg (FCFA)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = availableDate,
          onValueChange = { availableDate = it },
          label = { Text("Dispo (AAAA-MM-JJ)") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = producerPhone,
          onValueChange = { producerPhone = it },
          label = { Text("WhatsApp (+225)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = villageCity,
        onValueChange = { villageCity = it },
        label = { Text("Village / Ville / Localisation") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      // Champs spécifiques par famille
      when (family) {
        CropFamily.RENTE_EXPORT -> {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = humidityPct,
              onValueChange = { humidityPct = it },
              label = { Text("Taux d'humidité (%)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = graining,
              onValueChange = { graining = it },
              label = { Text("Grainage (anacarde)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RoleWorkflowConstants.CERTIFICATIONS.forEach { cert ->
              FilterChip(
                selected = certification == cert,
                onClick = { certification = cert },
                label = { Text(cert, maxLines = 1) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
          OutlinedTextField(
            value = coopNumber,
            onValueChange = { coopNumber = it },
            label = { Text("Numéro de coopérative") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        CropFamily.VIVRIERE_CEREALE -> {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RoleWorkflowConstants.PACKAGING_OPTIONS.forEach { p ->
              FilterChip(
                selected = packaging == p,
                onClick = { packaging = p },
                label = { Text(p) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RoleWorkflowConstants.DRYING_OPTIONS.forEach { d ->
              FilterChip(
                selected = drying == d,
                onClick = { drying = d },
                label = { Text(d) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Zone accessible gros camions (10–30 t)", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = truckAccess, onCheckedChange = { truckAccess = it })
          }
        }
        CropFamily.MARAICHERE_PERISSABLE -> {
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
              Text(
                text = "Activer alerte « Vente flash »",
                fontWeight = FontWeight.Bold,
                color = AlertRed,
              )
            }
            Switch(
              checked = flashSale,
              onCheckedChange = { checked -> flashSale = checked },
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = freshnessHours,
              onValueChange = { freshnessHours = it },
              label = { Text("Fraîcheur restante (h)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = caliber,
              onValueChange = { caliber = it },
              label = { Text("Calibre") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          OutlinedTextField(
            value = pickupDeadline,
            onValueChange = { pickupDeadline = it },
            label = { Text("Urgence d'enlèvement (date)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Chaîne de froid disponible")
            Switch(checked = coldChain, onCheckedChange = { coldChain = it })
          }
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Caisses de transport disponibles")
            Switch(checked = crates, onCheckedChange = { crates = it })
          }
        }
      }

      OutlinedButton(
        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
      ) {
        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (photoData.isBlank()) "Ajouter photo réelle de la récolte" else "Photo ajoutée (changer)")
      }
      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Remarques (optionnel)") },
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = {
          val linked = parcels.firstOrNull { it.id == selectedParcelId }
          onSave(
            ProducerStockSheet(
              userId = profile.userId,
              ownerName = profile.displayName,
              isOwnerVerified = isVerified,
              cropTag = cropTag.trim().ifBlank { family.sampleCrops.first() },
              cropFamily = family.key,
              tonnageEstimated = tonnage.replace(',', '.').toDoubleOrNull() ?: 1.0,
              priceFcfaPerKg = pricePerKg.toLongOrNull() ?: 0L,
              producerPhone = producerPhone.trim().ifBlank { profile.whatsappNumber.ifBlank { profile.phoneNumber } },
              availableDateIso = availableDate.trim().ifBlank { todayIsoDate() },
              villageCity = villageCity.trim().ifBlank { IvorianConstants.REGIONS.first() },
              gpsLat = linked?.centerLat ?: 0.0,
              gpsLon = linked?.centerLon ?: 0.0,
              photoData = photoData,
              humidityPct = humidityPct.replace(',', '.').toDoubleOrNull() ?: 0.0,
              nutCountGraining = graining.toIntOrNull() ?: 0,
              certification = certification,
              coopNumber = coopNumber.trim(),
              linkedParcelId = selectedParcelId,
              packagingType = packaging,
              dryingState = drying,
              truckAccess = truckAccess,
              flashSale = isVerified && flashSale,
              freshnessHoursLeft = freshnessHours.toIntOrNull() ?: 0,
              caliber = caliber.trim(),
              pickupDeadlineIso = pickupDeadline.trim(),
              coldChainAvailable = coldChain,
              cratesAvailable = crates,
              notes = notes.trim(),
            ),
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_producer_stock_button"),
      ) {
        Text("Publier la fiche de stock", fontWeight = FontWeight.Bold)
      }
    }
  }
}
