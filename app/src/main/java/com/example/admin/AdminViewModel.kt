package com.example.admin

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GuideOrder
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
  private val repository: AdminRepository,
  val isAdmin: Boolean,
  val currentUserId: String,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages = _messages.asSharedFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  val auditLogs: StateFlow<List<AdminAuditLog>> = if (isAdmin) {
    repository.observeAuditLogs()
      .catch { e -> handleStreamError("journal", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<AdminAuditLog>()).asStateFlow()

  val contents: StateFlow<List<AdminContentItem>> = if (isAdmin) {
    repository.observeContents()
      .catch { e -> handleStreamError("contenus", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<AdminContentItem>()).asStateFlow()

  val marketPrices: StateFlow<List<MarketPriceEntry>> = if (isAdmin) {
    repository.observeMarketPrices()
      .catch { e -> handleStreamError("prix", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<MarketPriceEntry>()).asStateFlow()

  val supportTickets: StateFlow<List<SupportTicket>> = if (isAdmin) {
    repository.observeAllSupportTickets()
      .catch { e -> handleStreamError("assistance", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<SupportTicket>()).asStateFlow()

  val mySupportTickets: StateFlow<List<SupportTicket>> = repository.observeMySupportTickets(currentUserId)
    .catch { e -> handleStreamError("mes tickets", e); emit(emptyList()) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  val scheduledNotifications: StateFlow<List<AdminScheduledNotification>> = if (isAdmin) {
    repository.observeScheduledNotifications()
      .catch { e -> handleStreamError("notifications", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<AdminScheduledNotification>()).asStateFlow()

  val shopManuals: StateFlow<List<ShopManual>> = if (isAdmin) {
    repository.observeShopManuals()
      .catch { e -> handleStreamError("manuels", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<ShopManual>()).asStateFlow()

  val allOrders: StateFlow<List<GuideOrder>> = if (isAdmin) {
    repository.observeAllGuideOrders()
      .catch { e -> handleStreamError("commandes", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<GuideOrder>()).asStateFlow()

  val backups: StateFlow<List<AdminBackupSnapshot>> = if (isAdmin) {
    repository.observeBackups()
      .catch { e -> handleStreamError("sauvegardes", e); emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
  } else MutableStateFlow(emptyList<AdminBackupSnapshot>()).asStateFlow()

  val settings: StateFlow<AdminGlobalSettings> = if (isAdmin) {
    repository.observeGlobalSettings()
      .catch { e -> handleStreamError("paramètres", e); emit(AdminGlobalSettings()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AdminGlobalSettings())
  } else MutableStateFlow(AdminGlobalSettings()).asStateFlow()

  val priceAnomalies: StateFlow<Map<String, MarketPriceAnomaly>> = combine(
    marketPrices,
    settings,
  ) { list, cfg ->
    MarketPriceCsvParser.detectAnomalies(list, cfg.stalePriceDays, cfg.priceAnomalyPct)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

  private fun handleStreamError(label: String, error: Throwable) {
    val fsErr = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (fsErr == null && error is CancellationException) throw error
    Log.w(TAG, "Erreur flux admin ($label)", fsErr ?: error)
  }

  private fun guardAdmin(block: suspend () -> Unit) {
    if (!isAdmin) {
      viewModelScope.launch { _messages.emit(AdminAccessPolicy.DENIED_MESSAGE) }
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      try {
        block()
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun logExternalAdminAction(action: String, targetType: String, targetId: String, summary: String) {
    if (!isAdmin) return
    viewModelScope.launch {
      repository.logAction(action, targetType, targetId, summary)
    }
  }

  fun saveContent(
    existingId: String?,
    contentType: String,
    title: String,
    cropTag: String,
    body: String,
    status: String,
    seasonNote: String,
    photoDataList: List<String>,
    onDone: () -> Unit = {},
  ) = guardAdmin {
    val res = repository.saveContent(existingId, contentType, title, cropTag, body, status, seasonNote, photoDataList)
    if (res.isSuccess) {
      onDone()
      _messages.emit("Contenu enregistré ($status).")
    } else {
      _messages.emit(res.exceptionOrNull()?.message ?: "Impossible d'enregistrer ce contenu.")
    }
  }

  fun deleteContent(contentId: String, title: String) = guardAdmin {
    val res = repository.deleteContent(contentId, title)
    _messages.emit(if (res.isSuccess) "Contenu supprimé." else "Échec de suppression du contenu.")
  }

  fun saveMarketPrice(draft: MarketPriceDraft, existingId: String? = null, onDone: () -> Unit = {}) = guardAdmin {
    val res = repository.saveMarketPrice(draft, existingId)
    if (res.isSuccess) {
      onDone()
      _messages.emit("Prix enregistré et journalisé.")
    } else {
      _messages.emit(res.exceptionOrNull()?.message ?: "Impossible d'enregistrer ce prix.")
    }
  }

  fun importPricesCsv(rows: List<MarketPriceDraft>, onDone: () -> Unit = {}) = guardAdmin {
    val res = repository.importMarketPricesBatch(rows)
    res.fold(
      onSuccess = { n ->
        onDone()
        _messages.emit("$n relevé(s) de prix importé(s).")
      },
      onFailure = { _messages.emit(it.message ?: "Échec de l'import CSV.") },
    )
  }

  fun publishAiMarketPrices(
    rows: List<MarketPriceDraft>,
    sourcesSummary: String,
    onDone: (Int) -> Unit = {},
  ) = guardAdmin {
    val summaryPrefix = if (sourcesSummary.isNotBlank()) {
      "Publication IA (${sourcesSummary.take(60)})"
    } else {
      "Publication IA"
    }
    val res = repository.importMarketPricesBatch(
      rows = rows,
      deterministicIds = true,
      auditAction = "ai_publish_prices",
      auditSummaryPrefix = summaryPrefix,
    )
    res.fold(
      onSuccess = { n ->
        onDone(n)
        _messages.emit("$n prix réels publiés automatiquement par l'IA.")
      },
      onFailure = { err ->
        _messages.emit(err.message ?: "Échec de publication IA des prix.")
      },
    )
  }

  fun deleteMarketPrice(priceId: String, label: String) = guardAdmin {
    val res = repository.deleteMarketPrice(priceId, label)
    _messages.emit(if (res.isSuccess) "Relevé de prix supprimé." else "Suppression impossible.")
  }

  fun submitSupportTicket(
    userName: String,
    subject: String,
    message: String,
    cropTag: String,
    photoData: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitSupportTicket(userName, subject, message, cropTag, photoData)
      _isBusy.value = false
      if (res.isSuccess) {
        onDone()
        _messages.emit("Votre question a bien été envoyée à l'assistance.")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible d'envoyer votre question.")
      }
    }
  }

  fun replySupportTicket(ticketId: String, status: String, reply: String, subject: String, onDone: () -> Unit = {}) =
    guardAdmin {
      val res = repository.replySupportTicket(ticketId, status, reply, subject)
      if (res.isSuccess) {
        onDone()
        _messages.emit("Réponse enregistrée (statut : $status).")
      } else {
        _messages.emit(res.exceptionOrNull()?.message ?: "Impossible de répondre au ticket.")
      }
    }

  fun scheduleNotification(
    title: String,
    body: String,
    targetRegion: String,
    targetCrop: String,
    scheduledAtIso: String,
    onDone: () -> Unit = {},
  ) = guardAdmin {
    val res = repository.scheduleNotification(title, body, targetRegion, targetCrop, scheduledAtIso)
    if (res.isSuccess) {
      onDone()
      _messages.emit("Notification programmée et journalisée.")
    } else {
      _messages.emit(res.exceptionOrNull()?.message ?: "Programmation impossible.")
    }
  }

  fun markNotificationStatus(notifId: String, title: String, status: String) = guardAdmin {
    val res = repository.updateNotificationStatus(notifId, title, status)
    _messages.emit(if (res.isSuccess) "Statut mis à jour ($status)." else "Mise à jour impossible.")
  }

  fun saveShopManual(
    existingId: String?,
    title: String,
    author: String,
    cropTag: String,
    description: String,
    priceFcfa: Long,
    freeGuide: Boolean,
    active: Boolean,
    onDone: () -> Unit = {},
  ) = guardAdmin {
    val res = repository.saveShopManual(existingId, title, author, cropTag, description, priceFcfa, freeGuide, active)
    if (res.isSuccess) {
      onDone()
      _messages.emit("Manuel boutique enregistré.")
    } else {
      _messages.emit(res.exceptionOrNull()?.message ?: "Enregistrement impossible.")
    }
  }

  fun updateOrderStatus(order: GuideOrder, newStatus: String, note: String, resendAccess: Boolean = false) =
    guardAdmin {
      val res = repository.updateOrderStatus(order.id, order.guideTitle, newStatus, note, resendAccess)
      _messages.emit(
        if (res.isSuccess) {
          if (resendAccess) "Accès renvoyé et journalisé." else "Commande mise à jour ($newStatus)."
        } else {
          res.exceptionOrNull()?.message ?: "Action impossible sur la commande."
        }
      )
    }

  fun createBackup(label: String) = guardAdmin {
    val res = repository.createBackupSnapshot(
      label = label,
      prices = marketPrices.value,
      contentsCount = contents.value.size,
      manualsCount = shopManuals.value.size,
      notificationsCount = scheduledNotifications.value.size,
      settings = settings.value,
    )
    _messages.emit(if (res.isSuccess) "Sauvegarde créée." else res.exceptionOrNull()?.message ?: "Erreur sauvegarde.")
  }

  fun testBackup(snapshot: AdminBackupSnapshot, onResult: (AdminBackupRestorePreview) -> Unit) = guardAdmin {
    val res = repository.testAndMarkBackupRestorable(snapshot)
    res.fold(
      onSuccess = { preview ->
        onResult(preview)
        _messages.emit(
          if (preview.isValid) "Test de restauration réussi."
          else "Sauvegarde invalide : ${preview.errorMessage}"
        )
      },
      onFailure = { _messages.emit("Erreur pendant le test de restauration.") },
    )
  }

  fun restoreBackup(snapshot: AdminBackupSnapshot) = guardAdmin {
    val res = repository.restoreBackup(snapshot)
    res.fold(
      onSuccess = { count -> _messages.emit("Restauration réussie : paramètres + $count relevé(s) de prix.") },
      onFailure = { _messages.emit(it.message ?: "Échec de la restauration.") },
    )
  }

  fun saveSettings(updated: AdminGlobalSettings) = guardAdmin {
    val res = repository.saveGlobalSettings(updated)
    _messages.emit(if (res.isSuccess) "Paramètres enregistrés." else "Échec de l'enregistrement.")
  }

  fun updateSecondaryPasscode(newPasscode: String, onDone: () -> Unit = {}) = guardAdmin {
    val res = repository.setSecondaryPasscode(newPasscode)
    if (res.isSuccess) {
      onDone()
      _messages.emit("Verrou secondaire admin mis à jour (haché et salé).")
    } else {
      _messages.emit(res.exceptionOrNull()?.message ?: "Mot de passe invalide (8 caractères minimum).")
    }
  }

  private companion object {
    const val TAG = "AdminVM"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
