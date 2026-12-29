package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.IvorianConstants
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange

object OnboardingOptions {
  val CULTURE_FAMILIES: List<Pair<String, List<String>>> = listOf(
    "Maraîchères" to listOf(
      "Tomate",
      "Piment",
      "Aubergine africaine",
      "Gombo",
      "Haricot vert",
      "Carotte",
      "Chou pommé",
      "Oignon",
      "Concombre",
      "Poivron",
      "Laitue",
      "Pastèque",
    ),
    "Vivrières / Céréales" to listOf(
      "Manioc",
      "Igname",
      "Banane plantain",
      "Riz",
      "Maïs",
      "Gingembre",
      "Arachide",
    ),
    "Rente / Export" to listOf(
      "Cacao",
      "Hévéa",
      "Palmier à huile",
      "Anacarde",
      "Café",
    ),
  )

  val FARM_SIZES = listOf(
    "Moins de 1 ha",
    "1 à 5 ha",
    "Plus de 5 ha",
  )

  val PURCHASE_VOLUMES = listOf(
    "Petit détaillant",
    "Demi-gros / en sacs",
    "Gros volume / camions",
  )

  val PAYMENT_METHODS = listOf(
    "Cash à l'enlèvement",
    "Wave",
    "Orange Money",
    "MTN MoMo",
    "Virement",
  )

  val INPUT_CATEGORIES = listOf(
    "Semences / Pépinières",
    "Engrais / Amendements",
    "Produits phytosanitaires",
    "Matériel agricole & outillage",
    "Irrigation",
  )

  val DELIVERY_OPTIONS = listOf(
    "Oui — dans toute la CI",
    "Oui — localement",
    "Retrait en boutique uniquement",
  )

  val ADVISOR_SPECIALTIES = listOf(
    "Maraîchage",
    "Cultures pérennes / rente",
    "Irrigation",
    "Protection phytosanitaire",
    "Montage de business plan",
    "Élevage",
  )

  val SUPPORT_MODES = listOf(
    "Conseil à distance (WhatsApp / Tél.)",
    "Visite sur parcelle",
    "Suivi mensuel",
  )

  const val ALL_CI_ZONE = "Toute la Côte d'Ivoire"

  fun roleDisplayLabel(role: String): String = when (role) {
    "Fournisseur d'intrants" -> "Fournisseur d'intrants & matériels"
    else -> role
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CropFamiliesSelector(
  title: String,
  selectedCrops: MutableList<String>,
  modifier: Modifier = Modifier,
) {
  var expandedFamily by remember { mutableStateOf("Maraîchères") }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${selectedCrops.size} sélectionné(s)",
        style = MaterialTheme.typography.labelSmall,
        color = ForestGreen,
        fontWeight = FontWeight.SemiBold,
      )
    }

    OnboardingOptions.CULTURE_FAMILIES.forEach { (family, items) ->
      val isOpen = expandedFamily == family
      val countInFamily = items.count { it in selectedCrops }
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
          1.dp,
          if (countInFamily > 0) ForestGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { expandedFamily = if (isOpen) "" else family }
              .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = family,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = if (countInFamily > 0) ForestGreen else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            if (countInFamily > 0) {
              Surface(
                color = SageContainer,
                shape = RoundedCornerShape(999.dp),
              ) {
                Text(
                  text = "$countInFamily",
                  style = MaterialTheme.typography.labelSmall,
                  color = ForestGreenDark,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
              Spacer(Modifier.width(6.dp))
            }
            Icon(
              imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = family,
              tint = ForestGreen,
            )
          }
          AnimatedVisibility(visible = isOpen) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            ) {
              items.forEach { crop ->
                val selected = crop in selectedCrops
                FilterChip(
                  selected = selected,
                  onClick = {
                    if (selected && selectedCrops.size > 1) {
                      selectedCrops.remove(crop)
                    } else if (!selected) {
                      selectedCrops.add(crop)
                    }
                  },
                  label = { Text(crop) },
                  leadingIcon = if (selected) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                  } else null,
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ForestGreen,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProducerSetupSection(
  selectedCrops: MutableList<String>,
  farmSize: String,
  onFarmSizeChange: (String) -> Unit,
  productionZone: String,
  onProductionZoneChange: (String) -> Unit,
  inCooperative: Boolean,
  onInCooperativeChange: (Boolean) -> Unit,
  cooperativeName: String,
  onCooperativeNameChange: (String) -> Unit,
) {
  RoleSectionCard(
    icon = Icons.Rounded.Agriculture,
    title = "Votre exploitation",
    subtitle = "Dites-nous ce que vous cultivez et sur quelle superficie.",
  ) {
    CropFamiliesSelector(
      title = "Type de cultures *",
      selectedCrops = selectedCrops,
    )

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Superficie exploitée *",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.FARM_SIZES.forEach { size ->
        val selected = farmSize == size
        FilterChip(
          selected = selected,
          onClick = { onFarmSizeChange(size) },
          label = { Text(size) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = productionZone,
      onValueChange = { if (it.length <= 120) onProductionZoneChange(it) },
      label = { Text("Village / zone de production (optionnel)") },
      placeholder = { Text("Ex. Village de Koupéla, axe Soubré") },
      leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("setup_production_zone_input"),
    )

    Spacer(Modifier.height(10.dp))
    Surface(
      color = SageContainer.copy(alpha = 0.55f),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onInCooperativeChange(!inCooperative) }
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Membre d'une coopérative ? (optionnel)",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = inCooperative,
          onCheckedChange = onInCooperativeChange,
          colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen),
        )
      }
    }
    AnimatedVisibility(visible = inCooperative) {
      Column {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = cooperativeName,
          onValueChange = { if (it.length <= 120) onCooperativeNameChange(it) },
          label = { Text("Nom de la coopérative") },
          placeholder = { Text("Ex. Coopérative SCAPCI") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyerSetupSection(
  businessName: String,
  onBusinessNameChange: (String) -> Unit,
  selectedCrops: MutableList<String>,
  purchaseVolume: String,
  onPurchaseVolumeChange: (String) -> Unit,
  targetZones: MutableList<String>,
  paymentMethods: MutableList<String>,
) {
  RoleSectionCard(
    icon = Icons.Rounded.Business,
    title = "Votre activité d'achat",
    subtitle = "Précisez vos produits recherchés et vos volumes.",
  ) {
    OutlinedTextField(
      value = businessName,
      onValueChange = { if (it.length <= 120) onBusinessNameChange(it) },
      label = { Text("Entreprise, commerce ou marché *") },
      placeholder = { Text("Ex. Marché de gros d'Abobo, Éts Kouassi") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("setup_business_name_input"),
    )

    Spacer(Modifier.height(14.dp))
    CropFamiliesSelector(
      title = "Produits recherchés *",
      selectedCrops = selectedCrops,
    )

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Volume habituel d'achat *",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.PURCHASE_VOLUMES.forEach { vol ->
        FilterChip(
          selected = purchaseVolume == vol,
          onClick = { onPurchaseVolumeChange(vol) },
          label = { Text(vol) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(14.dp))
    MultiZoneSelector(
      title = "Zones d'approvisionnement ciblées",
      selectedZones = targetZones,
    )

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Moyens de paiement proposés",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.PAYMENT_METHODS.forEach { method ->
        val selected = method in paymentMethods
        FilterChip(
          selected = selected,
          onClick = {
            if (selected) paymentMethods.remove(method) else paymentMethods.add(method)
          },
          label = { Text(method) },
          leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
          } else null,
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = TerracottaOrange,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupplierSetupSection(
  businessName: String,
  onBusinessNameChange: (String) -> Unit,
  inputCategories: MutableList<String>,
  deliveryService: String,
  onDeliveryServiceChange: (String) -> Unit,
  physicalAddress: String,
  onPhysicalAddressChange: (String) -> Unit,
  businessCatalog: String,
  onBusinessCatalogChange: (String) -> Unit,
) {
  RoleSectionCard(
    icon = Icons.Rounded.Storefront,
    title = "Votre boutique d'intrants",
    subtitle = "Aidez les producteurs à trouver vos produits et matériels.",
  ) {
    OutlinedTextField(
      value = businessName,
      onValueChange = { if (it.length <= 120) onBusinessNameChange(it) },
      label = { Text("Nom de la boutique / entreprise *") },
      placeholder = { Text("Ex. Agro-Intrants Bouaké") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("setup_supplier_name_input"),
    )

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Catégories de produits vendus *",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.INPUT_CATEGORIES.forEach { cat ->
        val selected = cat in inputCategories
        FilterChip(
          selected = selected,
          onClick = {
            if (selected) inputCategories.remove(cat) else inputCategories.add(cat)
          },
          label = { Text(cat) },
          leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
          } else null,
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Service de livraison *",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.DELIVERY_OPTIONS.forEach { option ->
        FilterChip(
          selected = deliveryService == option,
          onClick = { onDeliveryServiceChange(option) },
          label = { Text(option) },
          leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp)) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = physicalAddress,
      onValueChange = { if (it.length <= 160) onPhysicalAddressChange(it) },
      label = { Text("Adresse physique (quartier / repère)") },
      placeholder = { Text("Ex. Adjamé Forum, face pharmacie") },
      leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("setup_physical_address_input"),
    )

    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
      value = businessCatalog,
      onValueChange = { if (it.length <= 160) onBusinessCatalogChange(it) },
      label = { Text("WhatsApp Business ou catalogue (optionnel)") },
      placeholder = { Text("Ex. lien wa.me/c/... ou numéro pro") },
      leadingIcon = { Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = TerracottaOrange) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvisorSetupSection(
  specialties: MutableList<String>,
  qualificationExperience: String,
  onQualificationChange: (String) -> Unit,
  targetZones: MutableList<String>,
  supportModes: MutableList<String>,
  bio: String,
  onBioChange: (String) -> Unit,
) {
  RoleSectionCard(
    icon = Icons.Rounded.School,
    title = "Votre expertise agricole",
    subtitle = "Mettez en avant vos spécialités et vos zones de visite.",
  ) {
    Text(
      text = "Spécialités *",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.ADVISOR_SPECIALTIES.forEach { spec ->
        val selected = spec in specialties
        FilterChip(
          selected = selected,
          onClick = {
            if (selected) specialties.remove(spec) else specialties.add(spec)
          },
          label = { Text(spec) },
          leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
          } else null,
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = qualificationExperience,
      onValueChange = { if (it.length <= 160) onQualificationChange(it) },
      label = { Text("Diplôme / années d'expérience *") },
      placeholder = { Text("Ex. BTS Agriculture Tropicale, 10+ ans d'exp.") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("setup_qualification_input"),
    )

    Spacer(Modifier.height(14.dp))
    MultiZoneSelector(
      title = "Zones d'intervention",
      selectedZones = targetZones,
    )

    Spacer(Modifier.height(14.dp))
    Text(
      text = "Modes d'accompagnement proposés",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OnboardingOptions.SUPPORT_MODES.forEach { mode ->
        val selected = mode in supportModes
        FilterChip(
          selected = selected,
          onClick = {
            if (selected) supportModes.remove(mode) else supportModes.add(mode)
          },
          label = { Text(mode) },
          leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
          } else null,
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = TerracottaOrange,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = bio,
      onValueChange = { if (it.length <= 180) onBioChange(it) },
      label = { Text("Courte biographie (optionnel, 2 lignes max)") },
      placeholder = { Text("Présentez brièvement votre expertise de terrain…") },
      minLines = 2,
      maxLines = 2,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiZoneSelector(
  title: String,
  selectedZones: MutableList<String>,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val zones = listOf(OnboardingOptions.ALL_CI_ZONE) + IvorianConstants.REGIONS
      zones.forEach { zone ->
        val selected = zone in selectedZones
        FilterChip(
          selected = selected,
          onClick = {
            if (zone == OnboardingOptions.ALL_CI_ZONE) {
              if (selected) {
                selectedZones.remove(zone)
              } else {
                selectedZones.clear()
                selectedZones.add(zone)
              }
            } else {
              selectedZones.remove(OnboardingOptions.ALL_CI_ZONE)
              if (selected) selectedZones.remove(zone) else selectedZones.add(zone)
            }
          },
          label = { Text(zone, style = MaterialTheme.typography.labelMedium) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ForestGreen,
            selectedLabelColor = Color.White,
          ),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }
  }
}

@Composable
private fun RoleSectionCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  content: @Composable () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.28f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ForestGreen,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = ForestGreenDark,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      content()
    }
  }
}
