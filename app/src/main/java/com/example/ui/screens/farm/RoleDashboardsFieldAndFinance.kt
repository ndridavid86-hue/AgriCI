package com.example.ui.screens.farm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.formatFcfa
import com.example.farm.computeFinanceSummary
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import java.util.Locale

private val AgroClinicalDeep = Color(0xFF1A403E)
private val AgroClinicalMid = Color(0xFF286357)
private val AgroClinicalTint = Color(0xFFE1F0EE)

/**
 * Espace Producteur — Cockpit terrain complet (parcelles GPS, météo, rentabilité, conseils & prix).
 */
@Composable
internal fun ProducerDashboard(
  data: RoleDashboardData,
  actions: RoleDashboardActions,
  modifier: Modifier = Modifier,
) {
  val locked = !data.isVerified
  val financeSummary = remember(data.financeEntries) { computeFinanceSummary(data.financeEntries) }
  val totalAreaHa = remember(data.parcels) { data.parcels.sumOf { it.areaSqMeters } / 10_000.0 }
  val latestTip = remember(data.dailyTips) { data.dailyTips.firstOrNull() }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.3f)),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("role_dashboard_producer"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DashboardHeaderBanner(
        eyebrow = "Pilotage d'exploitation",
        title = "Espace Producteur",
        subtitle = if (data.userCity.isNotBlank()) {
          "Suivi parcelles, météo et rentabilité • ${data.userCity}"
        } else {
          "Pilotez vos cultures, vos parcelles GPS et vos revenus agricoles."
        },
        icon = Icons.Rounded.Terrain,
        gradientColors = listOf(ForestGreenDark, ForestGreen),
        accentColor = Color(0xFFFFE082),
        trailingBadgeText = "${data.parcels.size} parcelle(s)",
      )

      if (data.userCrops.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(data.userCrops.take(6)) { crop ->
            Surface(
              color = SageContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = crop,
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreenDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      // All producer services are free and unlocked.

      // 3-column terrain KPI strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DashboardKpiTile(
          label = "Surface GPS",
          value = if (totalAreaHa > 0.0) String.format(Locale.FRENCH, "%.2f ha", totalAreaHa) else "0 ha",
          sublabel = "${data.parcels.size} parcelle(s)",
          icon = Icons.Rounded.Map,
          accentColor = ForestGreen,
          backgroundColor = SageContainer.copy(alpha = 0.65f),
          modifier = Modifier.weight(1f),
        )
        DashboardKpiTile(
          label = "Solde net",
          value = if (financeSummary.netProfitFcfa == 0L) "0 FCFA" else formatFcfa(financeSummary.netProfitFcfa),
          sublabel = if (financeSummary.netProfitFcfa < 0L) "Déficit" else "Rentabilité",
          icon = Icons.Rounded.AccountBalanceWallet,
          accentColor = if (financeSummary.netProfitFcfa < 0L) AlertRed else TerracottaOrange,
          backgroundColor = ApricotContainer.copy(alpha = 0.55f),
          modifier = Modifier.weight(1.1f),
        )
        DashboardKpiTile(
          label = "Suivi journal",
          value = "${data.traceabilityLogs.size}",
          sublabel = "tâches notées",
          icon = Icons.Rounded.VerifiedUser,
          accentColor = ForestGreenDark,
          backgroundColor = SageContainer.copy(alpha = 0.45f),
          modifier = Modifier.weight(0.95f),
        )
      }

      // Featured Conseils Agricoles pulse
      Surface(
        color = SageContainer.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { actions.onOpenAdviceAndPrices() }
          .testTag("dashboard_tile_advice_prices"),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(17.dp))
              Text(
                text = "Conseils Agricoles",
                style = MaterialTheme.typography.labelLarge,
                color = ForestGreenDark,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = "Ouvrir →",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
          }
          if (latestTip != null) {
            Text(
              text = latestTip.body.ifBlank { latestTip.title },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // 2x2 Operational Grid
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardActionCard(
          title = "Parcelles GPS",
          subtitle = "Superficie, rotation & besoins",
          icon = Icons.Rounded.Map,
          accentColor = ForestGreen,
          containerColor = SageContainer.copy(alpha = 0.45f),
          locked = false,
          testTag = "dashboard_tile_gps_parcels",
          onClick = actions.onOpenGpsParcels,
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Météo parcelle",
          subtitle = "Pluie, vent & alertes semis",
          icon = Icons.Rounded.WbSunny,
          accentColor = Color(0xFF1565C0),
          containerColor = Color(0xFFE3F2FD).copy(alpha = 0.65f),
          locked = false,
          testTag = "dashboard_tile_weather",
          onClick = actions.onOpenWeather,
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardActionCard(
          title = "Comptabilité",
          subtitle = "Dépenses, ventes & marge",
          icon = Icons.Rounded.AccountBalanceWallet,
          accentColor = TerracottaOrange,
          containerColor = ApricotContainer.copy(alpha = 0.5f),
          locked = false,
          testTag = "dashboard_tile_finance",
          onClick = actions.onOpenFinance,
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Traçabilité",
          subtitle = "Calendrier cultural & export",
          icon = Icons.Rounded.VerifiedUser,
          accentColor = ForestGreenDark,
          containerColor = SageContainer.copy(alpha = 0.4f),
          locked = false,
          testTag = "dashboard_tile_traceability",
          onClick = actions.onOpenTraceability,
          modifier = Modifier.weight(1f),
        )
      }

      // Utility pills row
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CompactPillAction(
          label = "Calculateurs",
          icon = Icons.Rounded.Calculate,
          accent = TerracottaOrange,
          modifier = Modifier.weight(1f),
          onClick = actions.onOpenCalculators,
        )
        CompactPillAction(
          label = "Experts",
          icon = Icons.Rounded.School,
          accent = ForestGreen,
          modifier = Modifier.weight(1f),
          onClick = actions.onOpenExperts,
        )
        CompactPillAction(
          label = "Guides PDF",
          icon = Icons.Rounded.AutoStories,
          accent = ForestGreenDark,
          modifier = Modifier.weight(1f),
          onClick = actions.onOpenGuides,
        )
      }

      DashboardLinkRow(
        title = "Stocks (3 clics), Passeport & Cultures",
        subtitle = "Formulaires segmentés, mode hors-ligne & recommandations",
        icon = Icons.Rounded.VerifiedUser,
        accentColor = ForestGreen,
        locked = false,
        badgeText = "${data.stocksCount} lots",
        testTag = "dashboard_tile_producer_space",
        onClick = actions.onOpenProducerSpace,
      )
    }
  }
}

/**
 * Espace Conseiller agricole & Expert — Pôle clinique, veille sanitaire et audits de parcelles.
 */
@Composable
internal fun AgronomistDashboard(
  data: RoleDashboardData,
  actions: RoleDashboardActions,
  modifier: Modifier = Modifier,
) {
  val locked = !data.isVerified
  val latestAlert = remember(data.expertPosts) { data.expertPosts.firstOrNull() }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.2.dp, AgroClinicalMid.copy(alpha = 0.38f)),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("role_dashboard_agronomist"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DashboardHeaderBanner(
        eyebrow = "Pôle conseil & diagnostics",
        title = "Espace Conseiller agricole",
        subtitle = "Publiez vos bulletins phytosanitaires, encadrez les producteurs et auditez les parcelles.",
        icon = Icons.Rounded.School,
        gradientColors = listOf(AgroClinicalDeep, AgroClinicalMid),
        accentColor = Color(0xFFFFD180),
        trailingBadgeText = "${data.expertPosts.size} alertes",
      )

      // All advisor services are free and unlocked.

      // Clinical KPI Trio
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardKpiTile(
          label = "Bulletins",
          value = "${data.expertPosts.size}",
          icon = Icons.Rounded.School,
          accentColor = AgroClinicalMid,
          backgroundColor = AgroClinicalTint.copy(alpha = 0.65f),
          modifier = Modifier.weight(1f),
        )
        DashboardKpiTile(
          label = "Conseils jour",
          value = "${data.dailyTips.size}",
          icon = Icons.Rounded.Eco,
          accentColor = ForestGreen,
          backgroundColor = SageContainer.copy(alpha = 0.6f),
          modifier = Modifier.weight(1f),
        )
        DashboardKpiTile(
          label = "Audits tracés",
          value = "${data.traceabilityLogs.size}",
          icon = Icons.Rounded.VerifiedUser,
          accentColor = TerracottaOrange,
          backgroundColor = ApricotContainer.copy(alpha = 0.55f),
          modifier = Modifier.weight(1f),
        )
      }

      // Featured Expert Network Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Brush.linearGradient(listOf(AgroClinicalDeep.copy(alpha = 0.92f), ForestGreen)))
          .clickable(onClick = actions.onOpenExperts)
          .padding(14.dp)
          .testTag("dashboard_tile_experts"),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Réseau Experts & Alertes sanitaires",
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFFFFE082),
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = latestAlert?.title?.ifBlank { "Publiez des diagnostics et répondez aux questions terrain." }
              ?: "Publiez des diagnostics et répondez aux questions terrain.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // 2x2 Advisory Grid
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardActionCard(
          title = "Conseils Agricoles",
          subtitle = "Veille agronomique quotidienne",
          icon = Icons.Rounded.Eco,
          accentColor = ForestGreen,
          containerColor = SageContainer.copy(alpha = 0.5f),
          locked = false,
          testTag = "dashboard_tile_advice_prices",
          onClick = { actions.onOpenAdviceAndPrices() },
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Météo risque",
          subtitle = "Humidité, pluie & maladies",
          icon = Icons.Rounded.WbSunny,
          accentColor = Color(0xFF1565C0),
          containerColor = Color(0xFFE3F2FD).copy(alpha = 0.65f),
          locked = false,
          testTag = "dashboard_tile_weather",
          onClick = actions.onOpenWeather,
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardActionCard(
          title = "Traçabilité",
          subtitle = "Calendriers & certifications",
          icon = Icons.Rounded.VerifiedUser,
          accentColor = AgroClinicalMid,
          containerColor = AgroClinicalTint.copy(alpha = 0.55f),
          locked = locked,
          testTag = "dashboard_tile_traceability",
          onClick = actions.onOpenTraceability,
          modifier = Modifier.weight(1f),
        )
        DashboardActionCard(
          title = "Parcelles GPS",
          subtitle = "Surfaces & rotations",
          icon = Icons.Rounded.Map,
          accentColor = ForestGreenDark,
          containerColor = SageContainer.copy(alpha = 0.4f),
          locked = locked,
          testTag = "dashboard_tile_gps_parcels",
          onClick = actions.onOpenGpsParcels,
          modifier = Modifier.weight(1f),
        )
      }

      DashboardLinkRow(
        title = "Télé-diagnostic photo & WhatsApp",
        subtitle = "Diagnostics chiffrés (coût vs gain) & suivi des parcelles",
        icon = Icons.Rounded.School,
        accentColor = AgroClinicalMid,
        locked = false,
        badgeText = "${data.openDiagnosticsCount} ouverts",
        testTag = "dashboard_tile_advisor_space",
        onClick = actions.onOpenAdvisorSpace,
      )

      DashboardLinkRow(
        title = "Calculateurs de doses agricoles",
        subtitle = "Estimez engrais, bouillies et surfaces avec précision",
        icon = Icons.Rounded.Calculate,
        accentColor = TerracottaOrange,
        locked = locked,
        testTag = "dashboard_tile_calculators",
        onClick = actions.onOpenCalculators,
      )
    }
  }
}
