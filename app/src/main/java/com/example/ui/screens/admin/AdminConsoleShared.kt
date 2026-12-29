package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.admin.AdminAccessPolicy
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatFcfaAdmin(amount: Long): String {
  val nf = NumberFormat.getIntegerInstance(Locale.FRENCH)
  return "${nf.format(amount)} FCFA"
}

fun formatDateShortAdmin(millis: Long?): String {
  if (millis == null || millis <= 0L) return "—"
  return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH).format(Date(millis))
}

@Composable
fun AdminKpiCard(
  label: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = accent,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun AdminStatusPill(text: String, fgColor: Color, bgColor: Color) {
  Surface(
    color = bgColor,
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, fgColor.copy(alpha = 0.25f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = fgColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun AdminConfirmDialog(
  title: String,
  message: String,
  confirmLabel: String = "Confirmer",
  isDestructive: Boolean = true,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = if (isDestructive) AlertRed else TerracottaOrange,
        )
        Spacer(Modifier.width(8.dp))
        Text(title, fontWeight = FontWeight.Bold, color = if (isDestructive) AlertRed else ForestGreen)
      }
    },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = if (isDestructive) AlertRed else ForestGreen),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("admin_confirm_dialog_button"),
      ) {
        Text(confirmLabel, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
        Text("Annuler")
      }
    },
  )
}

@Composable
fun AdminPaginationBar(
  currentPage: Int,
  totalPages: Int,
  totalItems: Int,
  onPageChange: (Int) -> Unit,
) {
  if (totalPages <= 1) return
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedButton(
      onClick = { onPageChange((currentPage - 1).coerceAtLeast(0)) },
      enabled = currentPage > 0,
      modifier = Modifier.heightIn(min = 48.dp),
    ) { Text("Précédent") }
    Text(
      text = "Page ${currentPage + 1} / $totalPages ($totalItems)",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedButton(
      onClick = { onPageChange((currentPage + 1).coerceAtMost(totalPages - 1)) },
      enabled = currentPage < totalPages - 1,
      modifier = Modifier.heightIn(min = 48.dp),
    ) { Text("Suivant") }
  }
}

@Composable
fun AdminDeniedScreen(onBack: () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.35f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp)
        .testTag("admin_access_denied_screen"),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(AlertRed.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Block, contentDescription = "Accès refusé", tint = AlertRed, modifier = Modifier.size(34.dp))
        }
        Text(
          text = "Accès refusé",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = AlertRed,
        )
        Text(
          text = AdminAccessPolicy.DENIED_MESSAGE,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Button(
          onClick = onBack,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("admin_denied_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Retour à l'accueil")
        }
      }
    }
  }
}

@Composable
fun AdminPasscodeUnlockScreen(
  errorText: String?,
  onVerify: (String) -> Unit,
  onBack: () -> Unit,
) {
  var code by remember { mutableStateOf("") }
  var showCode by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(SageContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Lock, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(28.dp))
        }
        Text(
          text = "Verrou Console Admin",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = ForestGreen,
        )
        Text(
          text = "Compte privé vérifié par Google. Aucune inscription publique n'est autorisée.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        OutlinedTextField(
          value = code,
          onValueChange = { code = it },
          label = { Text("Mot de passe secondaire") },
          singleLine = true,
          visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showCode = !showCode }) {
              Icon(
                if (showCode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (showCode) "Masquer" else "Afficher",
              )
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_unlock_passcode_input"),
        )
        if (!errorText.isNullOrBlank()) {
          Text(errorText, color = AlertRed, style = MaterialTheme.typography.bodySmall)
        }
        Button(
          onClick = { onVerify(code) },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("admin_unlock_submit_button"),
        ) { Text("Déverrouiller", fontWeight = FontWeight.Bold) }
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
          Text("Retour")
        }
      }
    }
  }
}
