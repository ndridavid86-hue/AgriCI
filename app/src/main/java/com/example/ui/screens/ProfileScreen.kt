package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.R
import com.example.admin.SupportTicket
import com.example.data.model.BannedUser
import com.example.data.model.CommunityPost
import com.example.data.model.IvorianConstants
import com.example.data.model.MemberStarSummary
import com.example.data.model.PostReport
import com.example.data.model.ReferralRecord
import com.example.data.model.SponsoredAd
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VideoAttachment
import com.example.data.model.formatFcfa
import com.example.data.model.formatRemainingCountdown
import com.example.data.model.generateReferralCode
import com.example.data.model.isValidWhatsappNumber
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.AdEditorSheet
import com.example.ui.components.AdminVerifyPlanDialog
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.ManageProfileSpacesSheet
import com.example.ui.components.PlanteurAvatar
import com.example.ui.components.PlanteurPhoto
import com.example.data.model.VerificationLimitReason
import com.example.ui.components.ProfileSpacesSwitcherCard
import com.example.ui.components.VerificationRequiredModal
import com.example.ui.components.VerifiedRedStarBadge
import com.example.ui.components.VerifiedShieldBadge
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.components.compressImageToDataUri
import com.example.ui.components.formatAdRemainingLabel
import com.example.ui.components.formatRelativeFrenchTime
import com.example.ui.components.formatVerificationExpiryLabel
import com.example.ui.components.openVerificationWhatsApp
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WaveBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  profile: UserProfile,
  myPosts: List<CommunityPost>,
  offlineGuidesCount: Int,
  pendingOrdersCount: Int,
  notificationsEnabled: Boolean,
  isBusy: Boolean,
  memberStars: MemberStarSummary? = null,
  isAdmin: Boolean = false,
  isVerifiedMember: Boolean = false,
  onVerificationExpired: () -> Unit = {},
  userEmail: String = "",
  mySupportTickets: List<SupportTicket> = emptyList(),
  myNotifications: List<UserNotification> = emptyList(),
  allUsersAdmin: List<UserProfile> = emptyList(),
  bannedUsersAdmin: List<BannedUser> = emptyList(),
  postReportsAdmin: List<PostReport> = emptyList(),
  pendingReferralsAdmin: List<ReferralRecord> = emptyList(),
  allAdsAdmin: List<SponsoredAd> = emptyList(),
  totalPostsCount: Int = 0,
  onToggleNotifications: (Boolean) -> Unit,
  onUpdateProfile: (
    name: String,
    gender: String,
    cityCommune: String,
    whatsapp: String,
    phone: String,
    photoUrl: String,
    role: String,
    crops: List<String>,
    bio: String,
  ) -> Unit,
  onUpdateVisibility: (
    profileVisible: Boolean,
    showCity: Boolean,
    showWhatsapp: Boolean,
    showPhone: Boolean,
  ) -> Unit = { _, _, _, _ -> },
  onBanUser: (UserProfile, String) -> Unit = { _, _ -> },
  onUnbanUser: (String) -> Unit = {},
  onDeleteUser: (String) -> Unit = {},
  onToggleUserVerified: (UserProfile, Boolean, Long) -> Unit = { _, _, _ -> },
  onDismissReport: (String) -> Unit = {},
  onDeleteReportedPost: (String, String) -> Unit = { _, _ -> },
  onEnsureReferralCode: (UserProfile) -> Unit = {},
  onSubmitReferralCode: (String) -> Unit = {},
  onReviewReferral: (ReferralRecord, Boolean) -> Unit = { _, _ -> },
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
  onUpdateAd: (
    existingAd: SponsoredAd,
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
    active: Boolean,
    restartTimer: Boolean,
    onDone: () -> Unit,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
  onDeleteAd: (String) -> Unit = {},
  onDeletePost: (String) -> Unit,
  onUpdatePost: (
    postId: String,
    cropTag: String,
    content: String,
    photoDataList: List<String>,
    videoItems: List<VideoAttachment>,
    location: String,
    whatsappNumber: String,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  onOpenLibrary: () -> Unit = {},
  onOpenDavagroResources: () -> Unit = {},
  onOpenAdminConsole: () -> Unit = {},
  onOpenSupportDialog: () -> Unit = {},
  onSwitchRoleSpace: (String) -> Unit = {},
  onUpdateRoleSpaces: (roles: List<String>, activeRole: String) -> Unit = { _, _ -> },
  roleDashboardSlot: (@Composable () -> Unit)? = null,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showEditSheet by remember { mutableStateOf(false) }
  var showManageSpacesSheet by remember { mutableStateOf(false) }
  var fullScreenPhoto by remember { mutableStateOf<String?>(null) }
  var activeVideo by remember { mutableStateOf<VideoAttachment?>(null) }
  var editingPost by remember { mutableStateOf<CommunityPost?>(null) }
  var deleteConfirmPost by remember { mutableStateOf<CommunityPost?>(null) }
  var banTarget by remember { mutableStateOf<UserProfile?>(null) }
  var deleteTarget by remember { mutableStateOf<UserProfile?>(null) }
  var verifyTarget by remember { mutableStateOf<UserProfile?>(null) }
  var showAdEditor by remember { mutableStateOf(false) }
  var editingAd by remember { mutableStateOf<SponsoredAd?>(null) }
  var banReason by remember { mutableStateOf("") }
  var referralInput by remember { mutableStateOf("") }
  var showVerificationSheet by remember { mutableStateOf(false) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  val isCurrentlyVerified = isAdmin || profile.isCurrentlyVerified(nowMillis)
  val effectiveUntilMillis = profile.effectiveVerifiedUntilMillis()
  val myReferralCode = remember(profile.userId, profile.referralCode) {
    profile.referralCode.trim().uppercase().ifBlank { generateReferralCode(profile.userId) }
  }
  LaunchedEffect(profile.userId, profile.referralCode) {
    if (profile.userId.isNotBlank() && profile.referralCode.isBlank()) {
      onEnsureReferralCode(profile)
    }
  }
  val defaultBanReason = stringResource(R.string.admin_ban_reason_default)
  val bannedIds = remember(bannedUsersAdmin) { bannedUsersAdmin.map { it.userId }.toSet() }
  val effectiveSelectedTab = if (!isAdmin && selectedTab > 2) 0 else selectedTab
  LaunchedEffect(
    profile.userId,
    profile.verifiedMember,
    profile.verifiedAccount,
    effectiveUntilMillis,
    isAdmin,
    effectiveSelectedTab,
  ) {
    val shouldTrackSelf = !isAdmin && (profile.verifiedMember || profile.verifiedAccount) && effectiveUntilMillis > 0L
    val shouldTrackAdminTab = isAdmin && effectiveSelectedTab == 3
    if (shouldTrackSelf || shouldTrackAdminTab) {
      while (true) {
        val now = System.currentTimeMillis()
        nowMillis = now
        if (shouldTrackSelf && now >= effectiveUntilMillis) {
          onVerificationExpired()
          break
        }
        delay(1000L)
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
      contentPadding = PaddingValues(bottom = 96.dp),
    ) {
      // Member Header Card
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
              PlanteurAvatar(
                name = profile.displayName,
                photoUrl = profile.photoUrl,
                size = 64.dp,
              )
              Spacer(Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = profile.displayName,
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (profile.role.isNotBlank()) {
                  Spacer(Modifier.height(4.dp))
                  Surface(
                    color = SageContainer,
                    shape = RoundedCornerShape(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(14.dp),
                      )
                      Spacer(Modifier.width(4.dp))
                      Text(
                        text = profile.role,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
              OutlinedButton(
                onClick = { showEditSheet = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("profile_edit_button"),
              ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Modifier le profil", modifier = Modifier.size(16.dp))
              }
            }

            Spacer(Modifier.height(10.dp))

            // Visibility badge
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                color = if (profile.profileVisible) SageContainer else ApricotContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag(
                  if (profile.profileVisible) "profile_visible_badge" else "profile_locked_badge",
                ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = if (profile.profileVisible) Icons.Rounded.Public else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (profile.profileVisible) ForestGreen else TerracottaOrange,
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(Modifier.width(5.dp))
                  Text(
                    text = stringResource(
                      if (profile.profileVisible) R.string.profile_visible_badge else R.string.profile_locked_badge,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (profile.profileVisible) ForestGreen else TerracottaOrange,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = TerracottaOrange,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "${profile.effectiveCity()}, Côte d'Ivoire",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            if (profile.gender.isNotBlank()) {
              Spacer(Modifier.height(4.dp))
              Text(
                text = "Sexe : ${profile.gender}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            val firstLoginTimestamp = profile.firstLoginAt ?: profile.createdAt
            if (firstLoginTimestamp != null) {
              val formattedFirstLogin = remember(firstLoginTimestamp) {
                java.text.SimpleDateFormat("dd MMM yyyy 'à' HH:mm", java.util.Locale.FRENCH)
                  .format(firstLoginTimestamp.toDate())
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.profile_first_login_fmt, formattedFirstLogin),
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.testTag("profile_first_login_text"),
              )
            }

            Spacer(Modifier.height(6.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (profile.whatsappNumber.isNotBlank()) {
                Surface(
                  color = WhatsAppGreenContainer,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Phone,
                      contentDescription = null,
                      tint = WhatsAppGreen,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = "${stringResource(R.string.profile_whatsapp_label)} : ${profile.whatsappNumber}",
                      style = MaterialTheme.typography.labelSmall,
                      color = WhatsAppGreen,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
              if (profile.phoneNumber.isNotBlank()) {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Phone,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = "${stringResource(R.string.profile_phone_label)} : ${profile.phoneNumber}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
            }

            if (profile.bio.isNotBlank()) {
              Spacer(Modifier.height(12.dp))
              Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Spacer(Modifier.height(12.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              profile.crops.forEach { crop ->
                CategoryBadge(label = crop, backgroundColor = SageContainer, contentColor = ForestGreen)
              }
            }

            Spacer(Modifier.height(18.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              ProfileStat(label = stringResource(R.string.profile_stat_posts), value = myPosts.size.toString())
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(onClick = onOpenLibrary)
                  .padding(horizontal = 12.dp, vertical = 6.dp)
                  .testTag("profile_open_library"),
              ) {
                ProfileStat(label = stringResource(R.string.profile_stat_guides), value = offlineGuidesCount.toString())
              }
              ProfileStat(label = stringResource(R.string.profile_stat_pending), value = pendingOrdersCount.toString())
            }
          }
        }
      }

      item {
        Spacer(Modifier.height(12.dp))
        ProfileSpacesSwitcherCard(
          enabledSpaces = profile.effectiveRoles(),
          activeSpace = profile.role.ifBlank { profile.effectiveRoles().first() },
          isBusy = isBusy,
          onSwitchSpace = onSwitchRoleSpace,
          onManageSpaces = { showManageSpacesSheet = true },
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }

      item {
        val effectiveUntilMillis = profile.effectiveVerifiedUntilMillis()
        val isExpiredVerification = !isAdmin && !isCurrentlyVerified && effectiveUntilMillis > 0L && effectiveUntilMillis <= nowMillis
        Spacer(Modifier.height(12.dp))
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("profile_verification_card"),
          color = if (isCurrentlyVerified) DavagroGreenContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentlyVerified) DavagroGreen.copy(alpha = 0.45f) else DavagroOrange.copy(alpha = 0.4f),
          ),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (isCurrentlyVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (isCurrentlyVerified) DavagroGreen else DavagroOrange,
                modifier = Modifier.size(24.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = when {
                    isAdmin -> "Compte Administrateur"
                    isCurrentlyVerified -> "Profil Vérifié"
                    else -> "Statut : Compte standard"
                  },
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = when {
                    isAdmin -> "Accès administrateur illimité"
                    isCurrentlyVerified && effectiveUntilMillis > 0L ->
                      formatVerificationExpiryLabel(effectiveUntilMillis)
                    isCurrentlyVerified -> "Accès illimité activé"
                    isExpiredVerification -> "Votre statut Vérifié a expiré. Renouvelez votre vérification sur WhatsApp."
                    else -> "Vérification manuelle par notre équipe via WhatsApp"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isCurrentlyVerified) {
                VerifiedShieldBadge(compact = false)
              }
            }

            if (!isAdmin && isCurrentlyVerified && effectiveUntilMillis > 0L) {
              val countdownText = formatRemainingCountdown(effectiveUntilMillis, nowMillis)
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.3f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("profile_verification_countdown"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Temps restant",
                    tint = DavagroGreen,
                    modifier = Modifier.size(18.dp),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Validité restante du badge Vérifié",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = countdownText,
                      style = MaterialTheme.typography.titleMedium,
                      color = ForestGreenDark,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            } else if (!isAdmin) {
              Text(
                text = "Accès standard : 2 diagnostics IA/jour • 2 annonces B2B actives • Météo du jour",
                style = MaterialTheme.typography.bodySmall,
                color = TerracottaOrange,
                fontWeight = FontWeight.Medium,
              )
            }

            if (!isAdmin) {
              if (isCurrentlyVerified) {
                OutlinedButton(
                  onClick = { showVerificationSheet = true },
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.6f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_verification_status_button"),
                ) {
                  Text(
                    text = "Renouveler via WhatsApp",
                    color = DavagroGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              } else {
                Button(
                  onClick = {
                    openVerificationWhatsApp(
                      context = context,
                      fullName = profile.displayName,
                      role = profile.role,
                      email = userEmail,
                      city = profile.effectiveCity(),
                    )
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = DavagroGreen),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_verification_status_button"),
                ) {
                  Text(
                    text = if (isExpiredVerification) "Renouveler le badge Vérifié" else "Demander le badge Vérifié",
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
      }

      if (roleDashboardSlot != null) {
        item {
          Spacer(Modifier.height(12.dp))
          roleDashboardSlot()
          Spacer(Modifier.height(12.dp))
        }
      } else {
        item {
          Spacer(Modifier.height(12.dp))
        }
      }

      item {
        DavagroResourcesEntryCard(
          onClick = onOpenDavagroResources,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
      }

      item {
        TabRow(
          selectedTabIndex = effectiveSelectedTab,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = ForestGreen,
        ) {
          Tab(
            selected = effectiveSelectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text(stringResource(R.string.profile_tab_posts), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("profile_tab_posts"),
          )
          Tab(
            selected = effectiveSelectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Mes messages", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("profile_tab_messages"),
          )
          Tab(
            selected = effectiveSelectedTab == 2,
            onClick = { selectedTab = 2 },
            text = { Text(stringResource(R.string.profile_tab_settings), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("profile_tab_settings"),
          )
          if (isAdmin) {
            Tab(
              selected = effectiveSelectedTab == 3,
              onClick = { selectedTab = 3 },
              text = {
                Text(
                  text = stringResource(R.string.profile_tab_admin_dashboard),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              modifier = Modifier.testTag("profile_tab_admin_dashboard"),
            )
          }
        }
      }

      when (effectiveSelectedTab) {
        0 -> {
          if (myPosts.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.Forum,
                title = stringResource(R.string.profile_empty_posts),
                body = "Publiez vos annonces B2B dans l'onglet Marché ou vos questions dans le Fil communautaire.",
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            items(myPosts, key = { it.id }) { post ->
              val canModifyPost = !post.id.startsWith("seed_")
              Spacer(Modifier.height(12.dp))
              CommunityPostCard(
                post = post,
                isLiked = post.likedBy.contains(profile.userId),
                displayedLikes = post.likeCount,
                isOwner = true,
                canEdit = canModifyPost,
                canDelete = canModifyPost,
                isAuthorVerified = isCurrentlyVerified,
                onToggleLike = {},
                onOpenComments = {},
                onShare = {},
                onEdit = { editingPost = post },
                onDelete = { deleteConfirmPost = post },
                onPhotoClick = { fullScreenPhoto = it },
                onVideoClick = { activeVideo = it },
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
        1 -> {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Assistance & Messages",
                  style = MaterialTheme.typography.titleMedium,
                  color = ForestGreenDark,
                  fontWeight = FontWeight.Bold,
                )
                Button(
                  onClick = onOpenSupportDialog,
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .height(48.dp)
                    .testTag("profile_messages_new_ticket"),
                ) {
                  Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Écrire à l'assistance", maxLines = 1)
                }
              }
            }
          }

          if (mySupportTickets.isEmpty() && myNotifications.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.MarkEmailUnread,
                title = "Aucun message pour le moment",
                body = "Vos échanges avec l'assistance AgriCI et les réponses de l'équipe apparaîtront ici.",
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            if (mySupportTickets.isNotEmpty()) {
              item {
                Text(
                  text = "Mes demandes d'assistance (${mySupportTickets.size})",
                  style = MaterialTheme.typography.titleSmall,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
              }
              items(mySupportTickets, key = { "ticket_${it.id}" }) { ticket ->
                val statusLabel = when (ticket.status) {
                  "resolue" -> "Résolue"
                  "en_cours" -> "En cours"
                  else -> "Nouvelle"
                }
                val statusBg = when (ticket.status) {
                  "resolue" -> SageContainer
                  "en_cours" -> ApricotContainer
                  else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val statusColor = when (ticket.status) {
                  "resolue" -> ForestGreenDark
                  "en_cours" -> TerracottaOrange
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = ticket.subject.ifBlank { "Demande d'assistance" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                        Text(
                          text = statusLabel,
                          style = MaterialTheme.typography.labelSmall,
                          color = statusColor,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                    if (ticket.message.isNotBlank()) {
                      Text(
                        text = ticket.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    if (ticket.adminReply.isNotBlank()) {
                      Surface(
                        color = SageContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                          Text(
                            text = "Réponse de l'équipe AgriCI :",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreenDark,
                            fontWeight = FontWeight.Bold,
                          )
                          Spacer(Modifier.height(2.dp))
                          Text(
                            text = ticket.adminReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
            if (myNotifications.isNotEmpty()) {
              item {
                Text(
                  text = "Notifications récentes (${myNotifications.size})",
                  style = MaterialTheme.typography.titleSmall,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                )
              }
              items(myNotifications.take(15), key = { "notif_${it.id}" }) { notif ->
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(
                    1.dp,
                    if (notif.readState) MaterialTheme.colorScheme.outlineVariant else ForestGreen.copy(alpha = 0.45f),
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = notif.title.ifBlank { "Alerte AgriCI" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = formatRelativeFrenchTime(notif.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (notif.body.isNotBlank()) {
                      Text(
                        text = notif.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }
        2 -> {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              // Privacy & Visibility Controls
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = if (profile.profileVisible) Icons.Rounded.Public else Icons.Rounded.Lock,
                      contentDescription = null,
                      tint = ForestGreen,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = stringResource(R.string.profile_privacy_title),
                      style = MaterialTheme.typography.titleMedium,
                      color = ForestGreen,
                    )
                  }
                  Spacer(Modifier.height(10.dp))

                  PrivacySwitchRow(
                    title = stringResource(
                      if (profile.profileVisible) {
                        R.string.profile_privacy_master_visible
                      } else {
                        R.string.profile_privacy_master_locked
                      },
                    ),
                    subtitle = stringResource(R.string.profile_privacy_master_subtitle),
                    checked = profile.profileVisible,
                    enabled = !isBusy,
                    testTag = "privacy_master_switch",
                    onCheckedChange = { visible ->
                      onUpdateVisibility(
                        visible,
                        profile.showCity,
                        profile.showWhatsapp,
                        profile.showPhone,
                      )
                    },
                  )

                  HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                  )

                  PrivacySwitchRow(
                    title = stringResource(R.string.profile_privacy_city),
                    subtitle = profile.effectiveCity(),
                    checked = profile.showCity && profile.profileVisible,
                    enabled = !isBusy && profile.profileVisible,
                    testTag = "privacy_city_switch",
                    onCheckedChange = { checked ->
                      onUpdateVisibility(
                        profile.profileVisible,
                        checked,
                        profile.showWhatsapp,
                        profile.showPhone,
                      )
                    },
                  )
                  Spacer(Modifier.height(6.dp))
                  PrivacySwitchRow(
                    title = stringResource(R.string.profile_privacy_whatsapp),
                    subtitle = profile.whatsappNumber.ifBlank { "—" },
                    checked = profile.showWhatsapp && profile.profileVisible,
                    enabled = !isBusy && profile.profileVisible,
                    testTag = "privacy_whatsapp_switch",
                    onCheckedChange = { checked ->
                      onUpdateVisibility(
                        profile.profileVisible,
                        profile.showCity,
                        checked,
                        profile.showPhone,
                      )
                    },
                  )
                  Spacer(Modifier.height(6.dp))
                  PrivacySwitchRow(
                    title = stringResource(R.string.profile_privacy_phone),
                    subtitle = profile.phoneNumber.ifBlank { "—" },
                    checked = profile.showPhone && profile.profileVisible,
                    enabled = !isBusy && profile.profileVisible,
                    testTag = "privacy_phone_switch",
                    onCheckedChange = { checked ->
                      onUpdateVisibility(
                        profile.profileVisible,
                        profile.showCity,
                        profile.showWhatsapp,
                        checked,
                      )
                    },
                  )

                  Spacer(Modifier.height(10.dp))
                  Surface(
                    color = ApricotContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = stringResource(R.string.profile_privacy_admin_note),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(10.dp),
                    )
                  }
                }
              }

              // Notification preference switch
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .background(SageContainer, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ForestGreen)
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = stringResource(R.string.profile_notif_title),
                      style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                      text = stringResource(R.string.profile_notif_subtitle),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Spacer(Modifier.width(8.dp))
                  Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
                    modifier = Modifier.testTag("settings_notif_switch"),
                  )
                }
              }

              // Offline status info
              Surface(
                color = SageContainer,
                shape = RoundedCornerShape(18.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ForestGreen)
                  Spacer(Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Lecture hors ligne active",
                      style = MaterialTheme.typography.titleSmall,
                      color = ForestGreen,
                    )
                    Text(
                      text = "$offlineGuidesCount guide(s) enregistré(s) sur cet appareil.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              // Share & Referral Card (1 free month for both)
              Surface(
                color = SageContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CardGiftcard,
                      contentDescription = null,
                      tint = TerracottaOrange,
                      modifier = Modifier.size(22.dp),
                    )
                    Text(
                      text = "Partager l'application & Parrainage",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = ForestGreenDark,
                    )
                  }
                  Text(
                    text = "Partagez AgriCI avec votre code : si un membre s'abonne avec votre code et que l'administrateur valide, vous recevez tous les deux 1 mois gratuit de Compte Vérifié !",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "Votre code de parrainage",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                          text = myReferralCode,
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.ExtraBold,
                          color = ForestGreenDark,
                        )
                      }
                      if (profile.referralCount > 0) {
                        Surface(
                          color = TerracottaOrange.copy(alpha = 0.14f),
                          shape = RoundedCornerShape(8.dp),
                        ) {
                          Text(
                            text = "${profile.referralCount} filleul${if (profile.referralCount > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaOrange,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                          )
                        }
                      }
                    }
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedButton(
                      onClick = {
                        clipboardManager.setText(AnnotatedString(myReferralCode))
                        Toast.makeText(context, "Code $myReferralCode copié", Toast.LENGTH_SHORT).show()
                      },
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.5f)),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_copy_referral_code_button"),
                    ) {
                      Icon(Icons.Rounded.ContentCopy, contentDescription = "Copier le code", tint = ForestGreen, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Copier", color = ForestGreen, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                      onClick = {
                        onEnsureReferralCode(profile)
                        val shareMessage = buildString {
                          append("Rejoins-moi sur AgriCI !\n")
                          append("Télécharge / ouvre l'application : ${IvorianConstants.APP_SHARE_URL}\n")
                          append("Utilise mon code de parrainage : $myReferralCode\n")
                          append("En t'abonnant avec mon code, nous recevons tous les deux 1 mois gratuit de Compte Vérifié !")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                          type = "text/plain"
                          putExtra(Intent.EXTRA_SUBJECT, "AgriCI — Code de parrainage $myReferralCode")
                          putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                        runCatching {
                          context.startActivity(Intent.createChooser(intent, "Partager AgriCI"))
                        }.onFailure {
                          Toast.makeText(context, "Impossible d'ouvrir le partage.", Toast.LENGTH_SHORT).show()
                        }
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("profile_share_app_button"),
                    ) {
                      Icon(Icons.Rounded.Share, contentDescription = "Partager l'application", tint = Color.White, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Partager l'app", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                  }
                  if (profile.referredByCode.isBlank()) {
                    HorizontalDivider(color = ForestGreen.copy(alpha = 0.15f))
                    Text(
                      text = "Vous avez un code de parrainage ?",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = ForestGreenDark,
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      OutlinedTextField(
                        value = referralInput,
                        onValueChange = { referralInput = it.uppercase().take(32) },
                        singleLine = true,
                        placeholder = { Text("Ex. AGRI-ABC123") },
                        modifier = Modifier
                          .weight(1f)
                          .testTag("profile_apply_referral_input"),
                        shape = RoundedCornerShape(12.dp),
                      )
                      Button(
                        onClick = {
                          val cleaned = referralInput.trim().uppercase()
                          if (cleaned.isNotBlank()) {
                            onSubmitReferralCode(cleaned)
                            referralInput = ""
                          }
                        },
                        enabled = referralInput.trim().length >= 4 && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                          .height(52.dp)
                          .testTag("profile_apply_referral_button"),
                      ) {
                        Text("Valider", color = Color.White, fontWeight = FontWeight.Bold)
                      }
                    }
                  } else {
                    Text(
                      text = if (profile.referralRewardGranted) {
                        "Parrainage validé (${profile.referredByCode}) — 1 mois gratuit accordé."
                      } else {
                        "Code enregistré (${profile.referredByCode}) — en attente de validation admin."
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = ForestGreenDark,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }

              // Member support ticket button
              OutlinedButton(
                onClick = onOpenSupportDialog,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("profile_open_support_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SupportAgent,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Contacter l'assistance",
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                )
              }

              // Sign out button
              OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("profile_sign_out_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Logout,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.profile_sign_out),
                  color = MaterialTheme.colorScheme.error,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
        3 -> if (isAdmin) {
          item {
            Surface(
              color = SageContainer,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("admin_dashboard_header"),
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(26.dp),
                  )
                  Spacer(Modifier.width(10.dp))
                  Column {
                    Text(
                      text = stringResource(R.string.admin_dashboard_title),
                      style = MaterialTheme.typography.titleMedium,
                      color = ForestGreen,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = stringResource(R.string.admin_dashboard_subtitle),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  AdminStatChip(
                    label = stringResource(R.string.admin_stat_members),
                    value = allUsersAdmin.size.toString(),
                    accentColor = ForestGreen,
                    modifier = Modifier.weight(1f),
                  )
                  AdminStatChip(
                    label = stringResource(R.string.admin_stat_reports),
                    value = postReportsAdmin.size.toString(),
                    accentColor = AlertRed,
                    modifier = Modifier.weight(1f),
                  )
                  AdminStatChip(
                    label = stringResource(R.string.ads_admin_stat_active),
                    value = allAdsAdmin.count { it.isCurrentlyActive() }.toString(),
                    accentColor = TerracottaOrange,
                    modifier = Modifier.weight(1f),
                  )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                  onClick = onOpenAdminConsole,
                  shape = RoundedCornerShape(14.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_open_admin_console_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = "Ouvrir la Console Admin (12 modules)",
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          // Section: Pending Referrals
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Parrainages en attente (${pendingReferralsAdmin.size})",
                style = MaterialTheme.typography.titleSmall,
                color = TerracottaOrange,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          if (pendingReferralsAdmin.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "Aucun parrainage en attente de validation.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(14.dp),
                )
              }
            }
          } else {
            items(pendingReferralsAdmin, key = { "referral_${it.id}" }) { ref ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.45f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 5.dp),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "Filleul : ${ref.referredName.ifBlank { ref.referredUserId }}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "Code parrain : ${ref.referrerCode} • Récompense : +${ref.rewardDays} jours chacun",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                      onClick = { onReviewReferral(ref, true) },
                      enabled = !isBusy,
                      colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("admin_referral_approve_${ref.id}"),
                    ) {
                      Text("Valider (+1 mois chacun)", color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                      onClick = { onReviewReferral(ref, false) },
                      enabled = !isBusy,
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_referral_reject_${ref.id}"),
                    ) {
                      Text("Refuser", color = AlertRed, maxLines = 1)
                    }
                  }
                }
              }
            }
          }

          // Section: Reported Posts
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Flag, contentDescription = null, tint = AlertRed, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                text = "${stringResource(R.string.admin_section_reports)} (${postReportsAdmin.size})",
                style = MaterialTheme.typography.titleSmall,
                color = AlertRed,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          if (postReportsAdmin.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 4.dp),
              ) {
                Text(
                  text = stringResource(R.string.admin_reports_empty),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(14.dp),
                )
              }
            }
          } else {
            items(postReportsAdmin, key = { "report_${it.id}" }) { report ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 5.dp)
                  .testTag("admin_report_card_${report.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(color = AlertRedContainer, shape = RoundedCornerShape(8.dp)) {
                      Text(
                        text = report.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = AlertRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                    CategoryBadge(label = report.postCropTag.ifBlank { "Général" })
                  }
                  Text(
                    text = "Auteur : ${report.postAuthorName} • Signalé par ${report.reporterName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = report.postSnippet.ifBlank { "(Publication sans texte)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (report.details.isNotBlank()) {
                    Text(
                      text = "Précision : ${report.details}",
                      style = MaterialTheme.typography.bodySmall,
                      color = AlertRed,
                    )
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Button(
                      onClick = { onDeleteReportedPost(report.postId, report.id) },
                      enabled = !isBusy,
                      colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_report_delete_${report.id}"),
                    ) {
                      Text(stringResource(R.string.admin_report_delete_post), color = Color.White, maxLines = 1)
                    }
                    OutlinedButton(
                      onClick = { onDismissReport(report.id) },
                      enabled = !isBusy,
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_report_dismiss_${report.id}"),
                    ) {
                      Text(stringResource(R.string.admin_report_dismiss), maxLines = 1)
                    }
                  }
                }
              }
            }
          }

          // Section: Sponsored Ads Management (1 j / 7 j / 30 j)
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ads_admin_section_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = TerracottaOrange,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Button(
                onClick = {
                  editingAd = null
                  showAdEditor = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("admin_add_ad_button"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ajouter", color = Color.White)
              }
            }
          }
          if (allAdsAdmin.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 4.dp),
              ) {
                Text(
                  text = stringResource(R.string.ads_admin_empty),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(14.dp),
                )
              }
            }
          } else {
            items(allAdsAdmin, key = { "ad_${it.id}" }) { ad ->
              val isActiveNow = ad.isCurrentlyActive(nowMillis)
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                  1.dp,
                  if (isActiveNow) TerracottaOrange.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 5.dp),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (ad.photoData.isNotBlank()) {
                      PlanteurPhoto(
                        source = ad.photoData,
                        contentDescription = ad.title,
                        modifier = Modifier
                          .size(56.dp)
                          .clip(RoundedCornerShape(10.dp)),
                      )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = ad.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${ad.sellerName} • ${ad.durationDays} j" + if (ad.priceFcfa > 0L) " • ${formatFcfa(ad.priceFcfa.toInt())}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      val adCountdown = if (ad.active && ad.expiresAtMillis > 0L) {
                        formatRemainingCountdown(ad.expiresAtMillis, nowMillis)
                      } else {
                        ""
                      }
                      Text(
                        text = when {
                          !ad.active -> "Désactivée"
                          adCountdown.isNotBlank() && adCountdown != "Expiré" -> "Compte à rebours : $adCountdown"
                          adCountdown == "Expiré" -> "Expirée"
                          else -> formatAdRemainingLabel(ad.expiresAtMillis)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActiveNow) ForestGreen else AlertRed,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = {
                        editingAd = ad
                        showAdEditor = true
                      },
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_ad_edit_${ad.id}"),
                    ) {
                      Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Modifier / +", maxLines = 1)
                    }
                    OutlinedButton(
                      onClick = { onDeleteAd(ad.id) },
                      enabled = !isBusy,
                      border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_ad_delete_${ad.id}"),
                    ) {
                      Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer la publicité", tint = AlertRed, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }

          if (bannedUsersAdmin.isNotEmpty()) {
            item {
              Text(
                text = stringResource(R.string.admin_section_banned),
                style = MaterialTheme.typography.titleSmall,
                color = AlertRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              )
            }
            items(bannedUsersAdmin, key = { "banned_${it.userId}" }) { banned ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 4.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = null,
                    tint = AlertRed,
                    modifier = Modifier.size(22.dp),
                  )
                  Spacer(Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = banned.displayName.ifBlank { banned.userId },
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = banned.reason.ifBlank { defaultBanReason },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Spacer(Modifier.width(8.dp))
                  OutlinedButton(
                    onClick = { onUnbanUser(banned.userId) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .height(48.dp)
                      .testTag("admin_unban_button_${banned.userId}"),
                  ) {
                    Text(stringResource(R.string.admin_action_unban))
                  }
                }
              }
            }
          }

          item {
            Text(
              text = stringResource(R.string.admin_section_members),
              style = MaterialTheme.typography.titleSmall,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
            )
          }

          if (allUsersAdmin.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.AdminPanelSettings,
                title = stringResource(R.string.profile_tab_admin_dashboard),
                body = stringResource(R.string.profile_admin_empty),
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            items(allUsersAdmin, key = { it.userId }) { member ->
              val isMemberBanned = member.userId in bannedIds
              AdminMemberCard(
                member = member,
                nowMillis = nowMillis,
                isSelf = member.userId == profile.userId,
                isBanned = isMemberBanned,
                isBusy = isBusy,
                onToggleVerifiedClick = {
                  if (member.isCurrentlyVerified(nowMillis)) {
                    onToggleUserVerified(member, false, 0L)
                  } else {
                    verifyTarget = member
                  }
                },
                onRenewVerifiedClick = {
                  verifyTarget = member
                },
                onBanClick = {
                  banReason = defaultBanReason
                  banTarget = member
                },
                onUnbanClick = { onUnbanUser(member.userId) },
                onDeleteClick = { deleteTarget = member },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }
  }

  if (showEditSheet) {
    EditProfileSheet(
      profile = profile,
      isBusy = isBusy,
      onDismiss = { showEditSheet = false },
      onSave = { name, gender, city, wa, phone, photoUrl, role, crops, bio ->
        onUpdateProfile(name, gender, city, wa, phone, photoUrl, role, crops, bio)
        showEditSheet = false
      },
    )
  }

  if (showManageSpacesSheet) {
    ManageProfileSpacesSheet(
      enabledSpaces = profile.effectiveRoles(),
      activeSpace = profile.role.ifBlank { profile.effectiveRoles().first() },
      isBusy = isBusy,
      onDismiss = { showManageSpacesSheet = false },
      onSave = { selectedSpaces, activeSpace ->
        onUpdateRoleSpaces(selectedSpaces, activeSpace)
        showManageSpacesSheet = false
      },
    )
  }

  if (showVerificationSheet) {
    VerificationRequiredModal(
      reason = VerificationLimitReason.PROFILE_REQUEST,
      fullName = profile.displayName,
      role = profile.role,
      email = userEmail,
      city = profile.effectiveCity(),
      onDismiss = { showVerificationSheet = false },
    )
  }

  val pendingVerify = verifyTarget
  if (isAdmin && pendingVerify != null) {
    AdminVerifyPlanDialog(
      memberName = pendingVerify.displayName,
      onDismiss = { verifyTarget = null },
      onConfirm = { plan ->
        verifyTarget = null
        onToggleUserVerified(pendingVerify, true, plan.durationDays)
      },
    )
  }

  if (isAdmin && showAdEditor) {
    AdEditorSheet(
      existingAd = editingAd,
      isBusy = isBusy,
      onDismiss = {
        showAdEditor = false
        editingAd = null
      },
      onSave = { title, desc, price, seller, loc, wa, photo, crop, duration, active, restart ->
        val existing = editingAd
        if (existing == null) {
          onCreateAd(title, desc, price, seller, loc, wa, photo, crop, duration) {
            showAdEditor = false
          }
        } else {
          onUpdateAd(existing, title, desc, price, seller, loc, wa, photo, crop, duration, active, restart) {
            showAdEditor = false
            editingAd = null
          }
        }
      },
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

  val pendingBan = banTarget
  if (isAdmin && pendingBan != null) {
    AlertDialog(
      onDismissRequest = { banTarget = null },
      icon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = AlertRed) },
      title = { Text(stringResource(R.string.admin_ban_dialog_title)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "${pendingBan.displayName} — ${stringResource(R.string.admin_ban_dialog_body)}",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = banReason,
            onValueChange = { if (it.length <= 240) banReason = it },
            label = { Text(stringResource(R.string.admin_ban_reason_label)) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_ban_reason_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onBanUser(pendingBan, banReason.ifBlank { defaultBanReason })
            banTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          modifier = Modifier
            .height(48.dp)
            .testTag("admin_ban_confirm_button"),
        ) {
          Text(stringResource(R.string.admin_ban_confirm), color = Color.White)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { banTarget = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text(stringResource(R.string.admin_cancel))
        }
      },
    )
  }

  val pendingDelete = deleteTarget
  if (isAdmin && pendingDelete != null) {
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlertRed) },
      title = { Text(stringResource(R.string.admin_delete_dialog_title)) },
      text = {
        Text(
          text = "${pendingDelete.displayName} — ${stringResource(R.string.admin_delete_dialog_body)}",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteUser(pendingDelete.userId)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          modifier = Modifier
            .height(48.dp)
            .testTag("admin_delete_confirm_button"),
        ) {
          Text(stringResource(R.string.admin_delete_confirm), color = Color.White)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { deleteTarget = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text(stringResource(R.string.admin_cancel))
        }
      },
    )
  }

  val postToEdit = editingPost
  if (postToEdit != null) {
    PostComposerSheet(
      defaultCrop = postToEdit.cropTag,
      defaultLocation = postToEdit.location.ifBlank { profile.effectiveCity() },
      defaultWhatsapp = postToEdit.whatsappNumber.ifBlank { profile.whatsappNumber },
      isBusy = isBusy,
      editingPost = postToEdit,
      onDismiss = { editingPost = null },
      onSubmit = { cropTag, content, _, photos, videos, location, whatsapp ->
        onUpdatePost(postToEdit.id, cropTag, content, photos, videos, location, whatsapp)
        editingPost = null
      },
    )
  }

  val postToDelete = deleteConfirmPost
  if (postToDelete != null) {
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
            onDeletePost(postToDelete.id)
            deleteConfirmPost = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          modifier = Modifier
            .height(48.dp)
            .testTag("profile_delete_post_confirm_button"),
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
}

@Composable
private fun PrivacySwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  enabled: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(Modifier.width(8.dp))
    Switch(
      checked = checked,
      enabled = enabled,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun AdminStatChip(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = accentColor,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AdminMemberCard(
  member: UserProfile,
  nowMillis: Long = System.currentTimeMillis(),
  isSelf: Boolean,
  isBanned: Boolean,
  isBusy: Boolean,
  onToggleVerifiedClick: () -> Unit,
  onRenewVerifiedClick: () -> Unit = {},
  onBanClick: () -> Unit,
  onUnbanClick: () -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val memberUntilMillis = member.effectiveVerifiedUntilMillis()
  val isMemberVerified = member.isCurrentlyVerified(nowMillis)
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = 1.dp,
      color = when {
        isBanned -> AlertRed.copy(alpha = 0.45f)
        isMemberVerified -> ForestGreen.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.outlineVariant
      },
    ),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        PlanteurAvatar(name = member.displayName, photoUrl = member.photoUrl, size = 46.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = member.displayName,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isMemberVerified) {
              VerifiedShieldBadge(compact = true)
            }
          }
          if (member.role.isNotBlank()) {
            Text(
              text = member.role,
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
            )
          }
          if (isMemberVerified && memberUntilMillis > 0L) {
            val memberCountdown = formatRemainingCountdown(memberUntilMillis, nowMillis)
            Text(
              text = formatVerificationExpiryLabel(memberUntilMillis),
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreenDark,
            )
            if (memberCountdown.isNotBlank()) {
              Text(
                text = "Compte à rebours : $memberCountdown",
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(
            color = if (member.profileVisible) SageContainer else ApricotContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = if (member.profileVisible) "Visible" else "Verrouillé",
              style = MaterialTheme.typography.labelSmall,
              color = if (member.profileVisible) ForestGreen else TerracottaOrange,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (isBanned) {
            Surface(
              color = AlertRed.copy(alpha = 0.14f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = stringResource(R.string.admin_badge_banned),
                style = MaterialTheme.typography.labelSmall,
                color = AlertRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = "Ville / commune : ${member.effectiveCity().ifBlank { "Non renseigné" }}",
        style = MaterialTheme.typography.bodySmall,
      )
      Text(
        text = "WhatsApp : ${member.whatsappNumber.ifBlank { "Non renseigné" }}",
        style = MaterialTheme.typography.bodySmall,
        color = WhatsAppGreen,
      )
      Text(
        text = "Téléphone : ${member.phoneNumber.ifBlank { "Non renseigné" }}",
        style = MaterialTheme.typography.bodySmall,
      )
      if (member.gender.isNotBlank()) {
        Text(
          text = "Sexe : ${member.gender}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      val memberFirstLogin = member.firstLoginAt ?: member.createdAt
      if (memberFirstLogin != null) {
        val memberFirstLoginLabel = remember(memberFirstLogin) {
          java.text.SimpleDateFormat("dd MMM yyyy 'à' HH:mm", java.util.Locale.FRENCH)
            .format(memberFirstLogin.toDate())
        }
        Text(
          text = stringResource(R.string.profile_first_login_fmt, memberFirstLoginLabel),
          style = MaterialTheme.typography.bodySmall,
          color = ForestGreen,
        )
      }
      if (member.crops.isNotEmpty()) {
        Text(
          text = "Cultures : ${member.crops.joinToString(", ")}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (!isSelf) {
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onToggleVerifiedClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isMemberVerified) TerracottaOrange else ForestGreen,
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("admin_toggle_verified_${member.userId}"),
          ) {
            Text(
              text = if (isMemberVerified) "Retirer vérifié" else "Activer (1 mois • 2 000 F)",
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.labelMedium,
            )
          }
          if (isMemberVerified) {
            OutlinedButton(
              onClick = onRenewVerifiedClick,
              enabled = !isBusy,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.6f)),
              modifier = Modifier
                .height(48.dp)
                .testTag("admin_renew_verified_${member.userId}"),
            ) {
              Text(
                text = "Renouveler",
                color = ForestGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = if (isBanned) onUnbanClick else onBanClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(
              1.dp,
              if (isBanned) ForestGreen.copy(alpha = 0.6f) else TerracottaOrange.copy(alpha = 0.6f),
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag(
                if (isBanned) "admin_unban_member_${member.userId}"
                else "admin_ban_member_${member.userId}",
              ),
          ) {
            Icon(
              imageVector = Icons.Rounded.Block,
              contentDescription = null,
              tint = if (isBanned) ForestGreen else TerracottaOrange,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = stringResource(
                if (isBanned) R.string.admin_action_unban else R.string.admin_action_ban,
              ),
              color = if (isBanned) ForestGreen else TerracottaOrange,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("admin_delete_member_${member.userId}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              tint = AlertRed,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.admin_action_delete),
              color = AlertRed,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStat(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = ForestGreen,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSheet(
  profile: UserProfile,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    gender: String,
    cityCommune: String,
    whatsapp: String,
    phone: String,
    photoUrl: String,
    role: String,
    crops: List<String>,
    bio: String,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember { mutableStateOf(profile.displayName) }
  var selectedGender by remember { mutableStateOf(profile.gender) }
  var cityCommune by remember { mutableStateOf(profile.effectiveCity()) }
  var whatsapp by remember { mutableStateOf(profile.whatsappNumber) }
  var phone by remember { mutableStateOf(profile.phoneNumber) }
  var photoUrl by remember { mutableStateOf(profile.photoUrl) }
  var isCompressingPhoto by remember { mutableStateOf(false) }
  var role by remember { mutableStateOf(profile.role.ifBlank { IvorianConstants.USER_ROLES.first() }) }
  var roleExpanded by remember { mutableStateOf(false) }
  var bio by remember { mutableStateOf(profile.bio) }
  var localError by remember { mutableStateOf<String?>(null) }

  val invalidWhatsappMsg = stringResource(R.string.auth_whatsapp_invalid)
  val cityRequiredMsg = stringResource(R.string.setup_city_required)
  val phoneRequiredMsg = stringResource(R.string.setup_phone_required)
  val photoRequiredMsg = stringResource(R.string.setup_photo_required)
  val roleRequiredMsg = stringResource(R.string.setup_role_required)
  val genderRequiredMsg = stringResource(R.string.gender_required)

  val crops = remember {
    mutableStateListOf<String>().apply { addAll(profile.crops.ifEmpty { listOf("Cacao") }) }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      isCompressingPhoto = true
      try {
        val compressed = withContext(Dispatchers.IO) {
          compressImageToDataUri(context, uri, maxDimension = 160, jpegQuality = 70)
        }
        if (!compressed.isNullOrBlank()) {
          photoUrl = compressed
          localError = null
        }
      } finally {
        isCompressingPhoto = false
      }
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
        text = stringResource(R.string.profile_edit_title),
        style = MaterialTheme.typography.headlineSmall,
        color = ForestGreen,
      )
      Spacer(Modifier.height(14.dp))

      // Photo picker
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
              )
            },
          contentAlignment = Alignment.Center,
        ) {
          if (isCompressingPhoto) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ForestGreen)
          } else {
            PlanteurAvatar(name = name.ifBlank { "P" }, photoUrl = photoUrl, size = 64.dp)
          }
        }
        Spacer(Modifier.width(12.dp))
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .height(48.dp)
            .testTag("edit_photo_button"),
        ) {
          Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            stringResource(
              if (photoUrl.isBlank()) R.string.setup_photo_pick else R.string.setup_photo_change,
            ),
          )
        }
      }

      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          localError = null
        },
        label = { Text(stringResource(R.string.setup_name_label)) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.gender_label),
        style = MaterialTheme.typography.titleSmall,
      )
      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val masculinLabel = stringResource(R.string.gender_masculin)
        val femininLabel = stringResource(R.string.gender_feminin)
        listOf(
          masculinLabel to "edit_gender_masculin",
          femininLabel to "edit_gender_feminin",
        ).forEach { (option, tag) ->
          val selected = selectedGender == option
          Surface(
            onClick = {
              selectedGender = option
              localError = null
            },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
              width = if (selected) 1.5.dp else 1.dp,
              color = if (selected) ForestGreen else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag(tag),
          ) {
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
              }
              Text(
                text = option,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = cityCommune,
        onValueChange = {
          cityCommune = it
          localError = null
        },
        label = { Text(stringResource(R.string.setup_city_label)) },
        placeholder = { Text(stringResource(R.string.setup_city_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TerracottaOrange) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_city_input"),
      )
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = whatsapp,
        onValueChange = {
          whatsapp = it
          localError = null
        },
        label = { Text(stringResource(R.string.setup_whatsapp_label)) },
        placeholder = { Text(stringResource(R.string.setup_whatsapp_placeholder)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Phone,
            contentDescription = null,
            tint = WhatsAppGreen,
          )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_whatsapp_input"),
      )
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = phone,
        onValueChange = {
          phone = it
          localError = null
        },
        label = { Text(stringResource(R.string.setup_phone_label)) },
        placeholder = { Text(stringResource(R.string.setup_phone_placeholder)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Phone,
            contentDescription = null,
            tint = ForestGreen,
          )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_phone_input"),
      )
      Spacer(Modifier.height(12.dp))
      ExposedDropdownMenuBox(
        expanded = roleExpanded,
        onExpandedChange = { roleExpanded = !roleExpanded },
      ) {
        OutlinedTextField(
          value = role,
          onValueChange = {},
          readOnly = true,
          label = { Text(stringResource(R.string.setup_role_label)) },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .testTag("edit_role_dropdown"),
        )
        ExposedDropdownMenu(
          expanded = roleExpanded,
          onDismissRequest = { roleExpanded = false },
        ) {
          IvorianConstants.USER_ROLES.forEach { item ->
            DropdownMenuItem(
              text = { Text(item) },
              onClick = {
                role = item
                roleExpanded = false
              },
            )
          }
        }
      }
      Spacer(Modifier.height(12.dp))
      Text(text = stringResource(R.string.setup_crops_label), style = MaterialTheme.typography.titleSmall)
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        IvorianConstants.CROP_OPTIONS.forEach { crop ->
          val active = crops.contains(crop)
          FilterChip(
            selected = active,
            onClick = {
              if (active && crops.size > 1) crops.remove(crop)
              else if (!active) crops.add(crop)
            },
            label = { Text(crop) },
            leadingIcon = if (active) {
              { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ForestGreen,
              selectedLabelColor = Color.White,
              selectedLeadingIconColor = Color.White,
            ),
            modifier = Modifier.height(48.dp),
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = bio,
        onValueChange = { if (it.length <= 280) bio = it },
        label = { Text(stringResource(R.string.setup_bio_label)) },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      if (localError != null) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = localError.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      Spacer(Modifier.height(18.dp))
      Button(
        onClick = {
          when {
            cityCommune.trim().length < 2 -> localError = cityRequiredMsg
            !isValidWhatsappNumber(whatsapp) -> localError = invalidWhatsappMsg
            phone.isNotBlank() && !isValidWhatsappNumber(phone) -> localError = invalidWhatsappMsg
            role.isBlank() -> localError = roleRequiredMsg
            else -> onSave(
              name.trim(),
              selectedGender,
              cityCommune.trim(),
              normalizeWhatsappNumber(whatsapp),
              if (phone.isBlank()) "" else normalizeWhatsappNumber(phone),
              photoUrl,
              role,
              crops.toList(),
              bio.trim(),
            )
          }
        },
        enabled = name.trim().length >= 2 && !isBusy && !isCompressingPhoto,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("edit_profile_save_button"),
      ) {
        Text(stringResource(R.string.profile_save))
      }
    }
  }
}
