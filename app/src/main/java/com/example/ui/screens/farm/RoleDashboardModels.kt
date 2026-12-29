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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.admin.MarketPriceEntry
import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
import com.example.farm.ExpertPost
import com.example.farm.FarmFinanceEntry
import com.example.farm.FarmParcel
import com.example.farm.TraceabilityLog
import com.example.farm.UserReview
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ForestGreenDark

data class RoleDashboardData(
  val userRole: String,
  val isVerified: Boolean,
  val userCity: String = "",
  val userCrops: List<String> = emptyList(),
  val marketPrices: List<MarketPriceEntry> = emptyList(),
  val parcels: List<FarmParcel> = emptyList(),
  val financeEntries: List<FarmFinanceEntry> = emptyList(),
  val traceabilityLogs: List<TraceabilityLog> = emptyList(),
  val expertPosts: List<ExpertPost> = emptyList(),
  val dailyTips: List<DailyTip> = emptyList(),
  val b2bListings: List<CommunityPost> = emptyList(),
  val publicMembersCount: Int = 0,
  val verifiedMembersCount: Int = 0,
  val reviews: List<UserReview> = emptyList(),
  val guidesCount: Int = 0,
  val stocksCount: Int = 0,
  val flashSalesCount: Int = 0,
  val orderCallsCount: Int = 0,
  val inputOffersCount: Int = 0,
  val openDiagnosticsCount: Int = 0,
)

data class RoleDashboardActions(
  val onOpenAdviceAndPrices: () -> Unit,
  val onOpenGpsParcels: () -> Unit,
  val onOpenFinance: () -> Unit,
  val onOpenTraceability: () -> Unit,
  val onOpenExperts: () -> Unit,
  val onOpenWeather: () -> Unit,
  val onOpenMembers: () -> Unit,
  val onOpenCalculators: () -> Unit,
  val onOpenGuides: () -> Unit = {},
  val onOpenProducerSpace: () -> Unit = {},
  val onOpenBuyerSpace: () -> Unit = {},
  val onOpenSupplierSpace: () -> Unit = {},
  val onOpenAdvisorSpace: () -> Unit = {},
)

@Composable
internal fun DashboardHeaderBanner(
  eyebrow: String,
  title: String,
  subtitle: String,
  icon: ImageVector,
  gradientColors: List<Color>,
  accentColor: Color,
  trailingBadgeText: String? = null,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Brush.linearGradient(gradientColors))
      .padding(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color.White.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(24.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = eyebrow.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.88f),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (!trailingBadgeText.isNullOrBlank()) {
        Surface(
          color = Color.White.copy(alpha = 0.18f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = trailingBadgeText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
internal fun DashboardKpiTile(
  label: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  backgroundColor: Color,
  sublabel: String? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = backgroundColor,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = ForestGreenDark,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!sublabel.isNullOrBlank()) {
        Text(
          text = sublabel,
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
internal fun DashboardActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  containerColor: Color,
  locked: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (locked) AlertRedContainer.copy(alpha = 0.45f) else containerColor,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(
      1.dp,
      if (locked) AlertRed.copy(alpha = 0.28f) else accentColor.copy(alpha = 0.25f),
    ),
    modifier = modifier
      .heightIn(min = 68.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (locked) AlertRed.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (locked) AlertRed else accentColor,
            modifier = Modifier.size(18.dp),
          )
        }
        if (locked) {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Membre vérifié requis",
            tint = AlertRed,
            modifier = Modifier.size(14.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = if (locked) AlertRed else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun DashboardLinkRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  locked: Boolean,
  badgeText: String? = null,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (locked) AlertRedContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(
      1.dp,
      if (locked) AlertRed.copy(alpha = 0.24f) else accentColor.copy(alpha = 0.2f),
    ),
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(if (locked) AlertRed.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (locked) AlertRed else accentColor,
          modifier = Modifier.size(19.dp),
        )
      }
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = if (locked) AlertRed else MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (!badgeText.isNullOrBlank()) {
        Surface(
          color = if (locked) AlertRedContainer else accentColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = if (locked) AlertRed else accentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Spacer(Modifier.width(4.dp))
      }
      Icon(
        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = if (locked) AlertRed else accentColor,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
internal fun DashboardLockedBanner(text: String) {
  // Intentionally empty: all services are free for everyone.
}
