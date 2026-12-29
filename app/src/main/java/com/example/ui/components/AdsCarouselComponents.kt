package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IvorianConstants
import com.example.data.model.SponsoredAd
import com.example.data.model.formatFcfa
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OnApricotContainer
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import kotlin.math.ceil
import kotlin.math.roundToInt

fun formatAdRemainingLabel(expiresAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
  val remainingMs = expiresAtMillis - nowMillis
  if (remainingMs <= 0L) return "Expirée"
  val totalHours = remainingMs / 3_600_000L
  return when {
    totalHours >= 48L -> "${ceil(remainingMs / 86_400_000.0).toInt()} j restants"
    totalHours >= 24L -> "1 j restant"
    totalHours >= 1L -> "${totalHours} h restantes"
    else -> "< 1 h restante"
  }
}

/**
 * Fixed (non-scrolling vertically) advertising strip that continuously scrolls
 * horizontally from LEFT to RIGHT so sponsored articles remain permanently visible.
 */
@Composable
fun SponsoredAdsCarouselSection(
  ads: List<SponsoredAd>,
  isAdmin: Boolean,
  onOpenAdvertiseInfo: () -> Unit,
  onAdminAddAd: () -> Unit,
  onPhotoClick: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var isPaused by remember { mutableStateOf(false) }
  var selectedAd by remember { mutableStateOf<SponsoredAd?>(null) }
  val density = LocalDensity.current

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("feed_ads_section"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp),
    ) {
      // Compact pinned header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Campaign,
            contentDescription = null,
            tint = TerracottaOrange,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.ads_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { isPaused = !isPaused },
            modifier = Modifier.testTag("ads_pause_toggle"),
          ) {
            Icon(
              imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
              contentDescription = if (isPaused) "Reprendre le défilement" else "Mettre en pause",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          if (isAdmin) {
            IconButton(
              onClick = onAdminAddAd,
              modifier = Modifier.testTag("ads_admin_quick_add"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.ads_admin_add),
                tint = ForestGreen,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          TextButton(
            onClick = onOpenAdvertiseInfo,
            modifier = Modifier
              .height(48.dp)
              .testTag("ads_open_info_button"),
          ) {
            Text(
              text = stringResource(R.string.ads_cta_advertise),
              color = TerracottaOrange,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }

      // Smooth continuous LEFT -> RIGHT horizontal marquee ribbon
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (ads.isEmpty()) 68.dp else 86.dp)
          .clipToBounds()
          .testTag("ads_marquee_track"),
      ) {
        val cardWidthDp = if (ads.isEmpty()) 300.dp else 248.dp
        val gapDp = 12.dp
        val itemPitchPx = with(density) { (cardWidthDp + gapDp).toPx() }
        val containerWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)

        val baseCount = if (ads.isEmpty()) 1 else ads.size
        // Guarantee enough copies to completely cover the screen width during wrap-around.
        val minCopiesForScreen = ceil(containerWidthPx / (itemPitchPx * baseCount)).toInt().coerceAtLeast(1) + 1
        val loopWidthPx = itemPitchPx * baseCount

        var scrollOffsetPx by remember(baseCount) { mutableFloatStateOf(0f) }

        LaunchedEffect(isPaused, selectedAd != null, loopWidthPx) {
          if (isPaused || selectedAd != null) return@LaunchedEffect
          var lastNanos = 0L
          val speedPxPerSec = with(density) { 46.dp.toPx() }
          while (true) {
            withFrameNanos { now ->
              if (lastNanos != 0L) {
                val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                // Positive progression moves every card smoothly from LEFT -> RIGHT.
                scrollOffsetPx = (scrollOffsetPx + speedPxPerSec * dtSec) % loopWidthPx
              }
              lastNanos = now
            }
          }
        }

        val totalSlots = baseCount * minCopiesForScreen
        for (slot in 0 until totalSlots) {
          // Place items starting off-screen to the left and gliding rightward continuously.
          val rawX = (slot * itemPitchPx) + scrollOffsetPx - loopWidthPx
          val wrappedX = if (rawX > containerWidthPx) {
            rawX - totalSlots * itemPitchPx
          } else {
            rawX
          }
          if (wrappedX > containerWidthPx || wrappedX + itemPitchPx < 0f) continue

          if (ads.isEmpty()) {
            PromoBannerMarqueeCard(
              onClick = onOpenAdvertiseInfo,
              modifier = Modifier
                .offset { IntOffset(wrappedX.roundToInt(), 0) }
                .width(cardWidthDp)
                .height(68.dp)
                .padding(vertical = 2.dp),
            )
          } else {
            val ad = ads[slot % ads.size]
            CompactSponsoredAdCard(
              ad = ad,
              onClick = { selectedAd = ad },
              modifier = Modifier
                .offset { IntOffset(wrappedX.roundToInt(), 0) }
                .width(cardWidthDp)
                .height(84.dp)
                .padding(vertical = 2.dp),
            )
          }
        }
      }
    }
  }

  val activeDetail = selectedAd
  if (activeDetail != null) {
    SponsoredAdDetailSheet(
      ad = activeDetail,
      onPhotoClick = onPhotoClick,
      onDismiss = { selectedAd = null },
    )
  }
}

@Composable
private fun PromoBannerMarqueeCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.45f)),
    modifier = modifier.testTag("ads_empty_banner"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Brush.horizontalGradient(listOf(ForestGreenDark, ForestGreen)))
        .padding(horizontal = 12.dp, vertical = 8.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(color = StarGold, shape = RoundedCornerShape(8.dp)) {
          Text(
            text = "1j•7j•30j",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF2B2200),
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Annoncez vos articles ici",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "WhatsApp admin : ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFA7F3D0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun CompactSponsoredAdCard(
  ad: SponsoredAd,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.1.dp, TerracottaOrange.copy(alpha = 0.5f)),
    shadowElevation = 1.dp,
    modifier = modifier.testTag("sponsored_ad_card_${ad.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(SageContainer),
        contentAlignment = Alignment.Center,
      ) {
        if (ad.photoData.isNotBlank()) {
          PlanteurPhoto(
            source = ad.photoData,
            contentDescription = ad.title,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(28.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            color = TerracottaOrange,
            shape = RoundedCornerShape(5.dp),
          ) {
            Text(
              text = "PUB • ${ad.durationDays}j",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            )
          }
          Text(
            text = formatAdRemainingLabel(ad.expiresAtMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = ad.title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (ad.priceFcfa > 0L) {
            Text(
              text = formatFcfa(ad.priceFcfa.toInt()),
              style = MaterialTheme.typography.labelMedium,
              color = TerracottaOrange,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
            )
          }
          Text(
            text = ad.sellerName,
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (ad.whatsappNumber.isNotBlank()) {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = "Contacter par WhatsApp ou appel",
              tint = WhatsAppGreen,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SponsoredAdDetailSheet(
  ad: SponsoredAd,
  onPhotoClick: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val missingWaFormat = stringResource(R.string.post_whatsapp_missing_app)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(color = TerracottaOrange, shape = RoundedCornerShape(8.dp)) {
          Text(
            text = "${stringResource(R.string.ads_badge_sponsored)} • ${ad.durationDays} j",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text(
            text = formatAdRemainingLabel(ad.expiresAtMillis),
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
            fontWeight = FontWeight.SemiBold,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Fermer")
          }
        }
      }

      if (ad.photoData.isNotBlank()) {
        PlanteurPhoto(
          source = ad.photoData,
          contentDescription = ad.title,
          modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onPhotoClick(ad.photoData) },
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Text(
          text = ad.title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
        if (ad.priceFcfa > 0L) {
          Spacer(Modifier.width(8.dp))
          Text(
            text = formatFcfa(ad.priceFcfa.toInt()),
            style = MaterialTheme.typography.titleMedium,
            color = TerracottaOrange,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      Text(
        text = ad.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CategoryBadge(label = ad.cropTag, backgroundColor = SageContainer, contentColor = ForestGreen)
        Text(
          text = ad.sellerName,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
        )
        if (ad.location.isNotBlank()) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
          Text(
            text = ad.location,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (ad.whatsappNumber.isNotBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Contact vendeur : ${ad.whatsappNumber}",
          style = MaterialTheme.typography.labelLarge,
          color = ForestGreen,
          fontWeight = FontWeight.SemiBold,
        )
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              val rawDigits = ad.whatsappNumber.filter { it.isDigit() }
              val waDigits = if (rawDigits.length == 10) "225$rawDigits" else rawDigits
              val msg = URLEncoder.encode(
                "Bonjour ${ad.sellerName}, je vous écris au sujet de votre publicité sur AgriCI : ${ad.title}.",
                "UTF-8",
              )
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waDigits?text=$msg"))
              try {
                context.startActivity(intent)
              } catch (_: ActivityNotFoundException) {
                clipboard.setText(AnnotatedString(ad.whatsappNumber))
                Toast.makeText(
                  context,
                  String.format(missingWaFormat, ad.whatsappNumber),
                  Toast.LENGTH_LONG,
                ).show()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("ad_detail_whatsapp_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Chat,
              contentDescription = "Écrire sur WhatsApp",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Écrire sur WhatsApp",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }

          Button(
            onClick = {
              val cleaned = ad.whatsappNumber.filter { it.isDigit() || it == '+' }
              val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
              try {
                context.startActivity(dialIntent)
              } catch (_: ActivityNotFoundException) {
                clipboard.setText(AnnotatedString(ad.whatsappNumber))
                Toast.makeText(
                  context,
                  "Numéro copié : ${ad.whatsappNumber}",
                  Toast.LENGTH_LONG,
                ).show()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("ad_detail_call_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = "Appel téléphonique",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Appel téléphonique direct",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvertiseInfoSheet(
  onDismiss: () -> Unit,
  onCopied: () -> Unit = {},
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedDuration by remember { mutableIntStateOf(7) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Campaign, contentDescription = null, tint = TerracottaOrange)
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.ads_info_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Fermer")
        }
      }

      Text(
        text = stringResource(R.string.ads_info_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Text(
        text = stringResource(R.string.ads_duration_label),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IvorianConstants.AD_DURATION_OPTIONS.forEach { days ->
          val selected = selectedDuration == days
          Surface(
            onClick = { selectedDuration = days },
            color = if (selected) TerracottaOrange else ApricotContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
              1.2.dp,
              if (selected) TerracottaOrange else TerracottaOrange.copy(alpha = 0.35f),
            ),
            modifier = Modifier
              .weight(1f)
              .height(54.dp)
              .testTag("ads_info_duration_$days"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = when (days) {
                  1 -> stringResource(R.string.ads_duration_1)
                  7 -> stringResource(R.string.ads_duration_7)
                  else -> stringResource(R.string.ads_duration_30)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else OnApricotContainer,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Button(
        onClick = {
          val label = if (selectedDuration == 1) "1 jour" else "$selectedDuration jours"
          val msg = URLEncoder.encode(
            "Bonjour Administrateur AgriCI, je souhaite faire la publicité de mon article pendant $label. Pouvez-vous m'indiquer les modalités de paiement ?",
            "UTF-8",
          )
          val waIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/${IvorianConstants.WHATSAPP_PAYMENT_WA_ID}?text=$msg"),
          )
          try {
            context.startActivity(waIntent)
          } catch (_: ActivityNotFoundException) {
            clipboard.setText(AnnotatedString(IvorianConstants.WHATSAPP_ADMIN_SHORT))
            Toast.makeText(
              context,
              "WhatsApp non installé. Numéro copié : ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
              Toast.LENGTH_LONG,
            ).show()
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("ads_info_whatsapp_admin_button"),
      ) {
        Icon(Icons.Rounded.Phone, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.ads_info_wa_button),
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }

      OutlinedButton(
        onClick = {
          clipboard.setText(AnnotatedString(IvorianConstants.WHATSAPP_ADMIN_SHORT))
          onCopied()
          Toast.makeText(
            context,
            "Numéro copié : ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
            Toast.LENGTH_SHORT,
          ).show()
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("ads_info_copy_button"),
      ) {
        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("${stringResource(R.string.ads_info_copy_number)} (${IvorianConstants.WHATSAPP_ADMIN_SHORT})")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdEditorSheet(
  existingAd: SponsoredAd? = null,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    description: String,
    priceFcfa: Long,
    sellerName: String,
    location: String,
    whatsappNumber: String,
    photoData: String,
    cropTag: String,
    durationDays: Int,
    active: Boolean,
    restartTimer: Boolean,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember(existingAd?.id) { mutableStateOf(existingAd?.title.orEmpty()) }
  var description by remember(existingAd?.id) { mutableStateOf(existingAd?.description.orEmpty()) }
  var priceText by remember(existingAd?.id) {
    mutableStateOf(if ((existingAd?.priceFcfa ?: 0L) > 0L) existingAd!!.priceFcfa.toString() else "")
  }
  var sellerName by remember(existingAd?.id) { mutableStateOf(existingAd?.sellerName.orEmpty()) }
  var location by remember(existingAd?.id) { mutableStateOf(existingAd?.location.orEmpty()) }
  var whatsapp by remember(existingAd?.id) { mutableStateOf(existingAd?.whatsappNumber.orEmpty()) }
  var photoData by remember(existingAd?.id) { mutableStateOf(existingAd?.photoData.orEmpty()) }
  var cropTag by remember(existingAd?.id) { mutableStateOf(existingAd?.cropTag?.ifBlank { "Général" } ?: "Général") }
  var durationDays by remember(existingAd?.id) { mutableIntStateOf((existingAd?.durationDays?.toInt() ?: 1).takeIf { it in IvorianConstants.AD_DURATION_OPTIONS } ?: 1) }
  var active by remember(existingAd?.id) { mutableStateOf(existingAd?.active ?: true) }
  var restartTimer by remember(existingAd?.id) { mutableStateOf(existingAd == null) }
  var isCompressing by remember { mutableStateOf(false) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      isCompressing = true
      scope.launch {
        val compressed = withContext(Dispatchers.IO) {
          val attempt1 = compressImageToDataUri(context, uri, maxDimension = 640, jpegQuality = 65)
          if (attempt1 != null && attempt1.length <= 155_000) {
            attempt1
          } else {
            compressImageToDataUri(context, uri, maxDimension = 480, jpegQuality = 50)
          }
        }
        isCompressing = false
        if (compressed != null && compressed.length <= 155_000) {
          photoData = compressed
        } else {
          Toast.makeText(context, "Image trop lourde ou impossible à charger.", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  val canSubmit = title.trim().length >= 2 &&
    description.trim().length >= 2 &&
    sellerName.trim().length >= 2 &&
    !isBusy && !isCompressing

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = if (existingAd == null) "Nouvelle publicité (Admin)" else "Modifier / Renouveler la publicité",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Surface(
        onClick = {
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        color = SageContainer,
        modifier = Modifier
          .fillMaxWidth()
          .height(130.dp)
          .testTag("admin_ad_photo_picker"),
      ) {
        if (photoData.isNotBlank()) {
          Box(modifier = Modifier.fillMaxSize()) {
            PlanteurPhoto(
              source = photoData,
              contentDescription = "Aperçu de la publicité",
              modifier = Modifier.fillMaxSize(),
            )
            IconButton(
              onClick = { photoData = "" },
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .background(Color.Black.copy(alpha = 0.55f), CircleShape),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "Retirer l'image", tint = Color.White)
            }
          }
        } else {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            if (isCompressing) {
              CircularProgressIndicator(color = ForestGreen, modifier = Modifier.size(24.dp))
            } else {
              Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(30.dp))
              Spacer(Modifier.height(4.dp))
              Text("Ajouter une photo de l'article", color = ForestGreen, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { if (it.length <= 100) title = it },
        label = { Text("Nom de l'article *") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_ad_title_input"),
      )
      OutlinedTextField(
        value = description,
        onValueChange = { if (it.length <= 400) description = it },
        label = { Text("Description courte *") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_ad_desc_input"),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = priceText,
          onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(9) },
          label = { Text("Prix (FCFA)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("admin_ad_price_input"),
        )
        OutlinedTextField(
          value = sellerName,
          onValueChange = { if (it.length <= 80) sellerName = it },
          label = { Text("Vendeur *") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("admin_ad_seller_input"),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = location,
          onValueChange = { if (it.length <= 100) location = it },
          label = { Text("Lieu") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("admin_ad_location_input"),
        )
        OutlinedTextField(
          value = whatsapp,
          onValueChange = { if (it.length <= 24) whatsapp = it },
          label = { Text("WhatsApp vendeur") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("admin_ad_whatsapp_input"),
        )
      }

      Text("Catégorie / Culture", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val options = listOf("Général", "Matériel", "Terre", "Semences", "Intrants") + IvorianConstants.CROP_OPTIONS
        items(options) { tag ->
          FilterChip(
            selected = cropTag == tag,
            onClick = { cropTag = tag },
            label = { Text(tag, maxLines = 1) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
          )
        }
      }

      Text(stringResource(R.string.ads_duration_label), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IvorianConstants.AD_DURATION_OPTIONS.forEach { days ->
          FilterChip(
            selected = durationDays == days,
            onClick = { durationDays = days },
            label = { Text(if (days == 1) "1 jour" else "$days jours") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TerracottaOrange,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.testTag("admin_ad_duration_$days"),
          )
        }
      }

      if (existingAd != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Publicité active", style = MaterialTheme.typography.bodyMedium)
          Switch(
            checked = active,
            onCheckedChange = { active = it },
            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Redémarrer le compteur à partir d'aujourd'hui", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
          Switch(
            checked = restartTimer,
            onCheckedChange = { restartTimer = it },
            colors = SwitchDefaults.colors(checkedTrackColor = TerracottaOrange),
          )
        }
      }

      Spacer(Modifier.height(4.dp))
      Button(
        onClick = {
          onSave(
            title.trim(),
            description.trim(),
            priceText.toLongOrNull() ?: 0L,
            sellerName.trim(),
            location.trim(),
            whatsapp.trim(),
            photoData,
            cropTag,
            durationDays,
            active,
            restartTimer,
          )
        },
        enabled = canSubmit,
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("admin_ad_save_button"),
      ) {
        Text(
          text = if (existingAd == null) "Publier la publicité ($durationDays j)" else "Enregistrer les modifications",
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
