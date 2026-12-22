package id.xypi.ui.drawer

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sign

enum class AlphabetRailSide { Left, Right }

private val RailRowHeight = 20.dp
private val RailTouchPadding = 24.dp
private val RailInactiveAlpha = 0.45f
private val RailCircleSize = 28.dp
private val RailActiveScale = 1.3f
private val RailMaxBulge = 44.dp
private val RailPush = 8.dp
private val RailEdgeInset = 6.dp
private const val RailWaveSigmaRows = 4f

// Indeks huruf dari posisi Y: tiap huruf memiliki pita setinggi totalHeight / letterCount.
internal fun railLetterIndexForOffset(offsetY: Float, totalHeight: Float, letterCount: Int): Int {
    if (letterCount <= 0 || totalHeight <= 0f) return -1
    return (offsetY / totalHeight * letterCount).toInt().coerceIn(0, letterCount - 1)
}

@Composable
fun AlphabetRail(
    letters: List<String>,
    // Lambda agar perubahan huruf aktif tidak me-recompose pemanggil (drawer); hanya rail yang membaca.
    activeLetter: () -> String?,
    onLetterSelected: (String) -> Unit,
    onDragEnded: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    side: AlphabetRailSide = AlphabetRailSide.Right,
    isActive: Boolean = false,
) {
    if (letters.isEmpty()) return

    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) != 0f
    }
    // shortcut: skala animasi dibaca sekali per rail; perubahan pengaturan sistem terlihat setelah drawer dibuka ulang.

    // Posisi seret dibaca hanya di fase draw (Canvas) dan pointerInput:
    // gerakan jari tidak lagi me-recompose komposisi rel.
    val dragPos = remember { mutableFloatStateOf(-1f) }
    var dragIndex by remember { mutableStateOf<Int?>(null) }
    val activeIndex = dragIndex ?: letters.indexOf(activeLetter())
    val activeLetterText = letters.getOrNull(activeIndex).orEmpty()
    val railActive = dragIndex != null || isActive
    val haptic = LocalHapticFeedback.current
    val latestOnSelected by rememberUpdatedState(onLetterSelected)
    val latestOnDragEnded by rememberUpdatedState(onDragEnded)
    val latestHaptic by rememberUpdatedState(haptic)
    val description = stringResource(R.string.rail_slider_description)
    val density = LocalDensity.current
    val rowHeightPx = with(density) { RailRowHeight.toPx() }
    val topPaddingPx = with(density) { RailTouchPadding.toPx() }
    val contentHeightPx = rowHeightPx * letters.size
    val maxBulgePx = with(density) { RailMaxBulge.toPx() }
    val pushPx = with(density) { RailPush.toPx() }
    val circleBaseRadiusPx = with(density) { RailCircleSize.toPx() } / 2f
    val strokeWidthPx = with(density) { 1.5.dp.toPx() }
    val sigmaPx = rowHeightPx * RailWaveSigmaRows
    val inwardSign = if (side == AlphabetRailSide.Right) -1f else 1f

    val firstCenterYPx = rowHeightPx / 2f
    val lastCenterYPx = (letters.size - 1) * rowHeightPx + rowHeightPx / 2f
    val railAnimationSpec: AnimationSpec<Float> = if (animationsEnabled) {
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
    } else {
        snap()
    }
    // Posisi Y lingkaran digerakkan imperatif (pointerInput / efek huruf aktif),
    // dibaca hanya di draw — tidak ada state yang dibaca komposisi per event seret.
    val circleYAnim = remember { Animatable(firstCenterYPx) }
    val railScope = rememberCoroutineScope()
    LaunchedEffect(activeIndex) {
        if (dragPos.floatValue < 0f && activeIndex in letters.indices) {
            circleYAnim.animateTo(
                activeIndex * rowHeightPx + rowHeightPx / 2f,
                railAnimationSpec,
            )
        }
    }
    val animatedScale by animateFloatAsState(
        targetValue = if (railActive) RailActiveScale else 1f,
        animationSpec = railAnimationSpec,
        label = "railActiveScale",
    )

    val letterStyle = MaterialTheme.typography.labelMedium
    val activeColor = MaterialTheme.colorScheme.onBackground
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    // Diukur sekali per daftar huruf + gaya; drag hanya menggambar ulang Canvas.
    val letterLayouts = remember(letters, letterStyle, textMeasurer) {
        letters.map { letter ->
            textMeasurer.measure(
                text = letter,
                style = letterStyle,
                maxLines = 1,
                softWrap = false,
            )
        }
    }

    Box(
        modifier = modifier
            .height(RailRowHeight * letters.size + RailTouchPadding * 2)
            .semantics(mergeDescendants = true) {
                // Compose versi ini belum punya Role.Slider; rangeInfo + setProgress membuat TalkBack membacanya sebagai SeekBar/penggeser.
                contentDescription = description
                stateDescription = activeLetterText
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = (activeIndex + 1).coerceAtLeast(1).toFloat(),
                    range = 1f..letters.size.toFloat(),
                    steps = (letters.size - 1).coerceAtLeast(0),
                )
                setProgress { value ->
                    val index = (value.roundToInt() - 1).coerceIn(0, letters.lastIndex)
                    latestOnSelected(letters[index])
                    true
                }
            }
            .pointerInput(letters, contentHeightPx, topPaddingPx) {
                detectTapGestures { position ->
                    val index = railLetterIndexForOffset(
                        position.y - topPaddingPx,
                        contentHeightPx,
                        letters.size,
                    )
                    if (index >= 0) latestOnDragEnded(letters[index])
                }
            }
            .pointerInput(letters, contentHeightPx, topPaddingPx) {
                var lastIndex = -1
                var lastSelected: String? = null
                fun select(y: Float) {
                    val offsetY = y - topPaddingPx
                    val index = railLetterIndexForOffset(offsetY, contentHeightPx, letters.size)
                    if (index < 0) return
                    dragPos.floatValue = offsetY
                    railScope.launch {
                        circleYAnim.animateTo(
                            offsetY.coerceIn(firstCenterYPx, lastCenterYPx),
                            railAnimationSpec,
                        )
                    }
                    if (index == lastIndex) return
                    lastIndex = index
                    lastSelected = letters[index]
                    dragIndex = index
                    latestHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnSelected(letters[index])
                }
                fun endDrag() {
                    val selected = lastSelected
                    lastSelected = null
                    lastIndex = -1
                    if (selected != null) latestOnDragEnded(selected)
                    dragPos.floatValue = -1f
                    dragIndex = null
                }
                detectDragGestures(
                    onDragStart = { position ->
                        lastIndex = -1
                        lastSelected = null
                        select(position.y)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        select(change.position.y)
                    },
                    onDragEnd = { endDrag() },
                    onDragCancel = { endDrag() },
                )
            }
            .padding(
                start = if (side == AlphabetRailSide.Left) RailEdgeInset else 0.dp,
                end = if (side == AlphabetRailSide.Right) RailEdgeInset else 0.dp,
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val contentTop = (size.height - contentHeightPx) / 2f
            val visualActiveIndex = if (railActive) activeIndex else -1
            val drag = dragPos.floatValue.takeIf { it >= 0f }
            letters.forEachIndexed { index, _ ->
                if (index == visualActiveIndex) return@forEachIndexed
                val centerRelY = index * rowHeightPx + rowHeightPx / 2f
                var bulgeX = 0f
                var pushY = 0f
                if (drag != null) {
                    val delta = centerRelY - drag
                    val weight = exp(-(delta * delta) / (2f * sigmaPx * sigmaPx))
                    if (animationsEnabled) {
                        bulgeX = inwardSign * (maxBulgePx * weight).coerceIn(0f, maxBulgePx)
                    }
                    pushY = sign(delta) * pushPx * weight
                }
                val x = centerX + bulgeX
                val y = contentTop + centerRelY + pushY
                val layout = letterLayouts[index]
                withTransform({
                    translate(left = x, top = y)
                }) {
                    drawText(
                        textLayoutResult = layout,
                        color = inactiveColor.copy(alpha = if (railActive) 1f else RailInactiveAlpha),
                        topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f),
                    )
                }
            }
            if (visualActiveIndex in letters.indices) {
                val activeYContent = circleYAnim.value
                var activeBulgeX = 0f
                if (drag != null && animationsEnabled) {
                    val delta = activeYContent - drag
                    val weight = exp(-(delta * delta) / (2f * sigmaPx * sigmaPx))
                    activeBulgeX = inwardSign * (maxBulgePx * weight).coerceIn(0f, maxBulgePx)
                }
                val activeX = centerX + activeBulgeX
                val activeY = contentTop + activeYContent
                val layout = letterLayouts[visualActiveIndex]
                drawCircle(
                    color = activeColor,
                    radius = circleBaseRadiusPx * animatedScale,
                    center = Offset(activeX, activeY),
                    style = Stroke(width = strokeWidthPx),
                )
                withTransform({
                    translate(left = activeX, top = activeY)
                    scale(scaleX = animatedScale, scaleY = animatedScale, pivot = Offset.Zero)
                }) {
                    drawText(
                        textLayoutResult = layout,
                        color = activeColor,
                        topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AlphabetRailPreviewContent(
    darkTheme: Boolean,
    activeLetter: String = "E",
    isActive: Boolean = false,
) {
    XypiTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 8.dp),
        ) {
            AlphabetRail(
                letters = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "K", "M", "S"),
                activeLetter = { activeLetter },
                onLetterSelected = {},
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(48.dp),
                isActive = isActive,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 120, heightDp = 320)
@Composable
private fun AlphabetRailPreviewLight() {
    AlphabetRailPreviewContent(darkTheme = false)
}

@Preview(showBackground = true, widthDp = 120, heightDp = 320)
@Composable
private fun AlphabetRailPreviewDark() {
    AlphabetRailPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, widthDp = 120, heightDp = 320, fontScale = 2f)
@Composable
private fun AlphabetRailPreviewLargeFont() {
    AlphabetRailPreviewContent(darkTheme = false)
}

@Preview(showBackground = true, widthDp = 120, heightDp = 320)
@Composable
private fun AlphabetRailPreviewActive() {
    AlphabetRailPreviewContent(darkTheme = false, activeLetter = "S", isActive = true)
}
