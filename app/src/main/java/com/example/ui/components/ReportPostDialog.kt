package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.IvorianConstants
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportPostDialog(
  post: CommunityPost,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (reason: String, details: String) -> Unit,
) {
  var selectedReason by remember { mutableStateOf(IvorianConstants.REPORT_REASONS.first()) }
  var details by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.Flag,
        contentDescription = null,
        tint = AlertRed,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.report_dialog_title),
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.report_dialog_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
          color = AlertRedContainer,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "${post.authorName} • ${post.cropTag}",
              style = MaterialTheme.typography.labelMedium,
              color = AlertRed,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = post.content,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IvorianConstants.REPORT_REASONS.forEach { reason ->
            val selected = selectedReason == reason
            FilterChip(
              selected = selected,
              onClick = { selectedReason = reason },
              label = { Text(reason) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = AlertRed,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier.testTag("report_reason_${reason.take(8).lowercase().replace(" ", "_")}"),
            )
          }
        }

        OutlinedTextField(
          value = details,
          onValueChange = { if (it.length <= 400) details = it },
          label = { Text(stringResource(R.string.report_details_label)) },
          placeholder = { Text(stringResource(R.string.report_details_hint)) },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("report_details_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(selectedReason, details) },
        enabled = !isBusy,
        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
        modifier = Modifier
          .height(48.dp)
          .testTag("report_submit_button"),
      ) {
        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.report_submit), color = Color.White)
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
