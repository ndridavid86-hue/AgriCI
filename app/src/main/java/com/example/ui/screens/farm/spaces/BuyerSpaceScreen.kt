package com.example.ui.screens.farm.spaces

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PublicMember
import com.example.data.model.UserProfile
import com.example.data.model.formatFcfa
import com.example.farm.BuyerOrderCall
import com.example.farm.CropFamily
import com.example.farm.ProducerStockSheet
import com.example.farm.RoleWorkflowConstants
import com.example.farm.UserReview
import com.example.farm.computeBuyerPayerScore
import com.example.farm.estimateTransportCost
import com.example.farm.formatHoursRemainingLabel
import com.example.farm.todayIsoDate
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale

private val BuyerBannerColor = Color(0xFF7A340E)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyerSpaceScreen(
  profile: UserProfile,
  isVerified: Boolean,
  orderCalls: List<BuyerOrderCall>,
  producerStocks: List<ProducerStockSheet>,
  publicMembers: List<PublicMember>,
  allReviews: List<UserReview>,
  onSaveOrderCall: (BuyerOrderCall, () -> Unit) -> Unit,
  onDeleteOrderCall: (String) -> Unit,
  onOpenReviews: (userId: String, name: String, verified: Boolean) -> Unit,
  onBack: () -> Unit,
  userEmail: String = "",
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showOrderForm by remember { mutableStateOf(false) }
  var showVerificationSheet by remember { mutableStateOf(false) }
  var stockFamilyFilter by remember { mutableStateOf<CropFamily?>(null) }
  var stockQuery by remember { mutableStateOf("") }

  // Logistics calculator state
  var calcFamily by remember { mutableStateOf(CropFamily.VIVRIERE_CEREALE) }
  var calcTons by remember { mutableStateOf("20") }
  var calcDistance by remember { mutableStateOf("180") }
  var calcVehicleOverride by remember { mutableStateOf<String?>(null) }
  var calcColdChain by remember { mutableStateOf(false) }
  val logisticsEstimate = remember(calcFamily, calcTons, calcDistance, calcVehicleOverride, calcColdChain) {
    estimateTransportCost(
      family = calcFamily,
      tonnage = calcTons.replace(',', '.').toDoubleOrNull() ?: 1.0,
      distanceKm = calcDistance.replace(',', '.').toDoubleOrNull() ?: 50.0,
      vehicleOverride = calcVehicleOverride,
      coldChainNeeded = calcColdChain,
    )
  }

  val availableStocks = remember(producerStocks, stockFamilyFilter, stockQuery) {
    val q = stockQuery.trim().lowercase(Locale.FRENCH)
    producerStocks
      .filter { it.status == "disponible" }
      .filter { stockFamilyFilter == null || CropFamily.fromKey(it.cropFamily) == stockFamilyFilter }
      .filter {
        q.isBlank() ||
          it.cropTag.lowercase(Locale.FRENCH).contains(q) ||
          it.villageCity.lowercase(Locale.FRENCH).contains(q) ||
          it.ownerName.lowercase(Locale.FRENCH).contains(q)
      }
      .sortedByDescending { it.flashSale }
  }

  val flashStocks = remember(producerStocks) {
    producerStocks.filter { it.flashSale && it.status == "disponible" }
  }
  val payerScores = remember(publicMembers, allReviews) {
    publicMembers.map { m ->
      m to computeBuyerPayerScore(m.userId, allReviews, m.isCurrentlyVerified())
    }.sortedByDescending { it.second.averageRating }
  }

  Scaffold(
    topBar = {
      SpaceTopBar(
        title = "Espace Acheteurs & Grossistes",
        subtitle = "Accès gratuit • Contacts directs & appels d'offres",
        containerColor = BuyerBannerColor,
        onBack = onBack,
      )
    },
    floatingActionButton = {
      if (selectedTab == 1) {
        FloatingActionButton(
          onClick = { showOrderForm = true },
          containerColor = TerracottaOrange,
          contentColor = Color.White,
          modifier = Modifier.testTag("buyer_add_order_fab"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Publier un appel d'offres",
          )
        }
      }
    },
    containerColor = WarmWhiteBg,
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 12.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = TerracottaOrange,
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Récoltes dispo", maxLines = 1) },
          modifier = Modifier.testTag("buyer_tab_stocks"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Appels d'offres", maxLines = 1) },
          modifier = Modifier.testTag("buyer_tab_orders"),
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Logistique", maxLines = 1) },
          modifier = Modifier.testTag("buyer_tab_logistics"),
        )
        Tab(
          selected = selectedTab == 3,
          onClick = { selectedTab = 3 },
          text = { Text("Payeurs", maxLines = 1) },
          modifier = Modifier.testTag("buyer_tab_payers"),
        )
      }

      when (selectedTab) {
        0 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!isVerified) {
            item {
              VerifiedPerkBanner(
                badgeLabel = "Acheteur Sérieux",
                title = "Débloquez les contacts directs des Producteurs Vérifiés",
                description = "Gratuitement, vous consultez les récoltes (prix, quantités, régions) et recevez les alertes. Activez « Acheteur Sérieux » pour voir les numéros directs et poster vos appels d'offres sans limite.",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          item {
            OutlinedTextField(
              value = stockQuery,
              onValueChange = { stockQuery = it },
              label = { Text("Rechercher une culture ou une région") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("buyer_stock_search_input"),
            )
          }
          item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(
                selected = stockFamilyFilter == null,
                onClick = { stockFamilyFilter = null },
                label = { Text("Toutes") },
                modifier = Modifier.heightIn(min = 48.dp),
              )
              CropFamily.entries.forEach { fam ->
                FilterChip(
                  selected = stockFamilyFilter == fam,
                  onClick = { stockFamilyFilter = fam },
                  label = { Text(fam.shortLabel) },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
          if (flashStocks.isNotEmpty()) {
            item {
              Surface(
                color = AlertRedContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AlertRed, modifier = Modifier.size(18.dp))
                    Text("Alertes « Vente flash » (${flashStocks.size})", fontWeight = FontWeight.Bold, color = AlertRed)
                  }
                  flashStocks.take(3).forEach { s ->
                    Text(
                      "• ${s.cropTag} (${s.tonnageEstimated} t) — ${s.villageCity} • ${formatHoursRemainingLabel(s.freshnessHoursLeft)}",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                }
              }
            }
          }
          if (availableStocks.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.Eco,
                title = "Aucune récolte disponible",
                body = "Les nouvelles récoltes publiées par les producteurs apparaîtront ici avec notification automatique.",
              )
            }
          } else {
            items(availableStocks, key = { "stk_${it.id}" }) { stock ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(
                        "${stock.cropTag} • ${String.format(Locale.FRENCH, "%.1f", stock.tonnageEstimated)} t",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark,
                      )
                      Text(
                        "${stock.ownerName} • ${stock.villageCity.ifBlank { "Côte d'Ivoire" }} • Dispo ${stock.availableDateIso}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    VerifiedStatusPill(
                      label = if (stock.isOwnerVerified) "Producteur Vérifié" else "Standard",
                      verified = stock.isOwnerVerified,
                    )
                  }
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CropFamilyBadge(family = CropFamily.fromKey(stock.cropFamily))
                    if (stock.priceFcfaPerKg > 0L) {
                      Surface(color = SageContainer, shape = RoundedCornerShape(999.dp)) {
                        Text(
                          "${formatFcfa(stock.priceFcfaPerKg)} / kg",
                          style = MaterialTheme.typography.labelSmall,
                          color = ForestGreenDark,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                  }
                  if (stock.producerPhone.isNotBlank()) {
                    Button(
                      onClick = {
                        openWhatsAppDirect(
                          context,
                          stock.producerPhone,
                          "Bonjour ${stock.ownerName}, je suis intéressé par votre lot de ${stock.tonnageEstimated} t de ${stock.cropTag} (${stock.villageCity}) sur AgriCI.",
                        )
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(8.dp))
                      Text("Contacter sur WhatsApp", fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }
          }
        }

        1 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!isVerified) {
            item {
              VerifiedPerkBanner(
                badgeLabel = "Acheteur Sérieux",
                title = "Publiez vos demandes d'achat sans limite",
                description = "Le badge « Acheteur Sérieux » valide vos papiers d'entreprise et votre fiabilité de paiement pour publier des appels d'offres illimités et contractualiser.",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          if (orderCalls.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.ShoppingCart,
                title = "Aucun appel d'offres publié",
                body = "Publiez un besoin précis (ex. « Cherche 20 t de maïs sec avant le 15 ») avec paiement sécurisé à la livraison.",
              )
            }
          } else {
            items(orderCalls, key = { it.id }) { order ->
              val fam = CropFamily.fromKey(order.cropFamily)
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(
                        "Cherche ${String.format(Locale.FRENCH, "%.1f", order.quantityTons)} t de ${order.cropTag}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BuyerBannerColor,
                      )
                      Text(
                        "${order.buyerName} • ${order.region} • Avant ${order.deadlineDateIso}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (order.buyerId == profile.userId) {
                      IconButton(onClick = { onDeleteOrderCall(order.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = AlertRed)
                      }
                    }
                  }
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CropFamilyBadge(family = fam)
                    VerifiedStatusPill(label = if (order.isBuyerVerified) "Acheteur Sérieux" else "Standard", verified = order.isBuyerVerified)
                    Surface(color = SageContainer, shape = RoundedCornerShape(999.dp)) {
                      Text(
                        text = if (order.paymentMode == "instantane_livraison") "Paiement instantané à la livraison" else "Paiement sécurisé à la livraison",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  if (order.caliberSpec.isNotBlank()) {
                    Text("Spécification : ${order.caliberSpec}", style = MaterialTheme.typography.bodySmall)
                  }
                  if (order.offeredPriceFcfaPerKg > 0L) {
                    Text("Prix indicatif contrat : ${formatFcfa(order.offeredPriceFcfaPerKg)} / kg", style = MaterialTheme.typography.labelMedium, color = ForestGreenDark, fontWeight = FontWeight.Bold)
                  }
                  if (order.notes.isNotBlank()) {
                    Text(order.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = {
                        openWhatsAppDirect(
                          context,
                          order.buyerPhone,
                          "Bonjour ${order.buyerName}, je réponds à votre appel d'offres AgriCI : ${order.quantityTons} t de ${order.cropTag} (${order.region}).",
                        )
                      },
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                      Text("Proposer un lot")
                    }
                    OutlinedButton(
                      onClick = { onOpenReviews(order.buyerId, order.buyerName, order.isBuyerVerified) },
                      modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Avis payeur")
                    }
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
                badgeLabel = "Acheteur Sérieux",
                title = "Outils contrats, achats & transport réservés",
                description = "Activez le badge « Acheteur Sérieux » pour accéder au calculateur logistique complet et réserver directement des transporteurs partenaires.",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          item {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.2.dp, TerracottaOrange.copy(alpha = 0.28f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Calculateur logistique & réservation transport", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BuyerBannerColor)
                CropFamilySelectorRow(selectedFamily = calcFamily, onSelect = { calcFamily = it; calcVehicleOverride = null })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = calcTons,
                    onValueChange = { calcTons = it },
                    label = { Text("Tonnage (t)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = true,
                    modifier = Modifier.weight(1f),
                  )
                  OutlinedTextField(
                    value = calcDistance,
                    onValueChange = { calcDistance = it },
                    label = { Text("Distance (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = true,
                    modifier = Modifier.weight(1f),
                  )
                }
                Text("Type de véhicule :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  RoleWorkflowConstants.VEHICLE_TYPES.forEach { v ->
                    FilterChip(
                      selected = (calcVehicleOverride ?: logisticsEstimate.recommendedVehicle) == v,
                      onClick = { calcVehicleOverride = v },
                      label = { Text(v) },
                      modifier = Modifier.heightIn(min = 48.dp),
                    )
                  }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Option chaîne de froid (maraîchage)")
                  Switch(checked = calcColdChain, onCheckedChange = { calcColdChain = it })
                }
                Surface(
                  color = ApricotContainer.copy(alpha = 0.65f),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Estimation totale transport", style = MaterialTheme.typography.labelMedium, color = TerracottaDark)
                    Text(
                      formatFcfa(logisticsEstimate.totalCostFcfa),
                      style = MaterialTheme.typography.headlineSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = BuyerBannerColor,
                    )
                    Text("Véhicule : ${logisticsEstimate.recommendedVehicle} • ${logisticsEstimate.tripsNeeded} trajet(s)", style = MaterialTheme.typography.bodySmall)
                    if (logisticsEstimate.coldChainSurchargeFcfa > 0L) {
                      Text("Inclus chaîne de froid : ${formatFcfa(logisticsEstimate.coldChainSurchargeFcfa)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(logisticsEstimate.paymentRecommendation, style = MaterialTheme.typography.labelSmall, color = ForestGreenDark, fontWeight = FontWeight.Bold)
                    Text(logisticsEstimate.urgencyHint, style = MaterialTheme.typography.labelSmall, color = TerracottaDark)
                  }
                }
                Button(
                  onClick = {
                    openWhatsAppDirect(
                      context,
                      "2250153317298",
                      "Bonjour AgriCI Transport, je souhaite réserver un ${logisticsEstimate.recommendedVehicle} pour ${calcTons} t sur ${calcDistance} km (${calcFamily.label}). Estimation : ${formatFcfa(logisticsEstimate.totalCostFcfa)}.",
                    )
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reserve_carrier_button"),
                ) {
                  Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Réserver un transporteur partenaire", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        3 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            Text("Score public de rapidité de paiement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BuyerBannerColor)
            Text("Basé sur les notations croisées (« Rapidité de paiement » & « Transaction ») des membres vérifiés.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          items(payerScores.take(30), key = { it.first.userId }) { (member, score) ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, if (score.isTrusted) ForestGreen.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(member.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text("${member.role} • ${member.cityCommune.ifBlank { "Côte d'Ivoire" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                    Text(
                      text = if (score.paymentReviewsCount > 0) {
                        "${String.format(Locale.FRENCH, "%.1f", score.averageRating)}/5 (${score.paymentReviewsCount} avis) • ${score.badgeLabel}"
                      } else score.badgeLabel,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (score.badgeLabel.contains("Vigilance")) AlertRed else ForestGreenDark,
                    )
                  }
                }
                OutlinedButton(
                  onClick = { onOpenReviews(member.userId, member.displayName, member.isCurrentlyVerified()) },
                  modifier = Modifier.heightIn(min = 48.dp),
                ) {
                  Text("Noter")
                }
              }
            }
          }
        }
      }
    }
  }

  if (showOrderForm) {
    BuyerOrderCallFormSheet(
      profile = profile,
      isVerified = isVerified,
      onDismiss = { showOrderForm = false },
      onSave = { call -> onSaveOrderCall(call) { showOrderForm = false } },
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BuyerOrderCallFormSheet(
  profile: UserProfile,
  isVerified: Boolean,
  onDismiss: () -> Unit,
  onSave: (BuyerOrderCall) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var family by remember { mutableStateOf(CropFamily.VIVRIERE_CEREALE) }
  var cropTag by remember { mutableStateOf("Maïs") }
  var quantityTons by remember { mutableStateOf("20") }
  var caliberSpec by remember { mutableStateOf("Sec, grain sain") }
  var deadline by remember { mutableStateOf(todayIsoDate()) }
  var region by remember { mutableStateOf(profile.effectiveCity()) }
  var offeredPrice by remember { mutableStateOf("") }
  var instantPay by remember { mutableStateOf(false) }
  var notes by remember { mutableStateOf("") }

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
      Text("Publier un appel d'offres", style = MaterialTheme.typography.titleLarge, color = BuyerBannerColor, fontWeight = FontWeight.Bold)
      CropFamilySelectorRow(
        selectedFamily = family,
        onSelect = {
          family = it
          cropTag = it.sampleCrops.first()
          instantPay = it == CropFamily.MARAICHERE_PERISSABLE
        },
      )
      OutlinedTextField(value = cropTag, onValueChange = { cropTag = it }, label = { Text("Denrée recherchée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = quantityTons, onValueChange = { quantityTons = it }, label = { Text("Quantité (t)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(value = offeredPrice, onValueChange = { offeredPrice = it }, label = { Text("Prix/kg (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
      }
      OutlinedTextField(value = caliberSpec, onValueChange = { caliberSpec = it }, label = { Text("Calibre / qualité exigée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Avant le (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Zone de livraison") }, singleLine = true, modifier = Modifier.weight(1f))
      }
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Paiement instantané à la livraison (maraîchage)")
        Switch(checked = instantPay, onCheckedChange = { instantPay = it })
      }
      OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Conditions du contrat (optionnel)") }, modifier = Modifier.fillMaxWidth())
      Button(
        onClick = {
          onSave(
            BuyerOrderCall(
              buyerId = profile.userId,
              buyerName = profile.displayName,
              isBuyerVerified = isVerified,
              buyerPhone = profile.whatsappNumber.ifBlank { profile.phoneNumber },
              cropTag = cropTag.trim().ifBlank { family.sampleCrops.first() },
              cropFamily = family.key,
              quantityTons = quantityTons.replace(',', '.').toDoubleOrNull() ?: 1.0,
              caliberSpec = caliberSpec.trim(),
              deadlineDateIso = deadline.trim().ifBlank { todayIsoDate() },
              region = region.trim(),
              offeredPriceFcfaPerKg = offeredPrice.toLongOrNull() ?: 0L,
              paymentMode = if (instantPay) "instantane_livraison" else "a_la_livraison",
              notes = notes.trim(),
            ),
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_buyer_order_button"),
      ) {
        Text("Publier l'appel d'offres", fontWeight = FontWeight.Bold)
      }
    }
  }
}
