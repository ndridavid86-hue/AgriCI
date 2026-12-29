package com.example.ui.screens.farm.spaces

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.normalizeWhatsappNumber
import com.example.farm.CropFamily
import com.example.ui.components.VerificationInfoSheet
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpaceTopBar(
  title: String,
  subtitle: String,
  containerColor: Color,
  onBack: () -> Unit,
  actions: @Composable () -> Unit = {},
) {
  TopAppBar(
    title = {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.85f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    navigationIcon = {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("space_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Retour",
          tint = Color.White,
        )
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor),
  )
}

@Composable
internal fun CropFamilySelectorRow(
  selectedFamily: CropFamily,
  onSelect: (CropFamily) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(CropFamily.entries) { family ->
      val active = family == selectedFamily
      FilterChip(
        selected = active,
        onClick = { onSelect(family) },
        label = {
          Text(
            text = family.shortLabel,
            maxLines = 1,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = when (family) {
            CropFamily.RENTE_EXPORT -> ForestGreenDark
            CropFamily.VIVRIERE_CEREALE -> TerracottaOrange
            CropFamily.MARAICHERE_PERISSABLE -> Color(0xFFC62828)
          },
          selectedLabelColor = Color.White,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("crop_family_chip_${family.key}"),
      )
    }
  }
}

@Composable
internal fun CropFamilyBadge(
  family: CropFamily,
  showLogisticsHint: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val (bg, fg) = when (family) {
    CropFamily.RENTE_EXPORT -> SageContainer to ForestGreenDark
    CropFamily.VIVRIERE_CEREALE -> ApricotContainer to TerracottaDark
    CropFamily.MARAICHERE_PERISSABLE -> AlertRedContainer to AlertRed
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(0.8.dp, fg.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.LocalShipping,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = if (showLogisticsHint) "${family.shortLabel} • ${family.logisticsLabel}" else family.shortLabel,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun VerifiedStatusPill(
  label: String = "",
  verified: Boolean,
) {
  val bg = if (verified) ForestGreen.copy(alpha = 0.12f) else AlertRedContainer
  val fg = if (verified) ForestGreen else AlertRed
  val text = label.ifBlank { if (verified) "Vérifié" else "Vérification requise" }
  Surface(
    color = bg,
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(0.8.dp, fg.copy(alpha = 0.35f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
internal fun VerifiedPerkBanner(
  badgeLabel: String,
  title: String,
  description: String,
  buttonLabel: String = "",
  onUnlock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = AlertRedContainer,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (badgeLabel.isNotBlank()) {
        Text(
          text = badgeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = AlertRed,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      androidx.compose.material3.Button(
        onClick = onUnlock,
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        Text(
          text = buttonLabel.ifBlank { "Activer Vérifié (2 000 F / mois)" },
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
internal fun QuotaStatusBanner(
  used: Int,
  max: Int,
  unitLabel: String,
  badgeLabel: String,
  onUnlock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val reached = used >= max
  val bg = if (reached) AlertRedContainer else Color(0xFFFFF4E6)
  val fg = if (reached) AlertRed else Color(0xFFD96426)
  Surface(
    onClick = onUnlock,
    color = bg,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = badgeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = fg,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "$used / $max $unitLabel",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = "Vérifié (2 000 F)",
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
internal fun SpaceVerificationSheetHost(
  visible: Boolean,
  userName: String,
  userEmail: String,
  isVerified: Boolean,
  verifiedUntilMillis: Long = 0L,
  onDismiss: () -> Unit,
) {
  if (visible) {
    com.example.ui.components.VerificationInfoSheet(
      isVerified = isVerified,
      verifiedUntilMillis = verifiedUntilMillis,
      userName = userName,
      userEmail = userEmail,
      onDismiss = onDismiss,
    )
  }
}

@Composable
internal fun QrMatrixCanvas(
  code: String,
  sizeDp: Dp = 148.dp,
  darkColor: Color = Color(0xFF142A1B),
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, darkColor.copy(alpha = 0.2f)),
    modifier = modifier.size(sizeDp),
  ) {
    Canvas(modifier = Modifier.padding(10.dp)) {
      val grid = 15
      val cell = size.width / grid
      fun drawFinder(ox: Int, oy: Int) {
        for (x in 0 until 5) {
          for (y in 0 until 5) {
            val border = x == 0 || y == 0 || x == 4 || y == 4
            val center = x == 2 && y == 2
            if (border || center) {
              drawRect(
                color = darkColor,
                topLeft = Offset((ox + x) * cell, (oy + y) * cell),
                size = Size(cell, cell),
              )
            }
          }
        }
      }
      drawFinder(0, 0)
      drawFinder(grid - 5, 0)
      drawFinder(0, grid - 5)
      val seedBytes = code.ifBlank { "AGCI" }.encodeToByteArray()
      for (x in 0 until grid) {
        for (y in 0 until grid) {
          val inFinder = (x < 6 && y < 6) || (x >= grid - 6 && y < 6) || (x < 6 && y >= grid - 6)
          if (inFinder) continue
          val idx = (x * 7 + y * 13) % seedBytes.size
          val bit = ((seedBytes[idx].toInt() + x * 3 + y * 5) and 1) == 1
          if (bit) {
            drawRect(
              color = darkColor,
              topLeft = Offset(x * cell, y * cell),
              size = Size(cell, cell),
            )
          }
        }
      }
    }
  }
}

internal fun QrCodeLabelRow(code: String): String = code.ifBlank { "Code non généré" }

internal fun openWhatsAppDirect(context: Context, phone: String, message: String) {
  val digits = normalizeWhatsappNumber(phone.ifBlank { "2250153317298" }).filter { it.isDigit() }
  val encoded = runCatching { URLEncoder.encode(message, "UTF-8") }.getOrDefault("")
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$encoded"))
  runCatching {
    context.startActivity(intent)
  }.onFailure {
    Toast.makeText(context, "Impossible d'ouvrir WhatsApp sur cet appareil.", Toast.LENGTH_SHORT).show()
  }
}

internal fun sharePlainText(context: Context, title: String, content: String) {
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, title)
    putExtra(Intent.EXTRA_TEXT, content)
  }
  runCatching {
    context.startActivity(Intent.createChooser(intent, title))
  }.onFailure {
    Toast.makeText(context, "Partage indisponible.", Toast.LENGTH_SHORT).show()
  }
}
