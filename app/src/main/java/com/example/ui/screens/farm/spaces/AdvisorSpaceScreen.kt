package com.example.ui.screens.farm.spaces

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PublicMember
import com.example.data.model.UserProfile
import com.example.data.model.formatFcfa
import com.example.farm.AgroDiagnosticRequest
import com.example.farm.CropFamily
import com.example.farm.FarmParcel
import com.example.farm.buildSmartCalendarReminders
import com.example.farm.classifyCropFamily
import com.example.farm.isAdvisorRole
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.compressImageToDataUri
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val AdvisorDeep = Color(0xFF1A403E)
private val AdvisorMid = Color(0xFF286357)
private val AdvisorTint = Color(0xFFE1F0EE)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvisorSpaceScreen(
  profile: UserProfile,
  isVerified: Boolean,
  diagnostics: List<AgroDiagnosticRequest>,
  parcels: List<FarmParcel>,
  onCreateDiagnostic: (AgroDiagnosticRequest, () -> Unit) -> Unit,
  onReplyDiagnostic: (
    diagId: String,
    status: String,
    diagnosisText: String,
    solutionCostFcfa: Long,
    expectedGainLabel: String,
    neutralAdvice: String,
    onDone: () -> Unit,
  ) -> Unit,
  onDeleteDiagnostic: (String) -> Unit,
  onOpenWeather: () -> Unit,
  onBack: () -> Unit,
  publicMembers: List<PublicMember> = emptyList(),
  userEmail: String = "",
  onOpenForum: () -> Unit = onBack,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showCreateForm by remember { mutableStateOf(false) }
  var showVerificationSheet by remember { mutableStateOf(false) }
  var replyTarget by remember { mutableStateOf<AgroDiagnosticRequest?>(null) }

  val advisors = remember(publicMembers) {
    publicMembers
      .filter { isAdvisorRole(it.role) }
      .sortedBy { it.displayName.lowercase(Locale.FRENCH) }
  }

  Scaffold(
    topBar = {
      SpaceTopBar(
        title = "Espace Conseiller agricole",
        subtitle = "Accès gratuit • Annuaire, télé-diagnostic & suivi",
        containerColor = AdvisorDeep,
        onBack = onBack,
      )
    },
    floatingActionButton = {
      if (selectedTab == 1) {
        FloatingActionButton(
          onClick = { showCreateForm = true },
          containerColor = AdvisorMid,
          contentColor = Color.White,
          modifier = Modifier.testTag("advisor_add_diag_fab"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Demander un télé-diagnostic",
          )
        }
      }
    },
    containerColor = WarmWhiteBg,
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 12.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = AdvisorMid,
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Conseillers", maxLines = 1) },
          modifier = Modifier.testTag("advisor_tab_directory"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Télé-diagnostic", maxLines = 1) },
          modifier = Modifier.testTag("advisor_tab_diag"),
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Suivi parcelles", maxLines = 1) },
          modifier = Modifier.testTag("advisor_tab_parcels"),
        )
      }

      when (selectedTab) {
        0 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Surface(
              color = AdvisorTint,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, AdvisorMid.copy(alpha = 0.25f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Votre vitrine professionnelle",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = AdvisorDeep,
                )
                Text(
                  text = "${profile.displayName} • ${profile.role} • ${profile.effectiveCity()}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
                if (profile.crops.isNotEmpty()) {
                  Text(
                    text = "Spécialités : ${profile.crops.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                OutlinedButton(
                  onClick = onOpenForum,
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("advisor_open_forum_button"),
                ) {
                  Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Répondre aux questions sur le forum gratuit")
                }
              }
            }
          }
          if (!isVerified) {
            item {
              VerifiedPerkBanner(
                badgeLabel = "Conseiller Certifié",
                title = "Apparaissez en premier & conseillez par photo / WhatsApp",
                description = "Le badge « Conseiller Certifié » valide vos diplômes et avis clients, active le télé-diagnostic photo, le suivi de parcelles à distance et vous recommande en priorité.",
                onUnlock = { showVerificationSheet = true },
              )
            }
          }
          item {
            Text(
              text = "Annuaire des conseillers (${advisors.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = AdvisorDeep,
            )
          }
          if (advisors.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.School,
                title = "Aucun conseiller inscrit",
                body = "Les agronomes et conseillers agricoles inscrits sur AgriCI apparaissent ici.",
              )
            }
          } else {
            items(advisors, key = { it.userId }) { adv ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(adv.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdvisorDeep)
                      Text("${adv.role} • ${adv.cityCommune.ifBlank { "Côte d'Ivoire" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  if (adv.postsCount > 0L || adv.commentsCount > 0L || adv.starsCount > 0L) {
                    Text(
                      text = "Activité forum : ${adv.postsCount} pub. • ${adv.commentsCount} réponses • ${adv.starsCount} étoiles",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (adv.whatsappNumber.isNotBlank() || adv.phoneNumber.isNotBlank()) {
                    Button(
                      onClick = {
                        openWhatsAppDirect(
                          context,
                          adv.whatsappNumber.ifBlank { adv.phoneNumber },
                          "Bonjour ${adv.displayName}, je vous contacte via AgriCI pour un conseil agricole.",
                        )
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Contacter sur WhatsApp")
                    }
                  }
                }
              }
            }
          }
        }

        1 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (diagnostics.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.MedicalServices,
                title = "Aucun télé-diagnostic en cours",
                body = "Envoyez une photo d'une feuille malade ou d'un sol pour recevoir un diagnostic neutre et chiffré (coût vs gain attendu).",
              )
            }
          } else {
            items(diagnostics, key = { it.id }) { diag ->
              val fam = CropFamily.fromKey(diag.cropFamily)
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AdvisorMid.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(
                        "${diag.cropTag} • ${diag.producerName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdvisorDeep,
                      )
                      Text(diag.region.ifBlank { "Côte d'Ivoire" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (diag.producerId == profile.userId) {
                      IconButton(onClick = { onDeleteDiagnostic(diag.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = AlertRed)
                      }
                    }
                  }
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CropFamilyBadge(family = fam)
                    Surface(
                      color = when (diag.status) {
                        "resolu" -> SageContainer
                        "en_cours" -> ApricotContainer
                        else -> AdvisorTint
                      },
                      shape = RoundedCornerShape(999.dp),
                    ) {
                      Text(
                        text = when (diag.status) {
                          "resolu" -> "Résolu"
                          "en_cours" -> "En cours"
                          else -> "Nouveau"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AdvisorDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Text("Symptômes : ${diag.symptomNotes}", style = MaterialTheme.typography.bodySmall)
                  if (diag.photoData.isNotBlank()) {
                    PlanteurPhoto(
                      source = diag.photoData,
                      contentDescription = "Photo diagnostic ${diag.cropTag}",
                      modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
                    )
                  }
                  if (diag.diagnosisText.isNotBlank()) {
                    Surface(
                      color = SageContainer.copy(alpha = 0.55f),
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Diagnostic de ${diag.advisorName}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ForestGreenDark)
                        Text(diag.diagnosisText, style = MaterialTheme.typography.bodySmall)
                        if (diag.solutionCostFcfa > 0L || diag.expectedGainLabel.isNotBlank()) {
                          Text(
                            "Coût estimé : ${formatFcfa(diag.solutionCostFcfa)} • Gain attendu : ${diag.expectedGainLabel.ifBlank { "à évaluer" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TerracottaDark,
                            fontWeight = FontWeight.Bold,
                          )
                        }
                        if (diag.neutralAdvice.isNotBlank()) {
                          Text("Conseil neutre : ${diag.neutralAdvice}", style = MaterialTheme.typography.bodySmall, color = AdvisorDeep)
                        }
                      }
                    }
                  }
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = { replyTarget = diag },
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Diagnostiquer")
                    }
                    Button(
                      onClick = {
                        openWhatsAppDirect(
                          context,
                          diag.producerPhone,
                          "Bonjour ${diag.producerName}, je fais suite à votre demande de télé-diagnostic AgriCI sur ${diag.cropTag}.",
                        )
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("WhatsApp")
                    }
                  }
                }
              }
            }
          }
        }

        2 -> LazyColumn(
          contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            OutlinedButton(
              onClick = onOpenWeather,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
              Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Consulter la météo locale & risques climatiques")
            }
          }
          if (parcels.isEmpty()) {
            item {
              EmptyStatePanel(
                icon = Icons.Rounded.NotificationsActive,
                title = "Aucune parcelle suivie",
                body = "Les parcelles GPS enregistrées apparaissent ici avec leurs alertes météo et rappels de traitement.",
              )
            }
          } else {
            items(parcels, key = { it.id }) { parcel ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AdvisorMid.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                      Text(parcel.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AdvisorDeep)
                      Text(
                        "${parcel.cropTag} • ${String.format(Locale.FRENCH, "%.2f", parcel.areaSqMeters / 10_000.0)} ha • ${parcel.cityName.ifBlank { parcel.region }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    CropFamilyBadge(family = classifyCropFamily(parcel.cropTag))
                  }
                  buildSmartCalendarReminders(parcel).forEach { (whenLabel, task) ->
                    Text("• $whenLabel : $task", style = MaterialTheme.typography.bodySmall, color = AdvisorDeep)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateForm) {
    CreateDiagnosticSheet(
      profile = profile,
      onDismiss = { showCreateForm = false },
      onSubmit = { req -> onCreateDiagnostic(req) { showCreateForm = false } },
    )
  }

  replyTarget?.let { diag ->
    ReplyDiagnosticSheet(
      diag = diag,
      onDismiss = { replyTarget = null },
      onSubmit = { status, text, cost, gain, neutral ->
        onReplyDiagnostic(diag.id, status, text, cost, gain, neutral) { replyTarget = null }
      },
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateDiagnosticSheet(
  profile: UserProfile,
  onDismiss: () -> Unit,
  onSubmit: (AgroDiagnosticRequest) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var family by remember { mutableStateOf(CropFamily.MARAICHERE_PERISSABLE) }
  var cropTag by remember { mutableStateOf(profile.crops.firstOrNull().orEmpty().ifBlank { "Tomate" }) }
  var symptomNotes by remember { mutableStateOf("") }
  var photoData by remember { mutableStateOf("") }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      val data = withContext(Dispatchers.IO) { compressImageToDataUri(context, uri, 360, 68) }
      if (!data.isNullOrBlank()) photoData = data
    }
  }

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
      Text("Envoyer un télé-diagnostic", style = MaterialTheme.typography.titleLarge, color = AdvisorDeep, fontWeight = FontWeight.Bold)
      CropFamilySelectorRow(selectedFamily = family, onSelect = { family = it; cropTag = it.sampleCrops.first() })
      OutlinedTextField(value = cropTag, onValueChange = { cropTag = it }, label = { Text("Culture concernée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = symptomNotes, onValueChange = { symptomNotes = it }, label = { Text("Symptômes observés (feuilles, sol, tiges) *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      OutlinedButton(
        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
      ) {
        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (photoData.isBlank()) "Joindre photo feuille ou sol" else "Photo jointe (changer)")
      }
      Button(
        onClick = {
          onSubmit(
            AgroDiagnosticRequest(
              producerId = profile.userId,
              producerName = profile.displayName,
              producerPhone = profile.whatsappNumber.ifBlank { profile.phoneNumber },
              cropTag = cropTag.trim().ifBlank { family.sampleCrops.first() },
              cropFamily = family.key,
              region = profile.effectiveCity(),
              symptomNotes = symptomNotes.trim(),
              photoData = photoData,
            ),
          )
        },
        enabled = symptomNotes.trim().length >= 4,
        colors = ButtonDefaults.buttonColors(containerColor = AdvisorMid),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_diagnostic_button"),
      ) {
        Text("Envoyer au conseiller", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReplyDiagnosticSheet(
  diag: AgroDiagnosticRequest,
  onDismiss: () -> Unit,
  onSubmit: (status: String, text: String, cost: Long, gain: String, neutral: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var status by remember { mutableStateOf("resolu") }
  var text by remember { mutableStateOf(diag.diagnosisText) }
  var cost by remember { mutableStateOf(if (diag.solutionCostFcfa > 0) diag.solutionCostFcfa.toString() else "") }
  var gain by remember { mutableStateOf(diag.expectedGainLabel) }
  var neutral by remember { mutableStateOf(diag.neutralAdvice) }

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
      Text("Réponse conseiller • ${diag.cropTag}", style = MaterialTheme.typography.titleLarge, color = AdvisorDeep, fontWeight = FontWeight.Bold)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("en_cours" to "En cours", "resolu" to "Résolu").forEach { (k, l) ->
          FilterChip(selected = status == k, onClick = { status = k }, label = { Text(l) }, modifier = Modifier.heightIn(min = 48.dp))
        }
      }
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Diagnostic technique *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Coût estimé (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(value = gain, onValueChange = { gain = it }, label = { Text("Gain attendu") }, placeholder = { Text("Ex. +25 % rendement") }, singleLine = true, modifier = Modifier.weight(1f))
      }
      OutlinedTextField(value = neutral, onValueChange = { neutral = it }, label = { Text("Recommandation neutre (sans biais produit)") }, modifier = Modifier.fillMaxWidth())
      Button(
        onClick = { onSubmit(status, text.trim(), cost.toLongOrNull() ?: 0L, gain.trim(), neutral.trim()) },
        enabled = text.trim().length >= 5,
        colors = ButtonDefaults.buttonColors(containerColor = AdvisorMid),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_diagnostic_reply_button"),
      ) {
        Text("Publier le diagnostic chiffré", fontWeight = FontWeight.Bold)
      }
    }
  }
}
