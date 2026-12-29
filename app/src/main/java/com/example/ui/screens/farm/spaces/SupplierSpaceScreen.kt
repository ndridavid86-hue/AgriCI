package com.example.ui.screens.farm.spaces

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CreditScore
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.data.model.formatFcfa
import com.example.farm.InputCatalogOffer
import com.example.farm.RoleWorkflowConstants
import com.example.farm.generateQrVerificationCode
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg

private val SupplierDeep = Color(0xFF0E4552)
private val SupplierTeal = Color(0xFF1D6F7D)
private val SupplierTint = Color(0xFFE0F2F4)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupplierSpaceScreen(
  profile: UserProfile,
  isVerified: Boolean,
  offers: List<InputCatalogOffer>,
  onSaveOffer: (InputCatalogOffer, () -> Unit) -> Unit,
  onDeleteOffer: (String) -> Unit,
  onBack: () -> Unit,
  userEmail: String = "",
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showOfferForm by remember { mutableStateOf(false) }
  var showVerifyDialog by remember { mutableStateOf(false) }
  var showVerificationSheet by remember { mutableStateOf(false) }
  var qrPreviewOffer by remember { mutableStateOf<InputCatalogOffer?>(null) }

  val ownProductsCount = remember(offers, profile.userId) {
    offers.count { it.supplierId == profile.userId }
  }
  val sortedOffers = remember(offers, profile.crops, profile.cityCommune) {
    offers.sortedByDescending {
      it.targetedAdActive &&
        (it.targetedRegion.isBlank() || it.targetedRegion.equals(profile.effectiveCity(), ignoreCase = true))
    }
  }

  Scaffold(
    topBar = {
      SpaceTopBar(
        title = "Espace Fournisseurs d'intrants",
        subtitle = "Accès gratuit • Catalogue, QR & crédit-intrant",
        containerColor = SupplierDeep,
        onBack = onBack,
        actions = {
          IconButton(
            onClick = { showVerifyDialog = true },
            modifier = Modifier.testTag("verify_input_qr_button"),
          ) {
            Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Vérifier authenticité QR", tint = Color.White)
          }
        },
      )
    },
    floatingActionButton = {
      if (selectedTab == 0) {
        FloatingActionButton(
          onClick = { showOfferForm = true },
          containerColor = SupplierTeal,
          contentColor = Color.White,
          modifier = Modifier.testTag("supplier_add_offer_fab"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Ajouter un produit",
          )
        }
      }
    },
    containerColor = WarmWhiteBg,
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = SupplierTeal,
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Catalogue & Stocks", maxLines = 1) },
          modifier = Modifier.testTag("supplier_tab_catalog"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Fiches techniques", maxLines = 1) },
          modifier = Modifier.testTag("supplier_tab_guides"),
        )
      }

      when (selectedTab) {
        0 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!isVerified) {
            item {
              QuotaStatusBanner(
                used = ownProductsCount,
                max = RoleWorkflowConstants.FREE_MAX_SUPPLIER_PRODUCTS,
                unitLabel = "produits en vitrine",
                badgeLabel = "Vendeur Officiel",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          item {
            OutlinedButton(
              onClick = { showVerifyDialog = true },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
              Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = SupplierTeal, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Vérifier un numéro d'homologation / code QR", color = SupplierDeep)
            }
          }
          if (sortedOffers.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.Inventory2,
                title = "Aucun intrant publié",
                body = "Ajoutez gratuitement vos produits avec l'adresse de votre boutique et recevez les messages WhatsApp des clients.",
              )
            }
          } else {
            items(sortedOffers, key = { it.id }) { offer ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                  1.dp,
                  if (offer.targetedAdActive) TerracottaOrange.copy(alpha = 0.5f) else SupplierTeal.copy(alpha = 0.25f),
                ),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(offer.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SupplierDeep)
                      if (offer.homologationNumber.isNotBlank()) {
                        Text("Homologation : ${offer.homologationNumber}", style = MaterialTheme.typography.labelMedium, color = ForestGreenDark, fontWeight = FontWeight.SemiBold)
                      }
                    }
                    if (offer.supplierId == profile.userId) {
                      IconButton(onClick = { onDeleteOffer(offer.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = AlertRed)
                      }
                    }
                  }
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VerifiedStatusPill(label = if (offer.isSupplierVerified) "Vendeur Officiel" else "Boutique", verified = offer.isSupplierVerified)
                    Surface(color = SupplierTint, shape = RoundedCornerShape(999.dp)) {
                      Text("${offer.stockUnits} ${offer.unitLabel} en stock", style = MaterialTheme.typography.labelSmall, color = SupplierDeep, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    if (offer.targetedAdActive) {
                      Surface(color = ApricotContainer, shape = RoundedCornerShape(999.dp)) {
                        Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                          Icon(Icons.Rounded.Campaign, contentDescription = null, tint = TerracottaDark, modifier = Modifier.size(13.dp))
                          Spacer(Modifier.width(3.dp))
                          val tgt = listOf(offer.targetedCrop, offer.targetedRegion).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Sponsorisé" }
                          Text("Ciblé : $tgt", style = MaterialTheme.typography.labelSmall, color = TerracottaDark, fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                    if (offer.creditHarvestAllowed) {
                      Surface(color = SageContainer, shape = RoundedCornerShape(999.dp)) {
                        Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                          Icon(Icons.Rounded.CreditScore, contentDescription = null, tint = ForestGreenDark, modifier = Modifier.size(13.dp))
                          Spacer(Modifier.width(3.dp))
                          Text("Crédit récolte", style = MaterialTheme.typography.labelSmall, color = ForestGreenDark, fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                  }
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SupplierTeal, modifier = Modifier.size(14.dp))
                    Text(
                      "Dépôt : ${offer.depotCity.ifBlank { offer.depotRegion }} • ${formatFcfa(offer.unitPriceFcfa)} / ${offer.unitLabel}",
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                  if (offer.shopAddress.isNotBlank()) {
                    Text("Adresse boutique : ${offer.shopAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  if (offer.targetCropTags.isNotBlank()) {
                    Text("Cultures cibles : ${offer.targetCropTags}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  if (offer.creditHarvestAllowed && offer.creditTermsLabel.isNotBlank()) {
                    Text("Conditions crédit : ${offer.creditTermsLabel}", style = MaterialTheme.typography.labelSmall, color = TerracottaDark)
                  }
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (offer.isSupplierVerified && offer.qrVerificationCode.isNotBlank()) {
                      OutlinedButton(
                        onClick = { qrPreviewOffer = offer },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                      ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Code QR")
                      }
                    }
                    Button(
                      onClick = {
                        openWhatsAppDirect(
                          context,
                          offer.supplierPhone,
                          "Bonjour ${offer.supplierName}, je souhaite commander ${offer.productName} (dépôt ${offer.depotCity}).",
                        )
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = SupplierTeal),
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                      Text("WhatsApp")
                    }
                  }
                }
              }
            }
          }
        }

        1 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (sortedOffers.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.VerifiedUser,
                title = "Aucune fiche technique",
                body = "Les fiches simplifiées de dosage et précautions d'emploi apparaissent automatiquement pour chaque produit publié.",
              )
            }
          } else {
            items(sortedOffers, key = { "doc_${it.id}" }) { offer ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(offer.productName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SupplierDeep)
                  Text("Dosage recommandé : ${offer.dosageSummary.ifBlank { "Respecter strictement la dose étiquette." }}", style = MaterialTheme.typography.bodySmall)
                  Text("Précautions : ${offer.precautions.ifBlank { "Porter gants, masque, lunettes et bottes. Respecter le DAR." }}", style = MaterialTheme.typography.bodySmall, color = AlertRed)
                  if (offer.tutorialUrl.isNotBlank()) {
                    Text("Tutoriel audio/vidéo (FR) : ${offer.tutorialUrl}", style = MaterialTheme.typography.labelSmall, color = SupplierTeal, fontWeight = FontWeight.SemiBold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showOfferForm) {
    SupplierOfferFormSheet(
      profile = profile,
      isVerified = isVerified,
      onUnlockRequest = {
        showOfferForm = false
        showVerificationSheet = true
      },
      onDismiss = { showOfferForm = false },
      onSave = { offer -> onSaveOffer(offer) { showOfferForm = false } },
    )
  }

  SpaceVerificationSheetHost(
    visible = showVerificationSheet,
    userName = profile.displayName,
    userEmail = userEmail,
    isVerified = isVerified,
    verifiedUntilMillis = profile.verifiedUntilMillis,
    onDismiss = { showVerificationSheet = false },
  )

  qrPreviewOffer?.let { offer ->
    AlertDialog(
      onDismissRequest = { qrPreviewOffer = null },
      title = { Text("Authenticité • ${offer.productName}") },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
          QrMatrixCanvas(code = offer.qrVerificationCode.ifBlank { offer.homologationNumber })
          Text("Homologation : ${offer.homologationNumber}", fontWeight = FontWeight.Bold)
          Text(QrCodeLabelRow(offer.qrVerificationCode), style = MaterialTheme.typography.labelSmall, color = SupplierTeal)
          Text("À présenter à la réception pour lutter contre la contrefaçon.", style = MaterialTheme.typography.bodySmall)
        }
      },
      confirmButton = {
        TextButton(onClick = { qrPreviewOffer = null }) { Text("Fermer") }
      },
    )
  }

  if (showVerifyDialog) {
    var codeInput by remember { mutableStateOf("") }
    val match = remember(codeInput, offers) {
      val clean = codeInput.trim()
      if (clean.length < 3) null
      else offers.firstOrNull {
        it.homologationNumber.equals(clean, ignoreCase = true) ||
          it.qrVerificationCode.equals(clean, ignoreCase = true)
      }
    }
    AlertDialog(
      onDismissRequest = { showVerifyDialog = false },
      title = { Text("Contrôle anti-contrefaçon") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = codeInput,
            onValueChange = { codeInput = it },
            label = { Text("N° homologation ou code QR") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("verify_qr_code_input"),
          )
          if (codeInput.trim().length >= 3) {
            Surface(
              color = if (match != null) SageContainer else AlertRedContainer,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                  if (match != null) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning,
                  contentDescription = null,
                  tint = if (match != null) ForestGreen else AlertRed,
                )
                Text(
                  text = if (match != null) {
                    "Produit authentique répertorié : ${match.productName} (${match.supplierName}, dépôt ${match.depotCity})."
                  } else {
                    "Code introuvable dans le registre AgriCI : vigilance contrefaçon."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = if (match != null) ForestGreenDark else AlertRed,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showVerifyDialog = false }) { Text("Fermer") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SupplierOfferFormSheet(
  profile: UserProfile,
  isVerified: Boolean,
  onUnlockRequest: () -> Unit,
  onDismiss: () -> Unit,
  onSave: (InputCatalogOffer) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var productName by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("engrais") }
  var homologation by remember { mutableStateOf("") }
  var targetCrops by remember { mutableStateOf("Cacao, Maïs") }
  var depotCity by remember { mutableStateOf(profile.effectiveCity()) }
  var shopAddress by remember { mutableStateOf("") }
  var stockUnits by remember { mutableStateOf("50") }
  var unitLabel by remember { mutableStateOf("sac 50 kg") }
  var unitPrice by remember { mutableStateOf("") }
  var creditAllowed by remember { mutableStateOf(false) }
  var creditTerms by remember { mutableStateOf("Paiement différé à la récolte (max 4 mois)") }
  var targetedAdActive by remember { mutableStateOf(false) }
  var targetedCrop by remember { mutableStateOf("") }
  var targetedRegion by remember { mutableStateOf(profile.effectiveCity()) }
  var dosage by remember { mutableStateOf("") }
  var precautions by remember { mutableStateOf("Porter EPI complets (gants, masque, lunettes, bottes).") }
  var tutorialUrl by remember { mutableStateOf("") }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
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
        text = "Ajouter un intrant homologué",
        style = MaterialTheme.typography.titleLarge,
        color = SupplierDeep,
        fontWeight = FontWeight.Bold,
      )
      OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Nom du produit *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(
        value = homologation,
        onValueChange = { homologation = it },
        label = { Text("N° d'homologation (optionnel)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RoleWorkflowConstants.INPUT_CATEGORIES.forEach { (key, label) ->
          FilterChip(selected = category == key, onClick = { category = key }, label = { Text(label) }, modifier = Modifier.heightIn(min = 48.dp))
        }
      }
      OutlinedTextField(value = targetCrops, onValueChange = { targetCrops = it }, label = { Text("Cultures cibles") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = depotCity, onValueChange = { depotCity = it }, label = { Text("Ville / Dépôt de retrait") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = shopAddress, onValueChange = { shopAddress = it }, label = { Text("Adresse exacte de la boutique") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = stockUnits, onValueChange = { stockUnits = it }, label = { Text("Stock dispo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(value = unitLabel, onValueChange = { unitLabel = it }, label = { Text("Unité") }, singleLine = true, modifier = Modifier.weight(1f))
      }
      OutlinedTextField(value = unitPrice, onValueChange = { unitPrice = it }, label = { Text("Prix unitaire (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
          Text(
            text = "Proposer vente à crédit (à la récolte)",
            fontWeight = FontWeight.SemiBold,
          )
        }
        Switch(
          checked = creditAllowed,
          onCheckedChange = { creditAllowed = it },
        )
      }
      if (creditAllowed) {
        OutlinedTextField(value = creditTerms, onValueChange = { creditTerms = it }, label = { Text("Conditions du paiement différé") }, modifier = Modifier.fillMaxWidth())
      }

      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
          Text(
            text = "Publicité ciblée (culture + région)",
            fontWeight = FontWeight.SemiBold,
          )
        }
        Switch(
          checked = targetedAdActive,
          onCheckedChange = { targetedAdActive = it },
        )
      }
      if (targetedAdActive) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = targetedCrop, onValueChange = { targetedCrop = it }, label = { Text("Culture ciblée") }, placeholder = { Text("Tomate") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = targetedRegion, onValueChange = { targetedRegion = it }, label = { Text("Région ciblée") }, singleLine = true, modifier = Modifier.weight(1f))
        }
      }

      OutlinedTextField(value = dosage, onValueChange = { dosage = it }, label = { Text("Dosage simplifié (fiche technique)") }, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = precautions, onValueChange = { precautions = it }, label = { Text("Précautions d'emploi") }, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = tutorialUrl, onValueChange = { tutorialUrl = it }, label = { Text("Lien tutoriel audio/vidéo FR (optionnel)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      Button(
        onClick = {
          val qr = if (homologation.trim().length >= 2) {
            generateQrVerificationCode(productName, homologation)
          } else ""
          onSave(
            InputCatalogOffer(
              supplierId = profile.userId,
              supplierName = profile.displayName,
              isSupplierVerified = false,
              supplierPhone = profile.whatsappNumber.ifBlank { profile.phoneNumber },
              productName = productName.trim(),
              inputCategory = category,
              targetCropTags = targetCrops.trim(),
              homologationNumber = homologation.trim(),
              qrVerificationCode = qr,
              depotRegion = depotCity.trim(),
              depotCity = depotCity.trim(),
              shopAddress = shopAddress.trim(),
              stockUnits = stockUnits.toIntOrNull() ?: 0,
              unitLabel = unitLabel.trim().ifBlank { "unité" },
              unitPriceFcfa = unitPrice.toLongOrNull() ?: 0L,
              creditHarvestAllowed = creditAllowed,
              creditTermsLabel = if (creditAllowed) creditTerms.trim() else "",
              targetedAdActive = targetedAdActive,
              targetedCrop = if (targetedAdActive) targetedCrop.trim() else "",
              targetedRegion = if (targetedAdActive) targetedRegion.trim() else "",
              dosageSummary = dosage.trim(),
              precautions = precautions.trim(),
              tutorialUrl = tutorialUrl.trim(),
            ),
          )
        },
        enabled = productName.trim().length >= 2,
        colors = ButtonDefaults.buttonColors(containerColor = SupplierTeal),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_input_offer_button"),
      ) {
        Text(if (homologation.trim().length >= 2) "Publier avec code QR" else "Publier mon produit", fontWeight = FontWeight.Bold)
      }
    }
  }
}
