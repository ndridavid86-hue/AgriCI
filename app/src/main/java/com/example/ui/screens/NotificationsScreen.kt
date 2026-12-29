package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.admin.MarketPriceEntry
import com.example.ai.ADVICE_SECTION_PRICES_HEADER
import com.example.ai.ADVICE_SECTION_SOURCES_HEADER
import com.example.ai.ADVICE_SECTION_TRAINING_HEADER
import com.example.ai.DailyAgroAutoPublisher
import com.example.ai.PeakHourSlot
import com.example.ai.UNAVAILABLE_PRICE_LABEL
import com.example.data.model.DailyTip
import com.example.data.model.DocumentAttachment
import com.example.data.model.IvorianConstants
import com.example.data.model.UserNotification
import com.example.data.model.VideoAttachment
import com.example.data.model.formatFcfa
import com.example.data.model.hasDailyTipForToday
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CropFilterPill
import com.example.ui.components.DocumentAttachmentCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.VideoAttachmentChipCard
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.components.compressImageToDataUri
import com.example.ui.components.createLiveMediaUri
import com.example.ui.components.extractDocumentAttachment
import com.example.ui.components.extractVideoAttachment
import com.example.ui.components.formatRelativeFrenchTime
import com.example.ui.components.openDocumentAttachment
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
  dailyTips: List<DailyTip>,
  notifications: List<UserNotification>,
  marketPrices: List<MarketPriceEntry> = emptyList(),
  isAdmin: Boolean,
  isBusy: Boolean,
  onBack: () -> Unit,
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
  isAutoDailyTipEnabled: Boolean = true,
  isGeneratingAutoTip: Boolean = false,
  aiTipStatusNote: String? = null,
  onToggleAutoDailyTip: (Boolean) -> Unit = {},
  onGenerateAiTipNow: () -> Unit = {},
) {
  BackHandler(onBack = onBack)

  val memberAlerts = notifications.filter { it.type != "daily_tip" }
  val hasUnread = memberAlerts.any { !it.readState }
  val hasTipToday = remember(dailyTips) { hasDailyTipForToday(dailyTips) }
  var showComposer by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.alerts_title),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("alerts_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Retour",
            )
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
          onClick = { showComposer = true },
          containerColor = ForestGreen,
          contentColor = Color.White,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.testTag("alerts_admin_publish_tip_fab"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.alerts_admin_publish_tip))
        }
      }
    },
  ) { innerPadding ->
    AdviceAndAlertsContent(
      dailyTips = dailyTips,
      notifications = notifications,
      marketPrices = marketPrices,
      isAdmin = isAdmin,
      onMarkRead = onMarkRead,
      onDeleteDailyTip = onDeleteDailyTip,
      isAutoDailyTipEnabled = isAutoDailyTipEnabled,
      isGeneratingAutoTip = isGeneratingAutoTip,
      aiTipStatusNote = aiTipStatusNote,
      onToggleAutoDailyTip = onToggleAutoDailyTip,
      onGenerateAiTipNow = onGenerateAiTipNow,
      onOpenComposer = { showComposer = true },
      modifier = Modifier.padding(innerPadding),
    )
  }

  if (showComposer && isAdmin) {
    AdminDailyTipComposerSheet(
      isBusy = isBusy,
      marketPrices = marketPrices,
      onDismiss = { showComposer = false },
      onSubmit = { title, body, cropTag, photos, videos, documents ->
        onPublishDailyTip(title, body, cropTag, photos, videos, documents) {
          showComposer = false
        }
      },
    )
  }
}

@Composable
fun AdviceAndAlertsContent(
  dailyTips: List<DailyTip>,
  notifications: List<UserNotification>,
  marketPrices: List<MarketPriceEntry> = emptyList(),
  isAdmin: Boolean,
  onMarkRead: (String) -> Unit,
  onDeleteDailyTip: (String) -> Unit,
  isAutoDailyTipEnabled: Boolean = true,
  isGeneratingAutoTip: Boolean = false,
  aiTipStatusNote: String? = null,
  onToggleAutoDailyTip: (Boolean) -> Unit = {},
  onGenerateAiTipNow: () -> Unit = {},
  onOpenComposer: () -> Unit = {},
  headerSlot: (@Composable () -> Unit)? = null,
  extraFooterItems: (LazyListScope.() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val memberAlerts = notifications.filter { it.type != "daily_tip" }
  var selectedCrop by remember { mutableStateOf("Toutes") }
  val availableCrops = remember(dailyTips) {
    listOf("Toutes") + dailyTips.map { it.cropTag }.filter { it.isNotBlank() }.distinct().sorted()
  }
  val filteredTips = remember(dailyTips, selectedCrop) {
    if (selectedCrop == "Toutes") dailyTips else dailyTips.filter { it.cropTag.equals(selectedCrop, ignoreCase = true) }
  }

  if (dailyTips.isEmpty() && memberAlerts.isEmpty() && headerSlot == null && extraFooterItems == null && !isAdmin) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .padding(20.dp),
      contentAlignment = Alignment.Center,
    ) {
      EmptyStatePanel(
        icon = Icons.Rounded.Eco,
        title = "Aucun conseil publié aujourd'hui",
        body = "Le conseil agricole du jour est publié une fois par jour par l'administrateur, avec texte, image ou vidéo.",
      )
    }
  } else {
    LazyColumn(
      modifier = modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (headerSlot != null) {
        item { headerSlot() }
      }
        if (isAdmin) {
          item {
            AdminDailyTipStatusPanel(
              hasTipToday = hasDailyTipForToday(dailyTips),
              onOpenComposer = onOpenComposer,
            )
          }
        }

        if (dailyTips.isNotEmpty()) {
          if (availableCrops.size > 2) {
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableCrops) { crop ->
                  CropFilterPill(
                    label = crop,
                    selected = selectedCrop == crop,
                    onClick = { selectedCrop = crop },
                  )
                }
              }
            }
          }
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = stringResource(R.string.alerts_section_daily),
                style = MaterialTheme.typography.titleSmall,
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
              )
              if (isAdmin) {
                Surface(
                  color = SageContainer,
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.VerifiedUser,
                      contentDescription = null,
                      tint = ForestGreen,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = stringResource(R.string.alerts_admin_badge),
                      style = MaterialTheme.typography.labelSmall,
                      color = ForestGreen,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
            }
          }
          items(filteredTips, key = { it.id.ifBlank { it.title } }) { tip ->
            OfficialDailyTipCard(
              tip = tip,
              marketPrices = marketPrices,
              canDelete = isAdmin && tip.id.isNotBlank() && !tip.id.startsWith("seed_") && !tip.id.startsWith("ai_local_"),
              onDelete = { onDeleteDailyTip(tip.id) },
            )
          }
        }

        if (memberAlerts.isNotEmpty()) {
          item {
            Spacer(Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.alerts_section_members),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
          }
          items(memberAlerts, key = { it.id.ifBlank { it.title + it.body } }) { alert ->
            MemberAlertCard(
              notification = alert,
              onClick = { if (!alert.readState && alert.id.isNotBlank()) onMarkRead(alert.id) },
            )
          }
        }

        if (extraFooterItems != null) {
          extraFooterItems()
        }
      }
    }
  }

@Composable
private fun AdminDailyTipStatusPanel(
  hasTipToday: Boolean,
  onOpenComposer: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("admin_daily_tip_status_panel"),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.35f)),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(SageContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.VerifiedUser,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(20.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.alerts_ai_auto_title),
              style = MaterialTheme.typography.titleSmall,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = stringResource(R.string.alerts_ai_auto_subtitle),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Surface(
        color = if (hasTipToday) SageContainer else TerracottaOrange.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
          0.8.dp,
          if (hasTipToday) ForestGreen.copy(alpha = 0.4f) else TerracottaOrange.copy(alpha = 0.55f),
        ),
      ) {
        Text(
          text = if (hasTipToday) "Publié aujourd'hui (1/1)" else "En attente de publication (0/1)",
          style = MaterialTheme.typography.labelSmall,
          color = if (hasTipToday) ForestGreenDark else TerracottaOrange,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }

      if (hasTipToday) {
        Text(
          text = "Le conseil agricole du jour a déjà été publié. Supprimez-le ci-dessous si vous souhaitez le remplacer.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Button(
          onClick = onOpenComposer,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("admin_open_daily_tip_composer_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.alerts_ai_generate_now),
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun OfficialDailyTipCard(
  tip: DailyTip,
  marketPrices: List<MarketPriceEntry>,
  canDelete: Boolean,
  onDelete: () -> Unit,
) {
  val context = LocalContext.current
  val docOpenError = stringResource(R.string.alerts_tip_doc_open_error)
  var previewPhoto by remember { mutableStateOf<String?>(null) }
  var previewVideo by remember { mutableStateOf<VideoAttachment?>(null) }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .testTag("daily_tip_card_${tip.id}"),
    color = SageContainer,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.5.dp, ForestGreen.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ForestGreen),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Eco,
            contentDescription = "Conseil agricole officiel",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
          )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = tip.title,
              style = MaterialTheme.typography.titleSmall,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            if (canDelete) {
              IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("daily_tip_delete_${tip.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = stringResource(R.string.alerts_tip_delete),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          val isLocalAi = tip.id.startsWith("ai_local_")
          Spacer(Modifier.height(4.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (tip.cropTag.isNotBlank()) {
              CategoryBadge(
                label = tip.cropTag,
                backgroundColor = Color.White.copy(alpha = 0.85f),
                contentColor = ForestGreen,
              )
            }
            Surface(
              color = ForestGreen.copy(alpha = 0.12f),
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(0.6.dp, ForestGreen.copy(alpha = 0.35f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.VerifiedUser,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = stringResource(
                    if (isLocalAi) R.string.alerts_ai_local_badge else R.string.alerts_ai_badge,
                  ),
                  style = MaterialTheme.typography.labelSmall,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
          if (tip.body.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            StructuredDailyTipBody(body = tip.body)
          }
        }
      }

      if (tip.photoDataList.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          itemsIndexed(tip.photoDataList) { idx, photo ->
            PlanteurPhoto(
              source = photo,
              contentDescription = "Photo du conseil ${idx + 1}",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { previewPhoto = photo },
            )
          }
        }
      }

      if (tip.videoItems.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          itemsIndexed(tip.videoItems) { _, video ->
            VideoAttachmentChipCard(
              video = video,
              onClick = { previewVideo = video },
            )
          }
        }
      }

      if (tip.documentItems.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          tip.documentItems.forEach { doc ->
            DocumentAttachmentCard(
              doc = doc,
              onClick = {
                if (!openDocumentAttachment(context, doc)) {
                  Toast.makeText(context, docOpenError, Toast.LENGTH_LONG).show()
                }
              },
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))
      Text(
        text = formatRelativeFrenchTime(tip.createdAt),
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreen.copy(alpha = 0.8f),
      )
    }
  }

  previewPhoto?.let { src ->
    FullScreenPhotoDialog(source = src, onDismiss = { previewPhoto = null })
  }
  previewVideo?.let { video ->
    VideoPlayerDialog(video = video, onDismiss = { previewVideo = null })
  }
}

private data class ParsedDailyTipSections(
  val advice: String,
  val training: String,
  val priceLines: List<String>,
  val sources: String,
)

private fun parseDailyTipSections(body: String): ParsedDailyTipSections? {
  val hasStructured = body.contains(ADVICE_SECTION_PRICES_HEADER) ||
    body.contains(ADVICE_SECTION_TRAINING_HEADER)
  if (!hasStructured) return null

  var remaining = body.trim()
  var sources = ""
  val sourcesIdx = remaining.indexOf(ADVICE_SECTION_SOURCES_HEADER)
  if (sourcesIdx >= 0) {
    sources = remaining.substring(sourcesIdx + ADVICE_SECTION_SOURCES_HEADER.length).trim()
    remaining = remaining.substring(0, sourcesIdx).trim()
  }

  var priceLines: List<String> = emptyList()
  val pricesIdx = remaining.indexOf(ADVICE_SECTION_PRICES_HEADER)
  if (pricesIdx >= 0) {
    val block = remaining.substring(pricesIdx + ADVICE_SECTION_PRICES_HEADER.length).trim()
    priceLines = block.lines()
      .map { it.trim().removePrefix("•").removePrefix("-").trim() }
      .filter { it.isNotBlank() }
    remaining = remaining.substring(0, pricesIdx).trim()
  }

  var training = ""
  val trainingIdx = remaining.indexOf(ADVICE_SECTION_TRAINING_HEADER)
  if (trainingIdx >= 0) {
    training = remaining.substring(trainingIdx + ADVICE_SECTION_TRAINING_HEADER.length).trim()
    remaining = remaining.substring(0, trainingIdx).trim()
  }

  return ParsedDailyTipSections(
    advice = remaining,
    training = training,
    priceLines = priceLines,
    sources = sources,
  )
}

@Composable
private fun StructuredDailyTipBody(body: String) {
  val parsed = remember(body) { parseDailyTipSections(body) }
  if (parsed == null) {
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    return
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (parsed.advice.isNotBlank()) {
      Text(
        text = parsed.advice,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    if (parsed.training.isNotBlank()) {
      Surface(
        color = Color.White.copy(alpha = 0.78f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, ForestGreen.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Formation pratique",
            style = MaterialTheme.typography.labelMedium,
            color = ForestGreenDark,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = parsed.training,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    if (parsed.priceLines.isNotEmpty()) {
      Surface(
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, ForestGreen.copy(alpha = 0.3f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("daily_tip_maraichere_prices"),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.TrendingUp,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Prix vérifiés du marché (10 cultures maraîchères)",
              style = MaterialTheme.typography.labelMedium,
              color = ForestGreenDark,
              fontWeight = FontWeight.Bold,
            )
          }
          parsed.priceLines.forEach { line ->
            val colonIdx = line.indexOf(':')
            if (colonIdx > 0) {
              val crop = line.substring(0, colonIdx).trim()
              val detail = line.substring(colonIdx + 1).trim()
              val isUnavailable = detail.contains(UNAVAILABLE_PRICE_LABEL, ignoreCase = true)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Text(
                  text = crop,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.weight(0.42f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = detail,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isUnavailable) MaterialTheme.colorScheme.onSurfaceVariant else ForestGreenDark,
                  fontWeight = if (isUnavailable) FontWeight.Normal else FontWeight.SemiBold,
                  fontStyle = if (isUnavailable) FontStyle.Italic else FontStyle.Normal,
                  modifier = Modifier.weight(0.58f),
                )
              }
            } else {
              Text(
                text = line,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    if (parsed.sources.isNotBlank()) {
      Text(
        text = "Sources : ${parsed.sources}",
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreenDark.copy(alpha = 0.85f),
        fontStyle = FontStyle.Italic,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDailyTipComposerSheet(
  isBusy: Boolean,
  marketPrices: List<MarketPriceEntry> = emptyList(),
  onDismiss: () -> Unit,
  onSubmit: (
    title: String,
    body: String,
    cropTag: String,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    documentItems: List<DocumentAttachment>,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var selectedCrop by remember { mutableStateOf("Maraîchage") }
  val selectedPhotos = remember { mutableStateListOf<String>() }
  val selectedVideos = remember { mutableStateListOf<VideoAttachment>() }
  val selectedDocuments = remember { mutableStateListOf<DocumentAttachment>() }
  var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
  var pendingCameraMode by remember { mutableStateOf<String?>(null) }
  var isProcessingMedia by remember { mutableStateOf(false) }
  var mediaFeedback by remember { mutableStateOf<String?>(null) }

  val galleryPhotosLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(IvorianConstants.MAX_TIP_PHOTOS),
  ) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    scope.launch {
      isProcessingMedia = true
      mediaFeedback = null
      val remaining = (IvorianConstants.MAX_TIP_PHOTOS - selectedPhotos.size).coerceAtLeast(0)
      var added = 0
      uris.take(remaining).forEach { uri ->
        val encoded = compressImageToDataUri(context, uri)
        if (encoded != null) {
          selectedPhotos.add(encoded)
          added++
        }
      }
      if (added == 0 && remaining > 0) {
        mediaFeedback = "Impossible de lire les photos sélectionnées."
      }
      isProcessingMedia = false
    }
  }

  val galleryVideosLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(IvorianConstants.MAX_TIP_VIDEOS),
  ) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    scope.launch {
      isProcessingMedia = true
      mediaFeedback = null
      val remaining = (IvorianConstants.MAX_TIP_VIDEOS - selectedVideos.size).coerceAtLeast(0)
      uris.take(remaining).forEach { uri ->
        val video = extractVideoAttachment(context, uri, isLive = false)
        selectedVideos.add(video)
      }
      isProcessingMedia = false
    }
  }

  val documentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    if (selectedDocuments.size >= IvorianConstants.MAX_TIP_DOCUMENTS) {
      mediaFeedback = "Limite de ${IvorianConstants.MAX_TIP_DOCUMENTS} documents atteinte."
      return@rememberLauncherForActivityResult
    }
    val doc = extractDocumentAttachment(context, uri)
    if (doc != null) {
      selectedDocuments.add(doc)
      mediaFeedback = null
    } else {
      mediaFeedback = "Impossible d'ajouter ce document."
    }
  }

  val takePictureLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val uri = pendingCaptureUri
    pendingCaptureUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    if (selectedPhotos.size >= IvorianConstants.MAX_TIP_PHOTOS) return@rememberLauncherForActivityResult
    scope.launch {
      isProcessingMedia = true
      val encoded = compressImageToDataUri(context, uri)
      if (encoded != null) {
        selectedPhotos.add(encoded)
        mediaFeedback = null
      } else {
        mediaFeedback = "Impossible de traiter la photo prise."
      }
      isProcessingMedia = false
    }
  }

  val captureVideoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CaptureVideo(),
  ) { success ->
    val uri = pendingCaptureUri
    pendingCaptureUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    if (selectedVideos.size >= IvorianConstants.MAX_TIP_VIDEOS) return@rememberLauncherForActivityResult
    scope.launch {
      isProcessingMedia = true
      val video = extractVideoAttachment(context, uri, isLive = true)
      selectedVideos.add(video)
      mediaFeedback = null
      isProcessingMedia = false
    }
  }

  fun launchLivePhoto() {
    if (selectedPhotos.size >= IvorianConstants.MAX_TIP_PHOTOS) return
    val created = createLiveMediaUri(context, isVideo = false)
    if (created == null) {
      mediaFeedback = "Impossible d'ouvrir l'appareil photo."
      return
    }
    pendingCaptureUri = created.second
    takePictureLauncher.launch(created.second)
  }

  fun launchLiveVideo() {
    if (selectedVideos.size >= IvorianConstants.MAX_TIP_VIDEOS) return
    val created = createLiveMediaUri(context, isVideo = true)
    if (created == null) {
      mediaFeedback = "Impossible d'ouvrir la caméra vidéo."
      return
    }
    pendingCaptureUri = created.second
    captureVideoLauncher.launch(created.second)
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    val mode = pendingCameraMode
    pendingCameraMode = null
    if (!granted) {
      mediaFeedback = "Autorisation caméra refusée. Activez-la dans les paramètres pour filmer ou photographier."
      return@rememberLauncherForActivityResult
    }
    if (mode == "photo") launchLivePhoto()
    if (mode == "video") launchLiveVideo()
  }

  fun requestCameraAndRun(mode: String) {
    val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
      PackageManager.PERMISSION_GRANTED
    if (hasPerm) {
      if (mode == "photo") launchLivePhoto() else launchLiveVideo()
    } else {
      pendingCameraMode = mode
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  val hasMedia = selectedPhotos.isNotEmpty() || selectedVideos.isNotEmpty() || selectedDocuments.isNotEmpty()
  val canSubmit = title.trim().length >= 3 && (body.trim().length >= 5 || hasMedia) && !isBusy && !isProcessingMedia

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.VerifiedUser,
          contentDescription = null,
          tint = ForestGreen,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.alerts_tip_sheet_title),
          style = MaterialTheme.typography.headlineSmall,
          color = ForestGreen,
        )
      }
      Spacer(Modifier.height(14.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IvorianConstants.CROP_OPTIONS) { crop ->
          CropFilterPill(
            label = crop,
            selected = selectedCrop == crop,
            onClick = { selectedCrop = crop },
          )
        }
      }
      Spacer(Modifier.height(14.dp))
      OutlinedTextField(
        value = title,
        onValueChange = { if (it.length <= 120) title = it },
        label = { Text(stringResource(R.string.alerts_tip_title_label)) },
        placeholder = { Text(stringResource(R.string.alerts_tip_title_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_tip_title_input"),
      )
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = body,
        onValueChange = { if (it.length <= 3850) body = it },
        label = { Text(stringResource(R.string.alerts_tip_body_label)) },
        placeholder = { Text(stringResource(R.string.alerts_tip_body_optional_hint)) },
        minLines = 4,
        maxLines = 9,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_tip_body_input"),
      )
      Spacer(Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.alerts_tip_media_note),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(8.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { requestCameraAndRun("photo") },
          enabled = selectedPhotos.size < IvorianConstants.MAX_TIP_PHOTOS && !isProcessingMedia,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_tip_live_photo_button"),
        ) {
          Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Photo directe")
        }
        OutlinedButton(
          onClick = {
            galleryPhotosLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          enabled = selectedPhotos.size < IvorianConstants.MAX_TIP_PHOTOS && !isProcessingMedia,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_tip_gallery_photo_button"),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.alerts_tip_add_photos, selectedPhotos.size, IvorianConstants.MAX_TIP_PHOTOS))
        }
        OutlinedButton(
          onClick = { requestCameraAndRun("video") },
          enabled = selectedVideos.size < IvorianConstants.MAX_TIP_VIDEOS && !isProcessingMedia,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_tip_live_video_button"),
        ) {
          Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Vidéo directe")
        }
        OutlinedButton(
          onClick = {
            galleryVideosLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
          },
          enabled = selectedVideos.size < IvorianConstants.MAX_TIP_VIDEOS && !isProcessingMedia,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_tip_gallery_video_button"),
        ) {
          Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.alerts_tip_add_videos, selectedVideos.size, IvorianConstants.MAX_TIP_VIDEOS))
        }
        OutlinedButton(
          onClick = {
            documentLauncher.launch(
              arrayOf(
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.ms-powerpoint",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                "text/plain",
              )
            )
          },
          enabled = selectedDocuments.size < IvorianConstants.MAX_TIP_DOCUMENTS && !isProcessingMedia,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("admin_tip_document_button"),
        ) {
          Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.alerts_tip_add_documents, selectedDocuments.size, IvorianConstants.MAX_TIP_DOCUMENTS))
        }
      }

      if (mediaFeedback != null) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = mediaFeedback.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = AlertRed,
        )
      }

      if (selectedPhotos.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          itemsIndexed(selectedPhotos) { index, photo ->
            Box(modifier = Modifier.size(84.dp)) {
              PlanteurPhoto(
                source = photo,
                contentDescription = "Photo jointe ${index + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
              )
              Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .minimumInteractiveComponentSize()
                  .size(28.dp)
                  .clickable { selectedPhotos.removeAt(index) },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Retirer la photo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }

      if (selectedVideos.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          itemsIndexed(selectedVideos) { index, video ->
            Box {
              VideoAttachmentChipCard(
                video = video,
                onClick = {},
              )
              Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = CircleShape,
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(6.dp)
                  .minimumInteractiveComponentSize()
                  .size(28.dp)
                  .clickable { selectedVideos.removeAt(index) },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Retirer la vidéo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }

      if (selectedDocuments.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          selectedDocuments.forEachIndexed { index, doc ->
            DocumentAttachmentCard(
              doc = doc,
              onClick = { openDocumentAttachment(context, doc) },
              onRemove = { selectedDocuments.removeAt(index) },
            )
          }
        }
      }

      Spacer(Modifier.height(16.dp))
      Button(
        onClick = {
          onSubmit(
            title.trim(),
            body.trim(),
            selectedCrop,
            selectedPhotos.toList(),
            selectedVideos.toList(),
            selectedDocuments.toList(),
          )
        },
        enabled = canSubmit,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("admin_tip_submit_button"),
      ) {
        if (isBusy || isProcessingMedia) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = Color.White,
          )
        } else {
          Text(stringResource(R.string.alerts_tip_submit))
        }
      }
    }
  }
}

@Composable
private fun MemberAlertCard(
  notification: UserNotification,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Forum,
          contentDescription = "Activité des membres",
          tint = TerracottaOrange,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = notification.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          if (!notification.readState) {
            Spacer(Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(AlertRed),
            )
          }
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = notification.body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = formatRelativeFrenchTime(notification.createdAt),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
