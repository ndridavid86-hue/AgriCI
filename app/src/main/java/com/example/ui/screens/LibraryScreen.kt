package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ReadingProgressEntity
import com.example.data.model.GuideItem
import com.example.data.model.GuideOrder
import com.example.data.model.formatFcfa
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PdfAssetThumbnail
import com.example.ui.components.PdfGuidePageViewer
import com.example.ui.components.PlanteurImage
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg

@Composable
fun LibraryScreen(
  offlineGuides: List<GuideItem>,
  orders: List<GuideOrder>,
  readingProgress: Map<String, ReadingProgressEntity>,
  onOpenReader: (GuideItem) -> Unit,
  onDownloadGuide: (GuideItem) -> Unit = {},
  onBrowseMarketplace: () -> Unit,
  onCancelPendingOrder: (String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  if (onBack != null) {
    BackHandler(onBack = onBack)
  }
  var selectedTab by remember { mutableIntStateOf(0) }
  val pendingOrders = orders.filter { it.status == "pending_validation" }
  LaunchedEffect(pendingOrders.isEmpty()) {
    if (pendingOrders.isEmpty()) selectedTab = 0
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (onBack != null) 8.dp else 20.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("library_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                  contentDescription = "Retour",
                  tint = ForestGreen,
                )
              }
            }
            Text(
              text = stringResource(R.string.library_title),
              style = MaterialTheme.typography.headlineMedium,
              color = ForestGreen,
            )
          }
          CategoryBadge(
            label = "${offlineGuides.size} hors ligne",
            backgroundColor = SageContainer,
            contentColor = ForestGreen,
          )
        }
        if (pendingOrders.isNotEmpty()) {
          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ForestGreen,
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              text = { Text(stringResource(R.string.library_tab_offline)) },
              modifier = Modifier.testTag("library_tab_offline"),
            )
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              text = {
                Text("${stringResource(R.string.library_tab_orders)} (${pendingOrders.size})")
              },
              modifier = Modifier.testTag("library_tab_orders"),
            )
          }
        }
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (selectedTab == 0) {
        if (offlineGuides.isEmpty()) {
          item {
            EmptyStatePanel(
              icon = Icons.Rounded.AutoStories,
              title = stringResource(R.string.library_empty_offline_title),
              body = stringResource(R.string.library_empty_offline_body),
              action = {
                Button(
                  onClick = onBrowseMarketplace,
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                  Text("Explorer les guides")
                }
              },
            )
          }
        } else {
          items(offlineGuides, key = { it.id }) { guide ->
            val progress = readingProgress[guide.id]
            val ratio = if (progress != null && progress.totalChapters > 0) {
              ((progress.currentChapterIndex + 1).toFloat() / progress.totalChapters.toFloat()).coerceIn(0f, 1f)
            } else {
              0f
            }
            OfflineGuideCard(
              guide = guide,
              progressRatio = ratio,
              onClick = { onOpenReader(guide) },
              onDownload = { onDownloadGuide(guide) },
            )
          }
        }
      } else {
        if (pendingOrders.isEmpty()) {
          item {
            EmptyStatePanel(
              icon = Icons.Rounded.HourglassTop,
              title = stringResource(R.string.library_empty_orders_title),
              body = stringResource(R.string.library_empty_orders_body),
              action = {
                OutlinedButton(onClick = onBrowseMarketplace) {
                  Text("Parcourir le catalogue")
                }
              },
            )
          }
        } else {
          items(pendingOrders, key = { it.id }) { order ->
            PendingOrderCard(
              order = order,
              onCancel = { onCancelPendingOrder(order.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OfflineGuideCard(
  guide: GuideItem,
  progressRatio: Float,
  onClick: () -> Unit,
  onDownload: () -> Unit = {},
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("offline_guide_${guide.id}"),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (guide.assetPdfName != null) {
        PdfAssetThumbnail(
          assetPdfName = guide.assetPdfName,
          contentDescription = guide.title,
          modifier = Modifier
            .width(78.dp)
            .height(106.dp)
            .clip(RoundedCornerShape(12.dp)),
        )
      } else {
        PlanteurImage(
          imageKey = guide.coverKey,
          contentDescription = guide.title,
          modifier = Modifier
            .width(78.dp)
            .height(106.dp)
            .clip(RoundedCornerShape(12.dp)),
        )
      }
      Spacer(Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.OfflinePin,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.library_offline_badge),
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = guide.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = guide.author,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
          progress = { progressRatio },
          color = ForestGreen,
          trackColor = SageContainer,
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp)),
        )
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${(progressRatio * 100).toInt()} % lu",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (guide.freeGuide) {
              IconButton(
                onClick = onDownload,
                modifier = Modifier.testTag("library_download_guide_${guide.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Download,
                  contentDescription = "Télécharger la fiche PDF gratuite",
                  tint = ForestGreen,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Text(
              text = stringResource(R.string.library_open_reader),
              style = MaterialTheme.typography.labelLarge,
              color = TerracottaOrange,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PendingOrderCard(
  order: GuideOrder,
  onCancel: () -> Unit,
) {
  val operatorLabel = when (order.paymentMethod) {
    "wave" -> "Wave"
    "orange_money" -> "Orange Money"
    "mtn_momo" -> "MTN MoMo"
    else -> order.paymentMethod
  }
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CategoryBadge(
          label = stringResource(R.string.guides_pending_badge),
          backgroundColor = ApricotContainer,
          contentColor = TerracottaOrange,
        )
        Text(
          text = formatFcfa(order.amountFcfa.toInt()),
          style = MaterialTheme.typography.titleSmall,
          color = TerracottaOrange,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = order.guideTitle,
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "Opérateur : $operatorLabel • Tél : ${order.payerPhone}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Réf. SMS : ${order.transactionRef} (${order.referenceCode})",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onCancel) {
          Text("Annuler la demande", color = MaterialTheme.colorScheme.error)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineReaderScreen(
  guide: GuideItem,
  initialChapterIndex: Int,
  fontScale: Float,
  onAdjustFontScale: (Float) -> Unit,
  onProgressChanged: (chapterIndex: Int, totalChapters: Int) -> Unit,
  onDownloadGuide: (GuideItem) -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val total = guide.chapters.size.coerceAtLeast(1)
  val pdfAssetName = guide.assetPdfName
  val hasPdfView = pdfAssetName != null || guide.freeGuide
  var chapterIndex by remember(guide.id) { mutableIntStateOf(initialChapterIndex.coerceIn(0, total - 1)) }
  var readerMode by remember(guide.id) { mutableIntStateOf(if (hasPdfView) 1 else 0) }
  val isPdfMode = hasPdfView && readerMode == 1
  val chapter = guide.chapters.getOrNull(chapterIndex)

  LaunchedEffect(guide.id, chapterIndex) {
    onProgressChanged(chapterIndex, total)
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = guide.title,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(13.dp))
              Spacer(Modifier.width(4.dp))
              Text(
                text = if (isPdfMode) {
                  if (pdfAssetName != null) {
                    "PDF officiel hors ligne • ${guide.pageCount} p."
                  } else {
                    "Fiche pratique PDF gratuite • ${guide.pageCount} p."
                  }
                } else {
                  "Disponible hors ligne • ${chapterIndex + 1}/$total"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreen,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        actions = {
          if (!isPdfMode) {
            TextButton(onClick = { onAdjustFontScale(-0.1f) }) {
              Text("A-", fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { onAdjustFontScale(0.1f) }) {
              Text("A+", fontWeight = FontWeight.Bold)
            }
          }
          if (guide.freeGuide) {
            IconButton(
              onClick = { onDownloadGuide(guide) },
              modifier = Modifier.testTag("reader_download_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = "Télécharger la fiche PDF gratuite",
                tint = ForestGreen,
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    bottomBar = {
      if (!isPdfMode) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp) {
          Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
              progress = { (chapterIndex + 1).toFloat() / total.toFloat() },
              color = ForestGreen,
              trackColor = SageContainer,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = { if (chapterIndex > 0) chapterIndex-- },
                enabled = chapterIndex > 0,
                modifier = Modifier.height(48.dp),
              ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Précédent")
              }
              Button(
                onClick = { if (chapterIndex < total - 1) chapterIndex++ else onBack() },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.height(48.dp),
              ) {
                Text(if (chapterIndex < total - 1) "Suivant" else "Terminer")
                Spacer(Modifier.width(6.dp))
                Icon(
                  if (chapterIndex < total - 1) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.MenuBook,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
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
      if (hasPdfView) {
        TabRow(
          selectedTabIndex = readerMode,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = ForestGreen,
        ) {
          Tab(
            selected = readerMode == 0,
            onClick = { readerMode = 0 },
            text = { Text(stringResource(R.string.reader_mode_summary)) },
            modifier = Modifier.testTag("reader_tab_summary"),
          )
          Tab(
            selected = readerMode == 1,
            onClick = { readerMode = 1 },
            text = {
              Text(
                if (pdfAssetName != null) {
                  stringResource(R.string.reader_mode_pdf, guide.pageCount)
                } else {
                  "Fiche PDF (${guide.pageCount} p.)"
                },
              )
            },
            modifier = Modifier.testTag("reader_tab_pdf"),
          )
        }
      }

      if (isPdfMode && hasPdfView) {
        PdfGuidePageViewer(
          guide = guide,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        )
      } else if (chapter != null) {
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp)
            .widthIn(max = 680.dp),
        ) {
          CategoryBadge(label = "Chapitre ${chapter.number}")
          Spacer(Modifier.height(10.dp))
          Text(
            text = chapter.title,
            style = MaterialTheme.typography.headlineMedium,
            color = ForestGreen,
          )
          Spacer(Modifier.height(18.dp))
          Text(
            text = chapter.content,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = (16f * fontScale).sp,
              lineHeight = (26f * fontScale).sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(40.dp))
        }
      }
    }
  }
}
