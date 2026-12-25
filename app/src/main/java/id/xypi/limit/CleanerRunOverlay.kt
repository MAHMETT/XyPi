package id.xypi.limit

import android.annotation.SuppressLint
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Point
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.os.LocaleList
import android.text.TextUtils
import android.util.StateSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import id.xypi.R
import kotlin.math.roundToInt

class CleanerRunOverlay(private val context: Context) {
    private val windowManager: WindowManager? = context.getSystemService(WindowManager::class.java)
    private val localizedContext: Context = localizedContext(context)
    private var root: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var statusView: TextView? = null
    private var appView: TextView? = null
    private var progressView: ProgressView? = null
    private var toggleView: TextView? = null
    private var lastWasRunning: Boolean? = null
    private var added = false

    fun showOrUpdate(state: CleanerRunState): Boolean {
        if (state !is CleanerRunState.Running && state !is CleanerRunState.Paused) {
            hide()
            return true
        }
        val wm = windowManager
        if (wm == null) {
            hide()
            CleanerRunCoordinator.stop()
            return false
        }
        if (!added) {
            if (!addView(wm)) {
                CleanerRunCoordinator.stop()
                return false
            }
        }
        bind(state)
        return true
    }

    fun hide() {
        val view = root
        root = null
        params = null
        added = false
        lastWasRunning = null
        statusView = null
        appView = null
        progressView = null
        toggleView = null
        if (view != null) {
            try {
                windowManager?.removeViewImmediate(view)
            } catch (e: Exception) {
                // View may already be detached.
            }
        }
    }

    private fun addView(wm: WindowManager): Boolean {
        val display = displayBounds(wm)
        val cardWidth = minOf(dp(240), (display.x - dp(32)).coerceAtLeast(1))
        val cardHeight = dp(107)
        val windowParams = WindowManager.LayoutParams(
            cardWidth,
            cardHeight,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (display.x - cardWidth - dp(16)).coerceAtLeast(0)
            y = (display.y - cardHeight - dp(96)).coerceAtLeast(0)
        }
        val view = buildView(windowParams, wm)
        return try {
            wm.addView(view, windowParams)
            root = view
            params = windowParams
            added = true
            lastWasRunning = null
            true
        } catch (e: Exception) {
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildView(windowParams: WindowManager.LayoutParams, wm: WindowManager): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(COLOR_BG)
                setStroke(dp(1), COLOR_STROKE)
            }
            elevation = 0f
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48),
            )
            setOnTouchListener(createDragListener(windowParams, wm))
        }

        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }
        val status = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(COLOR_TEXT_PRIMARY)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val app = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            setTextColor(COLOR_TEXT_SECONDARY)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        texts.addView(status)
        texts.addView(app)
        statusView = status
        appView = app

        header.addView(texts)
        card.addView(header)

        val progress = ProgressView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(2),
            ).apply {
                topMargin = dp(8)
                marginStart = dp(16)
                marginEnd = dp(16)
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        progressView = progress
        card.addView(progress)

        val divider = View(context).apply {
            setBackgroundColor(COLOR_TRACK)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1),
            ).apply {
                marginStart = dp(16)
                marginEnd = dp(16)
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        card.addView(divider)

        val actionRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48),
            )
        }
        val stopButton = actionButton(
            R.string.cleaner_action_stop,
            R.string.cleaner_widget_stop_description,
        ).apply {
            setOnClickListener { CleanerRunCoordinator.stop() }
        }
        val toggle = actionButton(
            R.string.cleaner_action_pause,
            R.string.cleaner_widget_pause_description,
        ).apply {
            setOnClickListener {
                when (CleanerRunCoordinator.state.value) {
                    is CleanerRunState.Running -> CleanerRunCoordinator.pauseByTakeover()
                    is CleanerRunState.Paused -> CleanerRunCoordinator.resume()
                    else -> Unit
                }
            }
        }
        toggleView = toggle
        actionRow.addView(stopButton)
        actionRow.addView(toggle)
        card.addView(actionRow)

        return card
    }

    private fun actionButton(textRes: Int, descriptionRes: Int): TextView =
        TextView(context).apply {
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            typeface = Typeface.DEFAULT
            setTextColor(COLOR_ACCENT)
            setText(localizedContext.getString(textRes))
            contentDescription = localizedContext.getString(descriptionRes)
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f,
            )
            background = pressedBackground()
        }

    private fun pressedBackground(): StateListDrawable = StateListDrawable().apply {
        val pressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(10).toFloat()
            setColor(COLOR_PRESSED)
        }
        val normal = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(10).toFloat()
            setColor(Color.TRANSPARENT)
        }
        addState(intArrayOf(android.R.attr.state_pressed), pressed)
        addState(StateSet.WILD_CARD, normal)
    }

    private fun bind(state: CleanerRunState) {
        val running = state is CleanerRunState.Running
        val index: Int
        val total: Int
        val currentLabel: String
        when (state) {
            is CleanerRunState.Running -> {
                index = state.index
                total = state.total
                currentLabel = state.current.label
            }
            is CleanerRunState.Paused -> {
                index = state.index
                total = state.total
                currentLabel = state.current.label
            }
            else -> return
        }
        val statusText = if (running) {
            localizedContext.getString(R.string.cleaner_running, index + 1, total)
        } else {
            localizedContext.getString(R.string.cleaner_paused, index + 1, total)
        }
        statusView?.text = statusText
        appView?.text = currentLabel
        progressView?.fraction = if (total > 0) (index + 1).toFloat() / total else 0f
        toggleView?.apply {
            text = localizedContext.getString(
                if (running) R.string.cleaner_action_pause else R.string.cleaner_action_resume,
            )
            contentDescription = localizedContext.getString(
                if (running) {
                    R.string.cleaner_widget_pause_description
                } else {
                    R.string.cleaner_widget_resume_description
                },
            )
        }
        val previous = lastWasRunning
        lastWasRunning = running
        if (previous != null && previous != running) {
            statusView?.announceForAccessibility(statusText)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createDragListener(
        windowParams: WindowManager.LayoutParams,
        wm: WindowManager,
    ): View.OnTouchListener {
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        var minX = 0
        var maxX = 0
        var minY = 0
        var maxY = 0
        return View.OnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val bounds = displayBounds(wm)
                    val margin = dp(8)
                    minX = margin
                    maxX = (bounds.x - windowParams.width - margin).coerceAtLeast(margin)
                    minY = margin
                    maxY = (bounds.y - windowParams.height - margin).coerceAtLeast(margin)
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = windowParams.x
                    startY = windowParams.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    windowParams.x = (startX + (event.rawX - downRawX).toInt()).coerceIn(minX, maxX)
                    windowParams.y = (startY + (event.rawY - downRawY).toInt()).coerceIn(minY, maxY)
                    try {
                        root?.let { wm.updateViewLayout(it, windowParams) }
                    } catch (e: Exception) {
                        // Ignore update during animation/removal.
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }
    }

    private fun displayBounds(wm: WindowManager): Point {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            return Point(bounds.width(), bounds.height())
        }
        val metrics = context.resources.displayMetrics
        return Point(metrics.widthPixels, metrics.heightPixels)
    }

    private fun localizedContext(base: Context): Context {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return base
        val localeManager = base.getSystemService(LocaleManager::class.java) ?: return base
        val locales = localeManager.applicationLocales
        if (locales.isEmpty) return base
        val locale = locales[0] ?: return base
        val config = Configuration(base.resources.configuration).apply {
            setLocales(LocaleList(locale))
        }
        return base.createConfigurationContext(config)
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics,
        ).roundToInt()

    private class ProgressView(context: Context) : View(context) {
        private val trackPaint = Paint().apply { color = COLOR_TRACK }
        private val fillPaint = Paint().apply { color = COLOR_ACCENT }

        var fraction: Float = 0f
            set(value) {
                field = value.coerceIn(0f, 1f)
                invalidate()
            }

        override fun onDraw(canvas: Canvas) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), trackPaint)
            val fillWidth = width * fraction
            if (fillWidth > 0f) {
                canvas.drawRect(0f, 0f, fillWidth, height.toFloat(), fillPaint)
            }
        }
    }

    companion object {
        private val COLOR_BG = 0xFF1C1C1E.toInt()
        private val COLOR_STROKE = 0xFF6C6C70.toInt()
        private val COLOR_TEXT_PRIMARY = Color.WHITE
        private val COLOR_TEXT_SECONDARY = 0xFF8E8E93.toInt()
        private val COLOR_ACCENT = 0xFF2A91FF.toInt()
        private val COLOR_TRACK = 0xFF272729.toInt()
        private val COLOR_PRESSED = 0xFF242426.toInt()
    }
}
