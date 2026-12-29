package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer

private sealed interface ExpertBlock {
  data class TextBlock(val text: String) : ExpertBlock
  data class HeadingBlock(val text: String, val level: Int) : ExpertBlock
  data class BulletBlock(val bullet: String, val text: String) : ExpertBlock
  data class TableBlock(
    val headers: List<String>,
    val rows: List<List<String>>,
    val alignments: List<TableAlign>,
  ) : ExpertBlock
}

private enum class TableAlign { START, CENTER, END }

private val TABLE_SEPARATOR_CELL_REGEX = Regex("^:?-{2,}:?$")
private val NUMERIC_VALUE_REGEX = Regex("^[+-]?\\d[\\d\\s.,/%]*\\s*(?:fcfa|f\\s*cfa|cfa|kg|g|l|ml|ha|m²|m2|%|j|jours|mois|sac|sacs|t)?$", RegexOption.IGNORE_CASE)
private val ORDERED_LIST_REGEX = Regex("^(\\d+[.)])\\s+(.*)$")

private fun isTableRowLine(line: String): Boolean {
  val t = line.trim()
  return t.contains('|') && t.count { it == '|' } >= 2
}

private fun splitTableRow(line: String): List<String> {
  var s = line.trim()
  if (s.startsWith("|")) s = s.substring(1)
  if (s.endsWith("|")) s = s.substring(0, s.length - 1)
  return s.split('|').map { it.trim() }
}

private fun isTableSeparatorLine(line: String): Boolean {
  if (!isTableRowLine(line)) return false
  val cells = splitTableRow(line)
  return cells.isNotEmpty() && cells.all { it.isEmpty() || TABLE_SEPARATOR_CELL_REGEX.matches(it) }
}

private fun parseAlignment(sepCell: String): TableAlign {
  val t = sepCell.trim()
  return when {
    t.startsWith(":") && t.endsWith(":") -> TableAlign.CENTER
    t.endsWith(":") -> TableAlign.END
    else -> TableAlign.START
  }
}

private fun parseExpertBlocks(raw: String): List<ExpertBlock> {
  val lines = raw.lines()
  val blocks = mutableListOf<ExpertBlock>()
  val paragraphBuffer = mutableListOf<String>()

  fun flushParagraph() {
    if (paragraphBuffer.isNotEmpty()) {
      blocks.add(ExpertBlock.TextBlock(paragraphBuffer.joinToString("\n")))
      paragraphBuffer.clear()
    }
  }

  var i = 0
  while (i < lines.size) {
    val line = lines[i]
    val trimmed = line.trim()

    // Detect Markdown table: header row + separator row (+ optional body rows)
    if (
      i + 1 < lines.size &&
      isTableRowLine(trimmed) &&
      isTableSeparatorLine(lines[i + 1].trim())
    ) {
      flushParagraph()
      val headers = splitTableRow(trimmed)
      val sepCells = splitTableRow(lines[i + 1].trim())
      val colCount = maxOf(headers.size, sepCells.size)
      val alignments = (0 until colCount).map { idx ->
        parseAlignment(sepCells.getOrNull(idx).orEmpty())
      }
      val normalizedHeaders = (0 until colCount).map { headers.getOrNull(it).orEmpty() }
      val rows = mutableListOf<List<String>>()
      i += 2
      while (i < lines.size && isTableRowLine(lines[i].trim())) {
        val cells = splitTableRow(lines[i].trim())
        if (!cells.all { TABLE_SEPARATOR_CELL_REGEX.matches(it) }) {
          val normalizedRow = (0 until colCount).map { cells.getOrNull(it).orEmpty() }
          rows.add(normalizedRow)
        }
        i++
      }
      blocks.add(
        ExpertBlock.TableBlock(
          headers = normalizedHeaders,
          rows = rows,
          alignments = alignments,
        ),
      )
      continue
    }

    when {
      trimmed.isEmpty() -> flushParagraph()
      trimmed.startsWith("#### ") -> {
        flushParagraph()
        blocks.add(ExpertBlock.HeadingBlock(trimmed.removePrefix("#### ").trim(), 3))
      }
      trimmed.startsWith("### ") -> {
        flushParagraph()
        blocks.add(ExpertBlock.HeadingBlock(trimmed.removePrefix("### ").trim(), 2))
      }
      trimmed.startsWith("## ") -> {
        flushParagraph()
        blocks.add(ExpertBlock.HeadingBlock(trimmed.removePrefix("## ").trim(), 1))
      }
      trimmed.startsWith("# ") -> {
        flushParagraph()
        blocks.add(ExpertBlock.HeadingBlock(trimmed.removePrefix("# ").trim(), 1))
      }
      trimmed == "---" || trimmed == "***" -> {
        flushParagraph()
      }
      trimmed.startsWith("- ") || trimmed.startsWith("• ") || trimmed.startsWith("* ") -> {
        flushParagraph()
        val body = trimmed.substring(2).trim()
        blocks.add(ExpertBlock.BulletBlock("•", body))
      }
      else -> {
        val orderedMatch = ORDERED_LIST_REGEX.matchEntire(trimmed)
        if (orderedMatch != null) {
          flushParagraph()
          blocks.add(
            ExpertBlock.BulletBlock(
              bullet = orderedMatch.groupValues[1],
              text = orderedMatch.groupValues[2].trim(),
            ),
          )
        } else {
          paragraphBuffer.add(line)
        }
      }
    }
    i++
  }
  flushParagraph()
  return blocks
}

private fun formatInlineBold(
  raw: String,
  boldColor: Color = ForestGreen,
): AnnotatedString = buildAnnotatedString {
  var cursor = 0
  while (cursor < raw.length) {
    val boldStart = raw.indexOf("**", cursor)
    if (boldStart == -1) {
      append(raw.substring(cursor))
      break
    }
    val boldEnd = raw.indexOf("**", boldStart + 2)
    if (boldEnd == -1) {
      append(raw.substring(cursor))
      break
    }
    if (boldStart > cursor) {
      append(raw.substring(cursor, boldStart))
    }
    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
      append(raw.substring(boldStart + 2, boldEnd))
    }
    cursor = boldEnd + 2
  }
}

private fun stripMarkdownBold(raw: String): String =
  raw.replace("**", "").replace("`", "").trim()

private fun isSummaryRow(row: List<String>): Boolean {
  val joined = row.joinToString(" ").lowercase()
  return joined.contains("total") ||
    joined.contains("sous-total") ||
    joined.contains("marge nette") ||
    joined.contains("marge brute") ||
    joined.contains("bénéfice") ||
    joined.contains("benefice") ||
    joined.contains("imprévus") ||
    joined.contains("imprevus")
}

private fun computeColumnWidths(table: ExpertBlock.TableBlock): List<Dp> {
  val colCount = table.headers.size
  return (0 until colCount).map { colIdx ->
    val headerLen = stripMarkdownBold(table.headers.getOrNull(colIdx).orEmpty()).length
    val maxBodyLen = table.rows.maxOfOrNull { row ->
      stripMarkdownBold(row.getOrNull(colIdx).orEmpty()).length
    } ?: 0
    val longest = maxOf(headerLen, maxBodyLen)
    // Comfortable width bounds so labels never crush vertically and numbers fit cleanly on one line
    val dpEstimate = (longest * 7.8f + 24f).coerceIn(72f, 220f)
    dpEstimate.dp
  }
}

private fun inferColumnAlignment(
  table: ExpertBlock.TableBlock,
  colIdx: Int,
): TextAlign {
  val declared = table.alignments.getOrNull(colIdx) ?: TableAlign.START
  if (declared == TableAlign.CENTER) return TextAlign.Center
  if (declared == TableAlign.END) return TextAlign.End
  // Auto right-align numeric/FCFA columns for neat tabular readability
  val nonEmptyCells = table.rows
    .map { stripMarkdownBold(it.getOrNull(colIdx).orEmpty()) }
    .filter { it.isNotBlank() && it != "-" && it != "—" }
  if (nonEmptyCells.isNotEmpty()) {
    val numericCount = nonEmptyCells.count { NUMERIC_VALUE_REGEX.matches(it) }
    if (numericCount >= (nonEmptyCells.size * 0.6f)) {
      return TextAlign.End
    }
  }
  return TextAlign.Start
}

fun hasMarkdownTable(raw: String): Boolean {
  val lines = raw.lines()
  for (i in 0 until lines.size - 1) {
    if (isTableRowLine(lines[i]) && isTableSeparatorLine(lines[i + 1])) {
      return true
    }
  }
  return false
}

@Composable
fun AgroRichTextContent(
  raw: String,
  modifier: Modifier = Modifier,
) {
  val blocks = remember(raw) { parseExpertBlocks(raw) }
  Column(modifier = modifier) {
    blocks.forEachIndexed { idx, block ->
      if (idx > 0) {
        val spacing = when (block) {
          is ExpertBlock.HeadingBlock -> 10.dp
          is ExpertBlock.TableBlock -> 10.dp
          is ExpertBlock.BulletBlock -> 4.dp
          is ExpertBlock.TextBlock -> 7.dp
        }
        Spacer(Modifier.height(spacing))
      }
      when (block) {
        is ExpertBlock.HeadingBlock -> {
          val textStyle = when (block.level) {
            1 -> MaterialTheme.typography.titleMedium
            2 -> MaterialTheme.typography.titleSmall
            else -> MaterialTheme.typography.labelLarge
          }
          Text(
            text = stripMarkdownBold(block.text),
            style = textStyle,
            color = ForestGreen,
            fontWeight = FontWeight.Bold,
          )
        }
        is ExpertBlock.BulletBlock -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = block.bullet,
              style = MaterialTheme.typography.bodyMedium,
              color = ForestGreen,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(end = 6.dp),
            )
            Text(
              text = formatInlineBold(block.text),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
        is ExpertBlock.TextBlock -> {
          Text(
            text = formatInlineBold(block.text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        is ExpertBlock.TableBlock -> {
          StructuredMarkdownTable(table = block)
        }
      }
    }
  }
}

@Composable
private fun StructuredMarkdownTable(table: ExpertBlock.TableBlock) {
  val colWidths = remember(table) { computeColumnWidths(table) }
  val colAligns = remember(table) {
    table.headers.indices.map { idx -> inferColumnAlignment(table, idx) }
  }
  val hScroll = rememberScrollState()
  val borderColor = ForestGreen.copy(alpha = 0.22f)
  val cellDivider = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
  val zebraColor = SageContainer.copy(alpha = 0.30f)
  val summaryBg = SageContainer.copy(alpha = 0.85f)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = 1.dp,
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(hScroll),
      ) {
        Column {
          // Header Row
          Row(
            modifier = Modifier
              .height(IntrinsicSize.Min)
              .background(ForestGreen),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            table.headers.forEachIndexed { colIdx, header ->
              if (colIdx > 0) {
                Box(
                  modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.24f)),
                )
              }
              Box(
                modifier = Modifier
                  .width(colWidths[colIdx])
                  .padding(horizontal = 10.dp, vertical = 10.dp),
                contentAlignment = when (colAligns[colIdx]) {
                  TextAlign.End -> Alignment.CenterEnd
                  TextAlign.Center -> Alignment.Center
                  else -> Alignment.CenterStart
                },
              ) {
                Text(
                  text = stripMarkdownBold(header),
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  textAlign = colAligns[colIdx],
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          // Body Rows
          table.rows.forEachIndexed { rowIdx, row ->
            val highlightSummary = isSummaryRow(row)
            val rowBg = when {
              highlightSummary -> summaryBg
              rowIdx % 2 == 1 -> zebraColor
              else -> MaterialTheme.colorScheme.surface
            }
            HorizontalDivider(
              color = if (highlightSummary) ForestGreen.copy(alpha = 0.45f) else cellDivider,
              thickness = if (highlightSummary) 1.dp else 0.75.dp,
            )
            Row(
              modifier = Modifier
                .height(IntrinsicSize.Min)
                .background(rowBg),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              row.forEachIndexed { colIdx, cell ->
                if (colIdx > 0) {
                  Box(
                    modifier = Modifier
                      .width(1.dp)
                      .fillMaxHeight()
                      .background(cellDivider.copy(alpha = 0.6f)),
                  )
                }
                Box(
                  modifier = Modifier
                    .width(colWidths[colIdx])
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                  contentAlignment = when (colAligns[colIdx]) {
                    TextAlign.End -> Alignment.CenterEnd
                    TextAlign.Center -> Alignment.Center
                    else -> Alignment.CenterStart
                  },
                ) {
                  Text(
                    text = formatInlineBold(
                      raw = cell,
                      boldColor = if (highlightSummary) ForestGreen else MaterialTheme.colorScheme.onSurface,
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontWeight = if (highlightSummary) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (highlightSummary) ForestGreen else MaterialTheme.colorScheme.onSurface,
                    textAlign = colAligns[colIdx],
                  )
                }
              }
            }
          }
        }
      }

      if (hScroll.maxValue > 0) {
        HorizontalDivider(color = cellDivider.copy(alpha = 0.6f))
        Text(
          text = "↔ Faites glisser le tableau horizontalement pour voir toutes les colonnes",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .background(SageContainer.copy(alpha = 0.25f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
