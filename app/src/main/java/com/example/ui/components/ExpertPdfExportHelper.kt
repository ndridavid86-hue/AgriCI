package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.ai.AgroChatMessage
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Exporte une réponse de l'expert agricole AgriCI en fiche PDF structurée
 * (en-tête officiel, question posée, sections, listes, tableaux bordés et image
 * pédagogique éventuelle), sans aucune permission de stockage étendue.
 */
suspend fun downloadExpertAnswerPdf(
  context: Context,
  message: AgroChatMessage,
): Result<GuideDownloadResult> = withContext(Dispatchers.IO) {
  try {
    val fileName = buildExpertPdfFileName(message)
    val pdfBytes = renderExpertAnswerPdfBytes(message)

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
        } catch (_: Exception) {
          try {
            resolver.delete(uri, null, null)
          } catch (_: Exception) {
          }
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

private fun buildExpertPdfFileName(message: AgroChatMessage): String {
  val datePart = SimpleDateFormat("yyyyMMdd_HHmm", Locale.FRANCE).format(Date())
  val baseText = message.questionContext.ifBlank { message.text }.take(40)
  val slug = Normalizer.normalize(baseText, Normalizer.Form.NFD)
    .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    .replace(Regex("[^a-zA-Z0-9]+"), "_")
    .trim('_')
    .lowercase()
    .take(28)
    .ifBlank { "conseil" }
  return "agrici_expert_${slug}_$datePart.pdf"
}

private sealed interface PdfBlock {
  data class Heading(val text: String, val level: Int) : PdfBlock
  data class Paragraph(val text: String) : PdfBlock
  data class Bullet(val text: String, val marker: String) : PdfBlock
  data class Table(val headers: List<String>, val rows: List<List<String>>, val rightAlignCols: Set<Int>) : PdfBlock
}

private val PDF_TABLE_SEP_REGEX = Regex("^\\s*\\|?[\\s:\\-|]+\\|\\s*$")
private val PDF_NUMBERED_REGEX = Regex("^(\\d+[.)])\\s+(.*)$")
private val PDF_NUMERIC_CELL_REGEX = Regex("^[+\\-]?[\\d\\s.,]+\\s*(fcfa|f|%|ha|kg|g|l|ml|j|jours?|mois|an|ans)?$", RegexOption.IGNORE_CASE)

private fun parseMarkdownBlocksForPdf(raw: String): List<PdfBlock> {
  val lines = raw.lines()
  val blocks = mutableListOf<PdfBlock>()
  var i = 0
  while (i < lines.size) {
    val line = lines[i].trim()
    if (line.isEmpty()) {
      i++
      continue
    }
    // Check Markdown table
    if (line.contains('|') && i + 1 < lines.size) {
      val next = lines[i + 1].trim()
      if (next.contains('-') && PDF_TABLE_SEP_REGEX.matches(next)) {
        val headers = splitPipeRow(line)
        val sepCells = splitPipeRow(next)
        val rightCols = mutableSetOf<Int>()
        sepCells.forEachIndexed { idx, cell ->
          val t = cell.trim()
          if (t.endsWith(":") && !t.startsWith(":")) rightCols.add(idx)
        }
        val rows = mutableListOf<List<String>>()
        i += 2
        while (i < lines.size) {
          val rowLine = lines[i].trim()
          if (rowLine.isEmpty() || !rowLine.contains('|')) break
          val parsed = splitPipeRow(rowLine)
          if (parsed.isNotEmpty()) {
            val normalized = List(headers.size) { col -> parsed.getOrNull(col).orEmpty().trim() }
            rows.add(normalized)
          }
          i++
        }
        // Auto-detect numeric/FCFA columns if separator didn't specify alignment
        for (col in headers.indices) {
          val headerLower = headers[col].lowercase(Locale.FRANCE)
          if ("fcfa" in headerLower || "total" in headerLower || "p.u" in headerLower ||
            "prix" in headerLower || "qté" in headerLower || "qte" in headerLower || "montant" in headerLower
          ) {
            rightCols.add(col)
          } else if (rows.isNotEmpty() && rows.all { r ->
              val v = cleanInlineMarkdown(r.getOrNull(col).orEmpty())
              v.isEmpty() || PDF_NUMERIC_CELL_REGEX.matches(v)
            }
          ) {
            rightCols.add(col)
          }
        }
        blocks.add(PdfBlock.Table(headers.map(::cleanInlineMarkdown), rows.map { r -> r.map(::cleanInlineMarkdown) }, rightCols))
        continue
      }
    }

    when {
      line.startsWith("### ") -> blocks.add(PdfBlock.Heading(cleanInlineMarkdown(line.removePrefix("### ")), 3))
      line.startsWith("## ") -> blocks.add(PdfBlock.Heading(cleanInlineMarkdown(line.removePrefix("## ")), 2))
      line.startsWith("# ") -> blocks.add(PdfBlock.Heading(cleanInlineMarkdown(line.removePrefix("# ")), 1))
      line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ") ->
        blocks.add(PdfBlock.Bullet(cleanInlineMarkdown(line.substring(2)), "•"))
      else -> {
        val numbered = PDF_NUMBERED_REGEX.matchEntire(line)
        if (numbered != null) {
          blocks.add(PdfBlock.Bullet(cleanInlineMarkdown(numbered.groupValues[2]), numbered.groupValues[1]))
        } else {
          blocks.add(PdfBlock.Paragraph(cleanInlineMarkdown(line)))
        }
      }
    }
    i++
  }
  return blocks
}

private fun splitPipeRow(line: String): List<String> =
  line.trim().removePrefix("|").removeSuffix("|").split('|').map { it.trim() }

private fun cleanInlineMarkdown(raw: String): String =
  raw.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
    .replace(Regex("\\*([^*]+)\\*"), "$1")
    .replace(Regex("`([^`]+)`"), "$1")
    .replace("__", "")
    .trim()

private fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
  if (text.isBlank()) return emptyList()
  val result = mutableListOf<String>()
  val words = text.trim().split(Regex("\\s+"))
  var current = StringBuilder()
  for (word in words) {
    val candidate = if (current.isEmpty()) word else "$current $word"
    if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
      result.add(current.toString())
      current = StringBuilder(word)
    } else {
      current = StringBuilder(candidate)
    }
  }
  if (current.isNotEmpty()) result.add(current.toString())
  return result
}

private fun renderExpertAnswerPdfBytes(message: AgroChatMessage): ByteArray {
  val forestGreen = Color.rgb(27, 94, 32)
  val forestGreenDark = Color.rgb(18, 66, 22)
  val sageBg = Color.rgb(236, 245, 237)
  val zebraBg = Color.rgb(246, 249, 246)
  val summaryBg = Color.rgb(227, 241, 228)
  val borderColor = Color.rgb(200, 214, 202)
  val textDark = Color.rgb(33, 37, 34)
  val textMuted = Color.rgb(95, 105, 97)

  val pageWidth = 595 // A4 pt
  val pageHeight = 842
  val margin = 38f
  val contentWidth = pageWidth - margin * 2
  val bottomLimit = pageHeight - 46f

  val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.WHITE
    textSize = 15.5f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.rgb(214, 242, 217)
    textSize = 9.5f
  }
  val heading1Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = forestGreenDark
    textSize = 13.5f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val heading2Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = forestGreen
    textSize = 11.8f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = textDark
    textSize = 10f
  }
  val questionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = forestGreen
    textSize = 9f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val questionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = textDark
    textSize = 10f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
  }
  val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.WHITE
    textSize = 8.4f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val tableCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = textDark
    textSize = 8.2f
  }
  val tableSummaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = forestGreenDark
    textSize = 8.3f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    color = borderColor
    strokeWidth = 0.6f
  }
  val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = textMuted
    textSize = 8.2f
  }

  val pdf = PdfDocument()
  var pageNumber = 1
  var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
  var page = pdf.startPage(pageInfo)
  var canvas = page.canvas
  var y = margin

  fun drawFooter() {
    strokePaint.color = borderColor
    canvas.drawLine(margin, pageHeight - 32f, pageWidth - margin, pageHeight - 32f, strokePaint)
    canvas.drawText(
      "AgriCI • Fiche conseil de l'Expert Agronome Senior (Côte d'Ivoire) • Page $pageNumber",
      margin,
      pageHeight - 19f,
      footerPaint,
    )
  }

  fun startNextPage() {
    drawFooter()
    pdf.finishPage(page)
    pageNumber++
    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    page = pdf.startPage(pageInfo)
    canvas = page.canvas
    y = margin + 4f
  }

  fun ensureSpace(neededHeight: Float) {
    if (y + neededHeight > bottomLimit) {
      startNextPage()
    }
  }

  // Cover banner
  val dateStr = SimpleDateFormat("dd MMMM yyyy 'à' HH:mm", Locale.FRENCH).format(Date())
  fillPaint.color = forestGreen
  canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 60f), 8f, 8f, fillPaint)
  canvas.drawText("AgriCI — Fiche conseil de l'Expert Agricole", margin + 16f, y + 26f, headerTitlePaint)
  canvas.drawText("Généré le $dateStr • Accès libre et gratuit", margin + 16f, y + 45f, headerSubPaint)
  y += 74f

  // User question callout box
  if (message.questionContext.isNotBlank()) {
    val qLines = wrapLines(message.questionContext, questionPaint, contentWidth - 28f)
    val boxHeight = 26f + qLines.size * 13.5f + 8f
    ensureSpace(boxHeight)
    fillPaint.color = sageBg
    canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + boxHeight), 6f, 6f, fillPaint)
    fillPaint.color = forestGreen
    canvas.drawRect(margin, y, margin + 4f, y + boxHeight, fillPaint)
    canvas.drawText("VOTRE QUESTION", margin + 14f, y + 16f, questionLabelPaint)
    var qy = y + 31f
    qLines.forEach { ln ->
      canvas.drawText(ln, margin + 14f, qy, questionPaint)
      qy += 13.5f
    }
    y += boxHeight + 14f
  }

  // Render body blocks
  val blocks = parseMarkdownBlocksForPdf(message.text)
  blocks.forEach { block ->
    when (block) {
      is PdfBlock.Heading -> {
        val paint = if (block.level <= 2) heading1Paint else heading2Paint
        val lineH = if (block.level <= 2) 18f else 15.5f
        val lines = wrapLines(block.text, paint, contentWidth)
        y += 6f
        ensureSpace(lineH * lines.size + 8f)
        lines.forEach { ln ->
          canvas.drawText(ln, margin, y + 10f, paint)
          y += lineH
        }
        if (block.level == 1) {
          strokePaint.color = forestGreen
          canvas.drawLine(margin, y, margin + 120f, y, strokePaint)
          strokePaint.color = borderColor
          y += 5f
        } else {
          y += 2f
        }
      }
      is PdfBlock.Paragraph -> {
        val lines = wrapLines(block.text, bodyPaint, contentWidth)
        lines.forEach { ln ->
          ensureSpace(14.5f)
          canvas.drawText(ln, margin, y + 10f, bodyPaint)
          y += 14.5f
        }
        y += 4f
      }
      is PdfBlock.Bullet -> {
        val indent = 16f
        val lines = wrapLines(block.text, bodyPaint, contentWidth - indent)
        lines.forEachIndexed { idx, ln ->
          ensureSpace(14f)
          if (idx == 0) {
            canvas.drawText(block.marker, margin + 2f, y + 10f, heading2Paint)
          }
          canvas.drawText(ln, margin + indent, y + 10f, bodyPaint)
          y += 14f
        }
        y += 2f
      }
      is PdfBlock.Table -> {
        val colCount = block.headers.size.coerceAtLeast(1)
        // Allocate slightly wider column for the first (label) column when >= 3 columns.
        val colWeights = FloatArray(colCount) { col ->
          if (col == 0 && colCount >= 3) 1.9f else 1f
        }
        val totalWeight = colWeights.sum()
        val colWidths = FloatArray(colCount) { col ->
          contentWidth * (colWeights[col] / totalWeight)
        }
        val cellPadX = 4.5f
        val cellPadY = 4.5f
        val rowLineH = 10.8f

        fun drawTableHeader() {
          val wrappedHeaders = block.headers.mapIndexed { col, text ->
            wrapLines(text, tableHeaderPaint, (colWidths[col] - cellPadX * 2).coerceAtLeast(12f))
          }
          val maxLines = wrappedHeaders.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
          val hHeight = maxLines * rowLineH + cellPadY * 2
          ensureSpace(hHeight + 16f)
          fillPaint.color = forestGreen
          canvas.drawRect(margin, y, pageWidth - margin, y + hHeight, fillPaint)
          var x = margin
          wrappedHeaders.forEachIndexed { col, lines ->
            var ty = y + cellPadY + 7.8f
            lines.forEach { ln ->
              val drawX = if (col in block.rightAlignCols) {
                x + colWidths[col] - cellPadX - tableHeaderPaint.measureText(ln)
              } else {
                x + cellPadX
              }
              canvas.drawText(ln, drawX, ty, tableHeaderPaint)
              ty += rowLineH
            }
            x += colWidths[col]
          }
          strokePaint.color = forestGreenDark
          canvas.drawRect(margin, y, pageWidth - margin, y + hHeight, strokePaint)
          strokePaint.color = borderColor
          y += hHeight
        }

        y += 6f
        drawTableHeader()

        block.rows.forEachIndexed { rowIdx, row ->
          val joinedLower = row.joinToString(" ").lowercase(Locale.FRANCE)
          val isSummary = "total" in joinedLower || "marge" in joinedLower ||
            "bénéfice" in joinedLower || "benefice" in joinedLower || "imprévus" in joinedLower ||
            "imprevus" in joinedLower || "seuil" in joinedLower
          val paint = if (isSummary) tableSummaryPaint else tableCellPaint
          val wrappedCells = row.mapIndexed { col, cell ->
            wrapLines(cell, paint, (colWidths[col] - cellPadX * 2).coerceAtLeast(12f))
          }
          val maxLines = wrappedCells.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
          val rHeight = maxLines * rowLineH + cellPadY * 2
          if (y + rHeight > bottomLimit) {
            startNextPage()
            drawTableHeader()
          }
          fillPaint.color = when {
            isSummary -> summaryBg
            rowIdx % 2 == 1 -> zebraBg
            else -> Color.WHITE
          }
          canvas.drawRect(margin, y, pageWidth - margin, y + rHeight, fillPaint)
          var x = margin
          wrappedCells.forEachIndexed { col, lines ->
            var ty = y + cellPadY + 7.8f
            lines.forEach { ln ->
              val drawX = if (col in block.rightAlignCols) {
                x + colWidths[col] - cellPadX - paint.measureText(ln)
              } else {
                x + cellPadX
              }
              canvas.drawText(ln, drawX, ty, paint)
              ty += rowLineH
            }
            strokePaint.color = borderColor
            canvas.drawLine(x, y, x, y + rHeight, strokePaint)
            x += colWidths[col]
          }
          canvas.drawRect(margin, y, pageWidth - margin, y + rHeight, strokePaint)
          y += rHeight
        }
        y += 8f
      }
    }
  }

  // Optional embedded color illustration bitmap
  val bmp = message.generatedBitmap
  if (bmp != null) {
    val maxImgW = contentWidth
    val maxImgH = 260f
    val ratio = minOf(maxImgW / bmp.width.toFloat(), maxImgH / bmp.height.toFloat(), 1f)
    val drawW = (bmp.width * ratio).toInt().coerceAtLeast(1)
    val drawH = (bmp.height * ratio).toInt().coerceAtLeast(1)
    ensureSpace(drawH + 26f)
    y += 8f
    canvas.drawText("Illustration pédagogique", margin, y + 10f, heading2Paint)
    y += 16f
    val scaled = Bitmap.createScaledBitmap(bmp, drawW, drawH, true)
    val left = margin + (contentWidth - drawW) / 2f
    canvas.drawBitmap(scaled, left, y, null)
    y += drawH + 10f
  }

  drawFooter()
  pdf.finishPage(page)

  val out = ByteArrayOutputStream()
  pdf.writeTo(out)
  pdf.close()
  return out.toByteArray()
}
