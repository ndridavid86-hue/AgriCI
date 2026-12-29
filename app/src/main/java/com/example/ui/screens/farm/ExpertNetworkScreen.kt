package com.example.ui.screens.farm

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.IvorianConstants
import com.example.data.model.formatRemainingCountdown
import com.example.farm.ExpertComment
import com.example.farm.ExpertPost
import com.example.farm.ExpertSubscription
import com.example.farm.FarmSuiteConstants
import com.example.ui.components.openWavePaymentLink
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import com.example.ui.theme.WaveBlue
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertNetworkScreen(
  currentUserId: String,
  currentUserName: String,
  isAdmin: Boolean,
  ownSubscription: ExpertSubscription?,
  allSubscriptionsAdmin: List<ExpertSubscription>,
  posts: List<ExpertPost>,
  observeComments: (String) -> Flow<List<ExpertComment>>,
  onSubmitSubscription: (displayName: String, specialty: String, organization: String, payerPhone: String, txRef: String, onDone: () -> Unit) -> Unit,
  onAdminReviewSub: (userId: String, approve: Boolean, note: String) -> Unit,
  onPublishPost: (authorName: String, specialty: String, postType: String, title: String, body: String, cropTag: String, region: String, onDone: () -> Unit) -> Unit,
  onToggleLike: (ExpertPost) -> Unit,
  onDeletePost: (String) -> Unit,
  onAddComment: (postId: String, isExpertAuthor: Boolean, text: String, onDone: () -> Unit) -> Unit,
  onNotify: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val isActiveExpert = true
  var filterType by remember { mutableStateOf("tous") }
  var showSubDialog by remember { mutableStateOf(false) }
  var showPublishDialog by remember { mutableStateOf(false) }
  var activePostForComments by remember { mutableStateOf<ExpertPost?>(null) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(1_000L)
      nowMillis = System.currentTimeMillis()
    }
  }

  val filteredPosts = remember(posts, filterType) {
    if (filterType == "tous") posts else posts.filter { it.postType == filterType }
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Espace Experts", fontWeight = FontWeight.Bold, color = ForestGreen)
            Text("Alertes, diagnostics & réseau pro", style = MaterialTheme.typography.labelSmall)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("experts_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          if (isActiveExpert) showPublishDialog = true else showSubDialog = true
        },
        containerColor = if (isActiveExpert) ForestGreen else TerracottaOrange,
        contentColor = Color.White,
        icon = { Icon(if (isActiveExpert) Icons.Rounded.Add else Icons.Rounded.School, contentDescription = null) },
        text = { Text(if (isActiveExpert) "Publier" else "Rejoindre (25 000 F)") },
        modifier = Modifier.testTag("experts_primary_fab"),
      )
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Subscription / Banner Hero
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(Brush.linearGradient(listOf(ForestGreenDark, ForestGreen)))
              .padding(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = Color(0xFFFFE082))
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Techniciens, entreprises & agronomes",
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = "Publiez des alertes (épidémies, météo, bonnes pratiques), animez des discussions et proposez vos diagnostics et suivis aux producteurs.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
              )
              if (isActiveExpert) {
                Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                  Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFFA5D6A7), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                      "Accès gratuit et ouvert à tous",
                      color = Color.White,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                if (ownSubscription != null && ownSubscription.status == "active" && ownSubscription.expiresAtMillis > 0L) {
                  val countdown = formatRemainingCountdown(ownSubscription.expiresAtMillis, nowMillis)
                  Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color(0xFFFFE082), modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(
                        text = "Abonnement Expert actif — $countdown",
                        color = Color(0xFFFFE082),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("expert_subscription_countdown"),
                      )
                    }
                  }
                }
              } else {
                Text(
                  text = "Tarif : 25 000 FCFA / mois • Lien Wave : ${IvorianConstants.WAVE_PAY_LINK_BASE} • Capture WhatsApp : ${IvorianConstants.WHATSAPP_ADMIN_SHORT}",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFFFFE082),
                  fontWeight = FontWeight.Bold,
                )
                val pending = ownSubscription?.status == "pending_validation"
                Button(
                  onClick = { showSubDialog = true },
                  colors = ButtonDefaults.buttonColors(containerColor = WaveBlue),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().testTag("experts_subscribe_button"),
                ) {
                  Text(if (pending) "Demande en attente de validation admin" else "S'inscrire à l'Espace Experts (Wave)")
                }
              }
            }
          }
        }

        // Admin approval panel when there are pending/active subscriptions
        if (isAdmin && allSubscriptionsAdmin.isNotEmpty()) {
          item {
            Surface(
              color = ApricotContainer,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, TerracottaOrange.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Validation des abonnements Experts (${allSubscriptionsAdmin.size})", fontWeight = FontWeight.Bold, color = Color(0xFF6D2B04))
                allSubscriptionsAdmin.forEach { sub ->
                  Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text("${sub.displayName} • ${sub.specialty}", fontWeight = FontWeight.Bold)
                      Text("Wave : ${sub.payerPhone} • Réf : ${sub.transactionRef} • Statut : ${sub.status}", style = MaterialTheme.typography.labelSmall)
                      if (sub.status == "active" && sub.expiresAtMillis > 0L) {
                        val subCountdown = formatRemainingCountdown(sub.expiresAtMillis, nowMillis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Icon(Icons.Rounded.Timer, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                          Spacer(Modifier.width(4.dp))
                          Text(
                            text = "Temps restant : $subCountdown",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                          )
                        }
                      }
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                          onClick = { onAdminReviewSub(sub.userId, true, "Paiement Wave 25 000 FCFA vérifié") },
                          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        ) { Text("Valider 30 j") }
                        OutlinedButton(
                          onClick = { onAdminReviewSub(sub.userId, false, "Paiement non trouvé") },
                        ) { Text("Refuser") }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Post type filters
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = filterType == "tous",
                onClick = { filterType = "tous" },
                label = { Text("Tout") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
              )
            }
            items(FarmSuiteConstants.EXPERT_POST_TYPES) { (k, label) ->
              FilterChip(
                selected = filterType == k,
                onClick = { filterType = k },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
              )
            }
          }
        }

        if (filteredPosts.isEmpty()) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Aucune publication expert pour le moment", fontWeight = FontWeight.Bold, color = ForestGreen)
                Text("Les agronomes et entreprises abonnés publieront ici leurs alertes et diagnostics.", style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        } else {
          items(filteredPosts, key = { it.id }) { post ->
            val isAlert = post.postType.startsWith("alerte_")
            val typeLabel = FarmSuiteConstants.EXPERT_POST_TYPES.firstOrNull { it.first == post.postType }?.second ?: post.postType
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, if (isAlert) AlertRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Surface(color = if (isAlert) AlertRedContainer else SageContainer, shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                      if (isAlert) Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AlertRed, modifier = Modifier.size(14.dp))
                      Spacer(Modifier.width(4.dp))
                      Text(typeLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isAlert) AlertRed else ForestGreen)
                    }
                  }
                  if (post.authorId == currentUserId || isAdmin) {
                    IconButton(onClick = { onDeletePost(post.id) }) {
                      Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", modifier = Modifier.size(18.dp))
                    }
                  }
                }
                Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                Text("${post.authorName} • ${post.authorSpecialty} • ${post.cropTag}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(post.body, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                  TextButton(onClick = { onToggleLike(post) }) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (currentUserId in post.likedBy) TerracottaOrange else ForestGreen)
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likeCount}")
                  }
                  TextButton(onClick = { activePostForComments = post }) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Discussions (${post.commentCount})")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showSubDialog) {
    ExpertSubscriptionWaveDialog(
      defaultName = currentUserName,
      onSubmit = { name, spec, org, phone, txRef ->
        onSubmitSubscription(name, spec, org, phone, txRef) { showSubDialog = false }
      },
      onNotify = onNotify,
      onDismiss = { showSubDialog = false },
    )
  }

  if (showPublishDialog) {
    PublishExpertPostDialog(
      defaultName = ownSubscription?.displayName?.ifBlank { currentUserName } ?: currentUserName,
      defaultSpecialty = ownSubscription?.specialty?.ifBlank { "Agronome AgriCI" } ?: "Administrateur Agronome",
      onPublish = { name, spec, type, title, body, crop, region ->
        onPublishPost(name, spec, type, title, body, crop, region) { showPublishDialog = false }
      },
      onDismiss = { showPublishDialog = false },
    )
  }

  activePostForComments?.let { post ->
    ExpertCommentsSheet(
      post = post,
      commentsFlow = observeComments(post.id),
      isExpertAuthor = isActiveExpert,
      onAddComment = { text, clear -> onAddComment(post.id, isActiveExpert, text, clear) },
      onDismiss = { activePostForComments = null },
    )
  }
}

@Composable
private fun ExpertSubscriptionWaveDialog(
  defaultName: String,
  onSubmit: (String, String, String, String, String) -> Unit,
  onNotify: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  var name by remember { mutableStateOf(defaultName) }
  var specialty by remember { mutableStateOf("Technicien supérieur agricole") }
  var org by remember { mutableStateOf("") }
  var payerPhone by remember { mutableStateOf("") }
  var txRef by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rejoindre l'Espace Experts", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = Color(0xFFE3F5FC), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, WaveBlue.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("25 000 FCFA / mois", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0A4D73))
            Text(
              text = "Cliquez sur le lien Wave, insérez le montant (25 000 FCFA) puis envoyez la capture du dépôt par WhatsApp au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}. Un compte à rebours démarre dès la validation admin.",
              style = MaterialTheme.typography.bodySmall,
            )
            Button(
              onClick = {
                openWavePaymentLink(context, IvorianConstants.WAVE_PAY_LINK_BASE) { fallback ->
                  clipboard.setText(AnnotatedString(fallback))
                  onNotify("Lien Wave copié : $fallback")
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = WaveBlue),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().testTag("expert_sub_wave_link_button"),
            ) {
              Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Ouvrir le lien Wave (insérer 25 000 F)")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TextButton(onClick = {
                clipboard.setText(AnnotatedString(IvorianConstants.WAVE_PAY_LINK_BASE))
                onNotify("Lien Wave copié : ${IvorianConstants.WAVE_PAY_LINK_BASE}")
              }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copier lien Wave")
              }
              TextButton(onClick = {
                val msg = Uri.encode("Bonjour AgriCI, je souhaite activer mon abonnement Espace Experts (25 000 FCFA/mois). Voici la capture de mon dépôt Wave : ${txRef.trim()}")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${IvorianConstants.WHATSAPP_PAYMENT_WA_ID}?text=$msg"))
                runCatching { context.startActivity(intent) }
              }) {
                Text("Capture WhatsApp", color = WhatsAppGreen, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom complet / Entreprise") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Spécialité (ex. Agronome cacao, Phyto)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Structure / Cabinet (optionnel)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = payerPhone, onValueChange = { payerPhone = it }, label = { Text("Votre numéro Wave payeur") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = txRef, onValueChange = { txRef = it }, label = { Text("Référence / ID transaction Wave") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.trim().length < 2) { error = "Entrez votre nom."; return@Button }
          if (specialty.trim().length < 2) { error = "Précisez votre spécialité."; return@Button }
          if (payerPhone.filter { it.isDigit() }.length < 8) { error = "Numéro Wave invalide."; return@Button }
          if (txRef.trim().length < 3) { error = "Indiquez la référence Wave."; return@Button }
          onSubmit(name.trim(), specialty.trim(), org.trim(), payerPhone.trim(), txRef.trim())
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      ) { Text("Envoyer la demande") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
  )
}

@Composable
private fun PublishExpertPostDialog(
  defaultName: String,
  defaultSpecialty: String,
  onPublish: (String, String, String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var postType by remember { mutableStateOf("alerte_epidemie") }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var crop by remember { mutableStateOf("Tomate") }
  var region by remember { mutableStateOf("Toutes régions") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Publier dans l'Espace Experts", fontWeight = FontWeight.Bold, color = ForestGreen) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(FarmSuiteConstants.EXPERT_POST_TYPES) { (k, lbl) ->
            FilterChip(selected = postType == k, onClick = { postType = k }, label = { Text(lbl) })
          }
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre de l'alerte ou diagnostic") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Détails, solution & suivi conseillé") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(IvorianConstants.CROP_OPTIONS.take(15)) { c ->
            FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Région concernée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.trim().length < 2) { error = "Entrez un titre."; return@Button }
          if (body.trim().length < 5) { error = "Détaillez votre message."; return@Button }
          onPublish(defaultName, defaultSpecialty, postType, title.trim(), body.trim(), crop, region.trim())
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
      ) { Text("Publier") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpertCommentsSheet(
  post: ExpertPost,
  commentsFlow: Flow<List<ExpertComment>>,
  isExpertAuthor: Boolean,
  onAddComment: (String, () -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
  var text by remember { mutableStateOf("") }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Discussion — ${post.title}", fontWeight = FontWeight.Bold, color = ForestGreen)
      LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (comments.isEmpty()) {
          item { Text("Aucune réponse encore. Posez votre question ou partagez votre diagnostic.", style = MaterialTheme.typography.bodySmall) }
        } else {
          items(comments, key = { it.id }) { c ->
            Surface(color = if (c.isExpertAuthor) SageContainer else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
              Column(Modifier.padding(10.dp)) {
                Text(if (c.isExpertAuthor) "${c.authorName} • Expert" else c.authorName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                Text(c.text, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text("Répondre…") }, modifier = Modifier.weight(1f))
        IconButton(onClick = {
          if (text.trim().isNotEmpty()) onAddComment(text.trim()) { text = "" }
        }) {
          Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Envoyer", tint = ForestGreen)
        }
      }
      Spacer(Modifier.height(12.dp))
    }
  }
}
