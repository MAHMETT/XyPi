package id.xypi.limit

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import id.xypi.data.AutomationAction
import id.xypi.data.CleanerRunTarget
import id.xypi.data.CleanerAutomationLogic
import id.xypi.data.HuntDecision
import id.xypi.data.NodeText
import id.xypi.data.ScreenSnapshot
import id.xypi.data.Step
import java.util.Locale
import id.xypi.ui.cleaner.CleanerActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class CleanerAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var scope: CoroutineScope? = null
    private var overlay: CleanerRunOverlay? = null
    private var observedState: CleanerRunState = CleanerRunState.Idle
    private var step: Step = Step.DONE
    private var stepStartedAtMs: Long = 0L
    private var identityConfirmedForPackage: String? = null
    private var storageHuntSawInvisible: Boolean = false
    private var lastShowAttemptKey: String? = null

    private val debounceRunnable = Runnable { evaluate() }
    private val pollRunnable = Runnable { evaluate() }

    override fun onServiceConnected() {
        super.onServiceConnected()
        scope?.cancel()
        overlay?.hide()
        val newScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        scope = newScope
        overlay = CleanerRunOverlay(this)
        observedState = CleanerRunState.Idle
        newScope.launch {
            CleanerRunCoordinator.state.collect { state -> onCoordinatorState(state) }
        }
    }

    private fun onCoordinatorState(state: CleanerRunState) {
        val previous = observedState
        observedState = state
        when (state) {
            is CleanerRunState.Running -> {
                if (!showOverlay(state)) {
                    cancelPending()
                    step = Step.DONE
                    return
                }
                if (previous !is CleanerRunState.Running) startCurrentTarget()
            }
            is CleanerRunState.Paused -> {
                cancelPending()
                step = Step.DONE
                resetHuntState()
                showOverlay(state)
            }
            is CleanerRunState.Stopped -> {
                cancelPending()
                step = Step.DONE
                overlay?.hide()
                bringCleanerToFront()
            }
            is CleanerRunState.Finished -> {
                cancelPending()
                step = Step.DONE
                overlay?.hide()
                bringCleanerToFront()
            }
            is CleanerRunState.Interrupted -> {
                cancelPending()
                step = Step.DONE
                overlay?.hide()
            }
            CleanerRunState.Idle -> {
                cancelPending()
                step = Step.DONE
                overlay?.hide()
            }
        }
    }

    private fun showOverlay(state: CleanerRunState): Boolean {
        val shown = overlay?.showOrUpdate(state) ?: false
        if (!shown) {
            val current = CleanerRunCoordinator.state.value
            if (current is CleanerRunState.Running || current is CleanerRunState.Paused) {
                CleanerRunCoordinator.stop()
            }
        }
        return shown
    }

    private fun startCurrentTarget() {
        cancelPending()
        openCurrentOrFail()
    }

    private fun openCurrentOrFail() {
        cancelPending()
        while (true) {
            val state = CleanerRunCoordinator.state.value
            if (state !is CleanerRunState.Running) {
                step = Step.DONE
                return
            }
            resetHuntState()
            step = Step.OPEN_NEXT
            stepStartedAtMs = SystemClock.uptimeMillis()
            if (openAppInfo(state.current.packageName)) {
                step = Step.WAIT_APP_INFO
                stepStartedAtMs = SystemClock.uptimeMillis()
                schedulePoll()
                return
            }
            CleanerRunCoordinator.onStepFailed("open-app-info-failed")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString()
        if (step == Step.WAIT_APP_INFO || step == Step.WAIT_STORAGE_PAGE) {
            if (isTakeoverPackage(pkg)) {
                pauseForTakeover()
                return
            }
        }
        if (pkg == null || !pkg.contains("settings")) return
        handler.removeCallbacks(debounceRunnable)
        handler.postDelayed(debounceRunnable, DEBOUNCE_MS)
    }

    private fun evaluate() {
        handler.removeCallbacks(debounceRunnable)
        handler.removeCallbacks(pollRunnable)
        if (step != Step.WAIT_APP_INFO && step != Step.WAIT_STORAGE_PAGE) return
        val runState = CleanerRunCoordinator.state.value as? CleanerRunState.Running ?: return
        val target = runState.current
        val root = try {
            rootInActiveWindow
        } catch (e: Exception) {
            null
        }
        val windowPackage = root?.packageName?.toString()
        if (isTakeoverPackage(windowPackage)) {
            pauseForTakeover()
            return
        }
        val snapshot = buildSnapshot(root)
        if (step == Step.WAIT_APP_INFO) {
            val mismatch = snapshot.nodes.any { node ->
                node.visible &&
                    PACKAGE_NAME_REGEX.matches(node.text.trim()) &&
                    node.text.trim() != target.packageName
            }
            if (mismatch) {
                identityConfirmedForPackage = null
            }
            if (snapshot.nodes.any { node -> node.visible && node.text.trim() == target.packageName }) {
                identityConfirmedForPackage = target.packageName
            }
        }
        val identityPreviouslyConfirmed = identityConfirmedForPackage == target.packageName
        val now = SystemClock.uptimeMillis()
        val action = CleanerAutomationLogic.decide(step, target, snapshot, identityPreviouslyConfirmed)
        when (step) {
            Step.WAIT_APP_INFO -> when (action) {
                is AutomationAction.ClickStorage -> {
                    if (clickNodeByText(root, action.label)) {
                        step = Step.WAIT_STORAGE_PAGE
                        stepStartedAtMs = now
                        storageHuntSawInvisible = false
                        lastShowAttemptKey = null
                        schedulePoll()
                    } else {
                        waitOrTimeout(step, now)
                    }
                }
                is AutomationAction.AbortStep -> failAndAdvance(action.reason)
                AutomationAction.Wait -> {
                    maybeBringIntoView(root, snapshot, step, target, identityPreviouslyConfirmed)
                    waitOrTimeout(step, now)
                }
                else -> waitOrTimeout(step, now)
            }
            Step.WAIT_STORAGE_PAGE -> when (action) {
                is AutomationAction.ClickClearCache -> {
                    if (clickNodeByText(root, action.label)) {
                        finishCurrentTarget()
                    } else {
                        waitOrTimeout(step, now)
                    }
                }
                is AutomationAction.AbortStep -> failAndAdvance(action.reason)
                AutomationAction.Wait -> {
                    maybeBringIntoView(root, snapshot, step, target, identityPreviouslyConfirmed)
                    waitOrTimeout(step, now)
                }
                else -> waitOrTimeout(step, now)
            }
            else -> Unit
        }
    }

    private fun waitOrTimeout(currentStep: Step, nowMs: Long) {
        if (CleanerAutomationLogic.isTimedOut(stepStartedAtMs, nowMs, currentStep)) {
            when (currentStep) {
                Step.WAIT_APP_INFO -> failAndAdvance("timeout-app-info")
                Step.WAIT_STORAGE_PAGE -> failAndAdvance("timeout-storage")
                else -> Unit
            }
        } else {
            schedulePoll()
        }
    }

    private fun finishCurrentTarget() {
        cancelPending()
        CleanerRunCoordinator.onStepVerifiedTap()
        val state = CleanerRunCoordinator.state.value
        if (state is CleanerRunState.Running) openCurrentOrFail()
    }

    private fun failAndAdvance(reason: String) {
        cancelPending()
        CleanerRunCoordinator.onStepFailed(reason)
        val state = CleanerRunCoordinator.state.value
        if (state is CleanerRunState.Running) openCurrentOrFail()
    }

    private fun bringCleanerToFront() {
        try {
            val intent = Intent(this, CleanerActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.w("XypiCleaner", "open-cleaner-failed", e)
        }
    }

    private fun openAppInfo(packageName: String): Boolean = try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            // CLEAR_TOP prevents stack growth (standard launchMode recreates); identity gate protects stale singleTop OEMs.
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }

    private fun pauseForTakeover() {
        cancelPending()
        resetHuntState()
        CleanerRunCoordinator.pauseByTakeover()
    }

    private fun resetHuntState() {
        identityConfirmedForPackage = null
        storageHuntSawInvisible = false
        lastShowAttemptKey = null
    }

    private fun isTakeoverPackage(pkg: String?): Boolean {
        if (pkg.isNullOrEmpty()) return false
        return pkg != packageName && !pkg.contains("settings", ignoreCase = true)
    }

    private fun schedulePoll() {
        handler.removeCallbacks(pollRunnable)
        handler.postDelayed(pollRunnable, POLL_MS)
    }

    private fun cancelPending() {
        handler.removeCallbacks(debounceRunnable)
        handler.removeCallbacks(pollRunnable)
    }

    private fun maybeBringIntoView(
        root: AccessibilityNodeInfo?,
        snapshot: ScreenSnapshot,
        step: Step,
        target: CleanerRunTarget,
        identityPreviouslyConfirmed: Boolean,
    ) {
        if (root == null) return
        val rootPackage = root.packageName?.toString()
        if (rootPackage == null || !rootPackage.contains("settings", ignoreCase = true)) return
        if (step == Step.WAIT_STORAGE_PAGE &&
            snapshot.nodes.any { node ->
                !node.visible && normalizedLabel(node.text) in CleanerAutomationLogic.CLEAR_CACHE_LABELS
            }
        ) {
            storageHuntSawInvisible = true
        }
        val decision = CleanerAutomationLogic.huntDecision(
            step = step,
            target = target,
            snapshot = snapshot,
            identityPreviouslyConfirmed = identityPreviouslyConfirmed,
            storageHuntSawInvisible = storageHuntSawInvisible,
        )
        when (decision) {
            HuntDecision.None -> lastShowAttemptKey = null
            HuntDecision.BringStorageIntoView -> bringLiveLabelIntoView(
                root,
                target.packageName,
                step,
                CleanerAutomationLogic.STORAGE_ENTRY_LABELS,
            )
            HuntDecision.BringClearIntoView -> bringLiveLabelIntoView(
                root,
                target.packageName,
                step,
                CleanerAutomationLogic.CLEAR_CACHE_LABELS,
            )
            HuntDecision.ScrollHuntForward -> {
                lastShowAttemptKey = null
                scrollFirstScrollableForHunt(root, forward = true)
            }
            HuntDecision.ScrollHuntBackward -> {
                lastShowAttemptKey = null
                scrollFirstScrollableForHunt(root, forward = false)
            }
        }
    }

    private fun bringLiveLabelIntoView(
        root: AccessibilityNodeInfo,
        targetPackage: String,
        step: Step,
        labels: Set<String>,
    ): Boolean {
        val liveNode = findLiveNodeByNormalizedLabel(root, labels)
        if (liveNode == null) {
            lastShowAttemptKey = null
            return scrollFirstScrollableForHunt(root, forward = true)
        }
        val label = nodeText(liveNode)?.trim().orEmpty()
        val key = "$targetPackage|$step|$label"
        val skipShow = lastShowAttemptKey == key
        if (!skipShow) lastShowAttemptKey = key
        if (bringIntoView(liveNode, skipShow)) return true
        return scrollFirstScrollableForHunt(root, forward = true)
    }

    private fun findLiveNodeByNormalizedLabel(
        root: AccessibilityNodeInfo,
        labels: Set<String>,
    ): AccessibilityNodeInfo? {
        var visited = 0
        fun walk(node: AccessibilityNodeInfo, depth: Int): AccessibilityNodeInfo? {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return null
            visited++
            val text = nodeText(node)
            if (text != null && normalizedLabel(text) in labels) return node
            val childCount = node.childCount
            for (i in 0 until childCount) {
                if (visited >= MAX_NODES) break
                val child = try {
                    node.getChild(i)
                } catch (e: Exception) {
                    null
                } ?: continue
                walk(child, depth + 1)?.let { return it }
            }
            return null
        }
        return walk(root, 0)
    }

    private fun bringIntoView(node: AccessibilityNodeInfo, skipShow: Boolean): Boolean {
        if (!skipShow) {
            val shown = try {
                node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN.id)
            } catch (e: Exception) {
                false
            }
            if (shown) return true
        }
        return scrollFromAncestors(node, forward = true)
    }

    private fun scrollFromAncestors(node: AccessibilityNodeInfo, forward: Boolean): Boolean {
        val action = if (forward) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        } else {
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        }
        var ancestor: AccessibilityNodeInfo? = node
        while (ancestor != null) {
            val current = ancestor
            if (current.isScrollable) {
                val acted = try {
                    current.performAction(action)
                } catch (e: Exception) {
                    false
                }
                if (acted) return true
            }
            ancestor = try {
                current.parent
            } catch (e: Exception) {
                null
            }
        }
        return false
    }

    private fun scrollFirstScrollableForHunt(root: AccessibilityNodeInfo, forward: Boolean): Boolean {
        val action = if (forward) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        } else {
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        }
        var visited = 0
        fun walk(node: AccessibilityNodeInfo, depth: Int): Boolean {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return false
            visited++
            if (node.isScrollable) {
                val acted = try {
                    node.performAction(action)
                } catch (e: Exception) {
                    false
                }
                if (acted) return true
            }
            val childCount = node.childCount
            for (i in 0 until childCount) {
                if (visited >= MAX_NODES) break
                val child = try {
                    node.getChild(i)
                } catch (e: Exception) {
                    null
                } ?: continue
                if (walk(child, depth + 1)) return true
            }
            return false
        }
        return walk(root, 0)
    }

    private fun normalizedLabel(text: String): String = text.trim().lowercase(Locale.ROOT)

    private fun buildSnapshot(root: AccessibilityNodeInfo?): ScreenSnapshot {
        if (root == null) return ScreenSnapshot(null, emptyList())
        val nodes = ArrayList<NodeText>(MAX_NODES)
        var visited = 0
        fun walk(
            node: AccessibilityNodeInfo,
            depth: Int,
            lastClickableDepth: Int,
            ancestorsEnabled: Boolean,
            ancestorsVisible: Boolean,
        ) {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return
            visited++
            val clickable = node.isClickable || (depth - lastClickableDepth <= MAX_ANCESTOR_DEPTH)
            val enabled = ancestorsEnabled && node.isEnabled
            val visible = ancestorsVisible && node.isVisibleToUser
            nodeText(node)?.let { nodes += NodeText(it, clickable, enabled, visible) }
            val nextClickableDepth = if (node.isClickable) depth else lastClickableDepth
            val childCount = node.childCount
            for (i in 0 until childCount) {
                if (visited >= MAX_NODES) break
                val child = try {
                    node.getChild(i)
                } catch (e: Exception) {
                    null
                } ?: continue
                walk(child, depth + 1, nextClickableDepth, enabled, visible)
            }
        }
        walk(root, 0, -MAX_ANCESTOR_DEPTH - 1, true, true)
        return ScreenSnapshot(root.packageName?.toString(), nodes)
    }

    private fun clickNodeByText(root: AccessibilityNodeInfo?, label: String): Boolean {
        if (root == null) return false
        var visited = 0
        fun walk(node: AccessibilityNodeInfo, depth: Int): Boolean {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return false
            visited++
            val text = nodeText(node)
            if (text != null && text.equals(label, ignoreCase = true) && node.isVisibleToUser) {
                var current: AccessibilityNodeInfo? = node
                var hops = 0
                while (current != null && hops <= MAX_ANCESTOR_DEPTH) {
                    val candidate = current
                    if (candidate.isClickable && candidate.isEnabled) {
                        return try {
                            candidate.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        } catch (e: Exception) {
                            false
                        }
                    }
                    current = try {
                        candidate.parent
                    } catch (e: Exception) {
                        null
                    }
                    hops++
                }
            }
            val childCount = node.childCount
            for (i in 0 until childCount) {
                if (visited >= MAX_NODES) break
                val child = try {
                    node.getChild(i)
                } catch (e: Exception) {
                    null
                } ?: continue
                if (walk(child, depth + 1)) return true
            }
            return false
        }
        return walk(root, 0)
    }

    private fun nodeText(node: AccessibilityNodeInfo): String? {
        val text = node.text?.toString()?.trim()
        if (!text.isNullOrEmpty()) return text
        val description = node.contentDescription?.toString()?.trim()
        return if (description.isNullOrEmpty()) null else description
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cancelPending()
        overlay?.hide()
        overlay = null
        scope?.cancel()
        scope = null
        CleanerRunCoordinator.onServiceUnbound()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cancelPending()
        overlay?.hide()
        overlay = null
        scope?.cancel()
        scope = null
        super.onDestroy()
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val DEBOUNCE_MS = 1_000L
        private const val POLL_MS = 1_000L
        private const val MAX_NODES = 150
        private const val MAX_DEPTH = 12
        private const val MAX_ANCESTOR_DEPTH = 3
        private val PACKAGE_NAME_REGEX = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
    }
}
