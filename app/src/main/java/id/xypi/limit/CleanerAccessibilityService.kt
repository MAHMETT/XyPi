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
import id.xypi.data.CleanerAutomationLogic
import id.xypi.data.NodeText
import id.xypi.data.ScreenSnapshot
import id.xypi.data.Step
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
        val now = SystemClock.uptimeMillis()
        val action = CleanerAutomationLogic.decide(step, target, snapshot)
        when (step) {
            Step.WAIT_APP_INFO -> when (action) {
                is AutomationAction.ClickStorage -> {
                    if (clickNodeByText(root, action.label)) {
                        step = Step.WAIT_STORAGE_PAGE
                        stepStartedAtMs = now
                        schedulePoll()
                    } else {
                        waitOrTimeout(step, now)
                    }
                }
                is AutomationAction.AbortStep -> failAndAdvance(action.reason)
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
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }

    private fun pauseForTakeover() {
        cancelPending()
        CleanerRunCoordinator.pauseByTakeover()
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
    }
}
