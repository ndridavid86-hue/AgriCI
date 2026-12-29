package com.example.farm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoleWorkflowViewModel(
  private val repository: RoleWorkflowRepository,
  private val isVerified: Boolean,
  private val isAdmin: Boolean,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages = _messages.asSharedFlow()

  private val _pendingOfflineStocks = MutableStateFlow(repository.loadPendingOfflineStocks())
  val pendingOfflineStocks: StateFlow<List<ProducerStockSheet>> = _pendingOfflineStocks.asStateFlow()

  private val remoteStocks: StateFlow<List<ProducerStockSheet>> =
    repository.observeProducerStocks()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val producerStocks: StateFlow<List<ProducerStockSheet>> =
    combine(remoteStocks, _pendingOfflineStocks) { remote, pending ->
      val pendingIds = pending.map { it.id }.toSet()
      pending + remote.filterNot { it.id in pendingIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val buyerOrderCalls: StateFlow<List<BuyerOrderCall>> =
    repository.observeBuyerOrderCalls()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val inputCatalogOffers: StateFlow<List<InputCatalogOffer>> =
    repository.observeInputCatalog()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val agroDiagnostics: StateFlow<List<AgroDiagnosticRequest>> =
    repository.observeAgroDiagnostics()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun saveProducerStock(sheet: ProducerStockSheet, onDone: () -> Unit = {}) {
    val safeSheet = sheet.copy(isOwnerVerified = false)
    viewModelScope.launch {
      repository.saveProducerStock(safeSheet).fold(
        onSuccess = { syncedOnline ->
          _pendingOfflineStocks.value = repository.loadPendingOfflineStocks()
          if (syncedOnline) {
            _messages.tryEmit("Fiche de stock publiée.")
          } else {
            _messages.tryEmit("Réseau faible : stock enregistré hors-ligne, prêt à synchroniser.")
          }
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible d'enregistrer le stock.") },
      )
    }
  }

  fun syncOfflineStocks() {
    viewModelScope.launch {
      val count = repository.syncPendingOfflineStocks()
      _pendingOfflineStocks.value = repository.loadPendingOfflineStocks()
      if (count > 0) _messages.tryEmit("$count stock(s) hors-ligne synchronisé(s).")
      else if (_pendingOfflineStocks.value.isEmpty()) _messages.tryEmit("Tous vos stocks sont déjà à jour.")
      else _messages.tryEmit("Synchronisation reportée : vérifiez votre connexion.")
    }
  }

  fun deleteProducerStock(stockId: String) {
    viewModelScope.launch {
      repository.deleteProducerStock(stockId).fold(
        onSuccess = {
          _pendingOfflineStocks.value = repository.loadPendingOfflineStocks()
          _messages.tryEmit("Fiche de stock supprimée.")
        },
        onFailure = { _messages.tryEmit(it.message ?: "Suppression impossible.") },
      )
    }
  }

  fun saveBuyerOrderCall(order: BuyerOrderCall, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveBuyerOrderCall(order).fold(
        onSuccess = {
          _messages.tryEmit("Appel d'offres enregistré.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible d'enregistrer l'appel d'offres.") },
      )
    }
  }

  fun deleteBuyerOrderCall(orderId: String) {
    viewModelScope.launch {
      repository.deleteBuyerOrderCall(orderId).fold(
        onSuccess = { _messages.tryEmit("Appel d'offres supprimé.") },
        onFailure = { _messages.tryEmit(it.message ?: "Suppression impossible.") },
      )
    }
  }

  fun saveInputOffer(offer: InputCatalogOffer, onDone: () -> Unit = {}) {
    val safeOffer = offer.copy(isSupplierVerified = false)
    viewModelScope.launch {
      repository.saveInputOffer(safeOffer).fold(
        onSuccess = {
          _messages.tryEmit("Produit homologué publié dans le catalogue.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de publier l'intrant.") },
      )
    }
  }

  fun deleteInputOffer(offerId: String) {
    viewModelScope.launch {
      repository.deleteInputOffer(offerId).fold(
        onSuccess = { _messages.tryEmit("Fiche intrant supprimée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Suppression impossible.") },
      )
    }
  }

  fun createDiagnosticRequest(req: AgroDiagnosticRequest, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.createDiagnosticRequest(req).fold(
        onSuccess = {
          _messages.tryEmit("Demande de télé-diagnostic envoyée.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible d'envoyer le diagnostic.") },
      )
    }
  }

  fun replyToDiagnostic(
    diagId: String,
    advisorName: String,
    status: String,
    diagnosisText: String,
    solutionCostFcfa: Long,
    expectedGainLabel: String,
    neutralAdvice: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.replyToDiagnostic(
        diagId, advisorName, status, diagnosisText, solutionCostFcfa, expectedGainLabel, neutralAdvice,
      ).fold(
        onSuccess = {
          _messages.tryEmit("Diagnostic et recommandation chiffrée publiés.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Envoi du diagnostic refusé.") },
      )
    }
  }

  fun deleteDiagnostic(diagId: String) {
    viewModelScope.launch {
      repository.deleteDiagnostic(diagId).fold(
        onSuccess = { _messages.tryEmit("Diagnostic supprimé.") },
        onFailure = { _messages.tryEmit(it.message ?: "Suppression impossible.") },
      )
    }
  }
}
