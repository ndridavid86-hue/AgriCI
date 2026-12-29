package com.example.ui.screens.farm

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.model.IvorianConstants
import com.example.farm.FarmParcel
import com.example.farm.FarmSuiteConstants
import com.example.farm.TraceabilityLog
import com.example.farm.computeCertificationReadiness
import com.example.farm.generateCulturalCalendar
import com.example.farm.todayIsoDate
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraceabilityScreen(
  logs: List<TraceabilityLog>,
  parcels: List<FarmParcel>,
  defaultOperatorName: String,
  onSaveLog: (TraceabilityLog, () -> Unit) -> Unit,
  onDeleteLog: (String) -> Unit,
  onExportCsv: (android.content.Context, List<TraceabilityLog>) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var activeTab by remember { mutableStateOf("calendrier") } // calendrier | journal | certification
  var selectedCrop by remember { mutableStateOf(parcels.firstOrNull()?.cropTag ?: IvorianConstants.MARAICHERES_CROPS.first()) }
  var sowingDate by remember { mutableStateOf(todayIsoDate()) }
  var showAddLog by remember { mutableStateOf(false) }

  val calendarTasks = remember(selectedCrop, sowingDate) {
    generateCulturalCalendar(selectedCrop, sowingDate)
  }
  val readiness = remember(logs) { computeCertificationReadiness(logs) }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Traçabilité & calendrier", fontWeight = FontWeight.Bold, color = ForestGreen)
            Text("Prêt pour certification & export", style = MaterialTheme.typography.labelSmall)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("traceability_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        actions = {
          IconButton(onClick = { onExportCsv(context, logs) }, modifier = Modifier.testTag("traceability_export_csv")) {
            Icon(Icons.Rounded.Download, contentDescription = "Exporter CSV", tint = ForestGreen)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { showAddLog = true },
        containerColor = TerracottaOrange,
        contentColor = Color.White,
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Documenter") },
        modifier = Modifier.testTag("traceability_add_fab"),
      )
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("calendrier" to "Calendrier sur mesure", "journal" to "Journal (${logs.size})", "certification" to "Certification (${readiness.scorePct} %)").forEach { (k, label) ->
              item {
                FilterChip(
                  selected = activeTab == k,
                  onClick = { activeTab = k },
                  label = { Text(label) },
                  colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
                )
              }
            }
          }
        }

        when (activeTab) {
          "calendrier" -> {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ForestGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Générer votre itinéraire cultural", fontWeight = FontWeight.Bold, color = ForestGreen)
                  }
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(IvorianConstants.CROP_OPTIONS) { c ->
                      FilterChip(selected = selectedCrop == c, onClick = { selectedCrop = c }, label = { Text(c) })
                    }
                  }
                  OutlinedTextField(
                    value = sowingDate,
                    onValueChange = { sowingDate = it },
                    label = { Text("Date de semis prévue (AAAA-MM-JJ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }

            items(calendarTasks, key = { it.id }) { task ->
              val isDone = logs.any { it.cropTag.equals(selectedCrop, true) && it.activityType == task.activityType && it.notes.contains(task.title) }
              Surface(
                color = if (isDone) SageContainer else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isDone) ForestGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                  Icon(
                    if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isDone) ForestGreen else TerracottaOrange,
                    modifier = Modifier.size(24.dp),
                  )
                  Spacer(Modifier.width(10.dp))
                  Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${task.dueDateIso} • ${task.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                    Text(task.description, style = MaterialTheme.typography.bodySmall)
                  }
                  if (!isDone) {
                    TextButton(onClick = {
                      onSaveLog(
                        TraceabilityLog(
                          cropTag = selectedCrop,
                          activityType = task.activityType,
                          operatorName = defaultOperatorName,
                          dateIso = task.dueDateIso,
                          notes = "${task.title} — réalisé selon le calendrier cultural.",
                        )
                      ) {}
                    }) { Text("Fait") }
                  }
                }
              }
            }
          }

          "certification" -> {
            item {
              Surface(
                color = SageContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                      Text("Score préparation export / certification", fontWeight = FontWeight.Bold, color = ForestGreen)
                      Text("${readiness.scorePct} % — ${readiness.label}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                  }
                  LinearProgressIndicator(
                    progress = { (readiness.scorePct / 100f).coerceIn(0f, 1f) },
                    color = ForestGreen,
                    trackColor = Color.White,
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                  )
                }
              }
            }
            items(readiness.checks) { (label, ok) ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (ok) ForestGreen else TerracottaOrange,
                  )
                  Spacer(Modifier.width(10.dp))
                  Text(label, fontWeight = if (ok) FontWeight.SemiBold else FontWeight.Normal)
                }
              }
            }
            item {
              Surface(color = ApricotContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                  "Exportez votre journal au format CSV via le bouton en haut à droite pour présenter un dossier structuré aux acheteurs, coopératives et organismes de certification.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF5C2808),
                  modifier = Modifier.padding(12.dp),
                )
              }
            }
          }

          else -> {
            if (logs.isEmpty()) {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(18.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Aucune pratique consignée", fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text("Documentez vos traitements, doses, numéros de lot et récoltes.", style = MaterialTheme.typography.bodySmall)
                  }
                }
              }
            } else {
              items(logs, key = { it.id }) { log ->
                val actLabel = FarmSuiteConstants.TRACEABILITY_ACTIVITIES.firstOrNull { it.first == log.activityType }?.second ?: log.activityType
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      Text("$actLabel — ${log.cropTag}", fontWeight = FontWeight.Bold, color = ForestGreen)
                      Text("${log.dateIso} • ${log.parcelName.ifBlank { "Parcelle générale" }}", style = MaterialTheme.typography.labelSmall)
                      if (log.productName.isNotBlank()) Text("Produit : ${log.productName} (${log.quantityLabel})", style = MaterialTheme.typography.bodySmall)
                      if (log.lotNumber.isNotBlank() || log.phiDays > 0) {
                        Text("Lot : ${log.lotNumber.ifBlank { "—" }} • DAR : ${log.phiDays} j", style = MaterialTheme.typography.labelSmall, color = TerracottaOrange, fontWeight = FontWeight.Bold)
                      }
                      if (log.notes.isNotBlank()) Text(log.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteLog(log.id) }) {
                      Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer")
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showAddLog) {
    AddTraceabilityLogDialog(
      parcels = parcels,
      defaultOperator = defaultOperatorName,
      onSave = { log -> onSaveLog(log) { showAddLog = false } },
      onDismiss = { showAddLog = false },
    )
  }
}

@Composable
private fun AddTraceabilityLogDialog(
  parcels: List<FarmParcel>,
  defaultOperator: String,
  onSave: (TraceabilityLog) -> Unit,
  onDismiss: () -> Unit,
) {
  var activityType by remember { mutableStateOf("traitement_phyto") }
  var crop by remember { mutableStateOf(parcels.firstOrNull()?.cropTag ?: "Tomate") }
  var selectedParcel by remember { mutableStateOf<FarmParcel?>(parcels.firstOrNull()) }
  var productName by remember { mutableStateOf("") }
  var quantity by remember { mutableStateOf("") }
  var lotNumber by remember { mutableStateOf("") }
  var phiText by remember { mutableStateOf("0") }
  var operator by remember { mutableStateOf(defaultOperator) }
  var dateIso by remember { mutableStateOf(todayIsoDate()) }
  var notes by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Documenter une pratique", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(FarmSuiteConstants.TRACEABILITY_ACTIVITIES) { (k, lbl) ->
            FilterChip(selected = activityType == k, onClick = { activityType = k }, label = { Text(lbl) })
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(IvorianConstants.CROP_OPTIONS.take(15)) { c ->
            FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
          }
        }
        if (parcels.isNotEmpty()) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(parcels) { p ->
              FilterChip(selected = selectedParcel?.id == p.id, onClick = { selectedParcel = p; crop = p.cropTag }, label = { Text(p.name) })
            }
          }
        }
        OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Produit / intrant utilisé") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantité / dose (ex. 15 L, 2 sacs)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lotNumber, onValueChange = { lotNumber = it }, label = { Text("Numéro de lot") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phiText, onValueChange = { phiText = it.filter { c -> c.isDigit() } }, label = { Text("Délai avant récolte (DAR en jours)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = operator, onValueChange = { operator = it }, label = { Text("Opérateur / responsable") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Observations") }, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            TraceabilityLog(
              parcelId = selectedParcel?.id.orEmpty(),
              parcelName = selectedParcel?.name.orEmpty(),
              cropTag = crop,
              activityType = activityType,
              productName = productName.trim(),
              quantityLabel = quantity.trim(),
              lotNumber = lotNumber.trim(),
              phiDays = phiText.toIntOrNull() ?: 0,
              operatorName = operator.trim(),
              dateIso = dateIso.ifBlank { todayIsoDate() },
              notes = notes.trim(),
            )
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      ) { Text("Enregistrer") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}
