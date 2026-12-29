package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.google.firebase.Timestamp
import java.util.concurrent.TimeUnit

fun resolveBundledImage(key: String?): Int? = when (key) {
  "img_hero_farm" -> R.drawable.img_hero_farm
  "img_guide_cacao" -> R.drawable.img_guide_cacao
  "img_guide_anacarde" -> R.drawable.img_guide_anacarde
  "img_maraichage_field" -> R.drawable.img_maraichage_field
  else -> null
}

@Composable
fun PlanteurImage(
  imageKey: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val bundledRes = resolveBundledImage(imageKey)
  when {
    bundledRes != null -> {
      Image(
        painter = painterResource(id = bundledRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
      )
    }
    !imageKey.isNullOrBlank() -> {
      AsyncImage(
        model = imageKey,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        error = painterResource(id = R.drawable.img_hero_farm),
        placeholder = painterResource(id = R.drawable.img_hero_farm),
      )
    }
    else -> {
      Image(
        painter = painterResource(id = R.drawable.img_hero_farm),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
      )
    }
  }
}

@Composable
fun PlanteurWordmark(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(ForestGreen),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Eco,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
    }
    Text(
      text = "AgriCI",
      style = MaterialTheme.typography.titleLarge,
      color = ForestGreen,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun FarmerAvatar(
  name: String,
  size: Dp = 44.dp,
  useAccentColor: Boolean = false,
) {
  val initials = name.trim()
    .split(" ")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString("") { it.first().uppercase() }
    .ifEmpty { "PC" }
  val bg = if (useAccentColor) TerracottaOrange else ForestGreen
  Box(
    modifier = Modifier
      .size(size)
      .clip(CircleShape)
      .background(bg),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun CropFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(48.dp)
      .padding(vertical = 4.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable(onClick = onClick),
    color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(24.dp),
    tonalElevation = if (selected) 2.dp else 0.dp,
    border = if (selected) null else androidx.compose.foundation.BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outline,
    ),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 16.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun CategoryBadge(
  label: String,
  backgroundColor: Color = SageContainer,
  contentColor: Color = ForestGreen,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(backgroundColor)
      .padding(horizontal = 10.dp, vertical = 4.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun EmptyStatePanel(
  icon: ImageVector,
  title: String,
  body: String,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
  ) {
    Column(
      modifier = Modifier.padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(60.dp)
          .clip(CircleShape)
          .background(SageContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ForestGreen,
          modifier = Modifier.size(30.dp),
        )
      }
      Spacer(Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (action != null) {
        Spacer(Modifier.height(16.dp))
        action()
      }
    }
  }
}

fun formatRelativeFrenchTime(timestamp: Timestamp?): String {
  if (timestamp == null) return "À l'instant"
  val diffMs = (System.currentTimeMillis() - timestamp.toDate().time).coerceAtLeast(0L)
  val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
  val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
  val days = TimeUnit.MILLISECONDS.toDays(diffMs)
  return when {
    minutes < 1 -> "À l'instant"
    minutes < 60 -> "Il y a $minutes min"
    hours < 24 -> "Il y a $hours h"
    days == 1L -> "Hier"
    days < 30 -> "Il y a $days j"
    else -> "Il y a ${days / 30} mois"
  }
}
