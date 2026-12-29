package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.admin.ADMIN_CROPS_FILTER
import com.example.admin.ADMIN_REGIONS_FILTER
import com.example.admin.AdminSection
import com.example.admin.SupportTicket
import com.example.data.model.BannedUser
import com.example.data.model.GuideOrder
import com.example.data.model.IvorianConstants
import com.example.data.model.PostReport
import com.example.data.model.UserProfile
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange

@Composable
fun AdminHomeSection(
  allUsers: List<UserProfile>,
  orders: List<GuideOrder>,
  tickets: List<SupportTicket>,
  reports: List<PostReport>,
  onNavigate: (AdminSection) -> Unit,
) {
  var periodDays by remember { mutableIntStateOf(30) }
  var selectedRegion by remember { mutableStateOf("Toutes") }
  var selectedCrop by remember { mutableStateOf("Toutes") }

  val cutoffMillis = remember(periodDays) { System.currentTimeMillis() - periodDays * 86_400_000L }

  val filteredUsers = remember(allUsers, selectedRegion, selectedCrop) {
    allUsers.filter { u ->
      val rOk = selectedRegion == "Toutes" || u.region.contains(selectedRegion, ignoreCase = true) ||
        u.cityCommune.contains(selectedRegion, ignoreCase = true)
      val cOk = selectedCrop == "Toutes" || u.crops.any { it.equals(selectedCrop, ignoreCase = true) }
      rOk && cOk
    }
  }
  val newUsersCount = remember(filteredUsers, cutoffMillis) {
    filteredUsers.count { (it.createdAt?.toDate()?.time ?: 0L) >= cutoffMillis }
  }
  val activeUsersCount = remember(filteredUsers, cutoffMillis) {
    filteredUsers.count { (it.updatedAt?.toDate()?.time ?: 0L) >= cutoffMillis }
  }
  val validatedSales = remember(orders, cutoffMillis) {
    orders.filter { it.status == "validated" && (it.updatedAt?.toDate()?.time ?: Long.MAX_VALUE) >= cutoffMillis }
      .sumOf { it.amountFcfa }
  }
  val openTickets = remember(tickets) { tickets.count { it.status != "resolue" } }
  val failedPayments = remember(orders) { orders.count { it.status == "rejected" } }
  val pendingPayments = remember(orders) { orders.count { it.status == "pending_validation" } }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = "Tableau de bord",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = ForestGreen,
    )

    // Period filter
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(listOf(7 to "7 jours", 30 to "30 jours", 90 to "90 jours", 365 to "1 an")) { (days, label) ->
        FilterChip(
          selected = periodDays == days,
          onClick = { periodDays = days },
          label = { Text(label) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White),
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    // Region & Crop filters
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(ADMIN_REGIONS_FILTER.take(12)) { reg ->
        FilterChip(
          selected = selectedRegion == reg,
          onClick = { selectedRegion = reg },
          label = { Text("Rég. : $reg") },
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(ADMIN_CROPS_FILTER.take(16)) { crop ->
        FilterChip(
          selected = selectedCrop == crop,
          onClick = { selectedCrop = crop },
          label = { Text("Cult. : $crop") },
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    // KPI grid
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard("Inscrits", filteredUsers.size.toString(), Icons.Rounded.Group, ForestGreen, Modifier.weight(1f))
      AdminKpiCard("Actifs ($periodDays j)", activeUsersCount.toString(), Icons.Rounded.TrendingUp, Color(0xFF1565C0), Modifier.weight(1f))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard("Nouveaux", newUsersCount.toString(), Icons.Rounded.PersonAdd, TerracottaOrange, Modifier.weight(1f))
      AdminKpiCard("Ventes validées", formatFcfaAdmin(validatedSales), Icons.Rounded.Payments, ForestGreen, Modifier.weight(1f))
    }

    // À traiter
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("À traiter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
        TodoActionRow("Questions assistance ouvertes", openTickets, Icons.Rounded.SupportAgent, TerracottaOrange) {
          onNavigate(AdminSection.SUPPORT)
        }
        TodoActionRow("Signalements à examiner", reports.size, Icons.Rounded.ReportProblem, AlertRed) {
          onNavigate(AdminSection.ADS)
        }
        TodoActionRow("Paiements en attente / échoués", pendingPayments + failedPayments, Icons.Rounded.Payments, Color(0xFFB45309)) {
          onNavigate(AdminSection.SHOP)
        }
      }
    }
  }
}

@Composable
private fun TodoActionRow(
  label: String,
  count: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    color = if (count > 0) accent.copy(alpha = 0.08f) else SageContainer.copy(alpha = 0.5f),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = if (count > 0) accent else ForestGreen, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(10.dp))
      Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
      AdminStatusPill(
        text = count.toString(),
        fgColor = if (count > 0) accent else ForestGreen,
        bgColor = Color.White,
      )
    }
  }
}

@Composable
fun AdminUsersSection(
  allUsers: List<UserProfile>,
  bannedUsers: List<BannedUser>,
  currentAdminId: String,
  onVerifyUser: (UserProfile, Boolean, Long) -> Unit,
  onSuspendUser: (UserProfile, String) -> Unit,
  onReactivateUser: (String) -> Unit,
  onDeleteUser: (String) -> Unit,
) {
  var search by remember { mutableStateOf("") }
  var filterMode by remember { mutableStateOf("tous") } // tous, verifies, suspendus
  var page by remember { mutableIntStateOf(0) }
  var selectedUser by remember { mutableStateOf<UserProfile?>(null) }
  var pendingSuspend by remember { mutableStateOf<UserProfile?>(null) }
  var pendingDelete by remember { mutableStateOf<UserProfile?>(null) }
  var pendingVerify by remember { mutableStateOf<UserProfile?>(null) }

  val bannedIds = remember(bannedUsers) { bannedUsers.map { it.userId }.toSet() }
  val filtered = remember(allUsers, bannedIds, search, filterMode) {
    val q = search.trim().lowercase()
    allUsers.filter { u ->
      val modeOk = when (filterMode) {
        "verifies" -> u.isCurrentlyVerified()
        "suspendus" -> u.userId in bannedIds
        else -> true
      }
      val qOk = q.isEmpty() || u.displayName.lowercase().contains(q) ||
        u.effectiveCity().lowercase().contains(q) || u.role.lowercase().contains(q)
      modeOk && qOk
    }
  }
  val pageSize = 8
  val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
  val safePage = page.coerceIn(0, totalPages - 1)
  val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Utilisateurs (${filtered.size})",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = ForestGreen,
    )
    OutlinedTextField(
      value = search,
      onValueChange = { search = it; page = 0 },
      placeholder = { Text("Rechercher nom, ville ou rôle…") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      trailingIcon = if (search.isNotEmpty()) {
        { IconButton(onClick = { search = ""; page = 0 }) { Icon(Icons.Rounded.Close, contentDescription = "Effacer") } }
      } else null,
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().testTag("admin_users_search_input"),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(listOf("tous" to "Tous", "verifies" to "Vérifiés", "suspendus" to "Suspendus")) { (k, label) ->
        FilterChip(
          selected = filterMode == k,
          onClick = { filterMode = k; page = 0 },
          label = { Text(label) },
          modifier = Modifier.heightIn(min = 48.dp),
        )
      }
    }

    pageItems.forEach { user ->
      val isSuspended = user.userId in bannedIds
      val isVerified = user.isCurrentlyVerified()
      val isSelf = user.userId == currentAdminId
      Surface(
        onClick = { selectedUser = user },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isSuspended) AlertRed.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
              Text(user.displayName.ifBlank { "Membre sans nom" }, fontWeight = FontWeight.Bold)
              Text("${user.role.ifBlank { "Agriculteur" }} • ${user.effectiveCity()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isSuspended) AdminStatusPill("Suspendu", AlertRed, AlertRed.copy(alpha = 0.1f))
            else if (isVerified) AdminStatusPill("Vérifié", ForestGreen, SageContainer)
          }
          if (!isSelf) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
              if (isVerified) {
                OutlinedButton(
                  onClick = { onVerifyUser(user, false, 0L) },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Retirer", maxLines = 1)
                }
              } else {
                Button(
                  onClick = { onVerifyUser(user, true, IvorianConstants.VERIFICATION_DURATION_DAYS) },
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Activer 30j", color = Color.White, maxLines = 1)
                }
                OutlinedButton(
                  onClick = { pendingVerify = user },
                  modifier = Modifier.heightIn(min = 48.dp),
                ) {
                  Text("Durées", maxLines = 1)
                }
              }
              if (isSuspended) {
                Button(
                  onClick = { onReactivateUser(user.userId) },
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Réactiver", maxLines = 1)
                }
              } else {
                OutlinedButton(
                  onClick = { pendingSuspend = user },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(Icons.Rounded.Block, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Suspendre", color = AlertRed, maxLines = 1)
                }
              }
              IconButton(onClick = { pendingDelete = user }) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = "Supprimer le compte", tint = AlertRed)
              }
            }
          }
        }
      }
    }

    AdminPaginationBar(safePage, totalPages, filtered.size) { page = it }
  }

  selectedUser?.let { u ->
    AlertDialog(
      onDismissRequest = { selectedUser = null },
      title = { Text(u.displayName, fontWeight = FontWeight.Bold, color = ForestGreen) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Rôle : ${u.role.ifBlank { "—" }}")
          Text("Ville : ${u.effectiveCity().ifBlank { "—" }}")
          Text("Téléphone : ${u.phoneNumber.ifBlank { "—" }}")
          Text("WhatsApp : ${u.whatsappNumber.ifBlank { "—" }}")
          Text("Cultures : ${u.crops.joinToString(", ").ifBlank { "—" }}")
          Text("Créé le : ${formatDateShortAdmin(u.createdAt?.toDate()?.time)}")
          if (u.bio.isNotBlank()) Text("Bio : ${u.bio}")
        }
      },
      confirmButton = { TextButton(onClick = { selectedUser = null }) { Text("Fermer") } },
    )
  }

  pendingSuspend?.let { u ->
    var reason by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { pendingSuspend = null },
      title = { Text("Suspendre ${u.displayName}", color = AlertRed, fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it.take(280) },
          label = { Text("Motif obligatoire") },
          placeholder = { Text("Ex. arnaque, faux numéro, spam…") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            if (reason.trim().length >= 3) {
              onSuspendUser(u, reason.trim())
              pendingSuspend = null
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Confirmer") }
      },
      dismissButton = { TextButton(onClick = { pendingSuspend = null }) { Text("Annuler") } },
    )
  }

  pendingVerify?.let { u ->
    AlertDialog(
      onDismissRequest = { pendingVerify = null },
      title = { Text("Vérifier ${u.displayName}", color = ForestGreen, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Choisissez la durée validée :", style = MaterialTheme.typography.bodySmall)
          IvorianConstants.VERIFICATION_PLANS.forEach { plan ->
            OutlinedButton(
              onClick = {
                onVerifyUser(u, true, plan.durationDays)
                pendingVerify = null
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
              Text("${plan.durationLabel} • ${plan.priceLabel}")
            }
          }
        }
      },
      confirmButton = {},
      dismissButton = { TextButton(onClick = { pendingVerify = null }) { Text("Annuler") } },
    )
  }

  pendingDelete?.let { u ->
    AdminConfirmDialog(
      title = "Supprimer définitivement ?",
      message = "Cette action irréversible supprimera le compte « ${u.displayName} » et ses données sur demande.",
      confirmLabel = "Supprimer",
      isDestructive = true,
      onConfirm = {
        onDeleteUser(u.userId)
        pendingDelete = null
      },
      onDismiss = { pendingDelete = null },
    )
  }
}
