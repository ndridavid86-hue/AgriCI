package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.GuideItem
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.Normalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GuideDownloadResult(
  val fileName: String,
  val contentUri: Uri,
  val savedToPublicDownloads: Boolean,
)

/**
 * Exporte réellement un guide AgriCI en fichier PDF (copie exacte du PDF officiel
 * dans assets/guides/, ou génération PDF multi-pages à partir des chapitres),
 * sans aucune permission de stockage étendue (MediaStore.Downloads sur Android 10+).
 */
suspend fun downloadGuidePdf(
  context: Context,
  guide: GuideItem,
): Result<GuideDownloadResult> = withContext(Dispatchers.IO) {
  try {
    val fileName = buildSafePdfFileName(guide)
    val pdfBytes = readOrGenerateGuidePdfBytes(context, guide)

    // Always keep a clean copy in app cache for reliable FileProvider open/share.
    val cacheDir = File(context.cacheDir, "downloaded_guides").apply { mkdirs() }
    val cachedFile = File(cacheDir, fileName)
    cachedFile.writeBytes(pdfBytes)
    val fileProviderUri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      cachedFile,
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val resolver = context.contentResolver
      val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AgriCI")
        put(MediaStore.Downloads.IS_PENDING, 1)
      }
      val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
      if (uri != null) {
        try {
          resolver.openOutputStream(uri)?.use { out ->
            out.write(pdfBytes)
            out.flush()
          }
          values.clear()
          values.put(MediaStore.Downloads.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          return@withContext Result.success(
            GuideDownloadResult(
              fileName = fileName,
              contentUri = uri,
              savedToPublicDownloads = true,
            ),
          )
        } catch (e: Exception) {
          try {
            resolver.delete(uri, null, null)
          } catch (_: Exception) {
          }
          // Fall back to FileProvider copy below if MediaStore write fails.
        }
      }
    }

    Result.success(
      GuideDownloadResult(
        fileName = fileName,
        contentUri = fileProviderUri,
        savedToPublicDownloads = false,
      ),
    )
  } catch (e: Exception) {
    Result.failure(e)
  }
}

fun openDownloadedPdf(context: Context, uri: Uri): Boolean {
  val intent = Intent(Intent.ACTION_VIEW).apply {
    setDataAndType(uri, "application/pdf")
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  return try {
    context.startActivity(intent)
    true
  } catch (_: ActivityNotFoundException) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "application/pdf"
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      context.startActivity(Intent.createChooser(shareIntent, "Enregistrer ou ouvrir le guide PDF"))
      true
    } catch (_: Exception) {
      false
    }
  }
}

private fun buildSafePdfFileName(guide: GuideItem): String {
  val existing = guide.assetPdfName?.trim()
  if (!existing.isNullOrBlank()) {
    return if (existing.endsWith(".pdf", ignoreCase = true)) existing else "$existing.pdf"
  }
  val normalized = Normalizer.normalize(guide.title, Normalizer.Form.NFD)
    .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    .replace(Regex("[^a-zA-Z0-9]+"), "_")
    .trim('_')
    .lowercase()
    .take(48)
    .ifBlank { "guide_agrici" }
  return "agrici_$normalized.pdf"
}

private fun readOrGenerateGuidePdfBytes(context: Context, guide: GuideItem): ByteArray {
  val assetName = guide.assetPdfName?.trim()
  if (!assetName.isNullOrBlank()) {
    context.assets.open("guides/$assetName").use { input ->
      return input.readBytes()
    }
  }
  return generateTextGuidePdf(guide)
}

internal fun generateTextGuidePdf(guide: GuideItem): ByteArray {
  val pdf = PdfDocument()
  val pageWidth = 595 // A4 width in pt
  val pageHeight = 842 // A4 height in pt
  val margin = 44f
  val contentWidth = pageWidth - margin * 2

  val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(27, 94, 32)
    textSize = 20f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(85, 85, 85)
    textSize = 11f
    typeface = Typeface.DEFAULT
  }
  val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(27, 94, 32)
    textSize = 14f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(33, 33, 33)
    textSize = 11.5f
    typeface = Typeface.DEFAULT
  }
  val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(120, 120, 120)
    textSize = 9f
  }
  val rulePaint = Paint().apply {
    color = Color.rgb(27, 94, 32)
    strokeWidth = 1.5f
  }

  var pageNumber = 1
  var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
  var page = pdf.startPage(pageInfo)
  var canvas = page.canvas
  var y = margin + 12f

  fun drawFooter() {
    canvas.drawText(
      "AgriCI • Guide agricole en accès libre et gratuit • Page $pageNumber",
      margin,
      pageHeight - 24f,
      footerPaint,
    )
  }

  fun newPage() {
    drawFooter()
    pdf.finishPage(page)
    pageNumber++
    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    page = pdf.startPage(pageInfo)
    canvas = page.canvas
    y = margin + 10f
  }

  fun drawWrappedLines(text: String, paint: Paint, lineHeight: Float) {
    val paragraphs = text.split('\n')
    paragraphs.forEach { para ->
      val trimmed = para.trim()
      if (trimmed.isEmpty()) {
        y += lineHeight * 0.55f
        if (y > pageHeight - 54f) newPage()
        return@forEach
      }
      val words = trimmed.split(Regex("\\s+"))
      var line = StringBuilder()
      for (word in words) {
        val candidate = if (line.isEmpty()) word else "$line $word"
        if (paint.measureText(candidate) > contentWidth && line.isNotEmpty()) {
          if (y > pageHeight - 54f) newPage()
          canvas.drawText(line.toString(), margin, y, paint)
          y += lineHeight
          line = StringBuilder(word)
        } else {
          line = StringBuilder(candidate)
        }
      }
      if (line.isNotEmpty()) {
        if (y > pageHeight - 54f) newPage()
        canvas.drawText(line.toString(), margin, y, paint)
        y += lineHeight
      }
    }
  }

  // Cover header
  canvas.drawText("AgriCI — Bibliothèque pratique", margin, y, subtitlePaint)
  y += 28f
  drawWrappedLines(guide.title, titlePaint, 25f)
  y += 6f
  canvas.drawText(
    "Auteur : ${guide.author}  •  Culture : ${guide.category}  •  ${guide.pageCount} pages",
    margin,
    y,
    subtitlePaint,
  )
  y += 12f
  canvas.drawLine(margin, y, pageWidth - margin, y, rulePaint)
  y += 20f
  drawWrappedLines(guide.fullDescription.ifBlank { guide.shortDescription }, bodyPaint, 16.5f)
  y += 18f

  guide.chapters.forEach { chapter ->
    if (y > pageHeight - 100f) newPage()
    drawWrappedLines("Chapitre ${chapter.number} — ${chapter.title}", headingPaint, 20f)
    y += 4f
    drawWrappedLines(chapter.content, bodyPaint, 16.5f)
    y += 16f
  }

  drawFooter()
  pdf.finishPage(page)

  val out = ByteArrayOutputStream()
  pdf.writeTo(out)
  pdf.close()
  return out.toByteArray()
}
