package id.xypi.limit

import id.xypi.data.CleanerRunTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CleanerRunStatus { VERIFIED_TAP, FAILED, UNKNOWN }

data class CleanerRunResult(
    val target: CleanerRunTarget,
    val status: CleanerRunStatus,
    val reason: String? = null,
)

sealed interface CleanerRunState {
    data object Idle : CleanerRunState
    data class Running(
        val index: Int,
        val total: Int,
        val current: CleanerRunTarget,
    ) : CleanerRunState
    data class Paused(
        val index: Int,
        val total: Int,
        val current: CleanerRunTarget,
    ) : CleanerRunState
    data class Finished(val results: List<CleanerRunResult>) : CleanerRunState
    data class Stopped(val results: List<CleanerRunResult>) : CleanerRunState
    data class Interrupted(
        val reason: String,
        val resultsSoFar: List<CleanerRunResult>,
    ) : CleanerRunState
}

internal fun cleanedTotalBytes(results: List<CleanerRunResult>): Long {
    var total = 0L
    for (result in results) {
        if (result.status == CleanerRunStatus.VERIFIED_TAP) {
            total += (result.target.beforeBytes ?: 0L).coerceAtLeast(0L)
        }
    }
    return total.coerceAtLeast(0L)
}

object CleanerRunCoordinator {
    // StateFlow updates happen on the main thread only (service callbacks + UI); no locking needed.
    private val _state = MutableStateFlow<CleanerRunState>(CleanerRunState.Idle)
    val state: StateFlow<CleanerRunState> = _state.asStateFlow()

    // ponytail: in-memory run state only; process death aborts the run and relaunch re-analyzes, upgrade to persisted snapshot only if device evidence shows mid-run kills are common.
    private var targets: List<CleanerRunTarget> = emptyList()
    private var results: List<CleanerRunResult> = emptyList()

    fun start(queue: List<CleanerRunTarget>) {
        val current = _state.value
        if (current is CleanerRunState.Running || current is CleanerRunState.Paused) return
        targets = queue
        results = emptyList()
        _state.value = if (queue.isEmpty()) {
            CleanerRunState.Finished(emptyList())
        } else {
            CleanerRunState.Running(0, queue.size, queue[0])
        }
    }

    fun pauseByTakeover() {
        val current = _state.value as? CleanerRunState.Running ?: return
        _state.value = CleanerRunState.Paused(current.index, current.total, current.current)
    }

    fun resume() {
        val current = _state.value as? CleanerRunState.Paused ?: return
        _state.value = CleanerRunState.Running(current.index, current.total, current.current)
    }

    fun stop() {
        val current = activeTarget() ?: return
        val withUnknown = results + CleanerRunResult(current, CleanerRunStatus.UNKNOWN, "stopped")
        _state.value = CleanerRunState.Stopped(withUnknown)
    }

    fun onStepVerifiedTap() {
        val current = _state.value as? CleanerRunState.Running ?: return
        complete(current, CleanerRunStatus.VERIFIED_TAP, null)
    }

    fun onStepFailed(reason: String) {
        val current = _state.value as? CleanerRunState.Running ?: return
        complete(current, CleanerRunStatus.FAILED, reason)
    }

    fun onServiceUnbound() {
        val current = activeTarget() ?: return
        val withUnknown = results + CleanerRunResult(current, CleanerRunStatus.UNKNOWN, "service-unbound")
        _state.value = CleanerRunState.Interrupted("service-unbound", withUnknown)
    }

    fun reset() {
        val current = _state.value
        if (current !is CleanerRunState.Finished &&
            current !is CleanerRunState.Stopped &&
            current !is CleanerRunState.Interrupted
        ) {
            return
        }
        targets = emptyList()
        results = emptyList()
        _state.value = CleanerRunState.Idle
    }

    private fun activeTarget(): CleanerRunTarget? = when (val current = _state.value) {
        is CleanerRunState.Running -> current.current
        is CleanerRunState.Paused -> current.current
        else -> null
    }

    private fun complete(
        current: CleanerRunState.Running,
        status: CleanerRunStatus,
        reason: String?,
    ) {
        val updated = results + CleanerRunResult(current.current, status, reason)
        results = updated
        val nextIndex = current.index + 1
        _state.value = if (nextIndex >= targets.size) {
            CleanerRunState.Finished(updated)
        } else {
            CleanerRunState.Running(nextIndex, targets.size, targets[nextIndex])
        }
    }
}
