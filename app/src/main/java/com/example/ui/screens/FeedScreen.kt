package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.admin.MarketPriceEntry
import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
import com.example.data.model.IvorianConstants
import com.example.data.model.MemberStarSummary
import com.example.data.model.PostComment
import com.example.data.model.SponsoredAd
import com.example.data.model.UserProfile
import com.example.data.model.VideoAttachment
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.ActivityStarsRow
import com.example.ui.components.AdEditorSheet
import com.example.ui.components.AdvertiseInfoSheet
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CropFilterPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.PlanteurAvatar
import com.example.ui.components.PlanteurImage
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.PlanteurWordmark
import com.example.ui.components.ReportPostDialog
import com.example.ui.components.SponsoredAdsCarouselSection
import com.example.ui.components.VerifiedRedStarBadge
import com.example.ui.components.VideoAttachmentChipCard
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.components.compressImageToDataUri
import com.example.ui.components.createLiveMediaUri
import com.example.ui.components.extractVideoAttachment
import com.example.ui.components.formatDuration
import com.example.ui.components.formatRelativeFrenchTime
import com.example.ui.components.isLiveVideoAttachment
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
  currentUserId: String,
  profile: UserProfile,
  posts: List<CommunityPost>,
  seedLikesMap: Map<String, Boolean>,
  searchQuery: String,
  selectedCategory: String,
  selectedCity: String = "Toutes",
  unreadCount: Int,
  dailyTip: DailyTip?,
  isBusy: Boolean,
  topActiveMembers: List<MemberStarSummary> = emptyList(),
  memberStarsMap: Map<String, MemberStarSummary> = emptyMap(),
  sponsoredAds: List<SponsoredAd> = emptyList(),
  marketPrices: List<MarketPriceEntry> = emptyList(),
  isAdmin: Boolean = false,
  isCurrentUserVerified: Boolean = false,
  isFeedRefreshing: Boolean = false,
  todayPostCount: Int = 0,
  todayCommentCount: Int = 0,
  maxFreePostsPerDay: Int = IvorianConstants.MAX_FREE_PRODUCER_POSTS_PER_DAY,
  maxFreeCommentsPerDay: Int = IvorianConstants.MAX_FREE_PRODUCER_COMMENTS_PER_DAY,
  isNonVerifiedProducer: Boolean = false,
  onRequestVerification: () -> Unit = {},
  scrollToTopEvents: Flow<Unit> = emptyFlow(),
  roleDashboardSlot: (@Composable () -> Unit)? = null,
  onSearchChange: (String) -> Unit,
  onCategoryChange: (String) -> Unit,
  onCityChange: (String) -> Unit = {},
  onOpenAlerts: () -> Unit,
  onOpenAiAssistant: () -> Unit,
  onOpenCalculators: () -> Unit = {},
  onOpenMarketPrices: () -> Unit = {},
  onCreatePost: (
    cropTag: String,
    content: String,
    imageKey: String?,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    location: String,
    whatsappNumber: String,
  ) -> Unit,
  onUpdatePost: (
    postId: String,
    cropTag: String,
    content: String,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    location: String,
    whatsappNumber: String,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  onToggleLike: (CommunityPost) -> Unit,
  onDeletePost: (String) -> Unit,
  onRepostPost: (CommunityPost, String, () -> Unit) -> Unit = { _, _, _ -> },
  onReportPost: (CommunityPost, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
  onCreateAd: (
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
    onDone: () -> Unit,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
  observeComments: (CommunityPost) -> Flow<List<PostComment>>,
  onAddComment: (CommunityPost, String, () -> Unit) -> Unit,
) {
  val context = LocalContext.current
  val listState = rememberLazyListState()
  LaunchedEffect(scrollToTopEvents) {
    scrollToTopEvents.collect {
      listState.animateScrollToItem(0)
    }
  }
  var showSearch by remember { mutableStateOf(false) }
  var showComposer by remember { mutableStateOf(false) }
  var editingPost by remember { mutableStateOf<CommunityPost?>(null) }
  var deleteConfirmPost by remember { mutableStateOf<CommunityPost?>(null) }
  var reportingPost by remember { mutableStateOf<CommunityPost?>(null) }
  var repostingPost by remember { mutableStateOf<CommunityPost?>(null) }
  var showAdvertiseInfo by remember { mutableStateOf(false) }
  var showAdminAdEditor by remember { mutableStateOf(false) }
  var activeCommentPost by remember { mutableStateOf<CommunityPost?>(null) }
  var fullScreenPhoto by remember { mutableStateOf<String?>(null) }
  var activeVideo by remember { mutableStateOf<VideoAttachment?>(null) }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            PlanteurWordmark()
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = {
                  showSearch = !showSearch
                  if (!showSearch) onSearchChange("")
                },
                modifier = Modifier.testTag("feed_search_toggle"),
              ) {
                Icon(
                  imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                  contentDescription = "Rechercher",
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              }
              Box(contentAlignment = Alignment.Center) {
                IconButton(
                  onClick = onOpenAlerts,
                  modifier = Modifier.testTag("feed_alerts_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Alertes et notifications",
                    tint = MaterialTheme.colorScheme.onSurface,
                  )
                }
                if (unreadCount > 0) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(top = 8.dp, end = 8.dp)
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(AlertRed),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }

          AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchChange,
              placeholder = { Text(stringResource(R.string.feed_search_hint)) },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Effacer")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("feed_search_input"),
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          if (isNonVerifiedProducer && todayPostCount >= maxFreePostsPerDay) {
            onRequestVerification()
          } else {
            showComposer = true
          }
        },
        containerColor = TerracottaOrange,
        contentColor = Color.White,
        shape = RoundedCornerShape(18.dp),
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text(stringResource(R.string.feed_publish_fab)) },
        modifier = Modifier.testTag("feed_publish_fab"),
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("feed_pinned_ads_container"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
            SponsoredAdsCarouselSection(
              ads = sponsoredAds,
              isAdmin = isAdmin,
              onOpenAdvertiseInfo = { showAdvertiseInfo = true },
              onAdminAddAd = { showAdminAdEditor = true },
              onPhotoClick = { fullScreenPhoto = it },
            )
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      AnimatedVisibility(visible = isFeedRefreshing) {
        LinearProgressIndicator(
          color = ForestGreen,
          trackColor = SageContainer,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_refresh_indicator"),
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
          contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        // Daily agronomic tip banner
        if (dailyTip != null) {
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenAlerts)
                .testTag("feed_daily_tip_card"),
              color = SageContainer,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ForestGreen),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Conseils Agricoles • Voir →",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = dailyTip.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                  )
                  val summaryText = buildString {
                    if (dailyTip.body.isNotBlank()) {
                      append(dailyTip.body)
                    } else {
                      val parts = mutableListOf<String>()
                      if (dailyTip.photoDataList.isNotEmpty()) {
                        val n = dailyTip.photoDataList.size
                        parts.add(if (n == 1) "1 photo" else "$n photos")
                      }
                      if (dailyTip.videoItems.isNotEmpty()) {
                        val n = dailyTip.videoItems.size
                        parts.add(if (n == 1) "1 vidéo" else "$n vidéos")
                      }
                      if (dailyTip.documentItems.isNotEmpty()) {
                        val n = dailyTip.documentItems.size
                        parts.add(if (n == 1) "1 document" else "$n documents")
                      }
                      append(
                        if (parts.isNotEmpty()) {
                          "Contenu joint : ${parts.joinToString(" • ")}"
                        } else {
                          "Appuyez pour consulter le conseil agricole du jour."
                        }
                      )
                    }
                  }
                  Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val mediaChips = buildList {
                    if (dailyTip.photoDataList.isNotEmpty()) add("${dailyTip.photoDataList.size} photo(s)")
                    if (dailyTip.videoItems.isNotEmpty()) add("${dailyTip.videoItems.size} vidéo(s)")
                    if (dailyTip.documentItems.isNotEmpty()) add("${dailyTip.documentItems.size} doc(s)")
                  }
                  if (dailyTip.body.isNotBlank() && mediaChips.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                      text = mediaChips.joinToString(" • "),
                      style = MaterialTheme.typography.labelSmall,
                      color = ForestGreen,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
            }
          }
        }

        if (roleDashboardSlot != null) {
          item {
            roleDashboardSlot()
          }
        }

        if (isNonVerifiedProducer) {
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("feed_producer_quota_banner"),
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.45f)),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = TerracottaOrange,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Quota gratuit aujourd'hui : $todayPostCount/$maxFreePostsPerDay publications • $todayCommentCount/$maxFreeCommentsPerDay commentaires",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Text(
                  text = "Pour accéder à tous les autres services, devenez Membre vérifié (${IvorianConstants.VERIFICATION_PRICE_DISPLAY} par Wave).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                  onClick = onRequestVerification,
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("feed_quota_verify_button"),
                ) {
                  Text(
                    text = "Devenir Membre vérifié (2 000 F / mois)",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // Prominent CTA card: Parler à un expert agricole
        item {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(RoundedCornerShape(18.dp))
              .clickable(onClick = onOpenAiAssistant)
              .testTag("feed_ai_button"),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.4f)),
            shadowElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(ForestGreen),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.SupportAgent,
                  contentDescription = stringResource(R.string.ai_title),
                  tint = Color.White,
                  modifier = Modifier.size(26.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = stringResource(R.string.ai_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.ai_cta_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(8.dp))
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = ForestGreen,
              )
            }
          }
        }

        // Prominent CTA card: Calculateurs agricoles
        item {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(RoundedCornerShape(18.dp))
              .clickable(onClick = onOpenCalculators)
              .testTag("feed_calculators_button"),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, TerracottaOrange.copy(alpha = 0.45f)),
            shadowElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(TerracottaOrange),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Calculate,
                  contentDescription = stringResource(R.string.calc_title),
                  tint = Color.White,
                  modifier = Modifier.size(26.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = stringResource(R.string.calc_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TerracottaOrange,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.calc_cta_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(8.dp))
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TerracottaOrange,
              )
            }
          }
        }

        // Category pills + Quick City filter pills
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(IvorianConstants.FEED_FILTERS) { category ->
                CropFilterPill(
                  label = category,
                  selected = selectedCategory == category,
                  onClick = { onCategoryChange(category) },
                )
              }
            }
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(listOf("Toutes") + IvorianConstants.REGIONS) { city ->
                CropFilterPill(
                  label = if (city == "Toutes") "Toutes villes" else city,
                  selected = selectedCity == city,
                  onClick = { onCityChange(city) },
                )
              }
            }
          }
        }

        if (posts.isEmpty()) {
          item {
            EmptyStatePanel(
              icon = Icons.Rounded.Forum,
              title = stringResource(R.string.feed_empty_title),
              body = stringResource(R.string.feed_empty_body),
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              action = {
                Button(
                  onClick = {
                    if (isNonVerifiedProducer && todayPostCount >= maxFreePostsPerDay) {
                      onRequestVerification()
                    } else {
                      showComposer = true
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                  Text(stringResource(R.string.feed_publish_fab))
                }
              },
            )
          }
        } else {
          items(posts, key = { it.id }) { post ->
            val isSeed = post.id.startsWith("seed_")
            val liked = if (isSeed) seedLikesMap[post.id] == true else post.likedBy.contains(currentUserId)
            val displayedLikes = if (isSeed && liked) post.likeCount + 1L else post.likeCount
            val authorVerified = memberStarsMap[post.authorId]?.isVerified == true
            val isOwner = post.authorId == currentUserId
            val canModerate = !isSeed && (isOwner || isAdmin)
            CommunityPostCard(
              post = post,
              isLiked = liked,
              displayedLikes = displayedLikes,
              isOwner = isOwner,
              canEdit = canModerate,
              canDelete = canModerate,
              isAuthorVerified = authorVerified,
              onToggleLike = { onToggleLike(post) },
              onOpenComments = { activeCommentPost = post },
              onRepost = { repostingPost = post },
              onShare = {
                val locPart = if (post.location.isNotBlank()) " • ${post.location}" else ""
                val shareText = "${post.authorName} (${post.authorRegion}$locPart • ${post.cropTag}) sur AgriCI :\n\n${post.content}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Partager le conseil"))
              },
              onEdit = { editingPost = post },
              onDelete = { deleteConfirmPost = post },
              onReport = { reportingPost = post },
              canReport = !isSeed && !isOwner,
              onPhotoClick = { fullScreenPhoto = it },
              onVideoClick = { activeVideo = it },
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
      }
    }
  }

  if (showComposer) {
    PostComposerSheet(
      defaultCrop = profile.crops.firstOrNull() ?: "Cacao",
      defaultLocation = profile.effectiveCity(),
      defaultWhatsapp = profile.whatsappNumber,
      isBusy = isBusy,
      onDismiss = { showComposer = false },
      onSubmit = { cropTag, content, imageKey, photos, videos, location, whatsapp ->
        onCreatePost(cropTag, content, imageKey, photos, videos, location, whatsapp)
        showComposer = false
      },
    )
  }

  val targetToEdit = editingPost
  if (targetToEdit != null) {
    PostComposerSheet(
      defaultCrop = targetToEdit.cropTag.ifBlank { profile.crops.firstOrNull() ?: "Cacao" },
      defaultLocation = targetToEdit.location.ifBlank { profile.effectiveCity() },
      defaultWhatsapp = targetToEdit.whatsappNumber.ifBlank { profile.whatsappNumber },
      isBusy = isBusy,
      editingPost = targetToEdit,
      onDismiss = { editingPost = null },
      onSubmit = { cropTag, content, _, photos, videos, location, whatsapp ->
        onUpdatePost(targetToEdit.id, cropTag, content, photos, videos, location, whatsapp)
        editingPost = null
      },
    )
  }

  val targetToDelete = deleteConfirmPost
  if (targetToDelete != null) {
    AlertDialog(
      onDismissRequest = { deleteConfirmPost = null },
      icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlertRed) },
      title = { Text(stringResource(R.string.feed_delete_post_dialog_title)) },
      text = {
        Text(
          text = stringResource(R.string.feed_delete_post_dialog_body),
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeletePost(targetToDelete.id)
            deleteConfirmPost = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          modifier = Modifier
            .height(48.dp)
            .testTag("feed_delete_confirm_button"),
        ) {
          Text(stringResource(R.string.feed_delete_post_confirm), color = Color.White)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { deleteConfirmPost = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text(stringResource(R.string.feed_cancel))
        }
      },
    )
  }

  val commentTarget = activeCommentPost
  if (commentTarget != null) {
    CommentsSheet(
      post = commentTarget,
      commentsFlow = remember(commentTarget.id) { observeComments(commentTarget) },
      isCommentLimitReached = isNonVerifiedProducer && todayCommentCount >= maxFreeCommentsPerDay,
      commentLimitLabel = "Limite gratuite atteinte ($todayCommentCount/$maxFreeCommentsPerDay commentaires aujourd'hui).",
      onRequestVerification = {
        activeCommentPost = null
        onRequestVerification()
      },
      onDismiss = { activeCommentPost = null },
      onSend = { text, clear -> onAddComment(commentTarget, text, clear) },
    )
  }

  val photoToShow = fullScreenPhoto
  if (photoToShow != null) {
    FullScreenPhotoDialog(
      source = photoToShow,
      onDismiss = { fullScreenPhoto = null },
    )
  }

  val videoToShow = activeVideo
  if (videoToShow != null) {
    VideoPlayerDialog(
      video = videoToShow,
      onDismiss = { activeVideo = null },
    )
  }

  val targetToRepost = repostingPost
  if (targetToRepost != null) {
    RepostDialog(
      post = targetToRepost,
      isBusy = isBusy,
      onDismiss = { repostingPost = null },
      onConfirm = { note ->
        onRepostPost(targetToRepost, note) {
          repostingPost = null
        }
      },
    )
  }

  val targetToReport = reportingPost
  if (targetToReport != null) {
    ReportPostDialog(
      post = targetToReport,
      isBusy = isBusy,
      onDismiss = { reportingPost = null },
      onSubmit = { reason, details ->
        onReportPost(targetToReport, reason, details) {
          reportingPost = null
        }
      },
    )
  }

  if (showAdvertiseInfo) {
    AdvertiseInfoSheet(
      onDismiss = { showAdvertiseInfo = false },
    )
  }

  if (isAdmin && showAdminAdEditor) {
    AdEditorSheet(
      existingAd = null,
      isBusy = isBusy,
      onDismiss = { showAdminAdEditor = false },
      onSave = { title, desc, price, seller, loc, wa, photo, crop, duration, _, _ ->
        onCreateAd(title, desc, price, seller, loc, wa, photo, crop, duration) {
          showAdminAdEditor = false
        }
      },
    )
  }
}

@Composable
fun CommunityPostCard(
  post: CommunityPost,
  isLiked: Boolean,
  displayedLikes: Long,
  isOwner: Boolean,
  canEdit: Boolean = isOwner,
  canDelete: Boolean = isOwner,
  canReport: Boolean = false,
  isAuthorVerified: Boolean = false,
  onToggleLike: () -> Unit,
  onOpenComments: () -> Unit,
  onRepost: () -> Unit = {},
  onShare: () -> Unit,
  onEdit: () -> Unit = {},
  onDelete: () -> Unit,
  onReport: () -> Unit = {},
  onPhotoClick: (String) -> Unit = {},
  onVideoClick: (VideoAttachment) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(
      width = if (isAuthorVerified) 1.3.dp else 1.dp,
      color = if (isAuthorVerified) ForestGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(vertical = 14.dp)) {
      if (post.isRepost) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Repeat,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Repartagé • publication de ${post.repostedFromAuthorName.orEmpty().ifBlank { "un membre" }}",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      // Author header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PlanteurAvatar(
          name = post.authorName,
          photoUrl = post.authorPhotoUrl,
          size = 44.dp,
          useAccentColor = post.cropTag == "Anacarde" || post.cropTag == "Maraîchage",
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = post.authorName,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isAuthorVerified) {
              VerifiedRedStarBadge(compact = true)
            }
          }
          if (post.authorRole.isNotBlank()) {
            Text(
              text = post.authorRole,
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = "${post.authorRegion} • ${formatRelativeFrenchTime(post.createdAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.width(6.dp))
        CategoryBadge(label = post.cropTag)
        if (canEdit && !post.id.startsWith("seed_")) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("post_edit_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = stringResource(R.string.feed_edit_post_cd),
              tint = ForestGreen,
            )
          }
        }
        if (canDelete && !post.id.startsWith("seed_")) {
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("post_delete_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.feed_delete_post_cd),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (canReport && !post.id.startsWith("seed_")) {
          IconButton(
            onClick = onReport,
            modifier = Modifier.testTag("post_report_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Flag,
              contentDescription = stringResource(R.string.report_post_cd),
              tint = AlertRed.copy(alpha = 0.85f),
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      // Body copy
      Text(
        text = post.content,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 14.dp),
      )

      // Multi-photo gallery (up to 5) or fallback single imageKey
      if (post.photoDataList.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        if (post.photoDataList.size == 1) {
          val src = post.photoDataList.first()
          PlanteurPhoto(
            source = src,
            contentDescription = "Photo de ${post.cropTag} publiée par ${post.authorName}",
            modifier = Modifier
              .fillMaxWidth()
              .height(220.dp)
              .padding(horizontal = 14.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable { onPhotoClick(src) },
          )
        } else {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(post.photoDataList.size) { index ->
              val src = post.photoDataList[index]
              PlanteurPhoto(
                source = src,
                contentDescription = "Photo ${index + 1} publiée par ${post.authorName}",
                modifier = Modifier
                  .width(220.dp)
                  .height(176.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onPhotoClick(src) },
              )
            }
          }
        }
      } else if (!post.imageKey.isNullOrBlank()) {
        Spacer(Modifier.height(12.dp))
        PlanteurImage(
          imageKey = post.imageKey,
          contentDescription = "Photo de ${post.cropTag} publiée par ${post.authorName}",
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onPhotoClick(post.imageKey) },
        )
      }

      // Video attachments (up to 5)
      if (post.videoItems.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(post.videoItems.size) { index ->
            val video = post.videoItems[index]
            VideoAttachmentChipCard(
              video = video,
              onClick = { onVideoClick(video) },
              modifier = Modifier.width(220.dp),
            )
          }
        }
      }

      // Post location badge & WhatsApp / Direct Phone Call buttons
      val callNumber = post.phoneNumber.ifBlank { post.whatsappNumber }
      if (post.isB2bListing) {
        Spacer(Modifier.height(8.dp))
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = if (post.postKind == "b2b_request") "Demande B2B" else "Offre B2B",
              style = MaterialTheme.typography.labelMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            if (post.priceFcfa > 0L) {
              Text(
                text = com.example.data.model.formatFcfa(post.priceFcfa.toInt()),
                style = MaterialTheme.typography.labelLarge,
                color = TerracottaOrange,
                fontWeight = FontWeight.Bold,
              )
            }
            if (post.quantityLabel.isNotBlank()) {
              Text(
                text = post.quantityLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      if (post.location.isNotBlank() || post.whatsappNumber.isNotBlank() || callNumber.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (post.location.isNotBlank()) {
            Surface(
              color = SageContainer,
              shape = RoundedCornerShape(10.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocationOn,
                  contentDescription = stringResource(R.string.post_location_label),
                  tint = ForestGreen,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = post.location,
                  style = MaterialTheme.typography.labelMedium,
                  color = ForestGreen,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          if (post.whatsappNumber.isNotBlank() || callNumber.isNotBlank()) {
            val missingWaFormat = stringResource(R.string.post_whatsapp_missing_app)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (post.whatsappNumber.isNotBlank()) {
                Surface(
                  onClick = {
                    val digits = post.whatsappNumber.filter { it.isDigit() }
                    val message = java.net.URLEncoder.encode(
                      "Bonjour ${post.authorName}, je vous écris suite à votre publication sur AgriCI (${post.cropTag}).",
                      "UTF-8",
                    )
                    val waIntent = Intent(
                      Intent.ACTION_VIEW,
                      Uri.parse("https://wa.me/$digits?text=$message"),
                    )
                    try {
                      context.startActivity(waIntent)
                    } catch (_: ActivityNotFoundException) {
                      clipboard.setText(AnnotatedString(post.whatsappNumber))
                      Toast.makeText(
                        context,
                        String.format(missingWaFormat, post.whatsappNumber),
                        Toast.LENGTH_LONG,
                      ).show()
                    }
                  },
                  color = WhatsAppGreenContainer,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f)),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("post_whatsapp_button_${post.id}"),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Phone,
                      contentDescription = null,
                      tint = WhatsAppGreen,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "WhatsApp",
                      style = MaterialTheme.typography.labelLarge,
                      color = WhatsAppGreen,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              if (callNumber.isNotBlank()) {
                Surface(
                  onClick = {
                    try {
                      context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$callNumber")))
                    } catch (_: Exception) {
                      clipboard.setText(AnnotatedString(callNumber))
                      Toast.makeText(context, "Numéro copié : $callNumber", Toast.LENGTH_SHORT).show()
                    }
                  },
                  color = SageContainer,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("post_call_button_${post.id}"),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Call,
                      contentDescription = null,
                      tint = ForestGreen,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Appeler",
                      style = MaterialTheme.typography.labelLarge,
                      color = ForestGreen,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "$displayedLikes mention${if (displayedLikes > 1) "s" else ""} J'aime",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          if (post.repostCount > 0) {
            Text(
              text = "${post.repostCount} repartage${if (post.repostCount > 1) "s" else ""}",
              style = MaterialTheme.typography.bodySmall,
              color = ForestGreen,
              fontWeight = FontWeight.Medium,
            )
          }
          Text(
            text = "${post.commentCount} commentaire${if (post.commentCount > 1) "s" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(8.dp))
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 14.dp),
      )

      // Action bar with 48dp accessible touch targets (Like, Comment, Repost, Share)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        TextButton(
          onClick = onToggleLike,
          contentPadding = PaddingValues(horizontal = 4.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("post_like_${post.id}"),
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
            contentDescription = stringResource(R.string.feed_like),
            tint = if (isLiked) TerracottaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
          )
          Spacer(Modifier.width(3.dp))
          Text(
            text = stringResource(R.string.feed_like),
            style = MaterialTheme.typography.labelMedium,
            color = if (isLiked) TerracottaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        TextButton(
          onClick = onOpenComments,
          contentPadding = PaddingValues(horizontal = 4.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("post_comment_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = stringResource(R.string.feed_comment),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
          )
          Spacer(Modifier.width(3.dp))
          Text(
            text = stringResource(R.string.feed_comment),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        TextButton(
          onClick = onRepost,
          contentPadding = PaddingValues(horizontal = 4.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("post_repost_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Repeat,
            contentDescription = "Repartager dans le fil",
            tint = ForestGreen,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(3.dp))
          Text(
            text = "Repartager",
            style = MaterialTheme.typography.labelMedium,
            color = ForestGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        TextButton(
          onClick = onShare,
          contentPadding = PaddingValues(horizontal = 4.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("post_share_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = stringResource(R.string.feed_share),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
          )
          Spacer(Modifier.width(3.dp))
          Text(
            text = stringResource(R.string.feed_share),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun RepostDialog(
  post: CommunityPost,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (note: String) -> Unit,
) {
  var note by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Rounded.Repeat, contentDescription = null, tint = ForestGreen) },
    title = { Text("Repartager dans le fil") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "${post.authorName} • ${post.cropTag}",
              style = MaterialTheme.typography.labelMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = post.content,
              style = MaterialTheme.typography.bodySmall,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        OutlinedTextField(
          value = note,
          onValueChange = { if (it.length <= 400) note = it },
          label = { Text("Ajouter un mot (optionnel)") },
          placeholder = { Text("Ex. Très utile, je remonte cette publication !") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("repost_note_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(note) },
        enabled = !isBusy,
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .height(48.dp)
          .testTag("repost_confirm_button"),
      ) {
        Text("Repartager", color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text(stringResource(R.string.feed_cancel))
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PostComposerSheet(
  defaultCrop: String,
  defaultLocation: String = "",
  defaultWhatsapp: String = "",
  isBusy: Boolean,
  editingPost: CommunityPost? = null,
  onDismiss: () -> Unit,
  onSubmit: (
    cropTag: String,
    content: String,
    imageKey: String?,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    location: String,
    whatsappNumber: String,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var content by remember(editingPost?.id) { mutableStateOf(editingPost?.content.orEmpty()) }
  var selectedCrop by remember(editingPost?.id) {
    mutableStateOf(editingPost?.cropTag?.ifBlank { defaultCrop } ?: defaultCrop)
  }
  var location by remember(editingPost?.id) {
    mutableStateOf(editingPost?.location?.ifBlank { defaultLocation } ?: defaultLocation)
  }
  var whatsappNumber by remember(editingPost?.id) {
    mutableStateOf(editingPost?.whatsappNumber?.ifBlank { defaultWhatsapp } ?: defaultWhatsapp)
  }
  val photoDataList = remember(editingPost?.id) {
    mutableStateListOf<String>().apply {
      addAll(editingPost?.photoDataList.orEmpty())
    }
  }
  val videoItems = remember(editingPost?.id) {
    mutableStateListOf<VideoAttachment>().apply {
      addAll(editingPost?.videoItems.orEmpty())
    }
  }
  var isProcessingMedia by remember { mutableStateOf(false) }
  var mediaError by remember { mutableStateOf<String?>(null) }
  var pendingLiveUri by remember { mutableStateOf<Uri?>(null) }
  var pendingLiveAction by remember { mutableStateOf<String?>(null) }

  val photosPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(IvorianConstants.MAX_POST_PHOTOS),
  ) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      isProcessingMedia = true
      try {
        val remaining = IvorianConstants.MAX_POST_PHOTOS - photoDataList.size
        val toProcess = uris.take(remaining.coerceAtLeast(0))
        toProcess.forEach { uri ->
          val compressed = withContext(Dispatchers.IO) {
            compressImageToDataUri(context, uri, maxDimension = 420, jpegQuality = 55)
          }
          if (!compressed.isNullOrBlank() && photoDataList.size < IvorianConstants.MAX_POST_PHOTOS) {
            photoDataList.add(compressed)
          }
        }
      } finally {
        isProcessingMedia = false
      }
    }
  }

  val videosPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(IvorianConstants.MAX_POST_VIDEOS),
  ) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      isProcessingMedia = true
      try {
        val remaining = IvorianConstants.MAX_POST_VIDEOS - videoItems.size
        val toProcess = uris.take(remaining.coerceAtLeast(0))
        toProcess.forEach { uri ->
          val attachment = withContext(Dispatchers.IO) {
            extractVideoAttachment(context, uri, isLive = false)
          }
          if (videoItems.size < IvorianConstants.MAX_POST_VIDEOS) {
            videoItems.add(attachment)
          }
        }
      } finally {
        isProcessingMedia = false
      }
    }
  }

  val takePictureLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val uri = pendingLiveUri
    pendingLiveUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      isProcessingMedia = true
      try {
        val compressed = withContext(Dispatchers.IO) {
          compressImageToDataUri(context, uri, maxDimension = 420, jpegQuality = 55)
        }
        if (!compressed.isNullOrBlank() && photoDataList.size < IvorianConstants.MAX_POST_PHOTOS) {
          photoDataList.add(compressed)
        } else {
          mediaError = context.getString(R.string.media_capture_error)
        }
      } finally {
        isProcessingMedia = false
      }
    }
  }

  val captureVideoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CaptureVideo(),
  ) { success ->
    val uri = pendingLiveUri
    pendingLiveUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      isProcessingMedia = true
      try {
        val attachment = withContext(Dispatchers.IO) {
          extractVideoAttachment(context, uri, isLive = true)
        }
        if (videoItems.size < IvorianConstants.MAX_POST_VIDEOS) {
          videoItems.add(attachment)
        }
      } finally {
        isProcessingMedia = false
      }
    }
  }

  fun launchLiveCaptureNow(isVideo: Boolean) {
    val pair = createLiveMediaUri(context, isVideo)
    if (pair == null) {
      mediaError = context.getString(R.string.media_capture_error)
      return
    }
    pendingLiveUri = pair.second
    mediaError = null
    try {
      if (isVideo) {
        captureVideoLauncher.launch(pair.second)
      } else {
        takePictureLauncher.launch(pair.second)
      }
    } catch (_: Exception) {
      pendingLiveUri = null
      mediaError = context.getString(R.string.media_capture_error)
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    val wantVideo = pendingLiveAction == "VIDEO"
    pendingLiveAction = null
    if (granted) {
      launchLiveCaptureNow(isVideo = wantVideo)
    } else {
      mediaError = context.getString(R.string.media_camera_permission_denied)
    }
  }

  fun requestOrLaunchLiveCapture(isVideo: Boolean) {
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      launchLiveCaptureNow(isVideo = isVideo)
    } else {
      pendingLiveAction = if (isVideo) "VIDEO" else "PHOTO"
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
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
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = if (editingPost != null) {
          stringResource(R.string.feed_edit_post_title)
        } else {
          stringResource(R.string.feed_composer_title)
        },
        style = MaterialTheme.typography.headlineSmall,
        color = ForestGreen,
      )
      Spacer(Modifier.height(12.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IvorianConstants.CROP_OPTIONS) { crop ->
          CropFilterPill(
            label = crop,
            selected = selectedCrop == crop,
            onClick = { selectedCrop = crop },
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = content,
        onValueChange = { if (it.length <= 2000) content = it },
        placeholder = { Text(stringResource(R.string.feed_composer_hint)) },
        minLines = 4,
        maxLines = 8,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("composer_text_input"),
      )

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = location,
        onValueChange = { if (it.length <= 120) location = it },
        label = { Text(stringResource(R.string.post_location_label)) },
        placeholder = { Text(stringResource(R.string.post_location_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("composer_location_input"),
      )

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = whatsappNumber,
        onValueChange = { if (it.length <= 24) whatsappNumber = it },
        label = { Text(stringResource(R.string.post_whatsapp_label)) },
        placeholder = { Text(stringResource(R.string.post_whatsapp_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = WhatsAppGreen) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("composer_whatsapp_input"),
      )

      Spacer(Modifier.height(10.dp))

      // Live capture actions (photo & video en direct)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = { requestOrLaunchLiveCapture(isVideo = false) },
          enabled = !isProcessingMedia && photoDataList.size < IvorianConstants.MAX_POST_PHOTOS,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("composer_live_photo_button"),
        ) {
          Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.media_live_photo),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Button(
          onClick = { requestOrLaunchLiveCapture(isVideo = true) },
          enabled = !isProcessingMedia && videoItems.size < IvorianConstants.MAX_POST_VIDEOS,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("composer_live_video_button"),
        ) {
          Icon(Icons.Rounded.FiberManualRecord, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.media_live_video),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      // Gallery pickers (up to 5 photos, up to 5 videos)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            photosPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          },
          enabled = !isProcessingMedia && photoDataList.size < IvorianConstants.MAX_POST_PHOTOS,
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("composer_add_photos_button"),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.media_gallery_photos),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        OutlinedButton(
          onClick = {
            videosPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
            )
          },
          enabled = !isProcessingMedia && videoItems.size < IvorianConstants.MAX_POST_VIDEOS,
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("composer_add_videos_button"),
        ) {
          Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.media_gallery_videos),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (mediaError != null) {
        Spacer(Modifier.height(8.dp))
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = mediaError.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Spacer(Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.feed_composer_media_note),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (isProcessingMedia) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = ForestGreen,
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Préparation des médias…",
            style = MaterialTheme.typography.bodySmall,
            color = ForestGreen,
          )
        }
      }

      // Selected photos preview
      if (photoDataList.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(photoDataList.size) { idx ->
            Box(
              modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(12.dp)),
            ) {
              PlanteurPhoto(
                source = photoDataList[idx],
                contentDescription = "Photo sélectionnée ${idx + 1}",
                modifier = Modifier.fillMaxSize(),
              )
              IconButton(
                onClick = { photoDataList.removeAt(idx) },
                modifier = Modifier.align(Alignment.TopEnd),
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.feed_composer_remove_photo),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Selected videos preview
      if (videoItems.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          videoItems.forEachIndexed { idx, video ->
            val isLive = isLiveVideoAttachment(video)
            Surface(
              color = if (isLive) AlertRed.copy(alpha = 0.08f) else SageContainer,
              border = if (isLive) BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)) else null,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (isLive) Icons.Rounded.FiberManualRecord else Icons.Rounded.Videocam,
                  contentDescription = null,
                  tint = if (isLive) AlertRed else ForestGreen,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLive) {
                      Surface(
                        color = AlertRed,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(end = 6.dp),
                      ) {
                        Text(
                          text = stringResource(R.string.media_live_badge),
                          style = MaterialTheme.typography.labelSmall,
                          color = Color.White,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                      }
                    }
                    Text(
                      text = video.label,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = if (isLive) {
                      if (video.durationSec > 0) {
                        "${stringResource(R.string.media_live_video_saved)} • ${formatDuration(video.durationSec)}"
                      } else {
                        stringResource(R.string.media_live_video_saved)
                      }
                    } else if (video.durationSec > 0) {
                      formatDuration(video.durationSec)
                    } else {
                      "Vidéo sélectionnée"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { videoItems.removeAt(idx) }) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Retirer la vidéo",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(16.dp))
      Button(
        onClick = {
          onSubmit(
            selectedCrop,
            content,
            null,
            photoDataList.toList(),
            videoItems.toList(),
            location.trim(),
            normalizeWhatsappNumber(whatsappNumber),
          )
        },
        enabled = (content.trim().isNotEmpty() || photoDataList.isNotEmpty() || videoItems.isNotEmpty()) && !isBusy && !isProcessingMedia,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("composer_submit_button"),
      ) {
        Text(
          text = if (editingPost != null) {
            stringResource(R.string.feed_edit_post_save)
          } else {
            stringResource(R.string.feed_composer_submit)
          },
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsSheet(
  post: CommunityPost,
  commentsFlow: Flow<List<PostComment>>,
  isCommentLimitReached: Boolean = false,
  commentLimitLabel: String = "",
  onRequestVerification: () -> Unit = {},
  onDismiss: () -> Unit,
  onSend: (String, () -> Unit) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
  var replyText by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = stringResource(R.string.feed_comments_title),
        style = MaterialTheme.typography.headlineSmall,
        color = ForestGreen,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "Publication de ${post.authorName}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(12.dp))

      if (comments.isEmpty()) {
        Text(
          text = "Aucun commentaire pour le moment. Partagez votre avis !",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 18.dp),
        )
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(comments, key = { it.id.ifBlank { it.text + it.authorName } }) { comment ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "${comment.authorName} • ${comment.authorRegion}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                  )
                  Text(
                    text = formatRelativeFrenchTime(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                  text = comment.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))
      if (isCommentLimitReached) {
        Surface(
          color = AlertRedContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = commentLimitLabel.ifBlank { "Quota gratuit de commentaires atteint pour aujourd'hui." },
              style = MaterialTheme.typography.bodySmall,
              color = AlertRed,
              fontWeight = FontWeight.SemiBold,
            )
            Button(
              onClick = onRequestVerification,
              colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("comment_quota_verify_button"),
            ) {
              Text(
                text = "Débloquer (2 000 FCFA / mois via Wave)",
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(Modifier.height(10.dp))
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = replyText,
          onValueChange = { if (it.length <= 600) replyText = it },
          placeholder = { Text(stringResource(R.string.feed_comments_hint)) },
          singleLine = true,
          enabled = !isCommentLimitReached,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("comment_input"),
        )
        Spacer(Modifier.width(8.dp))
        val canSendComment = replyText.isNotBlank() && !isCommentLimitReached
        IconButton(
          onClick = {
            if (canSendComment) {
              onSend(replyText) { replyText = "" }
            }
          },
          enabled = canSendComment,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (canSendComment) ForestGreen else MaterialTheme.colorScheme.surfaceVariant)
            .testTag("comment_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = stringResource(R.string.feed_comments_send),
            tint = if (canSendComment) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
