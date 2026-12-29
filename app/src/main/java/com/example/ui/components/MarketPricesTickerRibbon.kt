package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.admin.MarketPriceEntry
import com.example.data.model.formatFcfa
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.TerracottaOrange
import kotlin.math.roundToInt

/**
 * Compact, continuously scrolling horizontal ticker showing daily food prices
 * in FCFA directly underneath the sponsored ads carousel.
 */
@Composable
fun MarketPricesTickerRibbon(
  prices: List<MarketPriceEntry>,
  onOpenMarketPrices: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isPaused by remember { mutableStateOf(false) }
  val density = LocalDensity.current

  val displayItems = remember(prices) {
    prices
      .sortedWith(compareByDescending<MarketPriceEntry> { it.recordedDateIso }.thenBy { it.cropTag })
      .take(150)
  }

  val fallbackText = stringResource(R.string.prices_ticker_empty)
  val labelText = stringResource(R.string.prices_ticker_label)

  Surface(
    color = ForestGreenDark,
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp)
      .clickable(onClick = onOpenMarketPrices)
      .testTag("feed_market_prices_ticker"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Fixed left label badge
      Surface(
        color = TerracottaOrange,
        shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
        modifier = Modifier
          .fillMaxHeight()
          .padding(vertical = 8.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.TrendingUp,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }
      }

      // Smooth scrolling price marquee track
      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clipToBounds()
          .padding(horizontal = 4.dp)
          .testTag("prices_ticker_track"),
        contentAlignment = Alignment.CenterStart,
      ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val itemCount = if (displayItems.isEmpty()) 1 else displayItems.size
        var segmentWidthPx by remember(displayItems, fallbackText) { mutableIntStateOf(0) }
        var scrollOffsetPx by remember(displayItems, fallbackText) { mutableFloatStateOf(0f) }
        val speedPxPerSec = with(density) { 44.dp.toPx() }

        LaunchedEffect(isPaused, segmentWidthPx) {
          if (isPaused || segmentWidthPx <= 0) return@LaunchedEffect
          var lastNanos = 0L
          while (true) {
            withFrameNanos { now ->
              if (lastNanos != 0L) {
                val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                scrollOffsetPx = (scrollOffsetPx + speedPxPerSec * dtSec) % segmentWidthPx.toFloat()
              }
              lastNanos = now
            }
          }
        }

        val copies = if (segmentWidthPx > 0) {
          ((containerWidthPx / segmentWidthPx).toInt() + 2).coerceAtLeast(2)
        } else {
          2
        }

        for (copyIndex in 0 until copies) {
          val xPos = if (segmentWidthPx > 0) {
            copyIndex * segmentWidthPx - scrollOffsetPx
          } else {
            0f
          }
          if (segmentWidthPx > 0 && (xPos > containerWidthPx || xPos + segmentWidthPx < 0f)) continue

          Row(
            modifier = Modifier
              .offset { IntOffset(xPos.roundToInt(), 0) }
              .then(
                if (copyIndex == 0) {
                  Modifier.onSizeChanged { sz ->
                    if (sz.width > 0 && sz.width != segmentWidthPx) {
                      segmentWidthPx = sz.width
                    }
                  }
                } else {
                  Modifier
                },
              ),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (displayItems.isEmpty()) {
              Text(
                text = fallbackText,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                softWrap = false,
              )
              Spacer(Modifier.width(40.dp))
            } else {
              for (i in 0 until itemCount) {
                val item = displayItems[i]
                PriceTickerItemChip(item = item)
                Box(
                  modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .size(4.dp)
                    .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(999.dp)),
                )
              }
            }
          }
        }
      }

      // Compact pause/play control with full 48dp accessible touch target
      IconButton(
        onClick = { isPaused = !isPaused },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("prices_ticker_pause_toggle"),
      ) {
        Icon(
          imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
          contentDescription = stringResource(
            if (isPaused) R.string.prices_ticker_play_cd else R.string.prices_ticker_pause_cd,
          ),
          tint = Color.White.copy(alpha = 0.9f),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun PriceTickerItemChip(item: MarketPriceEntry) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Text(
      text = item.cropTag,
      style = MaterialTheme.typography.labelMedium,
      color = Color.White,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = "${formatFcfa(item.priceFcfa.toInt())}/${item.unit.ifBlank { "kg" }}",
      style = MaterialTheme.typography.labelMedium,
      color = Color(0xFFFFE082),
      fontWeight = FontWeight.ExtraBold,
      maxLines = 1,
      softWrap = false,
    )
    val loc = item.market.ifBlank { item.region }
    if (loc.isNotBlank()) {
      Text(
        text = "($loc)",
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.78f),
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}
