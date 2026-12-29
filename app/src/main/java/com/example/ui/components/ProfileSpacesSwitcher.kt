package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IvorianConstants
import com.example.farm.RoleArchetype
import com.example.farm.resolveRoleArchetype
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import java.util.Locale

private fun roleSpaceIcon(role: String): ImageVector =
  when (resolveRoleArchetype(role)) {
    RoleArchetype.AGRICULTEUR -> Icons.Rounded.Agriculture
    RoleArchetype.ACHETEUR -> Icons.Rounded.Storefront
    RoleArchetype.FOURNISSEUR -> Icons.Rounded.Inventory2
    RoleArchetype.AGRONOME -> Icons.Rounded.Psychology
  }

private fun roleSpaceTagSuffix(role: String): String =
  role.lowercase(Locale.FRENCH)
    .replace("[^a-z0-9]+".toRegex(), "_")
    .trim('_')

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSpacesSwitcherCard(
  enabledSpaces: List<String>,
  activeSpace: String,
  isBusy: Boolean,
  onSwitchSpace: (String) -> Unit,
  onManageSpaces: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spaces = remember(enabledSpaces, activeSpace) {
    (enabledSpaces + listOf(activeSpace))
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .ifEmpty { listOf(IvorianConstants.USER_ROLES.first()) }
  }
  val currentActive = if (activeSpace in spaces) activeSpace else spaces.first()

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.22f)),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("profile_spaces_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = SageContainer,
          shape = CircleShape,
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.SwapHoriz,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.profile_spaces_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.profile_spaces_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedButton(
          onClick = onManageSpaces,
          enabled = !isBusy,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.5f)),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("profile_manage_spaces_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.profile_spaces_manage),
            color = ForestGreen,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        spaces.forEach { space ->
          val isSelected = space == currentActive
          Surface(
            color = if (isSelected) ForestGreen else SageContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) ForestGreen else ForestGreen.copy(alpha = 0.25f),
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(enabled = !isBusy && !isSelected) {
                onSwitchSpace(space)
              }
              .testTag("profile_space_chip_${roleSpaceTagSuffix(space)}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = roleSpaceIcon(space),
                contentDescription = null,
                tint = if (isSelected) Color.White else ForestGreen,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = space,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) Color.White else ForestGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isSelected) {
                Spacer(Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = stringResource(R.string.profile_spaces_active_cd),
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      if (spaces.size == 1) {
        Spacer(Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.profile_spaces_single_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProfileSpacesSheet(
  enabledSpaces: List<String>,
  activeSpace: String,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (selectedSpaces: List<String>, activeSpace: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val selected = remember(enabledSpaces, activeSpace) {
    mutableStateListOf<String>().apply {
      val initial = (enabledSpaces + listOf(activeSpace))
        .filter { it in IvorianConstants.USER_ROLES }
        .distinct()
        .ifEmpty { listOf(IvorianConstants.USER_ROLES.first()) }
      addAll(initial)
    }
  }
  var nextActive by remember(enabledSpaces, activeSpace) {
    mutableStateOf(
      if (activeSpace in IvorianConstants.USER_ROLES) activeSpace else IvorianConstants.USER_ROLES.first(),
    )
  }
  var errorText by remember { mutableStateOf<String?>(null) }
  val minOneError = stringResource(R.string.profile_spaces_min_one_error)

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
        text = stringResource(R.string.profile_spaces_sheet_title),
        style = MaterialTheme.typography.headlineSmall,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.profile_spaces_sheet_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(14.dp))

      IvorianConstants.USER_ROLES.forEach { role ->
        val isChecked = selected.contains(role)
        val isActive = isChecked && nextActive == role
        val archetype = resolveRoleArchetype(role)
        Surface(
          color = when {
            isActive -> SageContainer.copy(alpha = 0.72f)
            isChecked -> SageContainer.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.surface
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(
            width = if (isChecked) 1.5.dp else 1.dp,
            color = if (isChecked) ForestGreen else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
              errorText = null
              if (isChecked) {
                if (selected.size <= 1) {
                  errorText = minOneError
                } else {
                  selected.remove(role)
                  if (nextActive == role) {
                    nextActive = selected.first()
                  }
                }
              } else {
                selected.add(role)
                nextActive = role
              }
            }
            .testTag("manage_space_option_${roleSpaceTagSuffix(role)}"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = isChecked,
              onCheckedChange = null,
              colors = CheckboxDefaults.colors(
                checkedColor = ForestGreen,
                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
            )
            Spacer(Modifier.width(8.dp))
            Icon(
              imageVector = roleSpaceIcon(role),
              contentDescription = null,
              tint = if (isChecked) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = role,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (isActive) {
                  Surface(
                    color = ForestGreen,
                    shape = RoundedCornerShape(8.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                      )
                      Spacer(Modifier.width(3.dp))
                      Text(
                        text = stringResource(R.string.profile_spaces_active_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
              Text(
                text = archetype.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (errorText != null) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = errorText.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(Modifier.height(16.dp))
      Button(
        onClick = {
          val ordered = IvorianConstants.USER_ROLES.filter { it in selected }
          if (ordered.isEmpty()) {
            errorText = minOneError
          } else {
            val resolvedActive = if (nextActive in ordered) nextActive else ordered.first()
            onSave(ordered, resolvedActive)
          }
        },
        enabled = !isBusy && selected.isNotEmpty(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_profile_spaces_button"),
      ) {
        Text(
          text = stringResource(R.string.profile_spaces_save),
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
