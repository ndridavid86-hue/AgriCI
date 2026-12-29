package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.example.data.model.GuideItem
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private object PdfBitmapCache {
  private val thumbCache = LruCache<String, Bitmap>(24)
  private val pageCache = LruCache<String, Bitmap>(8)

  fun getThumb(key: String): Bitmap? = thumbCache.get(key)
  fun putThumb(key: String, bitmap: Bitmap) {
    thumbCache.put(key, bitmap)
  }

  fun getPage(key: String): Bitmap? = pageCache.get(key)
  fun putPage(key: String, bitmap: Bitmap) {
    pageCache.put(key, bitmap)
  }
}

private suspend fun copyAssetPdfToCache(context: Context, assetPdfName: String): File =
  withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "pdf_previews").apply { mkdirs() }
    val outFile = File(dir, assetPdfName)
    if (!outFile.exists() || outFile.length() == 0L) {
      context.assets.open("guides/$assetPdfName").use { input ->
        outFile.outputStream().use { output ->
          input.copyTo(output)
        }
      }
    }
    outFile
  }

private fun renderPageFromRenderer(
  renderer: PdfRenderer,
  pageIndex: Int,
  targetWidthPx: Int,
): Bitmap {
  renderer.openPage(pageIndex).use { page ->
    val safeWidth = targetWidthPx.coerceAtLeast(180)
    val scale = safeWidth.toFloat() / page.width.toFloat()
    val height = (page.height * scale).toInt().coerceAtLeast(180)
    val bitmap = createBitmap(safeWidth, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(AndroidColor.WHITE)
    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
    return bitmap
  }
}

@Composable
fun PdfAssetThumbnail(
  assetPdfName: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val cacheKey = "thumb_$assetPdfName"
  var bitmap by remember(assetPdfName) { mutableStateOf(PdfBitmapCache.getThumb(cacheKey)) }
  var failed by remember(assetPdfName) { mutableStateOf(false) }

  LaunchedEffect(assetPdfName) {
    if (bitmap != null) return@LaunchedEffect
    try {
      val rendered = withContext(Dispatchers.IO) {
        val file = copyAssetPdfToCache(context, assetPdfName)
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
          PdfRenderer(fd).use { renderer ->
            if (renderer.pageCount > 0) {
              renderPageFromRenderer(renderer, 0, targetWidthPx = 380)
            } else {
              null
            }
          }
        }
      }
      if (rendered != null) {
        PdfBitmapCache.putThumb(cacheKey, rendered)
        bitmap = rendered
      } else {
        failed = true
      }
    } catch (_: Exception) {
      failed = true
    }
  }

  Box(
    modifier = modifier.background(if (bitmap != null) PureWhite else SageContainer),
    contentAlignment = Alignment.Center,
  ) {
    val current = bitmap
    if (current != null) {
      Image(
        bitmap = current.asImageBitmap(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (failed) {
      Icon(
        imageVector = Icons.Rounded.PictureAsPdf,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp),
      )
    } else {
      Icon(
        imageVector = Icons.Outlined.Description,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
        modifier = Modifier.size(32.dp),
      )
    }
  }
}

private class PdfRendererHolder(
  val pfd: ParcelFileDescriptor,
  val renderer: PdfRenderer,
  val mutex: Mutex = Mutex(),
) {
  fun closeSafely() {
    try {
      renderer.close()
    } catch (_: Exception) {
    }
    try {
      pfd.close()
    } catch (_: Exception) {
    }
  }
}

@Composable
fun PdfAssetPageViewer(
  assetPdfName: String,
  modifier: Modifier = Modifier,
) {
  PdfFilePageViewer(
    fileKey = assetPdfName,
    cachePrefix = assetPdfName,
    headerTitle = "Manuel PDF intégral hors ligne",
    loadErrorText = "Impossible d'ouvrir ce manuel PDF hors ligne.",
    fileProvider = { ctx -> copyAssetPdfToCache(ctx, assetPdfName) },
    modifier = modifier,
  )
}

@Composable
fun PdfGuidePageViewer(
  guide: GuideItem,
  modifier: Modifier = Modifier,
) {
  val assetName = guide.assetPdfName?.takeIf { it.isNotBlank() }
  PdfFilePageViewer(
    fileKey = assetName ?: "sheet_${guide.id}",
    cachePrefix = assetName ?: "sheet_${guide.id}",
    headerTitle = if (assetName != null) {
      "Manuel PDF intégral hors ligne"
    } else {
      "Fiche pratique PDF gratuite"
    },
    loadErrorText = "Impossible d'ouvrir cette fiche PDF pour le moment.",
    fileProvider = { ctx ->
      if (assetName != null) {
        copyAssetPdfToCache(ctx, assetName)
      } else {
        withContext(Dispatchers.IO) {
          val dir = File(ctx.cacheDir, "pdf_previews").apply { mkdirs() }
          val outFile = File(dir, "sheet_${guide.id}.pdf")
          outFile.writeBytes(generateTextGuidePdf(guide))
          outFile
        }
      }
    },
    modifier = modifier,
  )
}

@Composable
private fun PdfFilePageViewer(
  fileKey: String,
  cachePrefix: String,
  headerTitle: String,
  loadErrorText: String,
  fileProvider: suspend (Context) -> File,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var holder by remember(fileKey) { mutableStateOf<PdfRendererHolder?>(null) }
  var pageCount by remember(fileKey) { mutableIntStateOf(0) }
  var loadError by remember(fileKey) { mutableStateOf(false) }

  LaunchedEffect(fileKey) {
    loadError = false
    try {
      val created = withContext(Dispatchers.IO) {
        val file = fileProvider(context)
        val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fd)
        PdfRendererHolder(fd, renderer)
      }
      holder?.closeSafely()
      holder = created
      pageCount = created.renderer.pageCount
    } catch (_: Exception) {
      loadError = true
    }
  }

  DisposableEffect(fileKey) {
    onDispose {
      holder?.closeSafely()
      holder = null
    }
  }

  when {
    loadError -> {
      Box(
        modifier = modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PictureAsPdf,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(40.dp),
          )
          Text(
            text = loadErrorText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    holder == null || pageCount == 0 -> {
      Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator()
          Text(
            text = "Chargement du document PDF…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    else -> {
      val activeHolder = holder ?: return
      LazyColumn(
        modifier = modifier
          .fillMaxSize()
          .testTag("pdf_pages_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "pdf_header") {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PictureAsPdf,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = headerTitle,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Text(
                text = "$pageCount pages",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        items(count = pageCount, key = { index -> "${cachePrefix}_p_$index" }) { index ->
          PdfPageCard(
            assetPdfName = cachePrefix,
            holder = activeHolder,
            pageIndex = index,
            totalPages = pageCount,
          )
        }
      }
    }
  }
}

@Composable
private fun PdfPageCard(
  assetPdfName: String,
  holder: PdfRendererHolder,
  pageIndex: Int,
  totalPages: Int,
) {
  val cacheKey = "page_${assetPdfName}_$pageIndex"
  var bitmap by remember(cacheKey) { mutableStateOf(PdfBitmapCache.getPage(cacheKey)) }
  var aspectRatio by remember(cacheKey) { mutableStateOf(0.707f) }

  LaunchedEffect(cacheKey) {
    if (bitmap != null) {
      val b = bitmap!!
      aspectRatio = (b.width.toFloat() / b.height.toFloat()).coerceIn(0.45f, 1.8f)
      return@LaunchedEffect
    }
    try {
      val rendered = withContext(Dispatchers.IO) {
        holder.mutex.withLock {
          renderPageFromRenderer(holder.renderer, pageIndex, targetWidthPx = 980)
        }
      }
      PdfBitmapCache.putPage(cacheKey, rendered)
      aspectRatio = (rendered.width.toFloat() / rendered.height.toFloat()).coerceIn(0.45f, 1.8f)
      bitmap = rendered
    } catch (_: Exception) {
    }
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, HairlineBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(aspectRatio)
        .background(PureWhite),
      contentAlignment = Alignment.Center,
    ) {
      val current = bitmap
      if (current != null) {
        Image(
          bitmap = current.asImageBitmap(),
          contentDescription = "Page ${pageIndex + 1} sur $totalPages",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
      }
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, HairlineBorder),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(8.dp),
      ) {
        Text(
          text = "Page ${pageIndex + 1} / $totalPages",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}
