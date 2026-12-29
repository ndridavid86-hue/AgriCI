package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculators.AgroCalcMath
import com.example.calculators.AreaUnit
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmWhiteBg
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen(
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var selectedTab by remember { mutableIntStateOf(0) }
  var sharedAreaText by remember { mutableStateOf("") }
  var sharedAreaUnit by remember { mutableStateOf(AreaUnit.HECTARE) }

  val tabs = listOf(
    stringResource(R.string.calc_tab_area),
    stringResource(R.string.calc_tab_fertilizer),
    stringResource(R.string.calc_tab_phyto),
    stringResource(R.string.calc_tab_sprayer),
  )

  Scaffold(
    containerColor = WarmWhiteBg,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.calc_title),
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("calc_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Retour",
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
        )
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = ForestGreen,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
              color = ForestGreen,
            )
          },
        ) {
          tabs.forEachIndexed { index, title ->
            Tab(
              selected = selectedTab == index,
              onClick = { selectedTab = index },
              text = {
                Text(
                  text = title,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                )
              },
              modifier = Modifier.testTag("calc_tab_$index"),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        when (selectedTab) {
          0 -> AreaCalculatorTab(
            onUseArea = { areaM2 ->
              val useHectares = areaM2 >= 1_000.0
              sharedAreaUnit = if (useHectares) AreaUnit.HECTARE else AreaUnit.M2
              sharedAreaText = if (useHectares) {
                AgroCalcMath.formatFr(areaM2 / 10_000.0, 4).replace(" ", "")
              } else {
                AgroCalcMath.formatFr(areaM2, 1).replace(" ", "")
              }
              selectedTab = 1
              scope.launch {
                snackbarHostState.showSnackbar(
                  "Surface appliquée : ${AgroCalcMath.formatAreaSummary(areaM2)}",
                )
              }
            },
          )
          1 -> FertilizerCalculatorTab(
            areaText = sharedAreaText,
            areaUnit = sharedAreaUnit,
            onAreaTextChange = { sharedAreaText = it },
            onAreaUnitChange = { sharedAreaUnit = it },
          )
          2 -> PhytoCalculatorTab(
            areaText = sharedAreaText,
            areaUnit = sharedAreaUnit,
            onAreaTextChange = { sharedAreaText = it },
            onAreaUnitChange = { sharedAreaUnit = it },
          )
          3 -> SprayerCalculatorTab(
            areaText = sharedAreaText,
            areaUnit = sharedAreaUnit,
            onAreaTextChange = { sharedAreaText = it },
            onAreaUnitChange = { sharedAreaUnit = it },
          )
        }
      }

      Surface(
        color = DavagroOrangeContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DavagroOrange.copy(alpha = 0.28f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .heightIn(min = 48.dp)
          .clickable { openDavagroWhatsapp(context, DavagroLinks.GUIDES_WHATSAPP_URL) }
          .testTag("calc_davagro_guides_banner"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
            contentDescription = null,
            tint = DavagroOrange,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Retrouvez le calendrier complet de fertilisation et de traitement dans nos guides PDF →",
            style = MaterialTheme.typography.labelSmall,
            color = DavagroGreen,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}
