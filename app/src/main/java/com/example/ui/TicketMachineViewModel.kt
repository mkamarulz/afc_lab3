package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TicketMachineDatabase
import com.example.data.TokenRepository
import com.example.domain.CashDenomination
import com.example.domain.FareTable
import com.example.domain.IssuedToken
import com.example.domain.KioskEvent
import com.example.domain.KioskState
import com.example.domain.Station
import com.example.domain.TicketMachineStateMachine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransitionLogEntry(
  val id: Long,
  val fromState: String,
  val toState: String,
  val eventLabel: String,
)

data class TicketMachineUiState(
  val kioskState: KioskState = KioskState.Idle,
  val origin: Station = FareTable.defaultOrigin,
  val remainingTimeoutSeconds: Int = TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS,
  val isTimeoutActive: Boolean = false,
  val autoResetSeconds: Int? = null,
  val lastTransitionLabel: String = "Initial → Idle",
  val transitionHistory: List<TransitionLogEntry> = emptyList(),
  val feedbackMessage: String? = null,
  val feedbackIsError: Boolean = false,
  val showTokenLog: Boolean = false,
  val showDebugInspector: Boolean = false,
  val showOriginPicker: Boolean = false,
)

class TicketMachineViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: TokenRepository = TokenRepository(
    TicketMachineDatabase.getInstance(application).tokenDao(),
  )

  private val _uiState = MutableStateFlow(TicketMachineUiState())
  val uiState: StateFlow<TicketMachineUiState> = _uiState.asStateFlow()

  val issuedTokens: StateFlow<List<IssuedToken>> = repository.issuedTokens.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  private var inactivityTimerJob: Job? = null
  private var issuingJob: Job? = null
  private var autoResetJob: Job? = null
  private var transitionSeq: Long = 0L

  fun selectDestination(destination: Station) {
    val origin = _uiState.value.origin
    dispatch(KioskEvent.SelectDestination(origin = origin, destination = destination))
  }

  fun changeOrigin(newOrigin: Station) {
    cancelAutoReset()
    cancelInactivityTimer()
    val prev = _uiState.value.kioskState
    val changedState = prev !is KioskState.Idle
    _uiState.update { state ->
      val nextState = if (changedState) KioskState.Idle else state.kioskState
      val history = if (changedState) {
        appendHistory(state.transitionHistory, prev.stateName, nextState.stateName, "Origin→${newOrigin.code}")
      } else {
        state.transitionHistory
      }
      state.copy(
        origin = newOrigin,
        kioskState = nextState,
        showOriginPicker = false,
        isTimeoutActive = false,
        remainingTimeoutSeconds = TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS,
        autoResetSeconds = null,
        lastTransitionLabel = if (changedState) "${prev.stateName} → Idle" else state.lastTransitionLabel,
        transitionHistory = history,
        feedbackMessage = "Origin set to ${newOrigin.code} ${newOrigin.name}.",
        feedbackIsError = false,
      )
    }
  }

  fun proceedToPayment() {
    dispatch(KioskEvent.ProceedToPayment)
  }

  fun insertCash(denomination: CashDenomination) {
    dispatch(KioskEvent.InsertCash(denomination))
  }

  fun confirmIssue() {
    dispatch(KioskEvent.ConfirmIssue)
  }

  fun cancelTransaction() {
    dispatch(KioskEvent.Cancel)
  }

  fun simulateTimeout() {
    val state = _uiState.value.kioskState
    if (state is KioskState.DestinationChosen || state is KioskState.AwaitingPayment) {
      dispatch(KioskEvent.Timeout)
    }
  }

  fun returnToIdleNow() {
    cancelAutoReset()
    cancelInactivityTimer()
    dispatch(KioskEvent.AcknowledgeReset)
  }

  fun toggleTokenLog(visible: Boolean) {
    _uiState.update { it.copy(showTokenLog = visible) }
  }

  fun toggleDebugInspector() {
    _uiState.update { it.copy(showDebugInspector = !it.showDebugInspector) }
  }

  fun toggleOriginPicker(visible: Boolean) {
    _uiState.update { it.copy(showOriginPicker = visible) }
  }

  fun clearAllTokens() {
    viewModelScope.launch {
      repository.clearAll()
    }
  }

  fun clearFeedback() {
    _uiState.update { it.copy(feedbackMessage = null, feedbackIsError = false) }
  }

  private fun dispatch(event: KioskEvent) {
    val current = _uiState.value.kioskState
    val result = TicketMachineStateMachine.reduce(currentState = current, event = event)
    val stateChanged = current::class != result.newState::class || current != result.newState
    val label = if (stateChanged) {
      "${current.stateName} → ${result.newState.stateName}"
    } else {
      "${current.stateName} (${result.eventLabel})"
    }

    _uiState.update { state ->
      val updatedHistory = if (stateChanged || result.feedbackIsError) {
        appendHistory(state.transitionHistory, current.stateName, result.newState.stateName, result.eventLabel)
      } else {
        state.transitionHistory
      }
      state.copy(
        kioskState = result.newState,
        lastTransitionLabel = label,
        transitionHistory = updatedHistory,
        feedbackMessage = result.feedbackMessage ?: if (stateChanged) null else state.feedbackMessage,
        feedbackIsError = if (result.feedbackMessage != null) result.feedbackIsError else false,
      )
    }

    when (result.newState) {
      is KioskState.DestinationChosen,
      is KioskState.AwaitingPayment,
      -> {
        cancelAutoReset()
        if (result.resetTimer) {
          restartInactivityTimer()
        }
      }

      is KioskState.Issuing -> {
        cancelInactivityTimer()
        cancelAutoReset()
        val token = result.tokenToIssue
        if (token != null) {
          performIssueAndPersist(token)
        }
      }

      is KioskState.Complete -> {
        cancelInactivityTimer()
        startAutoResetTimer(seconds = 30)
      }

      is KioskState.Cancelled -> {
        cancelInactivityTimer()
        startAutoResetTimer(seconds = 15)
      }

      KioskState.Idle -> {
        cancelInactivityTimer()
        cancelAutoReset()
      }
    }
  }

  private fun performIssueAndPersist(token: IssuedToken) {
    issuingJob?.cancel()
    issuingJob = viewModelScope.launch {
      try {
        repository.saveToken(token)
        delay(1_600L)
        dispatch(KioskEvent.FinishIssuing(token))
      } catch (e: Exception) {
        _uiState.update { state ->
          state.copy(
            feedbackMessage = "Failed to save token record: ${e.message ?: "database error"}",
            feedbackIsError = true,
          )
        }
        dispatch(KioskEvent.AcknowledgeReset)
      }
    }
  }

  private fun restartInactivityTimer() {
    inactivityTimerJob?.cancel()
    _uiState.update {
      it.copy(
        remainingTimeoutSeconds = TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS,
        isTimeoutActive = true,
      )
    }
    inactivityTimerJob = viewModelScope.launch {
      for (sec in TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS downTo 1) {
        _uiState.update { it.copy(remainingTimeoutSeconds = sec, isTimeoutActive = true) }
        delay(1_000L)
      }
      _uiState.update { it.copy(remainingTimeoutSeconds = 0, isTimeoutActive = false) }
      dispatch(KioskEvent.Timeout)
    }
  }

  private fun cancelInactivityTimer() {
    inactivityTimerJob?.cancel()
    inactivityTimerJob = null
    _uiState.update {
      it.copy(
        isTimeoutActive = false,
        remainingTimeoutSeconds = TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS,
      )
    }
  }

  private fun startAutoResetTimer(seconds: Int) {
    autoResetJob?.cancel()
    autoResetJob = viewModelScope.launch {
      for (sec in seconds downTo 1) {
        _uiState.update { it.copy(autoResetSeconds = sec) }
        delay(1_000L)
      }
      _uiState.update { it.copy(autoResetSeconds = null) }
      dispatch(KioskEvent.AcknowledgeReset)
    }
  }

  private fun cancelAutoReset() {
    autoResetJob?.cancel()
    autoResetJob = null
    _uiState.update { it.copy(autoResetSeconds = null) }
  }

  private fun appendHistory(
    existing: List<TransitionLogEntry>,
    fromState: String,
    toState: String,
    eventLabel: String,
  ): List<TransitionLogEntry> {
    transitionSeq += 1L
    val entry = TransitionLogEntry(
      id = transitionSeq,
      fromState = fromState,
      toState = toState,
      eventLabel = eventLabel,
    )
    return (listOf(entry) + existing).take(6)
  }

  override fun onCleared() {
    super.onCleared()
    inactivityTimerJob?.cancel()
    issuingJob?.cancel()
    autoResetJob?.cancel()
  }
}
