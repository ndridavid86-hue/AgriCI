package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.admin.ADMIN_CROPS_FILTER
import com.example.admin.ADMIN_REGIONS_FILTER
import com.example.admin.AdminAuditLog
import com.example.admin.AdminBackupSnapshot
import com.example.admin.AdminCsvExporter
import com.example.admin.AdminGlobalSettings
import com.example.admin.AdminScheduledNotification
import com.example.admin.ShopManual
import com.example.admin.exportAdminCsvToDownloads
import com.example.admin.shareCsvUri
import com.example.data.model.CommunityPost
import com.example.data.model.GuideOrder
import com.example.data.model.UserProfile
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminNotificationsSection(
  notifications: List<AdminScheduledNotification>,
  onSchedule: (title: String, body: String, region: String, crop: String, scheduledIso: String, onDone: () -> Unit) -> Unit,
  onUpdateStatus: (id: String, title: String, status: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var region by remember { mutableStateOf("Toutes") }
  var crop by remember { mutableStateOf("Toutes") }
  var scheduleIso by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())) }
  var showConfirmPreview by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Notifications ciblées", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)

    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(title, { title = it.take(140) }, label = { Text("Titre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(body, { body = it.take(600) }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(scheduleIso, { scheduleIso = it.take(40) }, label = { Text("Date / heure prévue") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Région cible", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ADMIN_REGIONS_FILTER) { r ->
            FilterChip(selected = region == r, onClick = { region = r }, label = { Text(r) }, modifier = Modifier.heightIn(min = 48.dp))
          }
        }
        Text("Culture cible", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ADMIN_CROPS_FILTER.take(20)) { c ->
            FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) }, modifier = Modifier.heightIn(min = 48.dp))
          }
        }
        Button(
          onClick = { if (title.trim().length >= 2 && body.trim().length >= 2) showConfirmPreview = true },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Aperçu et programmer")
        }
      }
    }

    Text("Historique (${notifications.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
    notifications.forEach { n ->
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(n.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            AdminStatusPill(
              text = when (n.status) {
                "envoyee" -> "Envoyée"
                "annulee" -> "Annulée"
                else -> "Programmée"
              },
              fgColor = when (n.status) {
                "envoyee" -> ForestGreen
                "annulee" -> AlertRed
                else -> TerracottaOrange
              },
              bgColor = SageContainer.copy(alpha = 0.45f),
            )
          }
          Text(n.body, style = MaterialTheme.typography.bodySmall)
          Text("Cible : ${n.targetRegion} • ${n.targetCrop} • ${n.scheduledAtIso}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          if (n.status == "programmee") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(onClick = { onUpdateStatus(n.id, n.title, "envoyee") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Marquer envoyée") }
              OutlinedButton(onClick = { onUpdateStatus(n.id, n.title, "annulee") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Annuler", color = AlertRed) }
            }
          }
        }
      }
    }
  }

  if (showConfirmPreview) {
    AlertDialog(
      onDismissRequest = { showConfirmPreview = false },
      title = { Text("Confirmer l'aperçu", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Titre : $title", fontWeight = FontWeight.Bold)
          Text(body)
          Text("Cible : $region • $crop\nProgrammée : $scheduleIso", style = MaterialTheme.typography.bodySmall, color = TerracottaOrange)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSchedule(title, body, region, crop, scheduleIso) {
              title = ""
              body = ""
              showConfirmPreview = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Confirmer") }
      },
      dismissButton = { TextButton(onClick = { showConfirmPreview = false }) { Text("Modifier") } },
    )
  }
}

@Composable
fun AdminShopSection(
  manuals: List<ShopManual>,
  orders: List<GuideOrder>,
  onSaveManual: (id: String?, title: String, author: String, crop: String, desc: String, price: Long, free: Boolean, active: Boolean, onDone: () -> Unit) -> Unit,
  onUpdateOrder: (GuideOrder, String, String, Boolean) -> Unit,
) {
  var showManualDialog by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Text("Boutique & paiements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
      Button(
        onClick = { showManualDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Manuel")
      }
    }

    Text("Manuels ajoutés (${manuals.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
    manuals.forEach { m ->
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
          Column(modifier = Modifier.weight(1f)) {
            Text(m.title, fontWeight = FontWeight.Bold)
            Text("${m.cropTag} • ${m.author}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          AdminStatusPill(
            if (m.freeGuide) "Gratuit" else formatFcfaAdmin(m.priceFcfa),
            ForestGreen,
            SageContainer,
          )
        }
      }
    }

    Text("Commandes & paiements Mobile Money (${orders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
    if (orders.isEmpty()) {
      Text("Aucune commande enregistrée.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    orders.forEach { order ->
      val (lbl, fg) = when (order.status) {
        "validated" -> "Validée" to ForestGreen
        "rejected" -> "Échouée / Refusée" to AlertRed
        else -> "En attente" to TerracottaOrange
      }
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(order.guideTitle, fontWeight = FontWeight.Bold)
              Text("${formatFcfaAdmin(order.amountFcfa)} • ${order.paymentMethod.uppercase()} • ${order.payerPhone}", style = MaterialTheme.typography.bodySmall)
              Text("Réf : ${order.referenceCode} / ${order.transactionRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AdminStatusPill(lbl, fg, fg.copy(alpha = 0.1f))
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            if (order.status != "validated") {
              Button(
                onClick = { onUpdateOrder(order, "validated", "Paiement vérifié par l'admin", false) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) { Text("Valider") }
            }
            if (order.status == "pending_validation") {
              OutlinedButton(
                onClick = { onUpdateOrder(order, "rejected", "Paiement non reçu / référence invalide", false) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) { Text("Refuser", color = AlertRed) }
            }
            if (order.status == "validated") {
              OutlinedButton(
                onClick = { onUpdateOrder(order, "validated", "Accès renvoyé par l'administrateur", true) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Renvoyer l'accès")
              }
            }
          }
        }
      }
    }
  }

  if (showManualDialog) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("AgriCI") }
    var crop by remember { mutableStateOf("Tomate") }
    var desc by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("1000") }
    var isFree by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showManualDialog = false },
      title = { Text("Ajouter un manuel", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(title, { title = it }, label = { Text("Titre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(author, { author = it }, label = { Text("Auteur") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(crop, { crop = it }, label = { Text("Culture") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Manuel gratuit")
            Switch(checked = isFree, onCheckedChange = { isFree = it })
          }
          if (!isFree) {
            OutlinedTextField(
              priceText,
              { priceText = it.filter { ch -> ch.isDigit() } },
              label = { Text("Prix en FCFA") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (title.trim().length >= 2) {
              val price = if (isFree) 0L else (priceText.toLongOrNull() ?: 0L)
              onSaveManual(null, title, author, crop, desc, price, isFree, true) { showManualDialog = false }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Enregistrer") }
      },
      dismissButton = { TextButton(onClick = { showManualDialog = false }) { Text("Annuler") } },
    )
  }
}

@Composable
fun AdminStatsSection(
  allUsers: List<UserProfile>,
  posts: List<CommunityPost>,
  orders: List<GuideOrder>,
  onExportMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val cutoff30d = remember { System.currentTimeMillis() - 30L * 86_400_000L }
  val activeUsers = remember(allUsers, cutoff30d) { allUsers.count { (it.updatedAt?.toDate()?.time ?: 0L) >= cutoff30d } }
  val newUsers30d = remember(allUsers, cutoff30d) { allUsers.count { (it.createdAt?.toDate()?.time ?: 0L) >= cutoff30d } }
  val validatedSales = remember(orders) { orders.filter { it.status == "validated" }.sumOf { it.amountFcfa } }
  val topCrops = remember(posts, allUsers) {
    val map = mutableMapOf<String, Int>()
    posts.forEach { map[it.cropTag] = (map[it.cropTag] ?: 0) + 1 }
    allUsers.forEach { u -> u.crops.forEach { c -> map[c] = (map[c] ?: 0) + 1 } }
    map.entries.sortedByDescending { it.value }.take(10).map { it.key to it.value }
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Statistiques", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard("Inscrits", allUsers.size.toString(), Icons.Rounded.CheckCircle, ForestGreen, Modifier.weight(1f))
      AdminKpiCard("Actifs 30 j", activeUsers.toString(), Icons.Rounded.CheckCircle, Color(0xFF1565C0), Modifier.weight(1f))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard("Nouveaux 30 j", newUsers30d.toString(), Icons.Rounded.CheckCircle, TerracottaOrange, Modifier.weight(1f))
      AdminKpiCard("Ventes", formatFcfaAdmin(validatedSales), Icons.Rounded.CheckCircle, ForestGreen, Modifier.weight(1f))
    }

    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Cultures les plus consultées / suivies", fontWeight = FontWeight.Bold, color = ForestGreen)
        if (topCrops.isEmpty()) Text("Aucune donnée disponible.", style = MaterialTheme.typography.bodySmall)
        topCrops.forEach { (crop, count) ->
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(crop, style = MaterialTheme.typography.bodyMedium)
            Text(count.toString(), fontWeight = FontWeight.Bold, color = ForestGreen)
          }
        }
      }
    }

    Button(
      onClick = {
        val csv = AdminCsvExporter.buildStatsCsv(allUsers.size, activeUsers, newUsers30d, validatedSales, topCrops)
        val fileName = "statistiques_agrici_${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.csv"
        exportAdminCsvToDownloads(context, fileName, csv).fold(
          onSuccess = { uri ->
            onExportMessage("Export CSV enregistré : Téléchargements/AgriCI/$fileName")
            runCatching { shareCsvUri(context, uri, "Partager statistiques CSV") }
          },
          onFailure = { onExportMessage("Impossible d'exporter le CSV.") },
        )
      },
      colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("admin_export_stats_csv_button"),
    ) {
      Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Exporter en CSV", fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
fun AdminSettingsAndBackupsSection(
  settings: AdminGlobalSettings,
  backups: List<AdminBackupSnapshot>,
  onSaveSettings: (AdminGlobalSettings) -> Unit,
  onUpdatePasscode: (String, () -> Unit) -> Unit,
  onCreateBackup: (String) -> Unit,
  onTestBackup: (AdminBackupSnapshot) -> Unit,
  onRestoreBackup: (AdminBackupSnapshot) -> Unit,
) {
  var staleDays by remember(settings.stalePriceDays) { mutableStateOf(settings.stalePriceDays.toString()) }
  var anomalyPct by remember(settings.priceAnomalyPct) { mutableStateOf(settings.priceAnomalyPct.toString()) }
  var dailyBackup by remember(settings.backupDailyEnabled) { mutableStateOf(settings.backupDailyEnabled) }
  var newPasscode by remember { mutableStateOf("") }
  var pendingRestore by remember { mutableStateOf<AdminBackupSnapshot?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Paramètres & sécurité", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)

    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Alertes prix & sauvegarde quotidienne", fontWeight = FontWeight.Bold, color = ForestGreen)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            staleDays,
            { staleDays = it.filter { ch -> ch.isDigit() }.take(2) },
            label = { Text("Prix ancien (j)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            anomalyPct,
            { anomalyPct = it.filter { ch -> ch.isDigit() }.take(3) },
            label = { Text("Anomalie (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Sauvegarde quotidienne active")
          Switch(checked = dailyBackup, onCheckedChange = { dailyBackup = it })
        }
        Button(
          onClick = {
            onSaveSettings(
              settings.copy(
                stalePriceDays = (staleDays.toIntOrNull() ?: 7).coerceIn(1, 90),
                priceAnomalyPct = (anomalyPct.toIntOrNull() ?: 40).coerceIn(10, 300),
                backupDailyEnabled = dailyBackup,
              )
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text("Enregistrer les paramètres") }
      }
    }

    // Security / hashed secondary passcode
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Lock, contentDescription = null, tint = ForestGreen)
          Spacer(Modifier.width(8.dp))
          Text("Sécurité & accès privé", fontWeight = FontWeight.Bold, color = ForestGreen)
        }
        Text(
          "Aucune inscription publique : seul le compte Google administrateur vérifié peut ouvrir cette console. Les mots de passe secondaires sont hachés (PBKDF2 salé) et jamais affichés.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          "Mot de passe oublié (lien 15 min) : nécessite l'activation d'un serveur e-mail/modèle d'action côté console Firebase.",
          style = MaterialTheme.typography.labelSmall,
          color = TerracottaOrange,
        )
        OutlinedTextField(
          value = newPasscode,
          onValueChange = { newPasscode = it },
          label = { Text("Nouveau verrou secondaire (8+ car.)") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
          onClick = { if (newPasscode.length >= 8) onUpdatePasscode(newPasscode) { newPasscode = "" } },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text("Définir / remplacer le verrou haché") }
      }
    }

    // Backups & Restore Test
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Backup, contentDescription = null, tint = ForestGreen)
            Spacer(Modifier.width(8.dp))
            Text("Sauvegardes (${backups.size})", fontWeight = FontWeight.Bold, color = ForestGreen)
          }
          Button(
            onClick = {
              val lbl = "Sauvegarde ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH).format(Date())}"
              onCreateBackup(lbl)
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier.heightIn(min = 48.dp).testTag("admin_create_backup_button"),
          ) { Text("Créer") }
        }
        backups.forEach { bk ->
          Surface(color = SageContainer.copy(alpha = 0.35f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(bk.label, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (bk.verifiedRestorable) AdminStatusPill("Vérifiée", ForestGreen, Color.White)
              }
              Text(bk.summaryCounts, style = MaterialTheme.typography.bodySmall)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onTestBackup(bk) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                  Text("Tester")
                }
                OutlinedButton(onClick = { pendingRestore = bk }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                  Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Restaurer")
                }
              }
            }
          }
        }
      }
    }
  }

  pendingRestore?.let { bk ->
    AdminConfirmDialog(
      title = "Restaurer cette sauvegarde ?",
      message = "Les paramètres et les relevés de prix contenus dans « ${bk.label} » seront restaurés.",
      confirmLabel = "Restaurer",
      isDestructive = false,
      onConfirm = { onRestoreBackup(bk); pendingRestore = null },
      onDismiss = { pendingRestore = null },
    )
  }
}

@Composable
fun AdminAuditLogSection(logs: List<AdminAuditLog>) {
  var search by remember { mutableStateOf("") }
  var page by remember { mutableIntStateOf(0) }

  val filtered = remember(logs, search) {
    val q = search.trim().lowercase()
    if (q.isEmpty()) logs
    else logs.filter {
      it.action.lowercase().contains(q) ||
        it.summary.lowercase().contains(q) ||
        it.targetType.lowercase().contains(q)
    }
  }
  val pageSize = 12
  val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
  val safePage = page.coerceIn(0, totalPages - 1)
  val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.History, contentDescription = null, tint = ForestGreen)
      Spacer(Modifier.width(8.dp))
      Text("Journal immuable (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
    }
    Text(
      "Toutes les actions sensibles sont enregistrées de façon non modifiable et non supprimable.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedTextField(
      value = search,
      onValueChange = { search = it; page = 0 },
      placeholder = { Text("Filtrer par action ou résumé…") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    pageItems.forEach { log ->
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(log.action, fontWeight = FontWeight.Bold, color = ForestGreen, style = MaterialTheme.typography.labelLarge)
            Text(formatDateShortAdmin(log.createdAt?.toDate()?.time), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Text(log.summary, style = MaterialTheme.typography.bodySmall)
          Text("${log.targetType} • ${log.targetId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    AdminPaginationBar(safePage, totalPages, filtered.size) { page = it }
  }
}
