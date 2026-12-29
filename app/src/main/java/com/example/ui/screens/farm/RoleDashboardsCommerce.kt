package com.example.ui.screens.farm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.formatFcfa
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.CocoaBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LinenContainer
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange

private val BuyerDeep = Color(0xFF7A340E)
private val BuyerGold = Color(0xFFFFE082)
private val SupplierDeep = Color(0xFF0E4552)
private val SupplierTeal = Color(0xFF1D6F7D)
private val SupplierTint = Color(0xFFE0F2F4)

/**
 * Espace Acheteur & Grossiste — Palette Terracotta & Cacao orientée négoce et approvisionnement.
 */
@Composable
internal fun BuyerDashboard(
  data: RoleDashboardData,
  actions: RoleDashboardActions,
  modifier: Modifier = Modifier,
) {
  val locked = !data.isVerified
  val offersCount = remember(data.b2bListings) {
    data.b2bListings.count { it.postKind == "b2b_offer" || it.postKind.isBlank() }
  }
  val latestTip = remember(data.dailyTips) { data.dailyTips.firstOrNull() }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.2.dp, TerracottaOrange.copy(alpha = 0.35f)),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("role_dashboard_buyer"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DashboardHeaderBanner(
        eyebrow = "Bureau d'achat & négoce",
        title = "Espace Acheteur & Grossiste",
        subtitle = if (data.userCity.isNotBlank()) {
          "Approvisionnement actif autour de ${data.userCity}"
        } else {
          "Comparez les cours, sécurisez vos lots et trouvez des producteurs fiables."
        },
        icon = Icons.Rounded.ShoppingCart,
        gradientColors = listOf(BuyerDeep, TerracottaOrange),
        accentColor = BuyerGold,
        trailingBadgeText = "$offersCount offres",
      )

      // All buyer services are free and unlocked.

      // Asymmetric top KPI pair
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DashboardKpiTile(
          label = "Offres actives",
          value = "$offersCount",
          sublabel = "Lots B2B disponibles",
          icon = Icons.Rounded.Inventory2,
          accentColor = TerracottaDark,
          backgroundColor = ApricotContainer.copy(alpha = 0.7f),
          modifier = Modifier.weight(1.15f),
        )
        DashboardKpiTile(
          label = "Membres actifs",
          value = "${data.publicMembersCount}",
          sublabel = "${data.reviews.size} avis partagés",
          icon = Icons.Rounded.VerifiedUser,
          accentColor = CocoaBrown,
          backgroundColor = LinenContainer.copy(alpha = 0.75f),
          modifier = Modifier.weight(1f),
        )
      }

      // Featured Conseils Agricoles card
      Surface(
        color = ApricotContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.25f)),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { actions.onOpenAdviceAndPrices() }
          .testTag("dashboard_tile_advice_prices"),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Conseils Agricoles",
              style = MaterialTheme.typography.labelLarge,
              color = BuyerDeep,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Voir tout →",
              style = MaterialTheme.typography.labelSmall,
              color = TerracottaDark,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = latestTip?.body?.ifBlank { latestTip.title }
              ?: "Consultez les conseils agricoles générés chaque jour par l'IA.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // 2-column sourcing cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DashboardActionCard(
          title = "Marketplace B2B",
          subtitle = "$offersCount offres disponibles",
          icon = Icons.Rounded.Storefront,
          accentColor = TerracottaOrange,
          containerColor = ApricotContainer.copy(alpha = 0.5f),
          locked = false,
          testTag = "dashboard_tile_b2b_market",
          onClick = actions.onOpenMembers,
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Confiance & Avis",
          subtitle = "${data.publicMembersCount} acteurs inscrits",
          icon = Icons.Rounded.Groups,
          accentColor = CocoaBrown,
          containerColor = LinenContainer.copy(alpha = 0.6f),
          locked = false,
          testTag = "dashboard_tile_members_trust",
          onClick = actions.onOpenMembers,
          modifier = Modifier.weight(1f),
        )
      }

      // Secondary horizontal commerce utilities
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CompactPillAction(
          label = "Conseils",
          icon = Icons.Rounded.Eco,
          accent = ForestGreen,
          modifier = Modifier.weight(1f),
          onClick = { actions.onOpenAdviceAndPrices() },
        )
        CompactPillAction(
          label = "Météo zones",
          icon = Icons.Rounded.WbSunny,
          accent = Color(0xFF1565C0),
          modifier = Modifier.weight(1f),
          onClick = actions.onOpenWeather,
        )
        CompactPillAction(
          label = "Experts",
          icon = Icons.Rounded.School,
          accent = TerracottaDark,
          modifier = Modifier.weight(1f),
          onClick = actions.onOpenExperts,
        )
      }

      DashboardLinkRow(
        title = "Appels d'offres, Logistique & Payeurs",
        subtitle = "Paiement à la livraison • ${data.flashSalesCount} vente(s) flash",
        icon = Icons.Rounded.LocalShipping,
        accentColor = TerracottaOrange,
        locked = false,
        badgeText = "${data.orderCallsCount} appels",
        testTag = "dashboard_tile_buyer_space",
        onClick = actions.onOpenBuyerSpace,
      )
    }
  }
}

/**
 * Espace Fournisseur d'intrants — Palette Bleu-Ardoise & Sarcelle orientée distribution B2B et dosage.
 */
@Composable
internal fun SupplierDashboard(
  data: RoleDashboardData,
  actions: RoleDashboardActions,
  modifier: Modifier = Modifier,
) {
  val locked = !data.isVerified
  val requestsCount = remember(data.b2bListings) {
    data.b2bListings.count { it.postKind == "b2b_request" }
  }
  val regionsCount = remember(data.b2bListings) {
    data.b2bListings.map { it.location }.filter { it.isNotBlank() }.distinct().size.coerceAtLeast(1)
  }
  val demandedCrops = remember(data.b2bListings, data.dailyTips) {
    (data.b2bListings.map { it.cropTag } + data.dailyTips.map { it.cropTag })
      .filter { it.isNotBlank() && it != "Général" }
      .distinct()
      .take(6)
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.2.dp, SupplierTeal.copy(alpha = 0.35f)),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("role_dashboard_supplier"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DashboardHeaderBanner(
        eyebrow = "Distribution & intrants",
        title = "Espace Fournisseur d'intrants",
        subtitle = "Ciblez les producteurs actifs, conseillez les doses exactes et répondez à la demande.",
        icon = Icons.Rounded.LocalShipping,
        gradientColors = listOf(SupplierDeep, SupplierTeal),
        accentColor = Color(0xFFB2EBF2),
        trailingBadgeText = "$regionsCount zones",
      )

      // All supplier services are free and unlocked.

      // 3-metric Business Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DashboardKpiTile(
          label = "Clients potentiels",
          value = "${data.publicMembersCount}",
          icon = Icons.Rounded.Groups,
          accentColor = SupplierTeal,
          backgroundColor = SupplierTint.copy(alpha = 0.65f),
          modifier = Modifier.weight(1f),
        )
        DashboardKpiTile(
          label = "Demandes B2B",
          value = "$requestsCount",
          icon = Icons.Rounded.Inventory2,
          accentColor = TerracottaOrange,
          backgroundColor = ApricotContainer.copy(alpha = 0.6f),
          modifier = Modifier.weight(1f),
        )
        DashboardKpiTile(
          label = "Zones actives",
          value = "$regionsCount",
          icon = Icons.Rounded.LocationOn,
          accentColor = ForestGreen,
          backgroundColor = SageContainer.copy(alpha = 0.6f),
          modifier = Modifier.weight(1f),
        )
      }

      // Split priority actions tailored for suppliers
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DashboardActionCard(
          title = "Calculateurs doses",
          subtitle = "NPK, phyto, pulvérisateur à prescrire",
          icon = Icons.Rounded.Calculate,
          accentColor = SupplierTeal,
          containerColor = SupplierTint.copy(alpha = 0.55f),
          locked = locked,
          testTag = "dashboard_tile_calculators",
          onClick = actions.onOpenCalculators,
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Offres & Demandes",
          subtitle = "Publiez vos intrants et semences B2B",
          icon = Icons.Rounded.Storefront,
          accentColor = TerracottaOrange,
          containerColor = ApricotContainer.copy(alpha = 0.55f),
          locked = false,
          testTag = "dashboard_tile_members_trust",
          onClick = actions.onOpenMembers,
          modifier = Modifier.weight(1f),
        )
      }

      // Demand intelligence strip
      if (demandedCrops.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Cultures les plus actives dans le réseau :",
            style = MaterialTheme.typography.labelMedium,
            color = SupplierDeep,
            fontWeight = FontWeight.Bold,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(demandedCrops) { crop ->
              Surface(
                color = SupplierTint.copy(alpha = 0.7f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.8.dp, SupplierTeal.copy(alpha = 0.28f)),
              ) {
                Text(
                  text = crop,
                  style = MaterialTheme.typography.labelSmall,
                  color = SupplierDeep,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
          }
        }
      }

      DashboardLinkRow(
        title = "Catalogue homologué, QR & Crédit",
        subtitle = "Anti-contrefaçon, stocks par dépôt & fiches dosage",
        icon = Icons.Rounded.Inventory2,
        accentColor = SupplierTeal,
        locked = false,
        badgeText = "${data.inputOffersCount} produits",
        testTag = "dashboard_tile_supplier_space",
        onClick = actions.onOpenSupplierSpace,
      )
      DashboardLinkRow(
        title = "Conseils Agricoles",
        subtitle = "${data.dailyTips.size} conseil(s) publié(s) par l'administrateur",
        icon = Icons.Rounded.Eco,
        accentColor = ForestGreen,
        locked = false,
        badgeText = "${data.dailyTips.size}",
        testTag = "dashboard_tile_advice_prices",
        onClick = { actions.onOpenAdviceAndPrices() },
      )
      DashboardLinkRow(
        title = "Espace Experts & Prescriptions",
        subtitle = "${data.expertPosts.size} publication(s) agronomique(s)",
        icon = Icons.Rounded.School,
        accentColor = SupplierTeal,
        locked = locked,
        testTag = "dashboard_tile_experts",
        onClick = actions.onOpenExperts,
      )
    }
  }
}

@Composable
internal fun CompactPillAction(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = accent.copy(alpha = 0.1f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.26f)),
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = accent,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
