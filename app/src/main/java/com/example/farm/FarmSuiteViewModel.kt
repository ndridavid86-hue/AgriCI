package com.example.farm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.admin.MarketPriceEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FarmSuiteViewModel(
  private val repository: FarmSuiteRepository,
  private val currentUserId: String,
  private val isVerified: Boolean,
  private val isAdmin: Boolean,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages = _messages.asSharedFlow()

  val marketPrices: StateFlow<List<MarketPriceEntry>> =
    repository.observeMarketPrices()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val financeEntries: StateFlow<List<FarmFinanceEntry>> =
    repository.observeFinanceEntries(currentUserId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val parcels: StateFlow<List<FarmParcel>> =
    repository.observeParcels(currentUserId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val traceabilityLogs: StateFlow<List<TraceabilityLog>> =
    repository.observeTraceabilityLogs(currentUserId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val reviews: StateFlow<List<UserReview>> =
    repository.observeAllReviews()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val ownExpertSubscription: StateFlow<ExpertSubscription?> =
    repository.observeOwnExpertSubscription(currentUserId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val allExpertSubscriptionsAdmin: StateFlow<List<ExpertSubscription>> =
    if (isAdmin) {
      repository.observeAllExpertSubscriptions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    } else {
      flowOf(emptyList<ExpertSubscription>()).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    }

  val expertPosts: StateFlow<List<ExpertPost>> =
    repository.observeExpertPosts()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun emitMessage(text: String) {
    _messages.tryEmit(text)
  }

  fun saveFinanceEntry(entry: FarmFinanceEntry, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveFinanceEntry(entry).fold(
        onSuccess = {
          _messages.tryEmit("Opération financière enregistrée.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Erreur d'enregistrement.") },
      )
    }
  }

  fun deleteFinanceEntry(entryId: String) {
    viewModelScope.launch {
      repository.deleteFinanceEntry(entryId).fold(
        onSuccess = { _messages.tryEmit("Opération supprimée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de supprimer.") },
      )
    }
  }

  fun saveParcel(parcel: FarmParcel, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveParcel(parcel).fold(
        onSuccess = {
          _messages.tryEmit("Parcelle enregistrée avec succès.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Erreur lors de l'enregistrement.") },
      )
    }
  }

  fun deleteParcel(parcelId: String) {
    viewModelScope.launch {
      repository.deleteParcel(parcelId).fold(
        onSuccess = { _messages.tryEmit("Parcelle supprimée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de supprimer.") },
      )
    }
  }

  fun saveTraceabilityLog(log: TraceabilityLog, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveTraceabilityLog(log).fold(
        onSuccess = {
          _messages.tryEmit("Action enregistrée dans la traçabilité.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Erreur d'enregistrement.") },
      )
    }
  }

  fun deleteTraceabilityLog(logId: String) {
    viewModelScope.launch {
      repository.deleteTraceabilityLog(logId).fold(
        onSuccess = { _messages.tryEmit("Entrée supprimée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de supprimer.") },
      )
    }
  }

  fun submitReview(
    reviewerName: String,
    targetUserId: String,
    targetUserName: String,
    contextType: String,
    rating: Int,
    comment: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.submitReview(reviewerName, targetUserId, targetUserName, contextType, rating, comment).fold(
        onSuccess = {
          _messages.tryEmit("Merci ! Votre avis a été publié.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de publier l'avis.") },
      )
    }
  }

  fun deleteReview(reviewId: String) {
    viewModelScope.launch {
      repository.deleteReview(reviewId).fold(
        onSuccess = { _messages.tryEmit("Avis supprimé.") },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de supprimer.") },
      )
    }
  }

  fun submitExpertSubscription(
    displayName: String,
    specialty: String,
    organization: String,
    payerPhone: String,
    transactionRef: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.submitExpertSubscriptionRequest(displayName, specialty, organization, payerPhone, transactionRef).fold(
        onSuccess = {
          _messages.tryEmit("Demande envoyée ! Validation administrateur après vérification Wave.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Erreur d'envoi.") },
      )
    }
  }

  fun adminReviewSubscription(userId: String, approve: Boolean, note: String) {
    viewModelScope.launch {
      repository.adminReviewExpertSubscription(userId, approve, note).fold(
        onSuccess = { _messages.tryEmit(if (approve) "Abonnement Expert activé (30 jours)." else "Demande refusée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Action impossible.") },
      )
    }
  }

  fun publishExpertPost(
    authorName: String,
    authorSpecialty: String,
    postType: String,
    title: String,
    body: String,
    cropTag: String,
    region: String,
    photoData: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.publishExpertPost(authorName, authorSpecialty, postType, title, body, cropTag, region, photoData).fold(
        onSuccess = {
          _messages.tryEmit("Publication expert mise en ligne.")
          onDone()
        },
        onFailure = { _messages.tryEmit(it.message ?: "Impossible de publier.") },
      )
    }
  }

  fun deleteExpertPost(postId: String) {
    viewModelScope.launch {
      repository.deleteExpertPost(postId).fold(
        onSuccess = { _messages.tryEmit("Publication supprimée.") },
        onFailure = { _messages.tryEmit(it.message ?: "Suppression refusée.") },
      )
    }
  }

  fun toggleExpertPostLike(post: ExpertPost) {
    viewModelScope.launch {
      repository.toggleExpertPostLike(post)
    }
  }

  fun observeExpertComments(postId: String): Flow<List<ExpertComment>> =
    repository.observeExpertComments(postId)

  fun addExpertComment(postId: String, authorName: String, isExpertAuthor: Boolean, text: String, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.addExpertComment(postId, authorName, isExpertAuthor, text).fold(
        onSuccess = { onDone() },
        onFailure = { _messages.tryEmit(it.message ?: "Commentaire impossible.") },
      )
    }
  }

  fun exportFinanceCsv(context: Context, entries: List<FarmFinanceEntry>) {
    val header = "Date,Type,Categorie,Libelle,Montant_FCFA,Parcelle,Culture,Cycle,Notes"
    val lines = entries.map {
      listOf(
        csvSafeCell(it.dateIso),
        csvSafeCell(it.entryType),
        csvSafeCell(it.category),
        csvSafeCell(it.label),
        it.amountFcfa.toString(),
        csvSafeCell(it.parcelName),
        csvSafeCell(it.cropTag),
        csvSafeCell(it.cycleLabel),
        csvSafeCell(it.notes),
      ).joinToString(",")
    }
    repository.shareCsvExport(context, "agrici_finances_${todayIsoDate()}.csv", (listOf(header) + lines).joinToString("\n"))
      .onFailure { _messages.tryEmit("Impossible d'exporter le fichier CSV.") }
  }

  fun exportTraceabilityCsv(context: Context, logs: List<TraceabilityLog>) {
    val header = "Date,Parcelle,Culture,Activite,Produit,Quantite,Numero_Lot,DAR_Jours,Operateur,Notes"
    val lines = logs.map {
      listOf(
        csvSafeCell(it.dateIso),
        csvSafeCell(it.parcelName),
        csvSafeCell(it.cropTag),
        csvSafeCell(it.activityType),
        csvSafeCell(it.productName),
        csvSafeCell(it.quantityLabel),
        csvSafeCell(it.lotNumber),
        it.phiDays.toString(),
        csvSafeCell(it.operatorName),
        csvSafeCell(it.notes),
      ).joinToString(",")
    }
    repository.shareCsvExport(context, "agrici_tracabilite_${todayIsoDate()}.csv", (listOf(header) + lines).joinToString("\n"))
      .onFailure { _messages.tryEmit("Impossible d'exporter la traçabilité.") }
  }
}
