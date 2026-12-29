package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import android.widget.Toast
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GuideItem
import com.example.data.model.IvorianConstants
import com.example.data.seed.DavagroShowcaseItem
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CropFilterPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FarmerAvatar
import com.example.ui.components.PdfAssetThumbnail
import com.example.ui.components.PlanteurImage
import com.example.ui.components.openWavePaymentLink
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroGreenDark
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WaveBlue

@Composable
fun GuidesMarketplaceScreen(
  freeSheets: List<GuideItem>,
  showcaseManuals: List<DavagroShowcaseItem>,
  guides: List<GuideItem>,
  searchQuery: String,
  selectedCategory: String,
  offlineGuidesCount: Int = 0,
  onSearchChange: (String) -> Unit,
  onCategoryChange: (String) -> Unit,
  onReadFreeSheet: (GuideItem) -> Unit,
  onSelectGuide: (GuideItem) -> Unit,
  onOpenLibrary: () -> Unit = {},
  onOpenDavagroResources: () -> Unit = {},
) {
  val context = LocalContext.current
  val filterOptions = remember {
    listOf("Tous", "Gingembre", "Cultures maraîchères") +
      IvorianConstants.CROP_OPTIONS.filterNot {
        it == "Gingembre" || it == "Cultures maraîchères"
      }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item(key = "guides_header") {
        GuidesHeaderBanner(
          searchQuery = searchQuery,
          offlineGuidesCount = offlineGuidesCount,
          onSearchChange = onSearchChange,
          onOpenLibrary = onOpenLibrary,
        )
      }

      item(key = "davagro_resources_entry") {
        DavagroResourcesEntryCard(
          onClick = onOpenDavagroResources,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }

      if (freeSheets.isNotEmpty()) {
        item(key = "free_sheets_header") {
          SectionTitleRow(
            title = stringResource(R.string.guides_free_sheets_title),
            badge = stringResource(R.string.guides_free_label),
            badgeBg = DavagroGreenContainer,
            badgeFg = DavagroGreen,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
        items(freeSheets, key = { it.id }) { sheet ->
          FreeTechnicalSheetCard(
            sheet = sheet,
            onReadPdf = { onReadFreeSheet(sheet) },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }

      item(key = "showcase_header") {
        SectionTitleRow(
          title = stringResource(R.string.guides_showcase_title),
          badge = "DAVAGRO",
          badgeBg = DavagroOrangeContainer,
          badgeFg = DavagroOrange,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
      }

      items(showcaseManuals, key = { it.id }) { item ->
        DavagroShowcaseCard(
          item = item,
          onViewShop = {
            openDavagroWhatsapp(context, DavagroLinks.manualInquiryWhatsappUrl(item.title))
          },
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }

      item(key = "catalog_filter_header") {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.guides_filter_by_crop),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            CategoryBadge(
              label = stringResource(R.string.guides_count_badge_fmt, guides.size),
              backgroundColor = DavagroGreenContainer,
              contentColor = DavagroGreen,
            )
          }
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(filterOptions, key = { it }) { option ->
              CropFilterPill(
                label = option,
                selected = selectedCategory == option,
                onClick = { onCategoryChange(option) },
                modifier = Modifier.testTag("guides_filter_$option"),
              )
            }
          }
        }
      }

      if (guides.isEmpty()) {
        item(key = "guides_empty_state") {
          EmptyStatePanel(
            icon = Icons.Rounded.AutoStories,
            title = stringResource(R.string.guides_empty_crop_title_fmt, selectedCategory),
            body = stringResource(R.string.guides_empty_crop_body),
            modifier = Modifier.padding(horizontal = 16.dp),
            action = {
              Button(
                onClick = {
                  onCategoryChange("Tous")
                  onSearchChange("")
                },
                colors = ButtonDefaults.buttonColors(containerColor = DavagroGreen),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("guides_reset_filter_button"),
              ) {
                Text(stringResource(R.string.guides_show_all_crops))
              }
            },
          )
        }
      } else {
        items(guides, key = { it.id }) { guide ->
          ShowcaseGuideCatalogCard(
            guide = guide,
            onOpenDetail = { onSelectGuide(guide) },
            onViewShop = {
              openDavagroWhatsapp(context, DavagroLinks.manualInquiryWhatsappUrl(guide.title))
            },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }

      item(key = "guides_bottom_assistance") {
        DirectAssistanceCard(
          onContactWhatsapp = {
            openDavagroWhatsapp(context, DavagroLinks.CATALOG_INQUIRY_WHATSAPP_URL)
          },
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun GuidesHeaderBanner(
  searchQuery: String,
  offlineGuidesCount: Int,
  onSearchChange: (String) -> Unit,
  onOpenLibrary: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(Brush.verticalGradient(listOf(DavagroGreenDark, DavagroGreen)))
      .padding(horizontal = 16.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.guides_title),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = PureWhite,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.guides_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = PureWhite.copy(alpha = 0.88f),
        )
      }
      Spacer(Modifier.width(12.dp))
      Icon(
        imageVector = Icons.Rounded.AutoStories,
        contentDescription = null,
        tint = PureWhite.copy(alpha = 0.9f),
        modifier = Modifier.size(32.dp),
      )
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchChange,
      placeholder = { Text(stringResource(R.string.guides_search_hint)) },
      leadingIcon = {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = DavagroGreen)
      },
      trailingIcon = {
        if (searchQuery.isNotBlank()) {
          IconButton(onClick = { onSearchChange("") }) {
            Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PureWhite,
        unfocusedContainerColor = PureWhite,
        focusedBorderColor = DavagroOrange,
        unfocusedBorderColor = Color.Transparent,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("guides_search_input"),
    )

    OutlinedButton(
      onClick = onOpenLibrary,
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = PureWhite.copy(alpha = 0.14f),
        contentColor = PureWhite,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("guides_open_library_button"),
    ) {
      Icon(Icons.Rounded.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.guides_open_my_library, offlineGuidesCount),
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun SectionTitleRow(
  title: String,
  badge: String,
  badgeBg: Color,
  badgeFg: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    CategoryBadge(label = badge, backgroundColor = badgeBg, contentColor = badgeFg)
  }
}

@Composable
private fun FreeTechnicalSheetCard(
  sheet: GuideItem,
  onReadPdf: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onReadPdf),
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.2.dp, DavagroGreen.copy(alpha = 0.25f)),
    shadowElevation = 2.dp,
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(136.dp)) {
        PlanteurImage(
          imageKey = sheet.coverKey,
          contentDescription = sheet.title,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
        ) {
          CategoryBadge(
            label = "PDF gratuit • ${sheet.pageCount} p.",
            backgroundColor = DavagroGreen,
            contentColor = PureWhite,
          )
        }
      }
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = sheet.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = sheet.shortDescription,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        Button(
          onClick = onReadPdf,
          colors = ButtonDefaults.buttonColors(
            containerColor = DavagroGreen,
            contentColor = PureWhite,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("read_free_sheet_${sheet.id}"),
        ) {
          Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.guides_read_pdf),
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun DavagroShowcaseCard(
  item: DavagroShowcaseItem,
  onViewShop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, HairlineBorder),
    shadowElevation = 2.dp,
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(128.dp)) {
        PlanteurImage(
          imageKey = item.coverKey,
          contentDescription = item.title,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp),
        ) {
          CategoryBadge(
            label = "500 FCFA l'unité",
            backgroundColor = WaveBlue,
            contentColor = PureWhite,
          )
        }
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(10.dp),
        ) {
          CategoryBadge(
            label = item.pagesOrCount,
            backgroundColor = DavagroOrangeContainer,
            contentColor = DavagroOrange,
          )
        }
      }
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = item.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "Après paiement Wave (500 FCFA), envoyez la capture au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.",
          style = MaterialTheme.typography.labelSmall,
          color = DavagroGreenDark,
        )
        Button(
          onClick = {
            openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_DOCUMENT) { link ->
              clipboardManager.setText(AnnotatedString(link))
              Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
            }
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = WaveBlue,
            contentColor = PureWhite,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("showcase_manual_wave_${item.id}"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Payer 500 FCFA avec Wave",
            fontWeight = FontWeight.SemiBold,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              clipboardManager.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_DOCUMENT))
              Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("showcase_manual_copy_wave_${item.id}"),
          ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Copier lien", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(
            onClick = onViewShop,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DavagroGreen),
            border = BorderStroke(1.dp, DavagroGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1.3f)
              .heightIn(min = 48.dp)
              .testTag("showcase_manual_shop_${item.id}"),
          ) {
            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Capture WhatsApp",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShowcaseGuideCatalogCard(
  guide: GuideItem,
  onOpenDetail: () -> Unit,
  onViewShop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onOpenDetail)
      .testTag("guide_card_${guide.id}"),
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, HairlineBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        val thumbModifier = Modifier
          .width(88.dp)
          .height(116.dp)
          .clip(RoundedCornerShape(12.dp))
        if (!guide.assetPdfName.isNullOrBlank()) {
          PdfAssetThumbnail(
            assetPdfName = guide.assetPdfName,
            contentDescription = guide.title,
            modifier = thumbModifier,
          )
        } else {
          PlanteurImage(
            imageKey = guide.coverKey,
            contentDescription = guide.title,
            modifier = thumbModifier,
            contentScale = ContentScale.Crop,
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CategoryBadge(
              label = "500 FCFA",
              backgroundColor = WaveBlue,
              contentColor = PureWhite,
            )
            Text(
              text = "${guide.pageCount} p.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.Medium,
            )
          }
          Text(
            text = guide.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = guide.author,
            style = MaterialTheme.typography.labelSmall,
            color = DavagroGreen,
          )
          Text(
            text = guide.shortDescription,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Button(
        onClick = {
          openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_DOCUMENT) { link ->
            clipboardManager.setText(AnnotatedString(link))
            Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = WaveBlue,
          contentColor = PureWhite,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("guide_wave_${guide.id}"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Payer 500 FCFA avec Wave",
          fontWeight = FontWeight.SemiBold,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = {
            clipboardManager.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_DOCUMENT))
            Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("guide_copy_wave_${guide.id}"),
        ) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Copier lien", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = onViewShop,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = DavagroGreen),
          border = BorderStroke(1.dp, DavagroGreen),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1.3f)
            .heightIn(min = 48.dp)
            .testTag("guide_shop_${guide.id}"),
        ) {
          Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Envoyer capture (${IvorianConstants.WHATSAPP_ADMIN_SHORT})",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun DirectAssistanceCard(
  onContactWhatsapp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = DavagroGreenContainer,
    border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.3f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.SupportAgent,
          contentDescription = null,
          tint = DavagroGreen,
          modifier = Modifier.size(28.dp),
        )
        Text(
          text = stringResource(R.string.guides_assistance_title),
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = DavagroGreenDark,
        )
      }
      Button(
        onClick = onContactWhatsapp,
        colors = ButtonDefaults.buttonColors(
          containerColor = DavagroGreen,
          contentColor = PureWhite,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("guides_assistance_whatsapp_button"),
      ) {
        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.guides_assistance_cta),
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideDetailScreen(
  guide: GuideItem,
  onBack: () -> Unit,
  onOpenReader: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = guide.category,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("guide_detail_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = PureWhite,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
      )
    },
    bottomBar = {
      Surface(color = PureWhite, shadowElevation = 8.dp) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (guide.freeGuide) {
            Button(
              onClick = onOpenReader,
              colors = ButtonDefaults.buttonColors(
                containerColor = DavagroGreen,
                contentColor = PureWhite,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .heightIn(min = 48.dp)
                .testTag("guide_detail_read_button"),
            ) {
              Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(stringResource(R.string.guides_read_pdf), fontWeight = FontWeight.SemiBold)
            }
          } else {
            Column(
              modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Document à 500 FCFA l'unité • Envoyez la capture au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
                style = MaterialTheme.typography.labelSmall,
                color = DavagroGreenDark,
                fontWeight = FontWeight.Medium,
              )
              Button(
                onClick = {
                  openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_DOCUMENT) { link ->
                    clipboardManager.setText(AnnotatedString(link))
                    Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = WaveBlue,
                  contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("guide_detail_wave_button"),
              ) {
                Icon(
                  Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Payer 500 FCFA avec Wave", fontWeight = FontWeight.SemiBold)
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_DOCUMENT))
                    Toast.makeText(context, "Lien Wave copié", Toast.LENGTH_SHORT).show()
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("guide_detail_copy_wave_button"),
                ) {
                  Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Copier lien", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                  onClick = {
                    openDavagroWhatsapp(context, DavagroLinks.manualInquiryWhatsappUrl(guide.title))
                  },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = DavagroGreen),
                  border = BorderStroke(1.dp, DavagroGreen),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .testTag("guide_detail_shop_button"),
                ) {
                  Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Envoyer capture WhatsApp", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }
      }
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
          .widthIn(max = 700.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, HairlineBorder),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            val coverModifier = Modifier.fillMaxWidth().height(220.dp)
            if (!guide.assetPdfName.isNullOrBlank()) {
              PdfAssetThumbnail(
                assetPdfName = guide.assetPdfName,
                contentDescription = guide.title,
                modifier = coverModifier,
              )
            } else {
              PlanteurImage(
                imageKey = guide.coverKey,
                contentDescription = guide.title,
                modifier = coverModifier,
                contentScale = ContentScale.Crop,
              )
            }
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                CategoryBadge(
                  label = if (guide.freeGuide) "Fiche PDF gratuite" else stringResource(R.string.guides_official_pdf_badge),
                  backgroundColor = DavagroGreenContainer,
                  contentColor = DavagroGreen,
                )
                CategoryBadge(
                  label = guide.category,
                  backgroundColor = DavagroOrangeContainer,
                  contentColor = DavagroOrange,
                )
              }
              Text(
                text = guide.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = guide.author,
                  style = MaterialTheme.typography.bodySmall,
                  color = DavagroGreen,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = "${guide.pageCount} pages",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (guide.reviewCount > 0) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Rounded.Star,
                      contentDescription = null,
                      tint = StarGold,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                      text = "${guide.rating} (${guide.reviewCount})",
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
              Text(
                text = guide.fullDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        if (guide.previewPages.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.guides_preview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              guide.previewPages.forEach { excerpt ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(
                    Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = DavagroGreen,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = excerpt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        if (guide.chapters.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Sommaire (${guide.chapters.size} chapitres)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              guide.chapters.forEachIndexed { idx, chapter ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "${chapter.number}. ${chapter.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DavagroGreenDark,
                  )
                  Text(
                    text = chapter.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                if (idx < guide.chapters.lastIndex) {
                  HorizontalDivider(color = HairlineBorder)
                }
              }
            }
          }
        }

        if (guide.reviews.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = stringResource(R.string.guides_reviews_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              guide.reviews.forEachIndexed { idx, review ->
                Row(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  FarmerAvatar(name = review.authorName, size = 38.dp)
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = review.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = "• ${review.region}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      repeat(review.rating.coerceIn(1, 5)) {
                        Icon(
                          Icons.Rounded.Star,
                          contentDescription = null,
                          tint = StarGold,
                          modifier = Modifier.size(14.dp),
                        )
                      }
                      Spacer(Modifier.width(6.dp))
                      Text(
                        text = review.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = review.comment,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
                if (idx < guide.reviews.lastIndex) {
                  HorizontalDivider(color = HairlineBorder)
                }
              }
            }
          }
        }
      }
    }
  }
}
