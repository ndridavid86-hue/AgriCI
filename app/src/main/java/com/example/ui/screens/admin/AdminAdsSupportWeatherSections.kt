package com.example.ui.screens.admin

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.admin.SupportTicket
import com.example.data.model.PostReport
import com.example.data.model.SponsoredAd
import com.example.ui.components.PlanteurPhoto
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.weather.ALL_IVORIAN_CITIES

@Composable
fun AdminAdsAndReportsSection(
  ads: List<SponsoredAd>,
  reports: List<PostReport>,
  onSetAdActive: (SponsoredAd, Boolean, String) -> Unit,
  onDeleteAd: (String) -> Unit,
  onDismissReport: (String) -> Unit,
  onDeleteReportedPost: (String, String) -> Unit,
) {
  var pendingRejectAd by remember { mutableStateOf<SponsoredAd?>(null) }
  var pendingDeleteAd by remember { mutableStateOf<SponsoredAd?>(null) }
  var pendingDeleteReport by remember { mutableStateOf<PostReport?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Annonces & signalements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)

    // Fraud / post reports
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, if (reports.isNotEmpty()) AlertRed.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = AlertRed)
          Spacer(Modifier.width(8.dp))
          Text("Signalements d'arnaque / abus (${reports.size})", fontWeight = FontWeight.Bold, color = AlertRed)
        }
        if (reports.isEmpty()) {
          Text("Aucun signalement en attente.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        reports.forEach { rep ->
          Surface(color = AlertRed.copy(alpha = 0.06f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("${rep.reason} • Auteur : ${rep.postAuthorName}", fontWeight = FontWeight.Bold)
              if (rep.postSnippet.isNotBlank()) Text("« ${rep.postSnippet} »", style = MaterialTheme.typography.bodySmall)
              if (rep.details.isNotBlank()) Text("Détail : ${rep.details}", style = MaterialTheme.typography.bodySmall)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onDismissReport(rep.id) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                  Text("Classer")
                }
                Button(
                  onClick = { pendingDeleteReport = rep },
                  colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("Supprimer") }
              }
            }
          }
        }
      }
    }

    // Sponsored Ads moderation
    Text("Annonces sponsorisées (${ads.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
    if (ads.isEmpty()) {
      Text("Aucune annonce enregistrée.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    ads.forEach { ad ->
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(ad.title, fontWeight = FontWeight.Bold)
              Text("${ad.sellerName} • ${ad.cropTag} • ${formatFcfaAdmin(ad.priceFcfa)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AdminStatusPill(
              text = if (ad.active) "Validée" else "Masquée",
              fgColor = if (ad.active) ForestGreen else TerracottaOrange,
              bgColor = if (ad.active) SageContainer else TerracottaOrange.copy(alpha = 0.12f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            if (!ad.active) {
              Button(
                onClick = { onSetAdActive(ad, true, "Annonce validée") },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Valider")
              }
            } else {
              OutlinedButton(
                onClick = { pendingRejectAd = ad },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) {
                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Refuser/Masquer")
              }
            }
            OutlinedButton(
              onClick = { pendingDeleteAd = ad },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = AlertRed, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
  }

  pendingRejectAd?.let { ad ->
    var reason by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { pendingRejectAd = null },
      title = { Text("Refuser / masquer l'annonce", fontWeight = FontWeight.Bold, color = TerracottaOrange) },
      text = {
        OutlinedTextField(reason, { reason = it }, label = { Text("Motif") }, placeholder = { Text("Ex. prix trompeur, hors charte…") }, modifier = Modifier.fillMaxWidth())
      },
      confirmButton = {
        Button(
          onClick = {
            onSetAdActive(ad, false, reason.ifBlank { "Masquée par l'administrateur" })
            pendingRejectAd = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Confirmer") }
      },
      dismissButton = { TextButton(onClick = { pendingRejectAd = null }) { Text("Annuler") } },
    )
  }

  pendingDeleteAd?.let { ad ->
    AdminConfirmDialog(
      title = "Supprimer l'annonce ?",
      message = "L'annonce « ${ad.title} » sera supprimée définitivement.",
      confirmLabel = "Supprimer",
      onConfirm = { onDeleteAd(ad.id); pendingDeleteAd = null },
      onDismiss = { pendingDeleteAd = null },
    )
  }

  pendingDeleteReport?.let { rep ->
    AdminConfirmDialog(
      title = "Supprimer la publication signalée ?",
      message = "La publication de ${rep.postAuthorName} sera supprimée et le signalement clôturé.",
      confirmLabel = "Supprimer",
      onConfirm = { onDeleteReportedPost(rep.postId, rep.id); pendingDeleteReport = null },
      onDismiss = { pendingDeleteReport = null },
    )
  }
}

@Composable
fun AdminSupportSection(
  tickets: List<SupportTicket>,
  onReplyTicket: (ticketId: String, status: String, reply: String, subject: String, onDone: () -> Unit) -> Unit,
) {
  var statusFilter by remember { mutableStateOf("tous") }
  var activeTicket by remember { mutableStateOf<SupportTicket?>(null) }

  val filtered = remember(tickets, statusFilter) {
    if (statusFilter == "tous") tickets else tickets.filter { it.status == statusFilter }
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("Assistance (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(listOf("tous" to "Tous", "nouvelle" to "Nouvelle", "en_cours" to "En cours", "resolue" to "Résolue")) { (k, lbl) ->
        FilterChip(selected = statusFilter == k, onClick = { statusFilter = k }, label = { Text(lbl) }, modifier = Modifier.heightIn(min = 48.dp))
      }
    }

    if (filtered.isEmpty()) {
      Surface(color = SageContainer.copy(alpha = 0.4f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Aucune demande d'assistance dans ce statut.", modifier = Modifier.padding(16.dp))
      }
    }

    filtered.forEach { t ->
      val (lbl, fg, bg) = when (t.status) {
        "resolue" -> Triple("Résolue", ForestGreen, SageContainer)
        "en_cours" -> Triple("En cours", TerracottaOrange, TerracottaOrange.copy(alpha = 0.12f))
        else -> Triple("Nouvelle", AlertRed, AlertRed.copy(alpha = 0.1f))
      }
      Surface(
        onClick = { activeTicket = t },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(t.subject, fontWeight = FontWeight.Bold)
              Text("${t.userName} • ${t.cropTag.ifBlank { "Général" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AdminStatusPill(lbl, fg, bg)
          }
          Text(t.message.take(150), style = MaterialTheme.typography.bodySmall)
          if (t.photoData.isNotBlank()) {
            PlanteurPhoto(source = t.photoData, contentDescription = "Photo du membre", modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp)))
          }
          if (t.adminReply.isNotBlank()) {
            Text("Votre réponse : ${t.adminReply}", style = MaterialTheme.typography.bodySmall, color = ForestGreen, fontWeight = FontWeight.Medium)
          }
        }
      }
    }
  }

  activeTicket?.let { t ->
    var reply by remember { mutableStateOf(t.adminReply) }
    var status by remember { mutableStateOf(if (t.status == "nouvelle") "en_cours" else t.status) }
    AlertDialog(
      onDismissRequest = { activeTicket = null },
      title = { Text("Répondre : ${t.subject}", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(t.message, style = MaterialTheme.typography.bodySmall)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("nouvelle" to "Nouvelle", "en_cours" to "En cours", "resolue" to "Résolue")) { (k, lbl) ->
              FilterChip(selected = status == k, onClick = { status = k }, label = { Text(lbl) }, modifier = Modifier.heightIn(min = 48.dp))
            }
          }
          OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Réponse au producteur") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        }
      },
      confirmButton = {
        Button(
          onClick = { onReplyTicket(t.id, status, reply, t.subject) { activeTicket = null } },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Envoyer") }
      },
      dismissButton = { TextButton(onClick = { activeTicket = null }) { Text("Fermer") } },
    )
  }
}

@Composable
fun AdminWeatherSection(
  weatherSourceStatus: String,
  onOpenThresholdsEditor: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Météo agricole", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
    Surface(
      color = SageContainer,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = ForestGreen)
          Spacer(Modifier.width(8.dp))
          Text("État de la source météo", fontWeight = FontWeight.Bold, color = ForestGreen)
        }
        Text(weatherSourceStatus, style = MaterialTheme.typography.bodyMedium)
        Text(
          "Prévision indicative via Open-Meteo (sans clé côté client). Pour un service officiel et commercial en Côte d'Ivoire, un partenariat SODEXAM est recommandé avec clé d'API côté serveur.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
          onClick = onOpenThresholdsEditor,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_weather_open_thresholds_button"),
        ) {
          Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Modifier seuils & conseils par culture")
        }
      }
    }

    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.LocationCity, contentDescription = null, tint = ForestGreen)
          Spacer(Modifier.width(8.dp))
          Text("Localités couvertes (${ALL_IVORIAN_CITIES.size} villes CI)", fontWeight = FontWeight.Bold, color = ForestGreen)
        }
        Text(
          "Toutes les villes ivoiriennes préconfigurées avec leurs coordonnées GPS exactes (ex. ${ALL_IVORIAN_CITIES.take(8).joinToString(", ") { it.name }}…).",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
