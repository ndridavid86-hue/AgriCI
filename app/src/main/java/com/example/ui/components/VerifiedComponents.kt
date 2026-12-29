package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.data.model.VerificationPlan
import com.example.data.model.formatRemainingCountdown
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WaveBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun VerifiedShieldBadge(
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = ForestGreen.copy(alpha = 0.12f),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(0.8.dp, ForestGreen.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = if (compact) 6.dp else 9.dp,
        vertical = if (compact) 2.dp else 4.dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.VerifiedUser,
        contentDescription = "Membre vérifié",
        tint = ForestGreen,
        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
      )
      Text(
        text = "Vérifié",
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun VerifiedRedStarBadge(
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = TerracottaOrange.copy(alpha = 0.12f),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(0.8.dp, TerracottaOrange.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = if (compact) 6.dp else 8.dp,
        vertical = if (compact) 2.dp else 4.dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = "Compte vérifié",
        tint = TerracottaOrange,
        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
      )
      if (!compact) {
        Text(
          text = "Vérifié",
          style = MaterialTheme.typography.labelSmall,
          color = TerracottaOrange,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

fun formatVerificationExpiryLabel(
  expiresAtMillis: Long,
  nowMillis: Long = System.currentTimeMillis(),
): String {
  if (expiresAtMillis <= 0L) return "Membre vérifié actif"
  val dateFmt = SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE)
  val formattedDate = dateFmt.format(Date(expiresAtMillis))
  val countdown = formatRemainingCountdown(expiresAtMillis, nowMillis)
  return if (countdown == "Expiré") {
    "Expiré le $formattedDate"
  } else {
    "Expire dans $countdown ($formattedDate)"
  }
}

fun openWavePaymentLink(
  context: Context,
  url: String,
  clipboardFallback: (String) -> Unit = {},
) {
  val trimmed = url.trim()
  if (!trimmed.startsWith("https://pay.wave.com/")) {
    Toast.makeText(context, "Lien Wave invalide.", Toast.LENGTH_SHORT).show()
    return
  }
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed))
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    clipboardFallback(trimmed)
    Toast.makeText(
      context,
      "Impossible d'ouvrir Wave. Lien copié dans le presse-papiers.",
      Toast.LENGTH_LONG,
    ).show()
  }
}

fun openAdminVerificationWhatsapp(
  context: Context,
  userName: String = "",
  userEmail: String = "",
  planLabel: String = IvorianConstants.VERIFICATION_PRICE_DISPLAY,
  clipboardFallback: (String) -> Unit = {},
) {
  val intro = buildString {
    append("Bonjour, je viens d'effectuer le paiement Wave de 2 000 FCFA pour activer mon Compte Vérifié AgriCI (1 mois).")
    if (planLabel.isNotBlank() && planLabel != IvorianConstants.VERIFICATION_PRICE_DISPLAY) {
      append(" Formule : $planLabel.")
    }
    if (userName.isNotBlank() || userEmail.isNotBlank()) {
      append(" Compte : ")
      if (userName.isNotBlank()) append(userName.trim())
      if (userName.isNotBlank() && userEmail.isNotBlank()) append(" — ")
      if (userEmail.isNotBlank()) append(userEmail.trim())
      append(".")
    }
    append(" Voici ma capture du paiement Wave envoyée au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.")
  }
  val encoded = URLEncoder.encode(intro, "UTF-8")
  val intent = Intent(
    Intent.ACTION_VIEW,
    Uri.parse("https://wa.me/${IvorianConstants.WHATSAPP_PAYMENT_WA_ID}?text=$encoded"),
  )
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    clipboardFallback(IvorianConstants.WHATSAPP_PAYMENT_NUMBER)
    Toast.makeText(
      context,
      "WhatsApp introuvable. Numéro copié : ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
      Toast.LENGTH_LONG,
    ).show()
  }
}

@Composable
fun VerificationConditionsCard(
  userName: String = "",
  userEmail: String = "",
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.25f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SageContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Compte Membre Vérifié — 2 000 FCFA / mois",
            style = MaterialTheme.typography.titleSmall,
            color = ForestGreenDark,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Obligatoire pour accéder à tous les services (hors documents PDF à 500 FCFA)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = ApricotContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Seul service gratuit (tous profils) :",
            style = MaterialTheme.typography.labelMedium,
            color = TerracottaOrange,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "• Maximum ${IvorianConstants.MAX_FREE_PRODUCER_POSTS_PER_DAY} publications par jour\n• Maximum ${IvorianConstants.MAX_FREE_PRODUCER_COMMENTS_PER_DAY} commentaires par jour",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Surface(
        color = WaveBlue.copy(alpha = 0.08f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, WaveBlue.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Paiement Wave obligatoire (1 mois)",
            style = MaterialTheme.typography.labelLarge,
            color = WaveBlue,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = IvorianConstants.WAVE_VERIFICATION_MESSAGE,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_VERIFICATION) { copied ->
                  clipboard.setText(AnnotatedString(copied))
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = WaveBlue),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("verification_open_wave_button"),
            ) {
              Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Payer 2 000 F", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = {
                clipboard.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_VERIFICATION))
                Toast.makeText(context, "Lien Wave 2 000 F copié.", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, WaveBlue.copy(alpha = 0.6f)),
              modifier = Modifier
                .height(48.dp)
                .testTag("verification_copy_wave_link_button"),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = "Copier le lien Wave", tint = WaveBlue, modifier = Modifier.size(18.dp))
            }
          }
        }
      }

      Surface(
        color = WhatsAppGreenContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, WhatsAppGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Après le paiement : envoyez la capture au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
            style = MaterialTheme.typography.labelLarge,
            color = WhatsAppGreen,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Dès validation, un compte à rebours d'un mois (30 jours) démarre et l'option se désactive automatiquement à l'échéance.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Button(
            onClick = {
              openAdminVerificationWhatsapp(context, userName, userEmail) { copied ->
                clipboard.setText(AnnotatedString(copied))
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("verification_send_whatsapp_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Envoyer la capture (${IvorianConstants.WHATSAPP_ADMIN_SHORT})", fontWeight = FontWeight.Bold)
          }
        }
      }

      VerificationBulletRow(
        icon = Icons.Rounded.Schedule,
        tint = ForestGreen,
        text = "Durée : 1 mois (30 jours) avec compte à rebours en direct et désactivation automatique.",
      )
      VerificationBulletRow(
        icon = Icons.Rounded.Payments,
        tint = TerracottaOrange,
        text = "Documents PDF : 500 FCFA l'unité via le lien Wave dédié (hors abonnement).",
      )
    }
  }
}

@Composable
private fun VerificationBulletRow(
  icon: ImageVector,
  tint: Color,
  text: String,
) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(16.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifiedOnlyGateScreen(
  serviceName: String,
  serviceDescription: String,
  serviceIcon: ImageVector,
  userName: String = "",
  userEmail: String = "",
  previewContent: (@Composable () -> Unit)? = null,
  onBack: (() -> Unit)? = null,
) {
  if (onBack != null) {
    BackHandler(onBack = onBack)
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = if (onBack != null) {
      {
        TopAppBar(
          title = { Text(serviceName, style = MaterialTheme.typography.titleLarge) },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("verified_gate_back_button")) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )
      }
    } else {
      {}
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(ForestGreenDark, ForestGreen)))
            .padding(20.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
            }
            Text(
              text = "Service réservé aux membres vérifiés",
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = serviceDescription,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.9f),
              textAlign = TextAlign.Center,
            )
          }
        }

        if (previewContent != null) {
          previewContent()
        }

        VerificationConditionsCard(
          userName = userName,
          userEmail = userEmail,
        )
        Spacer(Modifier.height(24.dp))
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationInfoSheet(
  isVerified: Boolean,
  verifiedUntilMillis: Long,
  userName: String = "",
  userEmail: String = "",
  onExpired: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(isVerified, verifiedUntilMillis) {
    if (isVerified && verifiedUntilMillis > 0L) {
      while (true) {
        nowMillis = System.currentTimeMillis()
        if (nowMillis >= verifiedUntilMillis) {
          onExpired()
          break
        }
        delay(1000L)
      }
    }
  }

  val active = isVerified && (verifiedUntilMillis == 0L || verifiedUntilMillis > nowMillis)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (active) {
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Compte vérifié actif",
              tint = ForestGreen,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "Compte Membre Vérifié actif",
              style = MaterialTheme.typography.titleLarge,
              color = ForestGreenDark,
              fontWeight = FontWeight.Bold,
            )
            if (verifiedUntilMillis > 0L) {
              Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "Compte à rebours avant désactivation automatique",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = formatRemainingCountdown(verifiedUntilMillis, nowMillis),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("verification_live_countdown"),
                  )
                  Text(
                    text = formatVerificationExpiryLabel(verifiedUntilMillis, nowMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
            Text(
              text = "À la fin de la période d'un mois (30 jours), l'option Compte Vérifié est désactivée automatiquement.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("verification_sheet_close_button"),
        ) {
          Text("Fermer", fontWeight = FontWeight.Bold)
        }
      } else {
        Text(
          text = "Activer le Compte Vérifié",
          style = MaterialTheme.typography.headlineSmall,
          color = ForestGreenDark,
          fontWeight = FontWeight.Bold,
        )
        VerificationConditionsCard(
          userName = userName,
          userEmail = userEmail,
        )
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .height(48.dp)
            .testTag("verification_sheet_dismiss_button"),
        ) {
          Text("Fermer")
        }
      }
    }
  }
}

@Composable
fun AdminVerifyPlanDialog(
  memberName: String,
  onDismiss: () -> Unit,
  onConfirm: (VerificationPlan) -> Unit,
) {
  val mandatoryPlan = IvorianConstants.VERIFICATION_PLANS.first()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Activer Membre Vérifié",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Confirmez l'activation du compte vérifié pour $memberName après réception de la capture Wave (2 000 FCFA) au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.",
          style = MaterialTheme.typography.bodyMedium,
        )
        HorizontalDivider()
        Surface(
          color = SageContainer,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "Formule unique : ${mandatoryPlan.durationLabel} (${mandatoryPlan.priceLabel})",
              style = MaterialTheme.typography.titleSmall,
              color = ForestGreenDark,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Un compte à rebours de 30 jours démarre immédiatement avec désactivation automatique à l'expiration.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(mandatoryPlan) },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier
          .height(48.dp)
          .testTag("admin_verify_confirm_button"),
      ) {
        Text("Activer 1 mois (2 000 F)", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("Annuler")
      }
    },
  )
}
