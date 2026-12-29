package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.data.model.VerificationLimitReason
import com.example.data.model.buildVerificationWhatsappUrl
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WaveBlue

fun openVerificationWhatsApp(
  context: Context,
  fullName: String,
  role: String,
  email: String,
  city: String,
) {
  val url = buildVerificationWhatsappUrl(
    fullName = fullName,
    role = role,
    email = email,
    city = city,
  )
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(
      context,
      "Impossible d'ouvrir WhatsApp. Contactez le +225 01 53 31 72 98.",
      Toast.LENGTH_LONG,
    ).show()
  }
}

@Composable
fun VerificationRequiredModal(
  reason: VerificationLimitReason,
  fullName: String,
  role: String,
  email: String,
  city: String,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val bodyText = when (reason) {
    VerificationLimitReason.AI_DIAGNOSTIC ->
      "Vous avez utilisé vos 2 diagnostics gratuits du jour. Pour éviter les abus et garantir un accompagnement de qualité, l'accès illimité à l'Assistant IA est réservé aux profils vérifiés."
    VerificationLimitReason.MARKETPLACE_B2B ->
      "Vous avez atteint la limite de 2 annonces actives. Pour lutter contre les faux comptes et sécuriser les échanges bord-champ en Côte d'Ivoire, la publication illimitée est réservée aux profils vérifiés."
    VerificationLimitReason.WEATHER_FORECAST ->
      "Les prévisions détaillées à 7 jours et les alertes d'intervention sont réservées aux profils vérifiés."
    VerificationLimitReason.PROFILE_REQUEST ->
      "Faites vérifier votre profil manuellement par notre équipe afin de renforcer la confiance auprès des autres acteurs agricoles sur AgriIvoire."
  }

  val benefits = listOf(
    "Badge « Vérifié » visible sur votre profil et vos annonces",
    "Diagnostics IA et annonces B2B illimités",
    "Météo agricole complète et mise en avant sur la plateforme",
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    shape = RoundedCornerShape(24.dp),
    modifier = Modifier.testTag("verification_required_modal"),
    icon = {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(DavagroGreenContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.VerifiedUser,
          contentDescription = "Bouclier de vérification AgriIvoire",
          tint = DavagroGreen,
          modifier = Modifier.size(36.dp),
        )
      }
    },
    title = {
      Text(
        text = if (reason == VerificationLimitReason.PROFILE_REQUEST) {
          "Demander le badge Vérifié"
        } else {
          "Limite atteinte — Vérifiez votre profil"
        },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = InkCharcoal,
        textAlign = TextAlign.Center,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = bodyText,
          style = MaterialTheme.typography.bodyMedium,
          color = InkMuted,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = DavagroOrangeContainer.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, DavagroOrange.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            benefits.forEach { benefit ->
              Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = DavagroGreen,
                  modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = benefit,
                  style = MaterialTheme.typography.bodySmall,
                  color = InkCharcoal,
                  fontWeight = FontWeight.Medium,
                )
              }
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = WaveBlue.copy(alpha = 0.09f),
          border = BorderStroke(1.dp, WaveBlue.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Paiement Wave (${IvorianConstants.VERIFICATION_PRICE_DISPLAY})",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = WaveBlue,
            )
            Text(
              text = "Cliquez sur le lien Wave, insérez le montant puis envoyez la capture du dépôt par WhatsApp au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}. Compte à rebours automatique après validation admin.",
              style = MaterialTheme.typography.bodySmall,
              color = InkCharcoal,
            )
          }
        }
      }
    },
    confirmButton = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_VERIFICATION) { fallback ->
              clipboard.setText(AnnotatedString(fallback))
              Toast.makeText(context, "Lien Wave copié : $fallback", Toast.LENGTH_LONG).show()
            }
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = WaveBlue,
            contentColor = PureWhite,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("verification_modal_wave_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Payer avec Wave (${IvorianConstants.VERIFICATION_PRICE_FCFA} FCFA)",
            fontWeight = FontWeight.SemiBold,
          )
        }
        OutlinedButton(
          onClick = {
            clipboard.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_BASE))
            Toast.makeText(context, "Lien Wave copié : ${IvorianConstants.WAVE_PAY_LINK_BASE}", Toast.LENGTH_SHORT).show()
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, WaveBlue.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("verification_modal_copy_wave_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = WaveBlue,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Copier le lien Wave",
            color = WaveBlue,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Button(
          onClick = {
            openVerificationWhatsApp(
              context = context,
              fullName = fullName,
              role = role,
              email = email,
              city = city,
            )
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = DavagroGreen,
            contentColor = PureWhite,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("verification_modal_whatsapp_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Envoyer la capture sur WhatsApp (${IvorianConstants.WHATSAPP_ADMIN_SHORT})",
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
          )
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("verification_modal_dismiss_button"),
        ) {
          Text(
            text = "Revenir plus tard",
            color = InkMuted,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    },
  )
}
