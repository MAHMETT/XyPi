package id.xypi.data

import java.util.Locale

data class CleanerRunTarget(
    val packageName: String,
    val label: String,
    val beforeBytes: Long?,
)

data class NodeText(
    val text: String,
    val clickable: Boolean,
    val enabled: Boolean,
    val visible: Boolean,
)

data class ScreenSnapshot(
    val windowPackage: String?,
    val nodes: List<NodeText>,
)

enum class Step {
    WAIT_APP_INFO,
    WAIT_STORAGE_PAGE,
    BACK_TO_APP_INFO,
    BACK_TO_LAUNCHER,
    OPEN_NEXT,
    DONE,
}

sealed interface AutomationAction {
    data class ClickStorage(val label: String) : AutomationAction
    data class ClickClearCache(val label: String) : AutomationAction
    data object Wait : AutomationAction
    data class AbortStep(val reason: String) : AutomationAction
    data object AdvanceNext : AutomationAction
    data object Finish : AutomationAction
}

sealed interface HuntDecision {
    data object None : HuntDecision
    data object BringStorageIntoView : HuntDecision
    data object BringClearIntoView : HuntDecision
    data object ScrollHuntForward : HuntDecision
    data object ScrollHuntBackward : HuntDecision
}

object CleanerAutomationLogic {
    internal val STORAGE_ENTRY_LABELS = setOf(
        "storage & cache",
        "penyimpanan & cache",
        "storage",
        "penyimpanan",
    )
    internal val CLEAR_CACHE_LABELS = setOf("clear cache", "hapus cache")
    internal val DENIED_LABELS = setOf("clear storage", "hapus penyimpanan", "hapus data", "delete data")

    fun buildRunQueue(rows: List<CleanerRow>, excludedKeys: Set<String>): List<CleanerRunTarget> =
        rows.filter { CleanerListLogic.isCleanable(it, excludedKeys) }
            .map { CleanerRunTarget(it.entry.packageName, it.entry.label, it.cacheBytes) }

    fun decide(
        step: Step,
        target: CleanerRunTarget,
        snapshot: ScreenSnapshot,
        identityPreviouslyConfirmed: Boolean = false,
    ): AutomationAction =
        when (step) {
            Step.WAIT_APP_INFO -> decideAppInfo(target, snapshot, identityPreviouslyConfirmed)
            Step.WAIT_STORAGE_PAGE -> decideStoragePage(snapshot)
            else -> AutomationAction.Wait
        }

    fun huntDecision(
        step: Step,
        target: CleanerRunTarget,
        snapshot: ScreenSnapshot,
        identityPreviouslyConfirmed: Boolean,
        storageHuntSawInvisible: Boolean,
    ): HuntDecision = when (step) {
        Step.WAIT_APP_INFO -> {
            val identityVisible = snapshot.nodes.any { node ->
                node.visible && node.text.trim() == target.packageName
            }
            if (!identityVisible && !identityPreviouslyConfirmed) {
                HuntDecision.None
            } else {
                val storagePresent = snapshot.nodes.any { node ->
                    node.normalized() in STORAGE_ENTRY_LABELS
                }
                if (storagePresent) HuntDecision.BringStorageIntoView else HuntDecision.ScrollHuntForward
            }
        }
        Step.WAIT_STORAGE_PAGE -> {
            val pageGuard = snapshot.nodes.any { node ->
                node.visible && (
                    node.text.trim() == target.label ||
                        node.text.trim().equals("Storage", ignoreCase = true)
                    )
            }
            if (!pageGuard) {
                HuntDecision.None
            } else {
                val clearLabelPresent = snapshot.nodes.any { node ->
                    node.normalized() in CLEAR_CACHE_LABELS
                }
                val invisibleCandidate = snapshot.nodes.any { node ->
                    !node.visible && node.normalized() in CLEAR_CACHE_LABELS
                }
                when {
                    invisibleCandidate -> HuntDecision.BringClearIntoView
                    !clearLabelPresent && storageHuntSawInvisible -> HuntDecision.ScrollHuntBackward
                    !clearLabelPresent -> HuntDecision.ScrollHuntForward
                    else -> HuntDecision.None
                }
            }
        }
        else -> HuntDecision.None
    }

    private fun decideAppInfo(
        target: CleanerRunTarget,
        snapshot: ScreenSnapshot,
        identityPreviouslyConfirmed: Boolean,
    ): AutomationAction {
        val identityVisible = snapshot.nodes.any { node ->
            node.visible && node.text.trim() == target.packageName
        }
        if (!identityVisible && !identityPreviouslyConfirmed) return AutomationAction.Wait
        val storage = snapshot.nodes.firstOrNull { node ->
            val normalized = node.normalized()
            !isDenied(normalized) &&
                normalized in STORAGE_ENTRY_LABELS &&
                node.clickable && node.enabled && node.visible
        } ?: return AutomationAction.Wait
        return AutomationAction.ClickStorage(storage.text.trim())
    }

    private fun decideStoragePage(snapshot: ScreenSnapshot): AutomationAction {
        val candidates = snapshot.nodes.filter { node ->
            val normalized = node.normalized()
            !isDenied(normalized) && normalized in CLEAR_CACHE_LABELS
        }
        if (candidates.isEmpty()) return AutomationAction.Wait
        val actionable = candidates.firstOrNull { it.clickable && it.enabled && it.visible }
        if (actionable != null) return AutomationAction.ClickClearCache(actionable.text.trim())
        if (candidates.any { !it.visible }) return AutomationAction.Wait
        return AutomationAction.AbortStep("clear-cache-disabled")
    }

    fun isTimedOut(stepStartedAtMs: Long, nowMs: Long, step: Step): Boolean {
        val budgetMs = when (step) {
            Step.WAIT_APP_INFO, Step.WAIT_STORAGE_PAGE -> 8_000L
            Step.BACK_TO_APP_INFO, Step.BACK_TO_LAUNCHER, Step.OPEN_NEXT -> 5_000L
            Step.DONE -> return false
        }
        return nowMs - stepStartedAtMs >= budgetMs
    }

    private fun NodeText.normalized(): String = text.trim().lowercase(Locale.ROOT)

    private fun isDenied(normalized: String): Boolean = normalized in DENIED_LABELS
}
