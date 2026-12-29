package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.admin.MarketPriceEntry
import com.example.data.model.DailyTip
import com.example.data.model.DocumentAttachment
import com.example.data.model.UserNotification
import com.example.data.model.VideoAttachment
import com.example.data.model.hasDailyTipForToday
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.WarmWhiteBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdviceAndPricesHubScreen(
  dailyTips: List<DailyTip>,
  notifications: List<UserNotification>,
  prices: List<MarketPriceEntry> = emptyList(),
  isVerifiedUser: Boolean = true,
  isAdmin: Boolean,
  isBusy: Boolean,
  userName: String = "",
  userEmail: String = "",
  isAutoDailyTipEnabled: Boolean = true,
  isGeneratingAutoTip: Boolean = false,
  aiTipStatusNote: String? = null,
  isGeneratingAiPrices: Boolean = false,
  aiPricesStatusNote: String? = null,
  onToggleAutoDailyTip: (Boolean) -> Unit = {},
  onGenerateAiTipNow: () -> Unit = {},
  onRefreshAiPrices: (() -> Unit)? = null,
  onMarkRead: (String) -> Unit,
  onMarkAllRead: (List<UserNotification>) -> Unit,
  onPublishDailyTip: (
    title: String,
    body: String,
    cropTag: String,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    documentItems: List<DocumentAttachment>,
    onDone: () -> Unit,
  ) -> Unit,
  onDeleteDailyTip: (String) -> Unit,
  onOpenMembersDirectory: () -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val memberAlerts = remember(notifications) { notifications.filter { it.type != "daily_tip" } }
  val hasUnread = memberAlerts.any { !it.readState }
  val hasTipToday = remember(dailyTips) { hasDailyTipForToday(dailyTips) }
  var showTipComposer by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = stringResource(R.string.advice_prices_hub_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ForestGreenDark,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (dailyTips.isEmpty()) {
                "1 conseil publié chaque jour par l'administrateur"
              } else {
                "${dailyTips.size} conseil(s) publié(s) par l'administrateur"
              },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("advice_prices_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        actions = {
          if (hasUnread) {
            TextButton(
              onClick = { onMarkAllRead(memberAlerts) },
              modifier = Modifier.testTag("alerts_mark_all_read"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DoneAll,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.alerts_mark_all_read))
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      if (isAdmin && !hasTipToday) {
        ExtendedFloatingActionButton(
          onClick = { showTipComposer = true },
          containerColor = ForestGreen,
          contentColor = Color.White,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.testTag("admin_publish_tip_fab"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.alerts_admin_publish_tip),
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    },
  ) { innerPadding ->
    AdviceAndAlertsContent(
      dailyTips = dailyTips,
      notifications = notifications,
      marketPrices = prices,
      isAdmin = isAdmin,
      onMarkRead = onMarkRead,
      onDeleteDailyTip = onDeleteDailyTip,
      isAutoDailyTipEnabled = isAutoDailyTipEnabled,
      isGeneratingAutoTip = isGeneratingAutoTip,
      aiTipStatusNote = aiTipStatusNote,
      onToggleAutoDailyTip = onToggleAutoDailyTip,
      onGenerateAiTipNow = onGenerateAiTipNow,
      onOpenComposer = { showTipComposer = true },
      modifier = Modifier.padding(innerPadding),
    )
  }

  if (showTipComposer && isAdmin) {
    AdminDailyTipComposerSheet(
      isBusy = isBusy,
      marketPrices = prices,
      onDismiss = { showTipComposer = false },
      onSubmit = { title, body, cropTag, photos, videos, documents ->
        onPublishDailyTip(title, body, cropTag, photos, videos, documents) {
          showTipComposer = false
        }
      },
    )
  }
}
