package com.ahmadmol.enmath.features.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ahmadmol.enmath.core.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class FocusUiState(
    val scope: StudentScope? = null,
    val store: FocusStore = FocusStore(),
    val remainingMs: Long = FocusDefaults.FOCUS_25_MS,
    val progress: Float = 0f,
    val error: FocusWrite? = null,
    val tick: Long = 0L,
)

/**
 * UI orchestration for Focus Session. All persistence goes through [FocusSessionRepository].
 * Tick uses repository clock via [FocusSessionEngine] — never frame-count based.
 */
class FocusSessionViewModel(
    private val repository: FocusSessionRepository,
    private val clock: FocusClock = SystemFocusClock,
) : ViewModel() {
    private val _ui = MutableStateFlow(FocusUiState())
    val ui: StateFlow<FocusUiState> = _ui.asStateFlow()
    private var tickJob: Job? = null
    private var bound: StudentScope? = null

    fun bind(scope: StudentScope?) {
        if (scope?.ownerId != bound?.ownerId || scope?.generation != bound?.generation) {
            tickJob?.cancel()
            bound = scope
            _ui.value = FocusUiState(scope = scope)
            if (scope != null) refresh()
        }
    }

    fun refresh() {
        val scope = bound ?: return
        when (val read = repository.read(scope)) {
            is FocusRead.Ready -> applyStore(scope, read.store)
            FocusRead.OwnerChanged -> _ui.value = FocusUiState(error = FocusWrite.OWNER_CHANGED)
            FocusRead.StorageError -> _ui.value = _ui.value.copy(error = FocusWrite.STORAGE_ERROR)
        }
    }

    private fun applyStore(scope: StudentScope, store: FocusStore) {
        val active = store.active
        val remaining = active?.let { FocusSessionEngine.remainingMs(it, clock) } ?: FocusDefaults.FOCUS_25_MS
        val progress = active?.let { FocusSessionEngine.progress(it, clock) } ?: 0f
        _ui.value = FocusUiState(scope = scope, store = store, remainingMs = remaining, progress = progress, tick = clock.elapsedRealtime())
        if (active?.status == FocusSessionStatus.RUNNING) startTicker() else tickJob?.cancel()
    }

    private fun startTicker() {
        if (tickJob?.isActive == true) return
        tickJob = viewModelScope.launch {
            while (isActive) {
                val scope = bound ?: break
                val active = _ui.value.store.active
                if (active?.status != FocusSessionStatus.RUNNING) break
                val remaining = FocusSessionEngine.remainingMs(active, clock)
                val progress = FocusSessionEngine.progress(active, clock)
                _ui.value = _ui.value.copy(
                    remainingMs = remaining,
                    progress = progress,
                    tick = clock.elapsedRealtime(),
                )
                if (remaining <= 0L && !when (active.phase) {
                        FocusSessionPhase.FOCUS -> active.timerCompletedNaturally
                        FocusSessionPhase.BREAK -> active.breakTimerCompleted
                    }
                ) {
                    repository.markTimerNatural(scope, active.id)
                    refresh()
                    break
                }
                delay(250L)
            }
        }
    }

    fun prepare(goal: FocusSessionGoal, plannedFocusMs: Long, plannedBreakMs: Long = FocusDefaults.BREAK_MS): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val result = repository.prepare(scope, goal, plannedFocusMs, plannedBreakMs)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    fun start(): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val id = _ui.value.store.active?.id ?: return FocusWrite.INVALID
        val result = repository.start(scope, id)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    fun pause(): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val id = _ui.value.store.active?.id ?: return FocusWrite.INVALID
        val result = repository.pause(scope, id)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    fun resume(): FocusWrite = start()

    fun beginBreak(): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val id = _ui.value.store.active?.id ?: return FocusWrite.INVALID
        val result = repository.beginBreak(scope, id)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    fun finish(cancel: Boolean = false): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val id = _ui.value.store.active?.id ?: return FocusWrite.INVALID
        val result = repository.finish(scope, id, cancel)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    fun recordOutcome(
        outcome: FocusOutcome,
        sessionId: String? = null,
        linkedPracticeCommandId: String? = null,
    ): FocusWrite {
        val scope = bound ?: return FocusWrite.OWNER_CHANGED
        val id = sessionId ?: _ui.value.store.history.lastOrNull()?.id ?: return FocusWrite.INVALID
        val result = repository.recordOutcome(scope, id, outcome, linkedPracticeCommandId)
        if (result == FocusWrite.SAVED || result == FocusWrite.ALREADY_SAVED) refresh()
        else _ui.value = _ui.value.copy(error = result)
        return result
    }

    companion object {
        fun factory(repository: FocusSessionRepository, clock: FocusClock = SystemFocusClock) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    FocusSessionViewModel(repository, clock) as T
            }
    }
}
