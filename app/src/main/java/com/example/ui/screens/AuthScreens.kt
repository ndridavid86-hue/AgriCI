package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.IvorianConstants
import com.example.data.model.isValidWhatsappNumber
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.PlanteurAvatar
import com.example.ui.components.compressImageToDataUri
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AuthWelcomeScreen(
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
      scope = scope,
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
    ) {
      // Hero Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(340.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_farm),
          contentDescription = "Plantation agricole en Côte d'Ivoire",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  ForestGreenDark.copy(alpha = 0.25f),
                  ForestGreenDark.copy(alpha = 0.72f),
                  WarmWhiteBg,
                ),
                startY = 0f,
              )
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
          Surface(
            color = TerracottaOrange,
            shape = RoundedCornerShape(20.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Côte d'Ivoire",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
          Spacer(Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.auth_welcome_title),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      // Main Content Card
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp)
          .align(Alignment.CenterHorizontally)
          .padding(horizontal = 24.dp, vertical = 8.dp),
      ) {
        Text(
          text = stringResource(R.string.auth_welcome_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(22.dp))

        FeatureHighlightRow(
          icon = Icons.Rounded.Forum,
          title = "Fil d'actualité communautaire",
          subtitle = "Partagez jusqu'à 5 photos et 5 vidéos, aimez, commentez et gagnez des étoiles.",
        )
        Spacer(Modifier.height(12.dp))
        FeatureHighlightRow(
          icon = Icons.Rounded.NotificationsActive,
          title = "Conseil agricole du jour",
          subtitle = "Recevez chaque jour des alertes pratiques publiées par l'administrateur.",
        )
        Spacer(Modifier.height(12.dp))
        FeatureHighlightRow(
          icon = Icons.Rounded.AutoStories,
          title = "Documents & services via Wave",
          subtitle = "Documents à 500 FCFA l'unité via lien Wave, capture envoyée sur WhatsApp au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.",
        )

        Spacer(Modifier.height(26.dp))

        if (errorMessage != null) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(14.dp),
            )
          }
          Spacer(Modifier.height(12.dp))
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SageContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountCircle,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(24.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.auth_google_heading),
                  style = MaterialTheme.typography.titleMedium,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = stringResource(R.string.auth_google_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(Modifier.height(16.dp))

            Button(
              onClick = {
                errorMessage = null
                isLoading = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = scope,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                  onAuthCancelled = {
                    isLoading = false
                    errorMessage = context.getString(R.string.auth_error_cancelled)
                  },
                )
              },
              enabled = !isLoading,
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("google_sign_in_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White,
              ),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Login,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                  text = stringResource(R.string.auth_google_button),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.auth_google_note),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(32.dp))
      }
    }
  }
}

@Composable
private fun FeatureHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(SageContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ForestGreen,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
  initialName: String,
  defaultPhotoUrl: String = "",
  isBusy: Boolean,
  onSaveProfile: (
    name: String,
    gender: String,
    cityCommune: String,
    whatsapp: String,
    phone: String,
    photoUrl: String,
    role: String,
    crops: List<String>,
    bio: String,
    details: com.example.data.model.ProfileSetupDetails,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  // Common trunk
  var displayName by remember(initialName) { mutableStateOf(initialName) }
  var primaryPhone by remember { mutableStateOf("") }
  var isPhoneWhatsapp by remember { mutableStateOf(true) }
  var whatsappNumber by remember { mutableStateOf("") }
  var cityCommune by remember { mutableStateOf("") }
  var photoUrl by remember(defaultPhotoUrl) { mutableStateOf(defaultPhotoUrl) }
  var isCompressingPhoto by remember { mutableStateOf(false) }
  var selectedRole by remember { mutableStateOf("") }

  // Role-specific fields
  val selectedCrops = remember { mutableStateListOf("Tomate") }
  var farmSize by remember { mutableStateOf("") }
  var productionZone by remember { mutableStateOf("") }
  var inCooperative by remember { mutableStateOf(false) }
  var cooperativeName by remember { mutableStateOf("") }

  var businessName by remember { mutableStateOf("") }
  var purchaseVolume by remember { mutableStateOf("") }
  val targetZones = remember { mutableStateListOf<String>() }
  val paymentMethods = remember { mutableStateListOf<String>() }

  val inputCategories = remember { mutableStateListOf<String>() }
  var deliveryService by remember { mutableStateOf("") }
  var physicalAddress by remember { mutableStateOf("") }
  var businessCatalog by remember { mutableStateOf("") }

  val advisorSpecialties = remember { mutableStateListOf<String>() }
  var qualificationExperience by remember { mutableStateOf("") }
  val supportModes = remember { mutableStateListOf<String>() }
  var bio by remember { mutableStateOf("") }
  var referralCode by remember { mutableStateOf("") }

  var localError by remember { mutableStateOf<String?>(null) }

  val effectiveWhatsapp = if (isPhoneWhatsapp) primaryPhone else whatsappNumber
  val roleSpecificReady = when (selectedRole) {
    "Producteur" -> selectedCrops.isNotEmpty() && farmSize.isNotBlank()
    "Acheteur / Grossiste" -> businessName.trim().length >= 2 && selectedCrops.isNotEmpty() && purchaseVolume.isNotBlank()
    "Fournisseur d'intrants" -> businessName.trim().length >= 2 && inputCategories.isNotEmpty() && deliveryService.isNotBlank()
    "Conseiller agricole" -> advisorSpecialties.isNotEmpty() && qualificationExperience.trim().length >= 3
    else -> false
  }
  val completedSteps = listOf(
    displayName.trim().length >= 2,
    isValidWhatsappNumber(effectiveWhatsapp),
    cityCommune.trim().length >= 2,
    selectedRole.isNotBlank(),
    roleSpecificReady,
  ).count { it }

  val invalidPhoneMsg = stringResource(R.string.auth_whatsapp_invalid)
  val requiredWhatsappMsg = stringResource(R.string.auth_whatsapp_required)
  val requiredCityMsg = stringResource(R.string.setup_city_required)
  val requiredRoleMsg = stringResource(R.string.setup_role_required)

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      isCompressingPhoto = true
      localError = null
      scope.launch {
        val encoded = withContext(Dispatchers.IO) {
          compressImageToDataUri(context, uri, maxDimension = 160, jpegQuality = 70)
        }
        isCompressingPhoto = false
        if (encoded != null) {
          photoUrl = encoded
        } else {
          localError = "Impossible de lire cette photo. Essayez une autre image."
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmWhiteBg)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 18.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp),
    ) {
      Surface(
        color = SageContainer,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = "Inscription rapide — moins d'une minute",
          style = MaterialTheme.typography.labelMedium,
          color = ForestGreen,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.setup_title),
        style = MaterialTheme.typography.headlineLarge,
        color = ForestGreen,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Remplissez l'essentiel pour accéder immédiatement à AgriCI. Vous pourrez compléter les options bonus plus tard.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(Modifier.height(14.dp))

      // Progress indicator
      Surface(
        color = SageContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (completedSteps == 5) Icons.Rounded.CheckCircle else Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = "$completedSteps / 5 étapes prêtes",
                style = MaterialTheme.typography.labelLarge,
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = "${(completedSteps * 100) / 5}%",
              style = MaterialTheme.typography.labelMedium,
              color = ForestGreen,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Spacer(Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { completedSteps / 5f },
            color = if (completedSteps == 5) ForestGreen else TerracottaOrange,
            trackColor = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
          )
        }
      }

      Spacer(Modifier.height(16.dp))

      // Tronc commun
      Text(
        text = "Informations communes",
        style = MaterialTheme.typography.titleSmall,
        color = ForestGreenDark,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(8.dp))

      // 1. Optional photo / logo compact row
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (isCompressingPhoto) {
            Box(
              modifier = Modifier.size(56.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = ForestGreen, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
            }
          } else {
            PlanteurAvatar(
              name = displayName.ifBlank { "AG" },
              photoUrl = photoUrl,
              size = 56.dp,
            )
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Photo de profil ou logo (optionnel)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = if (photoUrl.isNotBlank() && photoUrl == defaultPhotoUrl) {
                stringResource(R.string.setup_photo_from_google)
              } else {
                "Modifiable plus tard dans votre profil."
              },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          OutlinedButton(
            onClick = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            enabled = !isCompressingPhoto,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("setup_photo_button"),
          ) {
            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (photoUrl.isBlank()) "Ajouter" else "Changer")
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // 2. Mandatory full name / structure
      OutlinedTextField(
        value = displayName,
        onValueChange = {
          displayName = it
          localError = null
        },
        label = { Text("Nom et prénom (ou structure / boutique) *") },
        placeholder = { Text(stringResource(R.string.setup_name_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ForestGreen) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("setup_name_input"),
      )

      Spacer(Modifier.height(12.dp))

      // 3. Mandatory phone + mandatory WhatsApp toggle
      OutlinedTextField(
        value = primaryPhone,
        onValueChange = {
          primaryPhone = it
          localError = null
        },
        label = {
          Text(
            if (isPhoneWhatsapp) "Téléphone / WhatsApp (+225) *"
            else "Numéro de téléphone (+225) *"
          )
        },
        placeholder = { Text(stringResource(R.string.setup_whatsapp_placeholder)) },
        leadingIcon = {
          Icon(
            imageVector = if (isPhoneWhatsapp) Icons.Rounded.Phone else Icons.Rounded.Call,
            contentDescription = null,
            tint = if (isPhoneWhatsapp) WhatsAppGreen else ForestGreen,
          )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("setup_phone_input"),
      )

      Spacer(Modifier.height(6.dp))
      Surface(
        color = SageContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              isPhoneWhatsapp = !isPhoneWhatsapp
              localError = null
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Utilisable sur WhatsApp",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              color = ForestGreenDark,
            )
            Text(
              text = "Un numéro WhatsApp actif est obligatoire pour chaque profil.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.width(8.dp))
          Switch(
            checked = isPhoneWhatsapp,
            onCheckedChange = {
              isPhoneWhatsapp = it
              localError = null
            },
            colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppGreen),
            modifier = Modifier.testTag("setup_phone_is_whatsapp_switch"),
          )
        }
      }

      AnimatedVisibility(visible = !isPhoneWhatsapp) {
        Column {
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = whatsappNumber,
            onValueChange = {
              whatsappNumber = it
              localError = null
            },
            label = { Text("Numéro WhatsApp obligatoire (+225) *") },
            placeholder = { Text(stringResource(R.string.setup_whatsapp_placeholder)) },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = WhatsAppGreen) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("setup_whatsapp_input"),
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      // 4. Mandatory localisation
      OutlinedTextField(
        value = cityCommune,
        onValueChange = {
          cityCommune = it
          localError = null
        },
        label = { Text("Région / Ville / Commune *") },
        placeholder = { Text(stringResource(R.string.setup_city_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("setup_city_input"),
      )
      Spacer(Modifier.height(6.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        items(IvorianConstants.REGIONS) { city ->
          val isCitySelected = cityCommune.equals(city, ignoreCase = true)
          FilterChip(
            selected = isCitySelected,
            onClick = {
              cityCommune = city
              localError = null
            },
            label = { Text(city, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ForestGreen,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.height(48.dp),
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      // 5. Mandatory 4-role selector
      Text(
        text = "Votre rôle principal *",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "Le formulaire s'adapte automatiquement à votre activité.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(8.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("setup_role_dropdown"),
      ) {
        IvorianConstants.USER_ROLES.forEach { role ->
          val isSelected = selectedRole == role
          FilterChip(
            selected = isSelected,
            onClick = {
              selectedRole = role
              localError = null
            },
            label = {
              Text(
                text = OnboardingOptions.roleDisplayLabel(role),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              )
            },
            leadingIcon = if (isSelected) {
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

      // Dynamic role-specific section
      AnimatedVisibility(visible = selectedRole.isNotBlank()) {
        Column {
          Spacer(Modifier.height(16.dp))
          when (selectedRole) {
            "Producteur" -> ProducerSetupSection(
              selectedCrops = selectedCrops,
              farmSize = farmSize,
              onFarmSizeChange = {
                farmSize = it
                localError = null
              },
              productionZone = productionZone,
              onProductionZoneChange = { productionZone = it },
              inCooperative = inCooperative,
              onInCooperativeChange = { inCooperative = it },
              cooperativeName = cooperativeName,
              onCooperativeNameChange = { cooperativeName = it },
            )
            "Acheteur / Grossiste" -> BuyerSetupSection(
              businessName = businessName,
              onBusinessNameChange = {
                businessName = it
                localError = null
              },
              selectedCrops = selectedCrops,
              purchaseVolume = purchaseVolume,
              onPurchaseVolumeChange = {
                purchaseVolume = it
                localError = null
              },
              targetZones = targetZones,
              paymentMethods = paymentMethods,
            )
            "Fournisseur d'intrants" -> SupplierSetupSection(
              businessName = businessName,
              onBusinessNameChange = {
                businessName = it
                localError = null
              },
              inputCategories = inputCategories,
              deliveryService = deliveryService,
              onDeliveryServiceChange = {
                deliveryService = it
                localError = null
              },
              physicalAddress = physicalAddress,
              onPhysicalAddressChange = { physicalAddress = it },
              businessCatalog = businessCatalog,
              onBusinessCatalogChange = { businessCatalog = it },
            )
            "Conseiller agricole" -> AdvisorSetupSection(
              specialties = advisorSpecialties,
              qualificationExperience = qualificationExperience,
              onQualificationChange = {
                qualificationExperience = it
                localError = null
              },
              targetZones = targetZones,
              supportModes = supportModes,
              bio = bio,
              onBioChange = { bio = it },
            )
          }
        }
      }

      Spacer(Modifier.height(14.dp))
      Surface(
        color = ApricotContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.CardGiftcard,
              contentDescription = null,
              tint = TerracottaOrange,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Code de parrainage (optionnel)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = ForestGreenDark,
            )
          }
          Text(
            text = "Saisissez le code d'un ami : vous recevez tous les deux 1 mois gratuit de Compte Vérifié après validation admin.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = referralCode,
            onValueChange = { referralCode = it.uppercase().take(16) },
            placeholder = { Text("Ex. AGRI-AB12CD") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("setup_referral_code_input"),
          )
        }
      }

      if (localError != null) {
        Spacer(Modifier.height(12.dp))
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = localError.orEmpty(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Spacer(Modifier.height(22.dp))

      Button(
        onClick = {
          when {
            displayName.trim().length < 2 ->
              localError = "Veuillez saisir votre nom et prénom (ou nom de la structure)."
            primaryPhone.isBlank() ->
              localError = "Veuillez saisir votre numéro de téléphone (+225)."
            !isValidWhatsappNumber(primaryPhone) ->
              localError = invalidPhoneMsg
            effectiveWhatsapp.isBlank() ->
              localError = requiredWhatsappMsg
            !isValidWhatsappNumber(effectiveWhatsapp) ->
              localError = invalidPhoneMsg
            cityCommune.trim().length < 2 ->
              localError = requiredCityMsg
            selectedRole.isBlank() ->
              localError = requiredRoleMsg
            selectedRole == "Producteur" && farmSize.isBlank() ->
              localError = "Veuillez choisir la superficie exploitée."
            selectedRole == "Acheteur / Grossiste" && businessName.trim().length < 2 ->
              localError = "Veuillez renseigner le nom de votre entreprise, commerce ou marché."
            selectedRole == "Acheteur / Grossiste" && purchaseVolume.isBlank() ->
              localError = "Veuillez sélectionner votre volume habituel d'achat."
            selectedRole == "Fournisseur d'intrants" && businessName.trim().length < 2 ->
              localError = "Veuillez renseigner le nom de votre boutique ou entreprise."
            selectedRole == "Fournisseur d'intrants" && inputCategories.isEmpty() ->
              localError = "Veuillez choisir au moins une catégorie de produits vendus."
            selectedRole == "Fournisseur d'intrants" && deliveryService.isBlank() ->
              localError = "Veuillez préciser votre service de livraison."
            selectedRole == "Conseiller agricole" && advisorSpecialties.isEmpty() ->
              localError = "Veuillez sélectionner au moins une spécialité."
            selectedRole == "Conseiller agricole" && qualificationExperience.trim().length < 3 ->
              localError = "Veuillez indiquer votre diplôme ou vos années d'expérience."
            else -> {
              val details = com.example.data.model.ProfileSetupDetails(
                businessName = businessName.trim(),
                farmSize = if (selectedRole == "Producteur") farmSize else "",
                productionZone = if (selectedRole == "Producteur") productionZone.trim() else "",
                inCooperative = selectedRole == "Producteur" && inCooperative,
                cooperativeName = if (selectedRole == "Producteur" && inCooperative) cooperativeName.trim() else "",
                purchaseVolume = if (selectedRole == "Acheteur / Grossiste") purchaseVolume else "",
                targetZones = if (selectedRole in listOf("Acheteur / Grossiste", "Conseiller agricole")) targetZones.toList() else emptyList(),
                paymentMethods = if (selectedRole == "Acheteur / Grossiste") paymentMethods.toList() else emptyList(),
                inputCategories = if (selectedRole == "Fournisseur d'intrants") inputCategories.toList() else emptyList(),
                deliveryService = if (selectedRole == "Fournisseur d'intrants") deliveryService else "",
                physicalAddress = if (selectedRole == "Fournisseur d'intrants") physicalAddress.trim() else "",
                businessCatalog = if (selectedRole == "Fournisseur d'intrants") businessCatalog.trim() else "",
                advisorSpecialties = if (selectedRole == "Conseiller agricole") advisorSpecialties.toList() else emptyList(),
                qualificationExperience = if (selectedRole == "Conseiller agricole") qualificationExperience.trim() else "",
                supportModes = if (selectedRole == "Conseiller agricole") supportModes.toList() else emptyList(),
                referralCode = referralCode.trim().uppercase(),
              )
              onSaveProfile(
                displayName.trim(),
                "",
                cityCommune.trim(),
                normalizeWhatsappNumber(effectiveWhatsapp),
                normalizeWhatsappNumber(primaryPhone),
                photoUrl,
                selectedRole,
                selectedCrops.toList(),
                if (selectedRole == "Conseiller agricole") bio.trim() else "",
                details,
              )
            }
          }
        },
        enabled = !isBusy && !isCompressingPhoto,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("setup_submit_button"),
      ) {
        if (isBusy) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
          Text(
            text = stringResource(R.string.setup_submit),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(Modifier.height(24.dp))
    }
  }
}
