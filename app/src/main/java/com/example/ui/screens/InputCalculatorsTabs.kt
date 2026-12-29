package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculators.AgroCalcMath
import com.example.calculators.AreaUnit
import com.example.calculators.GranularDoseUnit
import com.example.calculators.LiquidDoseUnit
import com.example.calculators.PhytoGranularDoseUnit
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OnApricotContainer
import com.example.ui.theme.OnSageContainer
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import kotlin.math.floor

@Composable
fun CalcTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String? = null,
  allowSigned: Boolean = false,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  OutlinedTextField(
    value = value,
    onValueChange = { raw ->
      val filtered = raw.filter { ch ->
        ch.isDigit() || ch == '.' || ch == ',' || (allowSigned && ch == '-')
      }
      onValueChange(filtered)
    },
    label = { Text(label, maxLines = 1) },
    placeholder = placeholder?.let { p -> { Text(p) } },
    leadingIcon = leadingIcon,
    singleLine = true,
    keyboardOptions = KeyboardOptions(
      keyboardType = if (allowSigned) KeyboardType.Text else KeyboardType.Decimal,
    ),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  )
}

@Composable
fun AreaInputCard(
  areaText: String,
  areaUnit: AreaUnit,
  onAreaTextChange: (String) -> Unit,
  onAreaUnitChange: (AreaUnit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val parsed = AgroCalcMath.parseDouble(areaText)
  val areaM2 = parsed?.let { AgroCalcMath.toSquareMeters(it, areaUnit) } ?: 0.0

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, HairlineBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = "Surface à traiter",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      CalcTextField(
        value = areaText,
        onValueChange = onAreaTextChange,
        label = "Superficie (${areaUnit.label})",
        placeholder = "Ex. 1,5",
        modifier = Modifier
          .fillMaxWidth()
          .testTag("calc_shared_area_input"),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AreaUnit.entries.forEach { unit ->
          val selected = areaUnit == unit
          FilterChip(
            selected = selected,
            onClick = { onAreaUnitChange(unit) },
            label = { Text(unit.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ForestGreen,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.testTag("calc_area_unit_${unit.name.lowercase()}"),
          )
        }
      }
      if (areaM2 > 0.0) {
        Text(
          text = "Équivalent : ${AgroCalcMath.formatAreaSummary(areaM2)}",
          style = MaterialTheme.typography.bodySmall,
          color = ForestGreen,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
fun ResultSummaryCard(
  title: String,
  headline: String,
  subheadline: String? = null,
  rows: List<Pair<String, String>>,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = SageContainer,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = headline,
        style = MaterialTheme.typography.headlineSmall,
        color = OnSageContainer,
        fontWeight = FontWeight.ExtraBold,
      )
      if (!subheadline.isNullOrBlank()) {
        Text(
          text = subheadline,
          style = MaterialTheme.typography.bodySmall,
          color = OnSageContainer.copy(alpha = 0.85f),
        )
      }
      if (rows.isNotEmpty()) {
        HorizontalDivider(color = ForestGreen.copy(alpha = 0.2f))
        rows.forEach { (label, value) ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.bodyMedium,
              color = OnSageContainer.copy(alpha = 0.85f),
              modifier = Modifier.weight(1f),
            )
            Text(
              text = value,
              style = MaterialTheme.typography.bodyMedium,
              color = OnSageContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SafetyBanner() {
  Surface(
    color = ApricotContainer,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Rounded.HealthAndSafety,
        contentDescription = null,
        tint = OnApricotContainer,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.calc_safety_note),
        style = MaterialTheme.typography.bodySmall,
        color = OnApricotContainer,
      )
    }
  }
}

@Composable
private fun ModeToggleRow(
  firstLabel: String,
  secondLabel: String,
  selectedIndex: Int,
  firstTag: String,
  secondTag: String,
  onSelect: (Int) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.surface)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    listOf(firstLabel to firstTag, secondLabel to secondTag).forEachIndexed { idx, (label, tag) ->
      val selected = selectedIndex == idx
      Surface(
        onClick = { onSelect(idx) },
        color = if (selected) ForestGreen else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag(tag),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun FertilizerCalculatorTab(
  areaText: String,
  areaUnit: AreaUnit,
  onAreaTextChange: (String) -> Unit,
  onAreaUnitChange: (AreaUnit) -> Unit,
) {
  // 0 = Granulés, 1 = Liquides
  var mode by remember { mutableIntStateOf(0) }
  val areaM2 = AgroCalcMath.parseDouble(areaText)?.let { AgroCalcMath.toSquareMeters(it, areaUnit) } ?: 0.0

  // Granular fertilizer state
  var granDoseText by remember { mutableStateOf("") }
  var granUnit by remember { mutableStateOf(GranularDoseUnit.KG_PER_HA) }
  var plantCountText by remember { mutableStateOf("") }
  var spacingRowText by remember { mutableStateOf("") }
  var spacingColText by remember { mutableStateOf("") }
  var bagWeightText by remember { mutableStateOf("50") }
  var applicationsCount by remember { mutableIntStateOf(1) }
  var bagPriceText by remember { mutableStateOf("") }

  // Liquid fertilizer state
  var liqDoseText by remember { mutableStateOf("") }
  var liqUnit by remember { mutableStateOf(LiquidDoseUnit.L_PER_HA) }
  var liqWaterHaText by remember { mutableStateOf("200") }
  var liqSprayerCapText by remember { mutableStateOf("16") }
  var liqContainerText by remember { mutableStateOf("1") }
  var liqPriceText by remember { mutableStateOf("") }

  val autoPlantsFromSpacing = remember(areaM2, spacingRowText, spacingColText) {
    val sr = AgroCalcMath.parseDouble(spacingRowText)
    val sc = AgroCalcMath.parseDouble(spacingColText)
    if (areaM2 > 0 && sr != null && sr > 0 && sc != null && sc > 0) {
      floor(areaM2 / (sr * sc)).toInt()
    } else {
      null
    }
  }

  val effectivePlantCount = AgroCalcMath.parseDouble(plantCountText) ?: autoPlantsFromSpacing?.toDouble()

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        ModeToggleRow(
          firstLabel = "Engrais granulés",
          secondLabel = "Engrais liquides",
          selectedIndex = mode,
          firstTag = "fert_mode_granular",
          secondTag = "fert_mode_liquid",
          onSelect = { mode = it },
        )
      }

      item {
        AreaInputCard(
          areaText = areaText,
          areaUnit = areaUnit,
          onAreaTextChange = onAreaTextChange,
          onAreaUnitChange = onAreaUnitChange,
        )
      }

      if (mode == 0) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Grain, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Dosage de l'engrais granulé", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
              CalcTextField(
                value = granDoseText,
                onValueChange = { granDoseText = it },
                label = "Dose (${granUnit.label})",
                placeholder = when (granUnit) {
                  GranularDoseUnit.KG_PER_HA -> "Ex. 200"
                  GranularDoseUnit.G_PER_M2 -> "Ex. 25"
                  GranularDoseUnit.G_PER_PLANT -> "Ex. 15"
                },
                modifier = Modifier.fillMaxWidth().testTag("fert_gran_dose"),
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GranularDoseUnit.entries) { unit ->
                  FilterChip(
                    selected = granUnit == unit,
                    onClick = { granUnit = unit },
                    label = { Text(unit.label) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ForestGreen,
                      selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("fert_gran_unit_${unit.name.lowercase()}"),
                  )
                }
              }

              if (granUnit == GranularDoseUnit.G_PER_PLANT) {
                CalcTextField(
                  value = plantCountText,
                  onValueChange = { plantCountText = it },
                  label = "Nombre total de plants",
                  placeholder = "Ex. 2500",
                  modifier = Modifier.fillMaxWidth().testTag("fert_gran_plants"),
                )
                Text(
                  "Ou calculez le nombre de plants via les écartements (m) :",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(spacingRowText, { spacingRowText = it }, "Entre lignes (m)", Modifier.weight(1f).testTag("fert_spacing_row"))
                  CalcTextField(spacingColText, { spacingColText = it }, "Sur la ligne (m)", Modifier.weight(1f).testTag("fert_spacing_col"))
                }
                if (autoPlantsFromSpacing != null && plantCountText.isBlank()) {
                  Text(
                    "Estimation : $autoPlantsFromSpacing plants sur cette surface",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }

              Text("Poids du sac (kg)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("25", "50", "100").forEach { preset ->
                  FilterChip(
                    selected = bagWeightText == preset,
                    onClick = { bagWeightText = preset },
                    label = { Text("$preset kg") },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = TerracottaOrange,
                      selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("fert_bag_preset_$preset"),
                  )
                }
              }
              CalcTextField(
                value = bagWeightText,
                onValueChange = { bagWeightText = it },
                label = "Poids d'un sac (kg)",
                modifier = Modifier.fillMaxWidth().testTag("fert_gran_bag_weight"),
              )

              Text("Fractionnement (nombre d'apports)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..4).forEach { count ->
                  FilterChip(
                    selected = applicationsCount == count,
                    onClick = { applicationsCount = count },
                    label = { Text("${count}x") },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ForestGreen,
                      selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("fert_apps_$count"),
                  )
                }
              }

              CalcTextField(
                value = bagPriceText,
                onValueChange = { bagPriceText = it },
                label = "Prix d'un sac en FCFA (optionnel)",
                placeholder = "Ex. 18000",
                modifier = Modifier.fillMaxWidth().testTag("fert_gran_price"),
              )
            }
          }
        }

        val res = AgroCalcMath.calculateGranularFertilizer(
          areaM2 = areaM2,
          doseValue = AgroCalcMath.parseDouble(granDoseText) ?: 0.0,
          doseUnit = granUnit,
          plantCount = effectivePlantCount,
          bagWeightKg = AgroCalcMath.parseDouble(bagWeightText) ?: 0.0,
          applicationsCount = applicationsCount,
          bagPriceFcfa = AgroCalcMath.parseDouble(bagPriceText),
        )
        if (res != null) {
          item {
            ResultSummaryCard(
              title = "Besoins en engrais granulés",
              headline = "${AgroCalcMath.formatFr(res.totalKg, 2)} kg",
              subheadline = "Soit ${AgroCalcMath.formatFr(res.totalGrams, 0)} g au total",
              rows = buildList {
                add("Sacs à acheter (${AgroCalcMath.formatFr(res.bagWeightKg, 0)} kg)" to "${res.bagsNeeded} sac(s)")
                add("Reste après épandage" to "${AgroCalcMath.formatFr(res.remainderKg, 2)} kg")
                if (applicationsCount > 1) {
                  add("Par apport ($applicationsCount apports)" to "${AgroCalcMath.formatFr(res.perApplicationKg, 2)} kg")
                }
                res.estimatedCostFcfa?.let { cost ->
                  add("Coût estimé" to AgroCalcMath.formatFcfaDouble(cost))
                }
              },
            )
          }
        } else {
          item {
            HintCard("Saisissez la superficie, la dose et le poids du sac pour calculer les quantités d'engrais granulés.")
          }
        }
      } else {
        item {
          LiquidFormCard(
            title = "Dosage de l'engrais liquide",
            icon = Icons.Rounded.WaterDrop,
            doseText = liqDoseText,
            onDoseTextChange = { liqDoseText = it },
            doseUnit = liqUnit,
            onDoseUnitChange = { liqUnit = it },
            waterHaText = liqWaterHaText,
            onWaterHaTextChange = { liqWaterHaText = it },
            sprayerCapText = liqSprayerCapText,
            onSprayerCapTextChange = { liqSprayerCapText = it },
            containerText = liqContainerText,
            onContainerTextChange = { liqContainerText = it },
            containerPresets = listOf("0.5" to "0,5 L", "1" to "1 L", "5" to "5 L"),
            priceText = liqPriceText,
            onPriceTextChange = { liqPriceText = it },
            tagPrefix = "fert_liq",
          )
        }
        val res = AgroCalcMath.calculateLiquidInput(
          areaM2 = areaM2,
          doseValue = AgroCalcMath.parseDouble(liqDoseText) ?: 0.0,
          doseUnit = liqUnit,
          waterPerHaL = AgroCalcMath.parseDouble(liqWaterHaText) ?: 0.0,
          sprayerCapacityL = AgroCalcMath.parseDouble(liqSprayerCapText) ?: 0.0,
          containerSizeL = AgroCalcMath.parseDouble(liqContainerText) ?: 0.0,
          containerPriceFcfa = AgroCalcMath.parseDouble(liqPriceText),
        )
        if (res != null) {
          item { LiquidResultCard(title = "Besoins en engrais liquide", res = res) }
        } else {
          item {
            HintCard("Saisissez la superficie, la dose, le volume d'eau/ha et la capacité du pulvérisateur.")
          }
        }
      }
    }
  }
}

@Composable
fun PhytoCalculatorTab(
  areaText: String,
  areaUnit: AreaUnit,
  onAreaTextChange: (String) -> Unit,
  onAreaUnitChange: (AreaUnit) -> Unit,
) {
  // 0 = Phyto granulés (WP/WG/SG/G), 1 = Phyto liquides (EC/SC/SL/EW)
  var mode by remember { mutableIntStateOf(0) }
  val areaM2 = AgroCalcMath.parseDouble(areaText)?.let { AgroCalcMath.toSquareMeters(it, areaUnit) } ?: 0.0

  // Granular phyto state
  var gDoseText by remember { mutableStateOf("") }
  var gUnit by remember { mutableStateOf(PhytoGranularDoseUnit.KG_PER_HA) }
  var gWaterHaText by remember { mutableStateOf("200") }
  var gSprayerCapText by remember { mutableStateOf("16") }
  var gPackSizeText by remember { mutableStateOf("1000") }
  var gPriceText by remember { mutableStateOf("") }

  // Liquid phyto state
  var lDoseText by remember { mutableStateOf("") }
  var lUnit by remember { mutableStateOf(LiquidDoseUnit.L_PER_HA) }
  var lWaterHaText by remember { mutableStateOf("200") }
  var lSprayerCapText by remember { mutableStateOf("16") }
  var lContainerText by remember { mutableStateOf("1") }
  var lPriceText by remember { mutableStateOf("") }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        ModeToggleRow(
          firstLabel = "Phyto granulés",
          secondLabel = "Phyto liquides",
          selectedIndex = mode,
          firstTag = "phyto_mode_granular",
          secondTag = "phyto_mode_liquid",
          onSelect = { mode = it },
        )
      }

      item {
        AreaInputCard(
          areaText = areaText,
          areaUnit = areaUnit,
          onAreaTextChange = onAreaTextChange,
          onAreaUnitChange = onAreaUnitChange,
        )
      }

      if (mode == 0) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                  "Produit phytosanitaire granulé (WP, WG, SG, G)",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              CalcTextField(
                value = gDoseText,
                onValueChange = { gDoseText = it },
                label = "Dose (${gUnit.label})",
                placeholder = when (gUnit) {
                  PhytoGranularDoseUnit.KG_PER_HA -> "Ex. 1,5"
                  PhytoGranularDoseUnit.G_PER_HA -> "Ex. 250"
                  PhytoGranularDoseUnit.G_PER_100L -> "Ex. 100"
                  PhytoGranularDoseUnit.G_PER_SPRAYER -> "Ex. 25"
                },
                modifier = Modifier.fillMaxWidth().testTag("phyto_gran_dose"),
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PhytoGranularDoseUnit.entries) { unit ->
                  FilterChip(
                    selected = gUnit == unit,
                    onClick = { gUnit = unit },
                    label = { Text(unit.label) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ForestGreen,
                      selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("phyto_gran_unit_${unit.name.lowercase()}"),
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CalcTextField(gWaterHaText, { gWaterHaText = it }, "Eau (L / ha)", Modifier.weight(1f).testTag("phyto_gran_water_ha"))
                CalcTextField(gSprayerCapText, { gSprayerCapText = it }, "Pulvérisateur (L)", Modifier.weight(1f).testTag("phyto_gran_sprayer_cap"))
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("15", "16", "20").forEach { cap ->
                  FilterChip(
                    selected = gSprayerCapText == cap,
                    onClick = { gSprayerCapText = cap },
                    label = { Text("$cap L") },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = TerracottaOrange,
                      selectedLabelColor = Color.White,
                    ),
                  )
                }
              }
              Text("Conditionnement (sachet / boîte en g)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("100" to "100 g", "250" to "250 g", "500" to "500 g", "1000" to "1 kg").forEach { (valStr, lbl) ->
                  FilterChip(
                    selected = gPackSizeText == valStr,
                    onClick = { gPackSizeText = valStr },
                    label = { Text(lbl) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ForestGreen,
                      selectedLabelColor = Color.White,
                    ),
                  )
                }
              }
              CalcTextField(gPackSizeText, { gPackSizeText = it }, "Poids d'un sachet/boîte (g)", Modifier.fillMaxWidth().testTag("phyto_gran_pack"))
              CalcTextField(gPriceText, { gPriceText = it }, "Prix d'un sachet/boîte FCFA (optionnel)", Modifier.fillMaxWidth().testTag("phyto_gran_price"))
            }
          }
        }

        val res = AgroCalcMath.calculatePhytoGranular(
          areaM2 = areaM2,
          doseValue = AgroCalcMath.parseDouble(gDoseText) ?: 0.0,
          doseUnit = gUnit,
          waterPerHaL = AgroCalcMath.parseDouble(gWaterHaText) ?: 0.0,
          sprayerCapacityL = AgroCalcMath.parseDouble(gSprayerCapText) ?: 0.0,
          packSizeG = AgroCalcMath.parseDouble(gPackSizeText) ?: 0.0,
          packPriceFcfa = AgroCalcMath.parseDouble(gPriceText),
        )
        if (res != null) {
          item {
            ResultSummaryCard(
              title = "Dosage phyto granulé",
              headline = if (res.totalProductG >= 1000) {
                "${AgroCalcMath.formatFr(res.totalProductKg, 2)} kg"
              } else {
                "${AgroCalcMath.formatFr(res.totalProductG, 1)} g"
              },
              subheadline = "Soit ${AgroCalcMath.formatFr(res.totalProductG, 1)} g au total",
              rows = buildList {
                add("Sachets / boîtes à acheter" to "${res.packsNeeded} unité(s)")
                add("Eau totale à préparer" to "${AgroCalcMath.formatFr(res.totalWaterL, 1)} L")
                add("Pulvérisateurs nécessaires" to formatSprayerBreakdown(res.fullSprayers, res.lastSprayerWaterL))
                add("Dose par pulvérisateur plein" to "${AgroCalcMath.formatFr(res.dosePerFullSprayerG, 1)} g")
                if (res.lastSprayerWaterL > 0.0) {
                  add("Dose dernier pulvérisateur (${AgroCalcMath.formatFr(res.lastSprayerWaterL, 1)} L)" to "${AgroCalcMath.formatFr(res.dosePerLastSprayerG, 1)} g")
                }
                res.estimatedCostFcfa?.let { cost ->
                  add("Coût estimé" to AgroCalcMath.formatFcfaDouble(cost))
                }
              },
            )
          }
        } else {
          item {
            HintCard("Saisissez la superficie, la dose du produit phyto granulé et le volume d'eau/ha.")
          }
        }
      } else {
        item {
          LiquidFormCard(
            title = "Produit phytosanitaire liquide (EC, SC, SL, EW)",
            icon = Icons.Rounded.Science,
            doseText = lDoseText,
            onDoseTextChange = { lDoseText = it },
            doseUnit = lUnit,
            onDoseUnitChange = { lUnit = it },
            waterHaText = lWaterHaText,
            onWaterHaTextChange = { lWaterHaText = it },
            sprayerCapText = lSprayerCapText,
            onSprayerCapTextChange = { lSprayerCapText = it },
            containerText = lContainerText,
            onContainerTextChange = { lContainerText = it },
            containerPresets = listOf("0.1" to "100 mL", "0.25" to "250 mL", "0.5" to "500 mL", "1" to "1 L"),
            priceText = lPriceText,
            onPriceTextChange = { lPriceText = it },
            tagPrefix = "phyto_liq",
          )
        }
        val res = AgroCalcMath.calculateLiquidInput(
          areaM2 = areaM2,
          doseValue = AgroCalcMath.parseDouble(lDoseText) ?: 0.0,
          doseUnit = lUnit,
          waterPerHaL = AgroCalcMath.parseDouble(lWaterHaText) ?: 0.0,
          sprayerCapacityL = AgroCalcMath.parseDouble(lSprayerCapText) ?: 0.0,
          containerSizeL = AgroCalcMath.parseDouble(lContainerText) ?: 0.0,
          containerPriceFcfa = AgroCalcMath.parseDouble(lPriceText),
        )
        if (res != null) {
          item { LiquidResultCard(title = "Dosage phyto liquide", res = res) }
        } else {
          item {
            HintCard("Saisissez la superficie, la dose du produit phyto liquide et le volume d'eau/ha.")
          }
        }
      }

      item { SafetyBanner() }
    }
  }
}

@Composable
fun SprayerCalculatorTab(
  areaText: String,
  areaUnit: AreaUnit,
  onAreaTextChange: (String) -> Unit,
  onAreaUnitChange: (AreaUnit) -> Unit,
) {
  val areaM2 = AgroCalcMath.parseDouble(areaText)?.let { AgroCalcMath.toSquareMeters(it, areaUnit) } ?: 0.0
  var capacityText by remember { mutableStateOf("16") }
  var byWaterPerHa by remember { mutableStateOf(true) }
  var waterPerHaText by remember { mutableStateOf("200") }
  var areaPerSprayerText by remember { mutableStateOf("") }
  var productDosePerSprayerText by remember { mutableStateOf("") }
  var productUnitLabel by remember { mutableStateOf("mL") }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        AreaInputCard(
          areaText = areaText,
          areaUnit = areaUnit,
          onAreaTextChange = onAreaTextChange,
          onAreaUnitChange = onAreaUnitChange,
        )
      }

      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, HairlineBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              "Caractéristiques du pulvérisateur",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("10", "15", "16", "20").forEach { cap ->
                FilterChip(
                  selected = capacityText == cap,
                  onClick = { capacityText = cap },
                  label = { Text("$cap L") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TerracottaOrange,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.testTag("sprayer_cap_preset_$cap"),
                )
              }
            }
            CalcTextField(
              value = capacityText,
              onValueChange = { capacityText = it },
              label = "Capacité de la cuve (L)",
              modifier = Modifier.fillMaxWidth().testTag("sprayer_capacity"),
            )

            Text(
              "Mode de calcul",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
            ModeToggleRow(
              firstLabel = "Litres / ha",
              secondLabel = "m² / pulvérisateur",
              selectedIndex = if (byWaterPerHa) 0 else 1,
              firstTag = "sprayer_mode_lha",
              secondTag = "sprayer_mode_m2",
              onSelect = { byWaterPerHa = (it == 0) },
            )

            if (byWaterPerHa) {
              CalcTextField(
                value = waterPerHaText,
                onValueChange = { waterPerHaText = it },
                label = "Volume de bouillie / hectare (L/ha)",
                placeholder = "Ex. 200",
                modifier = Modifier.fillMaxWidth().testTag("sprayer_water_ha"),
              )
            } else {
              CalcTextField(
                value = areaPerSprayerText,
                onValueChange = { areaPerSprayerText = it },
                label = "Surface couverte par 1 pulvérisateur (m²)",
                placeholder = "Ex. 800",
                modifier = Modifier.fillMaxWidth().testTag("sprayer_area_per_tank"),
              )
            }

            HorizontalDivider(color = HairlineBorder)
            Text(
              "Produit par pulvérisateur (optionnel)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CalcTextField(
                value = productDosePerSprayerText,
                onValueChange = { productDosePerSprayerText = it },
                label = "Dose / pulvérisateur ($productUnitLabel)",
                placeholder = "Ex. 50",
                modifier = Modifier.weight(1f).testTag("sprayer_product_dose"),
              )
              FilterChip(
                selected = productUnitLabel == "mL",
                onClick = { productUnitLabel = "mL" },
                label = { Text("mL") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
              )
              FilterChip(
                selected = productUnitLabel == "g",
                onClick = { productUnitLabel = "g" },
                label = { Text("g") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
              )
            }
          }
        }
      }

      val res = AgroCalcMath.calculateSprayers(
        areaM2 = areaM2,
        sprayerCapacityL = AgroCalcMath.parseDouble(capacityText) ?: 0.0,
        byWaterPerHa = byWaterPerHa,
        waterPerHaOrAreaPerSprayerM2 = AgroCalcMath.parseDouble(if (byWaterPerHa) waterPerHaText else areaPerSprayerText) ?: 0.0,
        productDosePerSprayer = AgroCalcMath.parseDouble(productDosePerSprayerText),
      )
      if (res != null) {
        item {
          ResultSummaryCard(
            title = "Nombre de pulvérisateurs",
            headline = "${AgroCalcMath.formatFr(res.exactSprayers, 2)} pulv.",
            subheadline = formatSprayerBreakdown(res.fullSprayers, res.lastSprayerWaterL),
            rows = buildList {
              add("Passages au total" to "${res.totalPassages} passage(s)")
              add("Eau totale nécessaire" to "${AgroCalcMath.formatFr(res.totalWaterL, 1)} L")
              add(
                "Surface par pulvérisateur" to
                  "${AgroCalcMath.formatFr(res.areaPerSprayerM2, 0)} m² (${AgroCalcMath.formatFr(res.areaPerSprayerM2 / 10_000.0, 3)} ha)",
              )
              add("Temps de travail estimé" to formatMinutesFrench(res.estimatedMinutes))
              res.totalProductAmount?.let { amt ->
                add("Produit total estimé" to "${AgroCalcMath.formatFr(amt, 1)} $productUnitLabel")
              }
            },
          )
        }
      } else {
        item {
          HintCard("Renseignez la superficie, la capacité du pulvérisateur et le débit pour connaître le nombre exact de pulvérisateurs à préparer.")
        }
      }
    }
  }
}

@Composable
private fun LiquidFormCard(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  doseText: String,
  onDoseTextChange: (String) -> Unit,
  doseUnit: LiquidDoseUnit,
  onDoseUnitChange: (LiquidDoseUnit) -> Unit,
  waterHaText: String,
  onWaterHaTextChange: (String) -> Unit,
  sprayerCapText: String,
  onSprayerCapTextChange: (String) -> Unit,
  containerText: String,
  onContainerTextChange: (String) -> Unit,
  containerPresets: List<Pair<String, String>>,
  priceText: String,
  onPriceTextChange: (String) -> Unit,
  tagPrefix: String,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, HairlineBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      }
      CalcTextField(
        value = doseText,
        onValueChange = onDoseTextChange,
        label = "Dose (${doseUnit.label})",
        placeholder = when (doseUnit) {
          LiquidDoseUnit.L_PER_HA -> "Ex. 1,5"
          LiquidDoseUnit.ML_PER_HA -> "Ex. 500"
          LiquidDoseUnit.ML_PER_L_WATER -> "Ex. 2,5"
          LiquidDoseUnit.ML_PER_SPRAYER -> "Ex. 40"
        },
        modifier = Modifier.fillMaxWidth().testTag("${tagPrefix}_dose"),
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(LiquidDoseUnit.entries) { unit ->
          FilterChip(
            selected = doseUnit == unit,
            onClick = { onDoseUnitChange(unit) },
            label = { Text(unit.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ForestGreen,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.testTag("${tagPrefix}_unit_${unit.name.lowercase()}"),
          )
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CalcTextField(waterHaText, onWaterHaTextChange, "Eau (L / ha)", Modifier.weight(1f).testTag("${tagPrefix}_water_ha"))
        CalcTextField(sprayerCapText, onSprayerCapTextChange, "Pulvérisateur (L)", Modifier.weight(1f).testTag("${tagPrefix}_sprayer_cap"))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("15", "16", "20").forEach { cap ->
          FilterChip(
            selected = sprayerCapText == cap,
            onClick = { onSprayerCapTextChange(cap) },
            label = { Text("$cap L") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TerracottaOrange,
              selectedLabelColor = Color.White,
            ),
          )
        }
      }
      Text("Format du bidon / flacon (L)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(containerPresets) { (valStr, lbl) ->
          FilterChip(
            selected = containerText == valStr,
            onClick = { onContainerTextChange(valStr) },
            label = { Text(lbl) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ForestGreen,
              selectedLabelColor = Color.White,
            ),
          )
        }
      }
      CalcTextField(containerText, onContainerTextChange, "Contenance d'un flacon/bidon (L)", Modifier.fillMaxWidth().testTag("${tagPrefix}_container"))
      CalcTextField(priceText, onPriceTextChange, "Prix d'un flacon/bidon FCFA (optionnel)", Modifier.fillMaxWidth().testTag("${tagPrefix}_price"))
    }
  }
}

@Composable
private fun LiquidResultCard(
  title: String,
  res: com.example.calculators.LiquidInputResult,
) {
  ResultSummaryCard(
    title = title,
    headline = if (res.totalProductL >= 1.0) {
      "${AgroCalcMath.formatFr(res.totalProductL, 2)} L"
    } else {
      "${AgroCalcMath.formatFr(res.totalProductMl, 0)} mL"
    },
    subheadline = "Soit ${AgroCalcMath.formatFr(res.totalProductMl, 0)} mL au total",
    rows = buildList {
      add("Bidons / flacons à acheter" to "${res.containersNeeded} unité(s)")
      add("Eau totale à préparer" to "${AgroCalcMath.formatFr(res.totalWaterL, 1)} L")
      add("Pulvérisateurs nécessaires" to formatSprayerBreakdown(res.fullSprayers, res.lastSprayerWaterL))
      add("Dose par pulvérisateur plein" to "${AgroCalcMath.formatFr(res.dosePerFullSprayerMl, 1)} mL")
      if (res.lastSprayerWaterL > 0.0) {
        add("Dose dernier pulvérisateur (${AgroCalcMath.formatFr(res.lastSprayerWaterL, 1)} L)" to "${AgroCalcMath.formatFr(res.dosePerLastSprayerMl, 1)} mL")
      }
      res.estimatedCostFcfa?.let { cost ->
        add("Coût estimé" to AgroCalcMath.formatFcfaDouble(cost))
      }
    },
  )
}

@Composable
private fun HintCard(message: String) {
  Surface(
    color = ApricotContainer,
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodySmall,
      color = OnApricotContainer,
      modifier = Modifier.padding(14.dp),
    )
  }
}

private fun formatSprayerBreakdown(full: Int, lastL: Double): String = when {
  full > 0 && lastL > 0.0 -> "$full plein(s) + 1 à ${AgroCalcMath.formatFr(lastL, 1)} L"
  full > 0 -> "$full plein(s)"
  lastL > 0.0 -> "1 pulvérisateur à ${AgroCalcMath.formatFr(lastL, 1)} L"
  else -> "0"
}

private fun formatMinutesFrench(minutes: Int): String {
  return if (minutes < 60) {
    "~$minutes min"
  } else {
    val h = minutes / 60
    val m = minutes % 60
    if (m == 0) "~${h} h" else "~${h} h ${m} min"
  }
}
