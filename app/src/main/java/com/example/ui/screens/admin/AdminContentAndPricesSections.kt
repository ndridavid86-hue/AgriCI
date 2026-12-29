package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.admin.AdminContentItem
import com.example.admin.MarketPriceAnomaly
import com.example.admin.MarketPriceCsvParser
import com.example.admin.MarketPriceDraft
import com.example.admin.MarketPriceEntry
import com.example.admin.PriceCsvImportResult
import com.example.data.model.IvorianConstants
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.compressImageToDataUri
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminContentsSection(
  contents: List<AdminContentItem>,
  onSaveContent: (
    existingId: String?,
    contentType: String,
    title: String,
    cropTag: String,
    body: String,
    status: String,
    seasonNote: String,
    photoDataList: List<String>,
    onDone: () -> Unit,
  ) -> Unit,
  onDeleteContent: (String, String) -> Unit,
) {
  var search by remember { mutableStateOf("") }
  var filterStatus by remember { mutableStateOf("tous") }
  var filterType by remember { mutableStateOf("tous") }
  var showEditor by remember { mutableStateOf(false) }
  var editingItem by remember { mutableStateOf<AdminContentItem?>(null) }
  var previewItem by remember { mutableStateOf<AdminContentItem?>(null) }
  var pendingDelete by remember { mutableStateOf<AdminContentItem?>(null) }
  var page by remember { mutableIntStateOf(0) }

  val filtered = remember(contents, search, filterStatus, filterType) {
    val q = search.trim().lowercase()
    contents.filter { c ->
      val sOk = filterStatus == "tous" || c.status == filterStatus
      val tOk = filterType == "tous" || c.contentType == filterType
      val qOk = q.isEmpty() || c.title.lowercase().contains(q) || c.cropTag.lowercase().contains(q) || c.body.lowercase().contains(q)
      sOk && tOk && qOk
    }
  }
  val pageSize = 8
  val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
  val safePage = page.coerceIn(0, totalPages - 1)
  val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Text("Contenus (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
      Button(
        onClick = { editingItem = null; showEditor = true },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.heightIn(min = 48.dp).testTag("admin_add_content_button"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Ajouter")
      }
    }

    OutlinedTextField(
      value = search,
      onValueChange = { search = it; page = 0 },
      placeholder = { Text("Rechercher titre ou culture…") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(listOf("tous" to "Tous", "culture" to "Cultures", "fiche" to "Fiches", "maladie" to "Maladies", "calendrier" to "Calendrier")) { (k, label) ->
        FilterChip(selected = filterType == k, onClick = { filterType = k; page = 0 }, label = { Text(label) }, modifier = Modifier.heightIn(min = 48.dp))
      }
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(listOf("tous" to "Tous statuts", "brouillon" to "Brouillon", "publie" to "Publié", "archive" to "Archivé")) { (k, label) ->
        FilterChip(selected = filterStatus == k, onClick = { filterStatus = k; page = 0 }, label = { Text(label) }, modifier = Modifier.heightIn(min = 48.dp))
      }
    }

    if (pageItems.isEmpty()) {
      Surface(color = SageContainer.copy(alpha = 0.4f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Aucun contenu. Cliquez sur « Ajouter » pour créer une fiche, maladie ou entrée du calendrier cultural.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
      }
    }

    pageItems.forEach { item ->
      val (statusLabel, fg, bg) = when (item.status) {
        "publie" -> Triple("Publié", ForestGreen, SageContainer)
        "archive" -> Triple("Archivé", Color(0xFF475569), Color(0xFFF1F5F9))
        else -> Triple("Brouillon", TerracottaOrange, TerracottaOrange.copy(alpha = 0.12f))
      }
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(item.title, fontWeight = FontWeight.Bold)
              Text("${item.contentType.replaceFirstChar { it.uppercase() }} • ${item.cropTag}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AdminStatusPill(statusLabel, fg, bg)
          }
          if (item.body.isNotBlank()) {
            Text(item.body.take(140), style = MaterialTheme.typography.bodySmall)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { previewItem = item }, modifier = Modifier.heightIn(min = 48.dp)) {
              Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Aperçu")
            }
            OutlinedButton(onClick = { editingItem = item; showEditor = true }, modifier = Modifier.heightIn(min = 48.dp)) {
              Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Modifier")
            }
            IconButton(onClick = { pendingDelete = item }) {
              Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = AlertRed)
            }
          }
        }
      }
    }

    AdminPaginationBar(safePage, totalPages, filtered.size) { page = it }
  }

  if (showEditor) {
    ContentEditorDialog(
      initial = editingItem,
      onSave = { type, title, crop, body, status, season, photos ->
        onSaveContent(editingItem?.id, type, title, crop, body, status, season, photos) { showEditor = false }
      },
      onDismiss = { showEditor = false },
    )
  }

  previewItem?.let { item ->
    AlertDialog(
      onDismissRequest = { previewItem = null },
      title = { Text("Aperçu : ${item.title}", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("${item.contentType.uppercase()} • ${item.cropTag} • Statut : ${item.status}", style = MaterialTheme.typography.labelMedium, color = TerracottaOrange)
          if (item.seasonNote.isNotBlank()) Text("Saison : ${item.seasonNote}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
          Text(item.body, style = MaterialTheme.typography.bodyMedium)
          item.photoDataList.forEach { photo ->
            PlanteurPhoto(source = photo, contentDescription = item.title, modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(10.dp)))
          }
        }
      },
      confirmButton = { TextButton(onClick = { previewItem = null }) { Text("Fermer") } },
    )
  }

  pendingDelete?.let { item ->
    AdminConfirmDialog(
      title = "Supprimer ce contenu ?",
      message = "Le contenu « ${item.title} » sera supprimé définitivement.",
      confirmLabel = "Supprimer",
      onConfirm = { onDeleteContent(item.id, item.title); pendingDelete = null },
      onDismiss = { pendingDelete = null },
    )
  }
}

@Composable
private fun ContentEditorDialog(
  initial: AdminContentItem?,
  onSave: (String, String, String, String, String, String, List<String>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var contentType by remember { mutableStateOf(initial?.contentType ?: "fiche") }
  var title by remember { mutableStateOf(initial?.title.orEmpty()) }
  var cropTag by remember { mutableStateOf(initial?.cropTag ?: IvorianConstants.MARAICHERES_CROPS.first()) }
  var body by remember { mutableStateOf(initial?.body.orEmpty()) }
  var seasonNote by remember { mutableStateOf(initial?.seasonNote.orEmpty()) }
  var status by remember { mutableStateOf(initial?.status ?: "brouillon") }
  val photos = remember { mutableStateListOf<String>().apply { addAll(initial?.photoDataList.orEmpty()) } }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null && photos.size < 5) {
      scope.launch {
        val dataUri = compressImageToDataUri(context, uri)
        if (!dataUri.isNullOrBlank()) photos.add(dataUri)
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Nouveau contenu" else "Modifier le contenu", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(listOf("culture" to "Culture", "fiche" to "Fiche", "maladie" to "Maladie", "calendrier" to "Calendrier")) { (k, lbl) ->
            FilterChip(selected = contentType == k, onClick = { contentType = k }, label = { Text(lbl) }, modifier = Modifier.heightIn(min = 48.dp))
          }
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = cropTag, onValueChange = { cropTag = it }, label = { Text("Culture concernée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = seasonNote, onValueChange = { seasonNote = it }, label = { Text("Période / saison (optionnel)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Texte détaillé") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
        Text("Statut", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(listOf("brouillon" to "Brouillon", "publie" to "Publié", "archive" to "Archivé")) { (k, lbl) ->
            FilterChip(
              selected = status == k,
              onClick = { status = k },
              label = { Text(lbl) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
        OutlinedButton(
          onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          enabled = photos.size < 5,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Ajouter photo (${photos.size}/5)")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { if (title.trim().length >= 2) onSave(contentType, title, cropTag, body, status, seasonNote, photos.toList()) },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.heightIn(min = 48.dp),
      ) { Text("Enregistrer") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}

@Composable
fun AdminPricesSection(
  prices: List<MarketPriceEntry>,
  anomalies: Map<String, MarketPriceAnomaly>,
  onSavePrice: (MarketPriceDraft, String?, () -> Unit) -> Unit,
  onImportCsv: (List<MarketPriceDraft>, () -> Unit) -> Unit,
  onDeletePrice: (String, String) -> Unit,
  isAutoAiPricesEnabled: Boolean = true,
  isGeneratingAiPrices: Boolean = false,
  aiPricesStatusNote: String? = null,
  onToggleAutoAiPrices: (Boolean) -> Unit = {},
  onGenerateAiPricesNow: () -> Unit = {},
) {
  var search by remember { mutableStateOf("") }
  var showAddDialog by remember { mutableStateOf(false) }
  var showCsvDialog by remember { mutableStateOf(false) }
  var onlyAlerts by remember { mutableStateOf(false) }
  var pendingDelete by remember { mutableStateOf<MarketPriceEntry?>(null) }
  var page by remember { mutableIntStateOf(0) }

  val filtered = remember(prices, anomalies, search, onlyAlerts) {
    val q = search.trim().lowercase()
    prices.filter { p ->
      val alertOk = !onlyAlerts || anomalies.containsKey(p.id)
      val qOk = q.isEmpty() || p.cropTag.lowercase().contains(q) || p.market.lowercase().contains(q) || p.region.lowercase().contains(q)
      alertOk && qOk
    }
  }
  val pageSize = 8
  val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
  val safePage = page.coerceIn(0, totalPages - 1)
  val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("Prix (${filtered.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)

    // AI Automatic Real Market Price Publisher card
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth().testTag("admin_ai_prices_panel"),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(22.dp))
            Column {
              Text("Gestion IA des prix réels", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
              Text(
                "Recherche web vérifiée (OCPV, CCC, marchés CI) & publication automatique d'un maximum de denrées.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Switch(
            checked = isAutoAiPricesEnabled,
            onCheckedChange = onToggleAutoAiPrices,
            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
            modifier = Modifier.testTag("admin_ai_prices_switch"),
          )
        }
        if (!aiPricesStatusNote.isNullOrBlank()) {
          Text(
            text = aiPricesStatusNote,
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
          )
        }
        Button(
          onClick = onGenerateAiPricesNow,
          enabled = !isGeneratingAiPrices,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_ai_publish_prices_button"),
        ) {
          if (isGeneratingAiPrices) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Collecte des prix réels en cours…")
          } else {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Publier le maximum de denrées (IA)")
          }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      Button(
        onClick = { showAddDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Ajouter prix")
      }
      OutlinedButton(
        onClick = { showCsvDialog = true },
        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_import_csv_button"),
      ) {
        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Import CSV")
      }
    }

    OutlinedTextField(
      value = search,
      onValueChange = { search = it; page = 0 },
      placeholder = { Text("Filtrer par culture, marché ou région…") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    FilterChip(
      selected = onlyAlerts,
      onClick = { onlyAlerts = !onlyAlerts; page = 0 },
      leadingIcon = { Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = if (onlyAlerts) Color.White else TerracottaOrange, modifier = Modifier.size(18.dp)) },
      label = { Text("Alertes prix anciens/anormaux (${anomalies.size})") },
      colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TerracottaOrange, selectedLabelColor = Color.White),
      modifier = Modifier.heightIn(min = 48.dp),
    )

    pageItems.forEach { p ->
      val anomaly = anomalies[p.id]
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (anomaly != null) TerracottaOrange.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text("${p.cropTag} — ${formatFcfaAdmin(p.priceFcfa)} / ${p.unit}", fontWeight = FontWeight.Bold, color = ForestGreen)
              Text("${p.market} (${p.region}) • ${p.recordedDateIso} • ${p.source}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { pendingDelete = p }) {
              Icon(Icons.Rounded.Delete, contentDescription = "Supprimer le prix", tint = AlertRed)
            }
          }
          if (anomaly != null) {
            AdminStatusPill(anomaly.reasons.joinToString(" • "), TerracottaOrange, TerracottaOrange.copy(alpha = 0.12f))
          }
        }
      }
    }

    AdminPaginationBar(safePage, totalPages, filtered.size) { page = it }
  }

  if (showAddDialog) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var crop by remember { mutableStateOf("Tomate") }
    var market by remember { mutableStateOf("Adjamé") }
    var region by remember { mutableStateOf("Abidjan") }
    var priceText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var dateIso by remember { mutableStateOf(today) }
    var source by remember { mutableStateOf("Relevé terrain") }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Ajouter un prix", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(crop, { crop = it }, label = { Text("Culture") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(market, { market = it }, label = { Text("Marché") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(region, { region = it }, label = { Text("Région") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              priceText,
              { priceText = it.filter { ch -> ch.isDigit() } },
              label = { Text("Prix FCFA") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(unit, { unit = it }, label = { Text("Unité") }, singleLine = true, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(dateIso, { dateIso = it }, label = { Text("Date (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(source, { source = it }, label = { Text("Source") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val price = priceText.toLongOrNull() ?: 0L
            if (price > 0L && crop.isNotBlank() && market.isNotBlank()) {
              onSavePrice(MarketPriceDraft(crop, market, region, price, unit, dateIso, source), null) { showAddDialog = false }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Enregistrer") }
      },
      dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Annuler") } },
    )
  }

  if (showCsvDialog) {
    var rawCsv by remember { mutableStateOf("culture,marche,region,prix_fcfa,unite,date,source\nTomate,Adjamé,Abidjan,600,kg,2026-12-24,Relevé terrain") }
    var parseResult by remember { mutableStateOf<PriceCsvImportResult?>(null) }

    AlertDialog(
      onDismissRequest = { showCsvDialog = false },
      title = { Text("Import CSV des prix", fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Format : culture,marché,région,prix_fcfa,unité,AAAA-MM-JJ,source", style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(
            value = rawCsv,
            onValueChange = { rawCsv = it; parseResult = null },
            minLines = 5,
            maxLines = 9,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedButton(
            onClick = { parseResult = MarketPriceCsvParser.parse(rawCsv) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
          ) { Text("Contrôler les erreurs") }

          parseResult?.let { res ->
            Text("${res.validRows.size} ligne(s) valide(s) • ${res.errors.size} erreur(s)", fontWeight = FontWeight.Bold, color = if (res.errors.isEmpty()) ForestGreen else AlertRed)
            res.errors.take(6).forEach { err ->
              Text("• $err", style = MaterialTheme.typography.bodySmall, color = AlertRed)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val res = parseResult ?: MarketPriceCsvParser.parse(rawCsv).also { parseResult = it }
            if (res.validRows.isNotEmpty() && res.errors.isEmpty()) {
              onImportCsv(res.validRows) { showCsvDialog = false }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Importer") }
      },
      dismissButton = { TextButton(onClick = { showCsvDialog = false }) { Text("Fermer") } },
    )
  }

  pendingDelete?.let { p ->
    AdminConfirmDialog(
      title = "Supprimer ce relevé ?",
      message = "Supprimer ${p.cropTag} (${formatFcfaAdmin(p.priceFcfa)} / ${p.unit}) à ${p.market} ?",
      confirmLabel = "Supprimer",
      onConfirm = { onDeletePrice(p.id, "${p.cropTag} ${p.market}"); pendingDelete = null },
      onDismiss = { pendingDelete = null },
    )
  }
}
