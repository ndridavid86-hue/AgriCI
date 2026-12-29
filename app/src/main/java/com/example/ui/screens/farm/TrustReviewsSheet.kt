package com.example.ui.screens.farm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.farm.FarmSuiteConstants
import com.example.farm.UserReview
import com.example.farm.computeTrustScore
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustReviewsSheet(
  targetUserId: String,
  targetUserName: String,
  targetIsVerified: Boolean,
  currentUserId: String,
  isAdmin: Boolean,
  allReviews: List<UserReview>,
  onSubmitReview: (contextType: String, rating: Int, comment: String, onDone: () -> Unit) -> Unit,
  onDeleteReview: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val targetReviews = remember(allReviews, targetUserId) {
    allReviews.filter { it.targetUserId == targetUserId }
  }
  val summary = remember(allReviews, targetUserId, targetIsVerified) {
    computeTrustScore(targetUserId, allReviews, targetIsVerified)
  }

  var rating by remember { mutableIntStateOf(5) }
  var contextType by remember { mutableStateOf("transaction") }
  var comment by remember { mutableStateOf("") }
  val canRate = currentUserId != targetUserId

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
          Text("Avis & confiance — $targetUserName", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
          Text(
            if (summary.reviewCount > 0) "${String.format(Locale.FRENCH, "%.1f", summary.averageRating)} / 5 (${summary.reviewCount} avis)" else "Aucun avis pour l'instant",
            style = MaterialTheme.typography.bodySmall,
          )
        }
        Surface(
          color = if (summary.badgeLabel == "Vigilance") AlertRedContainer else SageContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Rounded.Shield,
              contentDescription = null,
              tint = if (summary.badgeLabel == "Vigilance") AlertRed else ForestGreen,
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              summary.badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (summary.badgeLabel == "Vigilance") AlertRed else ForestGreen,
            )
          }
        }
      }

      if (canRate) {
        Surface(
          color = SageContainer.copy(alpha = 0.5f),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Laisser une note après échange", fontWeight = FontWeight.Bold, color = ForestGreen)
            Row(verticalAlignment = Alignment.CenterVertically) {
              (1..5).forEach { star ->
                IconButton(onClick = { rating = star }, modifier = Modifier.testTag("review_star_$star")) {
                  Icon(
                    if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "$star étoile(s)",
                    tint = StarGold,
                    modifier = Modifier.size(28.dp),
                  )
                }
              }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(FarmSuiteConstants.REVIEW_CONTEXTS) { (k, label) ->
                FilterChip(selected = contextType == k, onClick = { contextType = k }, label = { Text(label) })
              }
            }
            OutlinedTextField(
              value = comment,
              onValueChange = { comment = it },
              placeholder = { Text("Partagez votre expérience (ponctualité, qualité, sérieux)…") },
              modifier = Modifier.fillMaxWidth(),
              maxLines = 3,
            )
            Button(
              onClick = {
                onSubmitReview(contextType, rating, comment.trim()) {
                  comment = ""
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
              modifier = Modifier.fillMaxWidth().testTag("review_submit_button"),
            ) { Text("Publier mon avis") }
          }
        }
      }

      HorizontalDivider()

      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (targetReviews.isEmpty()) {
          item {
            Text(
              "Soyez le premier à évaluer ce membre après une transaction, un échange ou un conseil.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 12.dp),
            )
          }
        } else {
          items(targetReviews, key = { it.id }) { rev ->
            val ctxLabel = FarmSuiteConstants.REVIEW_CONTEXTS.firstOrNull { it.first == rev.contextType }?.second ?: rev.contextType
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(rev.reviewerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text("• $ctxLabel", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                  }
                  Row {
                    repeat(rev.rating.coerceIn(1, 5)) {
                      Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                    }
                  }
                  if (rev.comment.isNotBlank()) {
                    Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                  }
                }
                if (rev.reviewerId == currentUserId || isAdmin) {
                  IconButton(onClick = { onDeleteReview(rev.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer l'avis", modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
