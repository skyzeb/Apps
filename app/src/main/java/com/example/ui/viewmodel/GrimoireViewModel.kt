package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Servitor
import com.example.data.model.ServitorPolarity
import com.example.data.model.Sigil
import com.example.data.model.SigilInkColor
import com.example.data.model.SigilStyle
import com.example.data.model.UiState
import com.example.data.repository.GrimoireRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GrimoireViewModel(
  private val repository: GrimoireRepository,
) : ViewModel() {

  val sigilsState: StateFlow<UiState<List<Sigil>>> =
    repository
      .observeSigils()
      .map<List<Sigil>, UiState<List<Sigil>>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing local sigils", error)
        emit(UiState.Error(error.message ?: "Failed to load saved sigils"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val servitorsState: StateFlow<UiState<List<Servitor>>> =
    repository
      .observeServitors()
      .map<List<Servitor>, UiState<List<Servitor>>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing local servitors", error)
        emit(UiState.Error(error.message ?: "Failed to load active servitors"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _isSubmitting = MutableStateFlow(false)
  val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun saveSigil(
    intent: String,
    reducedLetters: String,
    style: SigilStyle,
    inkColor: SigilInkColor,
    seed: Long,
    showOuterRing: Boolean,
    charged: Boolean,
    notes: String,
    onSaved: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result =
        repository.createSigil(
          intent = intent,
          reducedLetters = reducedLetters,
          style = style,
          inkColor = inkColor,
          seed = seed,
          showOuterRing = showOuterRing,
          charged = charged,
          notes = notes,
        )
      _isSubmitting.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "Sigil saved to your Offline Grimoire."
          onSaved()
        }
        .onFailure { e ->
          _feedbackMessage.value = e.localizedMessage ?: "Could not save sigil."
        }
    }
  }

  fun toggleSigilCharged(sigil: Sigil) {
    viewModelScope.launch {
      val nextCharged = !sigil.charged
      val result = repository.updateSigilCharge(sigil.id, nextCharged, sigil.notes)
      result
        .onSuccess {
          _feedbackMessage.value =
            if (nextCharged) "Sigil marked as Charged & Activated." else "Sigil reset to Uncharged."
        }
        .onFailure { e ->
          _feedbackMessage.value = e.localizedMessage ?: "Failed to update sigil."
        }
    }
  }

  fun deleteSigil(sigilId: String) {
    viewModelScope.launch {
      val result = repository.deleteSigil(sigilId)
      result
        .onSuccess { _feedbackMessage.value = "Sigil removed from archive." }
        .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Failed to delete sigil." }
    }
  }

  fun createServitor(
    name: String,
    polarity: ServitorPolarity,
    purpose: String,
    sustenance: String,
    vessel: String,
    dissolutionTrigger: String,
    initialEnergy: Long,
    threefoldAcknowledged: Boolean,
    initialLogNote: String,
    onSuccess: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result =
        repository.createServitor(
          name = name,
          polarity = polarity,
          purpose = purpose,
          sustenance = sustenance,
          vessel = vessel,
          dissolutionTrigger = dissolutionTrigger,
          initialEnergy = initialEnergy,
          threefoldAcknowledged = threefoldAcknowledged,
          initialLogNote = initialLogNote,
        )
      _isSubmitting.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "Servitor '$name' registered on your Tracking Dashboard."
          onSuccess()
        }
        .onFailure { e ->
          _feedbackMessage.value = e.localizedMessage ?: "Could not create servitor."
        }
    }
  }

  fun feedServitor(servitor: Servitor) {
    viewModelScope.launch {
      val result = repository.feedServitor(servitor)
      result
        .onSuccess { _feedbackMessage.value = "${servitor.name} nourished (+20% resonance)." }
        .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Failed to feed servitor." }
    }
  }

  fun toggleServitorDormant(servitor: Servitor) {
    viewModelScope.launch {
      val result = repository.toggleServitorDormant(servitor)
      result
        .onSuccess { _feedbackMessage.value = "Updated status for ${servitor.name}." }
        .onFailure { e ->
          _feedbackMessage.value = e.localizedMessage ?: "Failed to update servitor status."
        }
    }
  }

  fun updateServitorNote(servitor: Servitor, note: String, energyLevel: Long) {
    viewModelScope.launch {
      val result = repository.updateServitorNote(servitor, note, energyLevel)
      result
        .onSuccess { _feedbackMessage.value = "Dashboard log saved for ${servitor.name}." }
        .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Failed to save log note." }
    }
  }

  fun dissolveServitor(servitor: Servitor, closingNote: String) {
    viewModelScope.launch {
      val result = repository.dissolveServitor(servitor, closingNote)
      result
        .onSuccess {
          _feedbackMessage.value = "${servitor.name} dissolved cleanly and reabsorbed."
        }
        .onFailure { e ->
          _feedbackMessage.value = e.localizedMessage ?: "Failed to dissolve servitor."
        }
    }
  }

  fun deleteServitor(servitorId: String) {
    viewModelScope.launch {
      val result = repository.deleteServitor(servitorId)
      result
        .onSuccess { _feedbackMessage.value = "Servitor record removed." }
        .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Failed to delete record." }
    }
  }

  private companion object {
    const val TAG = "GrimoireVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
