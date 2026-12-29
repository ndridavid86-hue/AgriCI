package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IvorianConstants
import com.example.data.model.MemberStarSummary
import com.example.data.model.PublicMember
import com.example.data.model.UserProfile
import com.example.farm.UserReview
import com.example.farm.computeTrustScore
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlanteurAvatar
import com.example.ui.components.VerifiedRedStarBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import java.util.Locale

private data class DirectoryMember(
  val userId: String,
  val displayName: String,
  val role: String,
  val photoUrl: String,
  val cityCommune: String,
  val whatsappNumber: String,
  val phoneNumber: String,
  val crops: List<String>,
  val isProfileLocked: Boolean,
  val showAdminLockedHint: Boolean,
  val isVerified: Boolean,
)

@Composable
fun MembersScreen(
  currentUserId: String,
  publicMembers: List<PublicMember>,
  allUsersAdmin: List<UserProfile>,
  memberStarsMap: Map<String, MemberStarSummary>,
  isAdmin: Boolean,
  reviews: List<UserReview> = emptyList(),
  onOpenReviews: (userId: String, displayName: String, isVerified: Boolean) -> Unit = { _, _, _ -> },
) {
  val context = LocalContext.current
  val allLabel = stringResource(R.string.members_category_all)
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(allLabel) }

  // Merge full records for verified admin ONLY; non-admins strictly read publicMembers
  val directoryMembers = remember(publicMembers, allUsersAdmin, memberStarsMap, isAdmin) {
    if (isAdmin && allUsersAdmin.isNotEmpty()) {
      val byId = LinkedHashMap<String, DirectoryMember>()
      allUsersAdmin.forEach { user ->
        val uid = user.userId.ifBlank { user.id }
        val isLocked = !user.profileVisible
        byId[uid] = DirectoryMember(
          userId = uid,
          displayName = user.displayName.ifBlank { "Membre AgriCI" },
          role = user.role.ifBlank { IvorianConstants.USER_ROLES.first() },
          photoUrl = user.photoUrl,
          cityCommune = user.effectiveCity(),
          whatsappNumber = user.whatsappNumber,
          phoneNumber = user.phoneNumber,
          crops = user.crops,
          isProfileLocked = isLocked,
          showAdminLockedHint = isLocked || !user.showCity || !user.showWhatsapp || !user.showPhone,
          isVerified = user.isCurrentlyVerified() || memberStarsMap[uid]?.isVerified == true,
        )
      }
      publicMembers.forEach { pub ->
        val uid = pub.userId.ifBlank { pub.id }
        if (uid !in byId) {
          byId[uid] = DirectoryMember(
            userId = uid,
            displayName = pub.displayName.ifBlank { "Membre AgriCI" },
            role = pub.role.ifBlank { IvorianConstants.USER_ROLES.first() },
            photoUrl = pub.photoUrl,
            cityCommune = pub.cityCommune,
            whatsappNumber = pub.whatsappNumber,
            phoneNumber = pub.phoneNumber,
            crops = emptyList(),
            isProfileLocked = !pub.profileVisible,
            showAdminLockedHint = !pub.profileVisible,
            isVerified = pub.isCurrentlyVerified() || memberStarsMap[uid]?.isVerified == true,
          )
        }
      }
      byId.values.sortedBy { it.displayName.lowercase() }
    } else {
      publicMembers.map { pub ->
        val uid = pub.userId.ifBlank { pub.id }
        val locked = !pub.profileVisible
        DirectoryMember(
          userId = uid,
          displayName = pub.displayName.ifBlank { "Membre AgriCI" },
          role = pub.role.ifBlank { IvorianConstants.USER_ROLES.first() },
          photoUrl = pub.photoUrl,
          cityCommune = if (locked) "" else pub.cityCommune,
          whatsappNumber = if (locked) "" else pub.whatsappNumber,
          phoneNumber = if (locked) "" else pub.phoneNumber,
          crops = emptyList(),
          isProfileLocked = locked,
          showAdminLockedHint = false,
          isVerified = pub.isCurrentlyVerified() || memberStarsMap[uid]?.isVerified == true,
        )
      }.sortedBy { it.displayName.lowercase() }
    }
  }

  val countsByRole = remember(directoryMembers) {
    val map = mutableMapOf<String, Int>()
    IvorianConstants.USER_ROLES.forEach { map[it] = 0 }
    directoryMembers.forEach { member ->
      map[member.role] = (map[member.role] ?: 0) + 1
    }
    map
  }

  val filteredMembers = remember(directoryMembers, searchQuery, selectedCategory, allLabel) {
    val q = searchQuery.trim().lowercase()
    directoryMembers.filter { member ->
      val matchesRole = selectedCategory == allLabel || member.role.equals(selectedCategory, ignoreCase = true)
      val matchesQuery = q.isEmpty() ||
        member.displayName.lowercase().contains(q) ||
        member.role.lowercase().contains(q) ||
        member.cityCommune.lowercase().contains(q) ||
        member.crops.any { it.lowercase().contains(q) }
      matchesRole && matchesQuery
    }
  }

  val groupedByRole = remember(filteredMembers) {
    val knownRoles = IvorianConstants.USER_ROLES.filter { role ->
      filteredMembers.any { it.role.equals(role, ignoreCase = true) }
    }
    val extraRoles = filteredMembers
      .map { it.role }
      .filter { role -> IvorianConstants.USER_ROLES.none { it.equals(role, ignoreCase = true) } }
      .distinct()
    (knownRoles + extraRoles).map { role ->
      role to filteredMembers.filter { it.role.equals(role, ignoreCase = true) }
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
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(bottom = 96.dp),
    ) {
      // Warm organic header banner
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                colors = listOf(ForestGreenDark, ForestGreen),
              ),
            )
            .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
              ) {
                Box(
                  modifier = Modifier.padding(10.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                  )
                }
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.members_title),
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = stringResource(R.string.members_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }
            Spacer(Modifier.height(14.dp))
            Surface(
              color = Color.White.copy(alpha = 0.14f),
              shape = RoundedCornerShape(20.dp),
            ) {
              Text(
                text = stringResource(R.string.members_count_fmt, directoryMembers.size),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // Search input
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(stringResource(R.string.members_search_hint)) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Effacer")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
            .testTag("members_search_input"),
        )
      }

      // Horizontal category filter pills with counts
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            RoleFilterPill(
              label = allLabel,
              count = directoryMembers.size,
              selected = selectedCategory == allLabel,
              onClick = { selectedCategory = allLabel },
              testTag = "members_filter_all",
            )
          }
          items(IvorianConstants.USER_ROLES.size) { index ->
            val role = IvorianConstants.USER_ROLES[index]
            RoleFilterPill(
              label = role,
              count = countsByRole[role] ?: 0,
              selected = selectedCategory.equals(role, ignoreCase = true),
              onClick = { selectedCategory = role },
              testTag = "members_filter_role_$index",
            )
          }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }

      if (filteredMembers.isEmpty()) {
        item {
          EmptyStatePanel(
            icon = Icons.Rounded.Groups,
            title = stringResource(R.string.members_empty_title),
            body = if (selectedCategory != allLabel && searchQuery.isBlank()) {
              stringResource(R.string.members_empty_category)
            } else {
              stringResource(R.string.members_empty_body)
            },
            modifier = Modifier.padding(16.dp),
          )
        }
      } else if (selectedCategory == allLabel) {
        groupedByRole.forEach { (role, members) ->
          item(key = "header_$role") {
            CategorySectionHeader(
              role = role,
              count = members.size,
              modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 6.dp),
            )
          }
          items(members, key = { "all_${role}_${it.userId}" }) { member ->
            DirectoryMemberCard(
              member = member,
              isSelf = member.userId == currentUserId,
              isAdmin = isAdmin,
              reviews = reviews,
              onOpenWhatsapp = { openWhatsapp(context, member.whatsappNumber) },
              onCall = { openDialer(context, member.phoneNumber) },
              onOpenReviews = { onOpenReviews(member.userId, member.displayName, member.isVerified) },
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
          }
        }
      } else {
        item(key = "selected_header") {
          CategorySectionHeader(
            role = selectedCategory,
            count = filteredMembers.size,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
          )
        }
        items(filteredMembers, key = { "cat_${it.userId}" }) { member ->
          DirectoryMemberCard(
            member = member,
            isSelf = member.userId == currentUserId,
            isAdmin = isAdmin,
            reviews = reviews,
            onOpenWhatsapp = { openWhatsapp(context, member.whatsappNumber) },
            onCall = { openDialer(context, member.phoneNumber) },
            onOpenReviews = { onOpenReviews(member.userId, member.displayName, member.isVerified) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun RoleFilterPill(
  label: String,
  count: Int,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier = Modifier
      .height(48.dp)
      .padding(vertical = 4.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(24.dp),
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Surface(
        color = if (selected) Color.White.copy(alpha = 0.24f) else SageContainer,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = count.toString(),
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) Color.White else ForestGreen,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun CategorySectionHeader(
  role: String,
  count: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(22.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(TerracottaOrange),
      )
      Spacer(Modifier.width(10.dp))
      Text(
        text = role,
        style = MaterialTheme.typography.titleMedium,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(Modifier.width(8.dp))
    Surface(
      color = SageContainer,
      shape = RoundedCornerShape(12.dp),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelMedium,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryMemberCard(
  member: DirectoryMember,
  isSelf: Boolean,
  isAdmin: Boolean,
  reviews: List<UserReview>,
  onOpenWhatsapp: () -> Unit,
  onCall: () -> Unit,
  onOpenReviews: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val trust = remember(member.userId, reviews, member.isVerified) {
    computeTrustScore(member.userId, reviews, member.isVerified)
  }
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("member_card_${member.userId}"),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(
      width = 1.dp,
      color = if (member.isProfileLocked) TerracottaOrange.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        PlanteurAvatar(
          name = member.displayName,
          photoUrl = member.photoUrl,
          size = 52.dp,
          useAccentColor = member.isProfileLocked,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = member.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isSelf) {
              CategoryBadge(
                label = "Vous",
                backgroundColor = SageContainer,
                contentColor = ForestGreen,
              )
            }
          }
          Spacer(Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Badge,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = member.role,
              style = MaterialTheme.typography.labelMedium,
              color = ForestGreen,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (member.isProfileLocked) {
          Spacer(Modifier.width(6.dp))
          Surface(
            color = ApricotContainer,
            shape = RoundedCornerShape(10.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = stringResource(R.string.members_locked_badge),
                tint = TerracottaOrange,
                modifier = Modifier.size(13.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.members_locked_badge),
                style = MaterialTheme.typography.labelSmall,
                color = TerracottaOrange,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      if (member.showAdminLockedHint && isAdmin) {
        Spacer(Modifier.height(8.dp))
        Surface(
          color = ApricotContainer,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.members_admin_locked_hint),
            style = MaterialTheme.typography.labelSmall,
            color = TerracottaOrange,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      if (member.isProfileLocked && !isAdmin) {
        Spacer(Modifier.height(10.dp))
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.members_locked_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        if (member.cityCommune.isNotBlank()) {
          Spacer(Modifier.height(10.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = TerracottaOrange,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
              text = "${member.cityCommune}, Côte d'Ivoire",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (member.crops.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            member.crops.take(4).forEach { crop ->
              CategoryBadge(label = crop, backgroundColor = SageContainer, contentColor = ForestGreen)
            }
          }
        }

        val hasWa = member.whatsappNumber.isNotBlank()
        val hasPhone = member.phoneNumber.isNotBlank()
        if (hasWa || hasPhone) {
          Spacer(Modifier.height(10.dp))
          if (isAdmin) {
            if (hasWa) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Phone,
                  contentDescription = null,
                  tint = WhatsAppGreen,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "WhatsApp : ${member.whatsappNumber}",
                  style = MaterialTheme.typography.labelSmall,
                  color = WhatsAppGreen,
                )
              }
            }
            if (hasPhone) {
              Spacer(Modifier.height(2.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Call,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Tél. : ${member.phoneNumber}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(Modifier.height(8.dp))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (hasWa) {
              OutlinedButton(
                onClick = onOpenWhatsapp,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.55f)),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                  containerColor = WhatsAppGreenContainer,
                  contentColor = WhatsAppGreen,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("member_whatsapp_button_${member.userId}"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Chat,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.members_whatsapp_action),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
            if (hasPhone) {
              OutlinedButton(
                onClick = onCall,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                  contentColor = ForestGreen,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("member_call_button_${member.userId}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Call,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.members_call_action),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        val isAlert = trust.badgeLabel == "Vigilance"
        Surface(
          color = if (isAlert) AlertRedContainer else SageContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (trust.reviewCount > 0) Icons.Rounded.Star else Icons.Rounded.Shield,
              contentDescription = null,
              tint = if (isAlert) AlertRed else if (trust.reviewCount > 0) StarGold else ForestGreen,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (trust.reviewCount > 0) {
                "${String.format(Locale.FRENCH, "%.1f", trust.averageRating)}/5 • ${trust.badgeLabel} (${trust.reviewCount})"
              } else {
                trust.badgeLabel
              },
              style = MaterialTheme.typography.labelSmall,
              color = if (isAlert) AlertRed else ForestGreen,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
          onClick = onOpenReviews,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.4f)),
          modifier = Modifier
            .height(48.dp)
            .testTag("member_reviews_button_${member.userId}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = StarGold,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = if (isSelf) "Mes avis" else "Avis / Noter",
            style = MaterialTheme.typography.labelMedium,
            color = ForestGreen,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

private fun openWhatsapp(context: Context, rawPhone: String) {
  val digits = rawPhone.filter { it.isDigit() }
  if (digits.isEmpty()) return
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits"))
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
  }
}

private fun openDialer(context: Context, rawPhone: String) {
  val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
  if (cleaned.isEmpty()) return
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
  }
}
