package com.example.ui.screens.farm

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.data.model.formatFcfa
import com.example.farm.FarmFinanceEntry
import com.example.farm.FarmParcel
import com.example.farm.FarmSuiteConstants
import com.example.farm.computeFinanceSummary
import com.example.farm.todayIsoDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmFinanceScreen(
  entries: List<FarmFinanceEntry>,
  parcels: List<FarmParcel>,
  onSaveEntry: (FarmFinanceEntry, () -> Unit) -> Unit,
  onDeleteEntry: (String) -> Unit,
  onExportCsv: (android.content.Context, List<FarmFinanceEntry>) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var filterType by remember { mutableStateOf("tous") } // tous | depense | revenu
  var viewMode by remember { mutableStateOf("operations") } // operations | parcelles | cycles
  var showAddDialog by remember { mutableStateOf(false) }

  val summary = remember(entries) { computeFinanceSummary(entries) }
  val filtered = remember(entries, filterType) {
    when (filterType) {
      "depense" -> entries.filter { it.entryType == "depense" }
      "revenu" -> entries.filter { it.entryType == "revenu" }
      else -> entries
    }
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Comptabilité simplifiée", fontWeight = FontWeight.Bold, color = ForestGreen)
            Text("Rentabilité par parcelle & cycle", style = MaterialTheme.typography.labelSmall)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("finance_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        actions = {
          IconButton(
            onClick = { onExportCsv(context, entries) },
            modifier = Modifier.testTag("finance_export_csv_button"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = "Exporter CSV", tint = ForestGreen)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = TerracottaOrange,
        contentColor = Color.White,
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Ajouter") },
        modifier = Modifier.testTag("finance_add_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Summary Hero Card
        item {
          val isProfit = summary.netProfitFcfa >= 0L
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(
                Brush.linearGradient(
                  if (isProfit) listOf(ForestGreenDark, ForestGreen) else listOf(Color(0xFF7D1A1A), AlertRed)
                )
              )
              .padding(20.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Bénéfice net réel", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
              Text(
                text = (if (summary.netProfitFcfa >= 0) "+" else "") + formatFcfa(summary.netProfitFcfa),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Rentabilité (ROI) : ${summary.roiPct} %",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFE082),
                fontWeight = FontWeight.Bold,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                  Column(Modifier.padding(10.dp)) {
                    Text("Revenus / ventes", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text(formatFcfa(summary.totalRevenuesFcfa), style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                  Column(Modifier.padding(10.dp)) {
                    Text("Dépenses totales", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text(formatFcfa(summary.totalExpensesFcfa), style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        // View tabs
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("operations" to "Opérations", "parcelles" to "Par parcelle", "cycles" to "Par cycle").forEach { (key, label) ->
              item {
                FilterChip(
                  selected = viewMode == key,
                  onClick = { viewMode = key },
                  label = { Text(label) },
                  colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
                )
              }
            }
          }
        }

        when (viewMode) {
          "parcelles" -> {
            items(summary.byParcel, key = { it.groupName }) { g ->
              ProfitabilityGroupCard(g.groupName, g.revenuesFcfa, g.expensesFcfa, g.netProfitFcfa, g.marginPct)
            }
          }
          "cycles" -> {
            items(summary.byCycle, key = { it.groupName }) { g ->
              ProfitabilityGroupCard(g.groupName, g.revenuesFcfa, g.expensesFcfa, g.netProfitFcfa, g.marginPct)
            }
          }
          else -> {
            // Expenses breakdown mini bar
            if (summary.expensesByCategory.isNotEmpty()) {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Répartition des dépenses", fontWeight = FontWeight.Bold, color = ForestGreen)
                    summary.expensesByCategory.take(5).forEach { (cat, amt) ->
                      val catLabel = FarmSuiteConstants.EXPENSE_CATEGORIES.firstOrNull { it.first == cat }?.second ?: cat
                      val ratio = if (summary.totalExpensesFcfa > 0) (amt.toFloat() / summary.totalExpensesFcfa.toFloat()) else 0f
                      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text(catLabel, style = MaterialTheme.typography.bodySmall)
                          Text(formatFcfa(amt), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                          progress = { ratio.coerceIn(0f, 1f) },
                          color = TerracottaOrange,
                          trackColor = SageContainer,
                          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                        )
                      }
                    }
                  }
                }
              }
            }

            item {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tous" to "Toutes", "depense" to "Dépenses", "revenu" to "Revenus").forEach { (k, label) ->
                  FilterChip(
                    selected = filterType == k,
                    onClick = { filterType = k },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TerracottaOrange, selectedLabelColor = Color.White),
                  )
                }
              }
            }

            if (filtered.isEmpty()) {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(18.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(40.dp))
                    Text("Aucune opération enregistrée", fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text("Ajoutez vos dépenses d'intrants, main-d'œuvre, semences et vos ventes pour suivre votre vraie rentabilité.", style = MaterialTheme.typography.bodySmall)
                  }
                }
              }
            } else {
              items(filtered, key = { it.id }) { e ->
                val isRevenue = e.entryType == "revenu"
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isRevenue) SageContainer else AlertRedContainer),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        if (isRevenue) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                        contentDescription = null,
                        tint = if (isRevenue) ForestGreen else AlertRed,
                      )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(e.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                      val meta = listOfNotNull(
                        e.dateIso,
                        e.parcelName.takeIf { it.isNotBlank() },
                        e.cropTag.takeIf { it.isNotBlank() },
                      ).joinToString(" • ")
                      Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                      Text(
                        text = (if (isRevenue) "+" else "-") + formatFcfa(e.amountFcfa),
                        color = if (isRevenue) ForestGreen else AlertRed,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                      )
                      IconButton(onClick = { onDeleteEntry(e.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", modifier = Modifier.size(18.dp))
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
  }

  if (showAddDialog) {
    AddFinanceEntryDialog(
      parcels = parcels,
      onSave = { entry ->
        onSaveEntry(entry) { showAddDialog = false }
      },
      onDismiss = { showAddDialog = false },
    )
  }
}

@Composable
private fun ProfitabilityGroupCard(
  name: String,
  revenues: Long,
  expenses: Long,
  net: Long,
  marginPct: Int,
) {
  val positive = net >= 0L
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontWeight = FontWeight.Bold, color = ForestGreen, style = MaterialTheme.typography.titleMedium)
        Surface(color = if (positive) SageContainer else AlertRedContainer, shape = RoundedCornerShape(10.dp)) {
          Text(
            text = "Marge $marginPct %",
            style = MaterialTheme.typography.labelSmall,
            color = if (positive) ForestGreen else AlertRed,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Revenus : ${formatFcfa(revenues)}", style = MaterialTheme.typography.bodySmall)
        Text("Dépenses : ${formatFcfa(expenses)}", style = MaterialTheme.typography.bodySmall)
      }
      Text(
        text = "Résultat : ${if (positive) "+" else ""}${formatFcfa(net)}",
        fontWeight = FontWeight.Bold,
        color = if (positive) ForestGreen else AlertRed,
      )
    }
  }
}

@Composable
private fun AddFinanceEntryDialog(
  parcels: List<FarmParcel>,
  onSave: (FarmFinanceEntry) -> Unit,
  onDismiss: () -> Unit,
) {
  var entryType by remember { mutableStateOf("depense") }
  var category by remember { mutableStateOf("intrants") }
  var label by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var cropTag by remember { mutableStateOf("") }
  var cycleLabel by remember { mutableStateOf("Cycle 2026") }
  var selectedParcel by remember { mutableStateOf<FarmParcel?>(null) }
  var dateIso by remember { mutableStateOf(todayIsoDate()) }
  var notes by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  val categories = if (entryType == "revenu") FarmSuiteConstants.REVENUE_CATEGORIES else FarmSuiteConstants.EXPENSE_CATEGORIES

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Nouvelle opération", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = entryType == "depense",
            onClick = { entryType = "depense"; category = FarmSuiteConstants.EXPENSE_CATEGORIES.first().first },
            label = { Text("Dépense") },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AlertRed, selectedLabelColor = Color.White),
          )
          FilterChip(
            selected = entryType == "revenu",
            onClick = { entryType = "revenu"; category = FarmSuiteConstants.REVENUE_CATEGORIES.first().first },
            label = { Text("Revenu / Vente") },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
          )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(categories) { (k, lbl) ->
            FilterChip(selected = category == k, onClick = { category = k }, label = { Text(lbl) })
          }
        }
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Libellé (ex. 2 sacs NPK, Vente 40 kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() } }, label = { Text("Montant (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (parcels.isNotEmpty()) {
          Text("Parcelle liée (optionnel)", style = MaterialTheme.typography.labelMedium)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChip(selected = selectedParcel == null, onClick = { selectedParcel = null }, label = { Text("Générale") }) }
            items(parcels) { p ->
              FilterChip(selected = selectedParcel?.id == p.id, onClick = { selectedParcel = p; cropTag = p.cropTag }, label = { Text(p.name) })
            }
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(IvorianConstants.CROP_OPTIONS.take(15)) { c ->
            FilterChip(selected = cropTag == c, onClick = { cropTag = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(value = cycleLabel, onValueChange = { cycleLabel = it }, label = { Text("Cycle cultural") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val amt = amountText.toLongOrNull() ?: 0L
          if (label.trim().isEmpty()) { error = "Entrez un libellé."; return@Button }
          if (amt <= 0L) { error = "Entrez un montant valide en FCFA."; return@Button }
          onSave(
            FarmFinanceEntry(
              entryType = entryType,
              category = category,
              amountFcfa = amt,
              label = label.trim(),
              parcelId = selectedParcel?.id.orEmpty(),
              parcelName = selectedParcel?.name.orEmpty(),
              cropTag = cropTag,
              cycleLabel = cycleLabel.trim(),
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
