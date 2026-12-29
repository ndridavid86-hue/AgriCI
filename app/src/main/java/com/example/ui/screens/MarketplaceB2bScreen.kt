package com.example.ui.screens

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.farm.UserReview
import com.example.data.model.CommunityPost
import com.example.data.model.IvorianConstants
import com.example.data.model.MemberStarSummary
import com.example.data.model.PublicMember
import com.example.data.model.MAX_FREE_ACTIVE_B2B_LISTINGS
import com.example.data.model.UserProfile
import com.example.data.model.canCreateB2bListing
import com.example.data.model.formatFcfa
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CropFilterPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.PlanteurAvatar
import com.example.ui.components.PlanteurImage
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.VerifiedShieldBadge
import com.example.ui.components.compressImageToDataUri
import com.example.ui.components.formatRelativeFrenchTime
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder

@Composable
fun MarketplaceB2bAndMembersHub(
  currentUserId: String,
  profile: UserProfile,
  b2bListings: List<CommunityPost>,
  verifiedUserIds: Set<String>,
  publicMembers: List<PublicMember>,
  allUsersAdmin: List<UserProfile>,
  memberStarsMap: Map<String, MemberStarSummary>,
  isAdmin: Boolean,
  isBusy: Boolean,
  isVerifiedUser: Boolean = true,
  reviews: List<UserReview> = emptyList(),
  onRequestVerification: () -> Unit = {},
  onCreateB2bListing: (
    postKind: String,
    listingCategory: String,
    cropTag: String,
    priceFcfa: Long,
    quantityLabel: String,
    location: String,
    whatsappNumber: String,
    phoneNumber: String,
    content: String,
    photoDataList: List<String>,
  ) -> Unit,
  onDeletePost: (String) -> Unit,
  onOpenReviews: (targetUserId: String, targetName: String, isVerified: Boolean) -> Unit = { _, _, _ -> },
) {
  var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Marketplace B2B, 1 = Annuaire Membres

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HubSwitchChip(
          label = "Marketplace B2B",
          icon = Icons.Rounded.Storefront,
          selected = activeSubTab == 0,
          onClick = { activeSubTab = 0 },
          modifier = Modifier
            .weight(1f)
            .testTag("hub_tab_b2b"),
        )
        HubSwitchChip(
          label = "Annuaire Membres",
          icon = Icons.Rounded.Groups,
          selected = activeSubTab == 1,
          onClick = { activeSubTab = 1 },
          modifier = Modifier
            .weight(1f)
            .testTag("hub_tab_members"),
        )
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      if (activeSubTab == 0) {
        MarketplaceB2bScreen(
          currentUserId = currentUserId,
          profile = profile,
          listings = b2bListings,
          verifiedUserIds = verifiedUserIds,
          isAdmin = isAdmin,
          isBusy = isBusy,
          isVerifiedUser = isVerifiedUser,
          onRequestVerification = onRequestVerification,
          onCreateListing = onCreateB2bListing,
          onDeletePost = onDeletePost,
        )
      } else {
        MembersScreen(
          currentUserId = currentUserId,
          publicMembers = publicMembers,
          allUsersAdmin = allUsersAdmin,
          memberStarsMap = memberStarsMap,
          isAdmin = isAdmin,
          reviews = reviews,
          onOpenReviews = onOpenReviews,
        )
      }
    }
  }
}

@Composable
private fun HubSwitchChip(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    color = if (selected) ForestGreen else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(14.dp),
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.height(48.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else ForestGreen,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MarketplaceB2bScreen(
  currentUserId: String,
  profile: UserProfile,
  listings: List<CommunityPost>,
  verifiedUserIds: Set<String>,
  isAdmin: Boolean,
  isBusy: Boolean,
  isVerifiedUser: Boolean,
  onRequestVerification: () -> Unit,
  onCreateListing: (
    postKind: String,
    listingCategory: String,
    cropTag: String,
    priceFcfa: Long,
    quantityLabel: String,
    location: String,
    whatsappNumber: String,
    phoneNumber: String,
    content: String,
    photoDataList: List<String>,
  ) -> Unit,
  onDeletePost: (String) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("Toutes") }
  var selectedCrop by remember { mutableStateOf("Tous") }
  var selectedCity by remember { mutableStateOf("Toutes") }
  var maxPriceFcfa by remember { mutableLongStateOf(0L) }
  var showComposer by remember { mutableStateOf(false) }
  var fullScreenPhoto by remember { mutableStateOf<String?>(null) }

  val activeUserListingsCount = remember(listings, profile.activeListingsCount, currentUserId) {
    maxOf(
      profile.activeListingsCount,
      listings.count { !it.id.startsWith("seed_") && it.authorId == currentUserId },
    )
  }

  val onPublishClick = {
    if (canCreateB2bListing(profile, isAdmin, activeUserListingsCount)) {
      showComposer = true
    } else {
      onRequestVerification()
    }
  }

  val filteredListings = remember(listings, verifiedUserIds, searchQuery, selectedCategory, selectedCrop, selectedCity, maxPriceFcfa) {
    val q = searchQuery.trim().lowercase()
    listings
      .filter { post ->
        val catOk = selectedCategory == "Toutes" || post.listingCategory.equals(selectedCategory, ignoreCase = true)
        val cropOk = selectedCrop == "Tous" || post.cropTag.equals(selectedCrop, ignoreCase = true)
        val cityOk = selectedCity == "Toutes" ||
          post.authorRegion.contains(selectedCity, ignoreCase = true) ||
          post.location.contains(selectedCity, ignoreCase = true)
        val priceOk = maxPriceFcfa <= 0L || post.priceFcfa <= maxPriceFcfa
        val qOk = q.isEmpty() ||
          post.content.lowercase().contains(q) ||
          post.cropTag.lowercase().contains(q) ||
          post.quantityLabel.lowercase().contains(q) ||
          post.listingCategory.lowercase().contains(q) ||
          post.location.lowercase().contains(q) ||
          post.authorName.lowercase().contains(q)
        catOk && cropOk && cityOk && priceOk && qOk
      }
      .sortedWith(
        compareByDescending<CommunityPost> { it.authorId in verifiedUserIds }
          .thenByDescending { it.createdAt?.seconds ?: 0L },
      )
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onPublishClick,
        containerColor = TerracottaOrange,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Publier une annonce") },
        modifier = Modifier.testTag("b2b_publish_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 700.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Priority info banner
        item {
          Surface(
            color = SageContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.45f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TerracottaOrange, modifier = Modifier.size(22.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Marketplace B2B AgriCI",
                  style = MaterialTheme.typography.titleSmall,
                  color = ForestGreenDark,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = if (isVerifiedUser || isAdmin) {
                    "Compte Vérifié : annonces illimitées et mises en avant en haut du marché."
                  } else {
                    "Jusqu'à $MAX_FREE_ACTIVE_B2B_LISTINGS annonces actives gratuites ($activeUserListingsCount / $MAX_FREE_ACTIVE_B2B_LISTINGS). Les profils vérifiés apparaissent en priorité."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        // Search input
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Rechercher produit, quantité, ville…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
              {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Effacer")
                }
              }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .testTag("b2b_search_input"),
          )
        }

        // Filters: Category
        item {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(IvorianConstants.B2B_LISTING_CATEGORIES) { cat ->
              CropFilterPill(
                label = cat,
                selected = selectedCategory == cat,
                onClick = { selectedCategory = cat },
              )
            }
          }
        }

        // Filters: Crop
        item {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(IvorianConstants.MARKETPLACE_CATEGORIES.take(20)) { crop ->
              FilterChip(
                selected = selectedCrop == crop,
                onClick = { selectedCrop = crop },
                label = { Text(crop) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ForestGreen,
                  selectedLabelColor = Color.White,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }

        // Filters: City & Max Price
        item {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(listOf("Toutes") + IvorianConstants.REGIONS) { city ->
                FilterChip(
                  selected = selectedCity == city,
                  onClick = { selectedCity = city },
                  label = { Text(if (city == "Toutes") "Toutes villes" else city) },
                  leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TerracottaOrange,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val priceOptions = listOf(
                0L to "Tous prix",
                10_000L to "≤ 10 000 F",
                50_000L to "≤ 50 000 F",
                250_000L to "≤ 250 000 F",
                1_000_000L to "≤ 1 M F",
              )
              items(priceOptions) { (limit, label) ->
                FilterChip(
                  selected = maxPriceFcfa == limit,
                  onClick = { maxPriceFcfa = limit },
                  label = { Text(label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ForestGreenDark,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
        }

        if (filteredListings.isEmpty()) {
          item {
            EmptyStatePanel(
              icon = Icons.Rounded.Storefront,
              title = if (listings.isEmpty()) {
                "Aucune annonce B2B publiée"
              } else {
                "Aucune annonce B2B correspondante"
              },
              body = if (listings.isEmpty()) {
                "Soyez le premier à publier une offre ou une demande réelle sur la Marketplace B2B."
              } else {
                "Modifiez vos filtres ou publiez une nouvelle offre ou demande pour votre ville."
              },
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              action = {
                Button(
                  onClick = onPublishClick,
                  colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
                ) {
                  Text("Publier une annonce")
                }
              },
            )
          }
        } else {
          items(filteredListings, key = { it.id }) { listing ->
            val isVerifiedAuthor = listing.authorId in verifiedUserIds
            val isOwner = listing.authorId == currentUserId
            val canDelete = !listing.id.startsWith("seed_") && (isOwner || isAdmin)
            B2bListingCard(
              listing = listing,
              isVerifiedAuthor = isVerifiedAuthor,
              isViewerVerified = isVerifiedUser || isOwner || isAdmin,
              canDelete = canDelete,
              onRequestVerification = onRequestVerification,
              onDelete = { onDeletePost(listing.id) },
              onPhotoClick = { fullScreenPhoto = it },
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }

  if (showComposer) {
    B2bListingComposerSheet(
      defaultCrop = profile.crops.firstOrNull() ?: "Gingembre",
      defaultLocation = profile.effectiveCity(),
      defaultWhatsapp = profile.whatsappNumber,
      defaultPhone = profile.phoneNumber.ifBlank { profile.whatsappNumber },
      isBusy = isBusy,
      onDismiss = { showComposer = false },
      onSubmit = { kind, category, crop, price, qty, loc, wa, phone, desc, photos ->
        onCreateListing(kind, category, crop, price, qty, loc, wa, phone, desc, photos)
        showComposer = false
      },
    )
  }

  val photoToShow = fullScreenPhoto
  if (photoToShow != null) {
    FullScreenPhotoDialog(
      source = photoToShow,
      onDismiss = { fullScreenPhoto = null },
    )
  }
}

@Composable
private fun B2bListingCard(
  listing: CommunityPost,
  isVerifiedAuthor: Boolean,
  isViewerVerified: Boolean,
  canDelete: Boolean,
  onRequestVerification: () -> Unit,
  onDelete: () -> Unit,
  onPhotoClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val isRequest = listing.postKind == "b2b_request"
  val isSupplierListing = listing.authorRole.contains("Fournisseur", ignoreCase = true) ||
    listing.listingCategory.contains("Intrant", ignoreCase = true) ||
    listing.listingCategory.contains("Engrais", ignoreCase = true) ||
    listing.listingCategory.contains("Semence", ignoreCase = true)
  val canContactDirectly = true
  val rawPhone = listing.phoneNumber.ifBlank { listing.whatsappNumber }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(
      width = if (isVerifiedAuthor) 1.5.dp else 1.dp,
      color = if (isVerifiedAuthor) DavagroGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (isVerifiedAuthor) 2.dp else 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("b2b_listing_card_${listing.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        PlanteurAvatar(
          name = listing.authorName,
          photoUrl = listing.authorPhotoUrl,
          size = 44.dp,
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = listing.authorName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isVerifiedAuthor) {
              Surface(
                color = DavagroOrange.copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, DavagroGreen.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  VerifiedShieldBadge(compact = true)
                  Text(
                    text = "Vérifié",
                    style = MaterialTheme.typography.labelSmall,
                    color = DavagroGreen,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
          Text(
            text = "${listing.authorRole.ifBlank { "Membre AgriCI" }} • ${listing.location.ifBlank { listing.authorRegion }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = formatRelativeFrenchTime(listing.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (canDelete) {
          IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer l'annonce", tint = AlertRed)
          }
        }
      }

      // Badges: Offer vs Request, Category, Crop
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          color = if (isRequest) ApricotContainer else SageContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = if (isRequest) "Demande d'achat" else "Offre B2B",
            style = MaterialTheme.typography.labelSmall,
            color = if (isRequest) TerracottaOrange else ForestGreenDark,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        CategoryBadge(label = listing.cropTag)
        if (listing.listingCategory.isNotBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = listing.listingCategory,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Price & Quantity highlight
      if (listing.priceFcfa > 0L || listing.quantityLabel.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = if (listing.priceFcfa > 0L) formatFcfa(listing.priceFcfa) else "Prix à discuter",
              style = MaterialTheme.typography.titleMedium,
              color = ForestGreenDark,
              fontWeight = FontWeight.Bold,
            )
            if (listing.quantityLabel.isNotBlank()) {
              Text(
                text = listing.quantityLabel,
                style = MaterialTheme.typography.labelLarge,
                color = TerracottaOrange,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Text(
        text = listing.content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (listing.photoDataList.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listing.photoDataList.size) { index ->
            val src = listing.photoDataList[index]
            PlanteurPhoto(
              source = src,
              contentDescription = listing.cropTag,
              modifier = Modifier
                .width(190.dp)
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onPhotoClick(src) },
            )
          }
        }
      } else if (!listing.imageKey.isNullOrBlank()) {
        PlanteurImage(
          imageKey = listing.imageKey,
          contentDescription = listing.cropTag,
          modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onPhotoClick(listing.imageKey) },
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Direct WhatsApp + Call CTA row (free and open to everyone)
      if (listing.whatsappNumber.isNotBlank() || rawPhone.isNotBlank()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (listing.whatsappNumber.isNotBlank()) {
            Button(
              onClick = {
                val digits = listing.whatsappNumber.filter { it.isDigit() }
                val msg = URLEncoder.encode(
                  "Bonjour ${listing.authorName}, je suis intéressé par votre annonce AgriCI (${listing.cropTag} - ${listing.quantityLabel.ifBlank { listing.location }}).",
                  "UTF-8",
                )
                try {
                  context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$msg")))
                } catch (_: ActivityNotFoundException) {
                  clipboard.setText(AnnotatedString(listing.whatsappNumber))
                  Toast.makeText(context, "WhatsApp introuvable. Numéro copié : ${listing.whatsappNumber}", Toast.LENGTH_LONG).show()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("b2b_whatsapp_${listing.id}"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
          if (rawPhone.isNotBlank()) {
            OutlinedButton(
              onClick = {
                try {
                  context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$rawPhone")))
                } catch (_: Exception) {
                  clipboard.setText(AnnotatedString(rawPhone))
                  Toast.makeText(context, "Numéro copié : $rawPhone", Toast.LENGTH_SHORT).show()
                }
              },
              border = BorderStroke(1.dp, ForestGreen),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("b2b_call_${listing.id}"),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Appeler", color = ForestGreen, fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun B2bListingComposerSheet(
  defaultCrop: String,
  defaultLocation: String,
  defaultWhatsapp: String,
  defaultPhone: String,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (
    postKind: String,
    listingCategory: String,
    cropTag: String,
    priceFcfa: Long,
    quantityLabel: String,
    location: String,
    whatsappNumber: String,
    phoneNumber: String,
    content: String,
    photoDataList: List<String>,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var postKind by remember { mutableStateOf("b2b_offer") }
  var selectedCategory by remember { mutableStateOf(IvorianConstants.B2B_LISTING_CATEGORIES[1]) }
  var selectedCrop by remember { mutableStateOf(defaultCrop) }
  var priceInput by remember { mutableStateOf("") }
  var quantityLabel by remember { mutableStateOf("") }
  var location by remember { mutableStateOf(defaultLocation) }
  var whatsapp by remember { mutableStateOf(defaultWhatsapp) }
  var phone by remember { mutableStateOf(defaultPhone) }
  var content by remember { mutableStateOf("") }
  val photos = remember { mutableStateListOf<String>() }
  var isProcessingMedia by remember { mutableStateOf(false) }

  val photosLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(IvorianConstants.MAX_POST_PHOTOS),
  ) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    scope.launch {
      isProcessingMedia = true
      try {
        uris.take(IvorianConstants.MAX_POST_PHOTOS - photos.size).forEach { uri ->
          val compressed = withContext(Dispatchers.IO) {
            compressImageToDataUri(context, uri, maxDimension = 420, jpegQuality = 55)
          }
          if (!compressed.isNullOrBlank()) photos.add(compressed)
        }
      } finally {
        isProcessingMedia = false
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Nouvelle annonce Marketplace B2B",
        style = MaterialTheme.typography.headlineSmall,
        color = ForestGreen,
        fontWeight = FontWeight.Bold,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = postKind == "b2b_offer",
          onClick = { postKind = "b2b_offer" },
          label = { Text("Offre de vente") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        )
        FilterChip(
          selected = postKind == "b2b_request",
          onClick = {
            postKind = "b2b_request"
            selectedCategory = "Demande d'achat"
          },
          label = { Text("Demande d'achat") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TerracottaOrange, selectedLabelColor = Color.White),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        )
      }

      Text("Catégorie", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IvorianConstants.B2B_LISTING_CATEGORIES.drop(1)) { cat ->
          CropFilterPill(
            label = cat,
            selected = selectedCategory == cat,
            onClick = { selectedCategory = cat },
          )
        }
      }

      Text("Culture / Produit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IvorianConstants.CROP_OPTIONS) { crop ->
          CropFilterPill(
            label = crop,
            selected = selectedCrop == crop,
            onClick = { selectedCrop = crop },
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = priceInput,
          onValueChange = { input -> priceInput = input.filter { it.isDigit() }.take(9) },
          label = { Text("Prix (FCFA)") },
          placeholder = { Text("Ex. 500") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = quantityLabel,
          onValueChange = { if (it.length <= 60) quantityLabel = it },
          label = { Text("Quantité / Unité") },
          placeholder = { Text("Ex. 2 tonnes / kg") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = location,
        onValueChange = { if (it.length <= 100) location = it },
        label = { Text("Ville / Localité *") },
        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = whatsapp,
          onValueChange = { if (it.length <= 20) whatsapp = it },
          label = { Text("WhatsApp (+225)") },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = WhatsAppGreen) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { if (it.length <= 20) phone = it },
          label = { Text("Téléphone appel") },
          leadingIcon = { Icon(Icons.Rounded.Call, contentDescription = null, tint = ForestGreen) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = content,
        onValueChange = { if (it.length <= 1500) content = it },
        label = { Text("Description détaillée *") },
        placeholder = { Text("Qualité, calibre, disponibilité, conditions d'enlèvement ou de livraison…") },
        minLines = 3,
        maxLines = 6,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedButton(
        onClick = {
          photosLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        enabled = !isProcessingMedia && photos.size < IvorianConstants.MAX_POST_PHOTOS,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        if (isProcessingMedia) {
          CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Ajouter des photos (${photos.size}/${IvorianConstants.MAX_POST_PHOTOS})")
        }
      }

      if (photos.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(photos.size) { idx ->
            Box(
              modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(10.dp)),
            ) {
              PlanteurPhoto(source = photos[idx], contentDescription = null, modifier = Modifier.fillMaxSize())
              IconButton(
                onClick = { photos.removeAt(idx) },
                modifier = Modifier.align(Alignment.TopEnd),
              ) {
                Box(
                  modifier = Modifier
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = "Retirer", tint = Color.White, modifier = Modifier.size(14.dp))
                }
              }
            }
          }
        }
      }

      Button(
        onClick = {
          onSubmit(
            postKind,
            selectedCategory,
            selectedCrop,
            priceInput.toLongOrNull() ?: 0L,
            quantityLabel.trim(),
            location.trim(),
            normalizeWhatsappNumber(whatsapp),
            normalizeWhatsappNumber(phone.ifBlank { whatsapp }),
            content.trim(),
            photos.toList(),
          )
        },
        enabled = content.trim().length >= 5 && location.trim().isNotEmpty() && !isBusy && !isProcessingMedia,
        colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("b2b_composer_submit"),
      ) {
        Text("Publier sur la Marketplace B2B", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}
