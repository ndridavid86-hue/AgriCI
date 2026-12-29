package com.example.ui.screens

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.ui.components.openWavePaymentLink
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroGreenDark
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WaveBlue

object DavagroLinks {
  const val GUIDES_WHATSAPP_URL =
    "https://wa.me/2250153317298?text=Bonjour%20M.%20N%27dri%2C%20je%20viens%20de%20l%27application%20AgriCI%20et%20je%20souhaite%20voir%20tous%20les%20guides%20PDF%20de%20la%20boutique%20DAVAGRO."

  const val CONSULTING_WHATSAPP_URL =
    "https://wa.me/2250153317298?text=Bonjour%20M.%20N%27dri%2C%20je%20viens%20de%20l%27application%20AgriCI%20et%20je%20souhaite%20un%20accompagnement%20agronomique."

  const val BOOST_WHATSAPP_URL =
    "https://wa.me/2250153317298?text=Bonjour%2C%20je%20souhaite%20booster%20mon%20offre%20sur%20AgriCI."

  const val CATALOG_INQUIRY_WHATSAPP_URL =
    "https://wa.me/2250153317298?text=Bonjour%20M.%20N%27dri%2C%20je%20viens%20de%20l%27application%20AgriCI%20et%20je%20souhaite%20des%20informations%20sur%20vos%20guides%20et%20formations."

  fun manualInquiryWhatsappUrl(manualTitle: String): String {
    val message =
      "Bonjour M. N'dri, je viens de l'application AgriCI et je souhaite des informations sur « $manualTitle » (boutique DAVAGRO)."
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    return "https://wa.me/2250153317298?text=$encoded"
  }
}

fun openDavagroWhatsapp(context: Context, url: String) {
  val opened = runCatching {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  }.isSuccess
  if (!opened) {
    Toast.makeText(
      context,
      "Impossible d'ouvrir WhatsApp. Contactez le +225 01 53 31 72 98.",
      Toast.LENGTH_LONG,
    ).show()
  }
}

@Composable
fun DavagroResourcesEntryCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.2.dp, DavagroGreen.copy(alpha = 0.28f)),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .testTag("open_davagro_resources_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(DavagroGreenContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Agriculture,
          contentDescription = null,
          tint = DavagroGreen,
          modifier = Modifier.size(24.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Surface(
          color = DavagroOrangeContainer,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = "EXPERTISE TERRAIN • DEPUIS 2013",
            style = MaterialTheme.typography.labelSmall,
            color = DavagroOrange,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Ressources & Accompagnement DAVAGRO",
          style = MaterialTheme.typography.titleSmall,
          color = DavagroGreen,
          fontWeight = FontWeight.Bold,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "Guides PDF, suivi parcelle & visibilité vendeurs",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = "Ouvrir Ressources et Accompagnement DAVAGRO",
        tint = DavagroOrange,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

private data class DavagroGuidePreview(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
)

private data class DavagroServiceItem(
  val title: String,
  val icon: ImageVector,
)

private val DAVAGRO_GUIDES = listOf(
  DavagroGuidePreview(
    title = "Initiation & Formation à l'Agriculture Tropicale (106 pages)",
    subtitle = "Bases complètes pour démarrer et structurer votre exploitation",
    icon = Icons.AutoMirrored.Rounded.MenuBook,
  ),
  DavagroGuidePreview(
    title = "La Culture de la Tomate : Itinéraire technique, coût & rentabilité (54 pages)",
    subtitle = "Conduite culturale pas à pas, fertilisation et protection",
    icon = Icons.Rounded.LocalFlorist,
  ),
  DavagroGuidePreview(
    title = "Pack Gingembre (6 guides + plan d'affaires)",
    subtitle = "Ensemble documentaire complet du semis à la commercialisation",
    icon = Icons.Rounded.Inventory2,
  ),
  DavagroGuidePreview(
    title = "Pack Débutant Agriculture (5 guides)",
    subtitle = "L'essentiel pratique pour sécuriser vos premières campagnes",
    icon = Icons.Rounded.Description,
  ),
)

private val DAVAGRO_CONSULTING_SERVICES = listOf(
  DavagroServiceItem(
    title = "Diagnostic à distance (photos/vidéos)",
    icon = Icons.Rounded.PhotoCamera,
  ),
  DavagroServiceItem(
    title = "Visite de parcelle (Abidjan & intérieur)",
    icon = Icons.Rounded.DirectionsWalk,
  ),
  DavagroServiceItem(
    title = "Suivi mensuel & Business Plan",
    icon = Icons.Rounded.TrendingUp,
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DavagroResourcesScreen(
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  Scaffold(
    containerColor = WarmWhiteBg,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Ressources & Accompagnement DAVAGRO",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = DavagroGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("davagro_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Retour",
              tint = DavagroGreen,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = PureWhite,
        ),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(WarmWhiteBg),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 1. En-tête
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(
                Brush.linearGradient(
                  colors = listOf(DavagroGreenDark, DavagroGreen),
                ),
              )
              .padding(20.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  color = PureWhite.copy(alpha = 0.18f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Agriculture,
                      contentDescription = null,
                      tint = PureWhite,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "DAVAGRO • Expertise Terrain",
                      style = MaterialTheme.typography.labelMedium,
                      color = PureWhite,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              Text(
                text = "Besoin d'aller plus loin sur votre parcelle ?",
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
              )

              Text(
                text = "Documents agricoles à 500 FCFA l'unité via Wave, puis envoyez la capture au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}. Expertise DAVAGRO (depuis 2013) — N'dri Hadamo David, Technicien Supérieur Agricole.",
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.92f),
              )
            }
          }
        }

        // 2. Bloc « Guides Pratiques & Plans d'affaires (PDF) »
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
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
                    .background(DavagroOrangeContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = DavagroOrange,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Text(
                  text = "Guides Pratiques & Plans d'affaires (PDF)",
                  style = MaterialTheme.typography.titleMedium,
                  color = DavagroGreen,
                  fontWeight = FontWeight.Bold,
                )
              }

              val clipboardManager = LocalClipboardManager.current
              DAVAGRO_GUIDES.forEachIndexed { index, guide ->
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = DavagroGreenContainer.copy(alpha = 0.45f),
                  border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.12f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("davagro_guide_card_$index"),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(38.dp)
                          .clip(RoundedCornerShape(10.dp))
                          .background(PureWhite),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = guide.icon,
                          contentDescription = null,
                          tint = DavagroGreen,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = guide.title,
                          style = MaterialTheme.typography.titleSmall,
                          color = DavagroGreenDark,
                          fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                          text = "${guide.subtitle} • 500 FCFA l'unité",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Button(
                        onClick = {
                          openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_DOCUMENT) { link ->
                            clipboardManager.setText(AnnotatedString(link))
                            Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                          }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                          containerColor = WaveBlue,
                          contentColor = PureWhite,
                        ),
                        modifier = Modifier
                          .weight(1.3f)
                          .heightIn(min = 48.dp)
                          .testTag("davagro_guide_wave_$index"),
                      ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Payer 500 F Wave", maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      OutlinedButton(
                        onClick = {
                          clipboardManager.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_DOCUMENT))
                          Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("davagro_guide_copy_$index"),
                      ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copier", maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                }
              }

              Spacer(Modifier.height(2.dp))
              Button(
                onClick = { openDavagroWhatsapp(context, DavagroLinks.GUIDES_WHATSAPP_URL) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = DavagroOrange,
                  contentColor = PureWhite,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 50.dp)
                  .testTag("davagro_guides_whatsapp_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Envoyer ma capture WhatsApp (${IvorianConstants.WHATSAPP_ADMIN_SHORT})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        // 3. Bloc « Consulting Agronomique Terrain »
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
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
                    .background(DavagroGreenContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = DavagroGreen,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Text(
                  text = "Consulting Agronomique Terrain",
                  style = MaterialTheme.typography.titleMedium,
                  color = DavagroGreen,
                  fontWeight = FontWeight.Bold,
                )
              }

              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DAVAGRO_CONSULTING_SERVICES.forEach { service ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(WarmWhiteBg)
                      .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = DavagroGreen,
                      modifier = Modifier.size(20.dp),
                    )
                    Text(
                      text = service.title,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.Medium,
                      modifier = Modifier.weight(1f),
                    )
                    Icon(
                      imageVector = service.icon,
                      contentDescription = null,
                      tint = DavagroGreen.copy(alpha = 0.7f),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }

              Spacer(Modifier.height(2.dp))
              Button(
                onClick = { openDavagroWhatsapp(context, DavagroLinks.CONSULTING_WHATSAPP_URL) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = DavagroGreen,
                  contentColor = PureWhite,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 50.dp)
                  .testTag("davagro_consulting_whatsapp_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SupportAgent,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Demander un accompagnement sur WhatsApp",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        // 4. Bloc « Visibilité pour Vendeurs & Fournisseurs »
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, DavagroOrange.copy(alpha = 0.3f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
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
                    .background(DavagroOrangeContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = DavagroOrange,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Text(
                  text = "Visibilité pour Vendeurs & Fournisseurs",
                  style = MaterialTheme.typography.titleMedium,
                  color = DavagroGreen,
                  fontWeight = FontWeight.Bold,
                )
              }

              Text(
                text = "Vendez-vous des semences, engrais, produits phyto ou du matériel agricole ? Mettez votre offre en avant auprès des producteurs actifs d'AgriCI.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              OutlinedButton(
                onClick = { openDavagroWhatsapp(context, DavagroLinks.BOOST_WHATSAPP_URL) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, DavagroOrange),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = DavagroOrange,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 50.dp)
                  .testTag("davagro_boost_whatsapp_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.TrendingUp,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Booster mon annonce / Devenir partenaire",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        // Payment instruction note
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = DavagroGreenContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            val clipboardManager = LocalClipboardManager.current
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Pour tout paiement dans l'application : cliquez sur le lien Wave, insérez le montant puis envoyez la capture du dépôt par WhatsApp au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.",
                style = MaterialTheme.typography.bodySmall,
                color = DavagroGreenDark,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_BASE) { link ->
                      clipboardManager.setText(AnnotatedString(link))
                      Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = WaveBlue, contentColor = PureWhite),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp)
                    .testTag("davagro_footer_wave_button"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Ouvrir Wave", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_BASE))
                    Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("davagro_footer_copy_wave_button"),
                ) {
                  Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Copier lien", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
          Spacer(Modifier.height(16.dp))
        }
      }
    }
  }
}
