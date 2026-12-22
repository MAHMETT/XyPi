package id.xypi.ui.drawer

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AlphabetRailSide { Left, Right }

private val InwardShift = 8.dp
private val RailRowHeight = 20.dp
private val RailTouchPadding = 24.dp
private val RailPopupShift = 48.dp
private val RailInactiveAlpha = 0.45f

// Indeks huruf dari posisi Y: tiap huruf memiliki pita setinggi totalHeight / letterCount.
internal fun railLetterIndexForOffset(offsetY: Float, totalHeight: Float, letterCount: Int): Int {
    if (letterCount <= 0 || totalHeight <= 0f) return -1
    return (offsetY / totalHeight * letterCount).toInt().coerceIn(0, letterCount - 1)
}

@Composable
fun AlphabetRail(
    letters: List<String>,
    activeLetter: String?,
    onLetterSelected: (String) -> Unit,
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
    val waveSpec: AnimationSpec<Float> =
        if (animationsEnabled) spring(dampingRatio = Spring.DampingRatioNoBouncy) else snap()

    var dragIndex by remember { mutableStateOf<Int?>(null) }
    val activeIndex = dragIndex ?: letters.indexOf(activeLetter)
    val activeLetterText = letters.getOrNull(activeIndex).orEmpty()
    val railActive = dragIndex != null || isActive
    val highlightedIndex = if (railActive) activeIndex else -1
    val haptic = LocalHapticFeedback.current
    val latestOnSelected by rememberUpdatedState(onLetterSelected)
    val latestHaptic by rememberUpdatedState(haptic)
    val description = stringResource(R.string.rail_slider_description)
    val density = LocalDensity.current
    val maxShiftPx = with(density) { InwardShift.toPx() }
    val inward = if (side == AlphabetRailSide.Right) -1f else 1f
    val rowHeightPx = with(density) { RailRowHeight.toPx() }
    val topPaddingPx = with(density) { RailTouchPadding.toPx() }
    val contentHeightPx = rowHeightPx * letters.size
    val popupShiftPx = with(density) { RailPopupShift.toPx() }
    val draggingIndex = dragIndex
    val popupOffsetY by animateFloatAsState(
        targetValue = when {
            draggingIndex != null -> (draggingIndex - (letters.size - 1) / 2f) * rowHeightPx
            activeIndex >= 0 -> (activeIndex - (letters.size - 1) / 2f) * rowHeightPx
            else -> 0f
        },
        animationSpec = waveSpec,
        label = "railPopupOffset",
    )

    Box(
        modifier = modifier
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
                    if (index >= 0) latestOnSelected(letters[index])
                }
            }
            .pointerInput(letters, contentHeightPx, topPaddingPx) {
                var lastIndex = -1
                fun select(y: Float) {
                    val index = railLetterIndexForOffset(
                        y - topPaddingPx,
                        contentHeightPx,
                        letters.size,
                    )
                    if (index < 0 || index == lastIndex) return
                    lastIndex = index
                    dragIndex = index
                    latestHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnSelected(letters[index])
                }
                detectDragGestures(
                    onDragStart = { position ->
                        lastIndex = -1
                        select(position.y)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        select(change.position.y)
                    },
                    onDragEnd = { dragIndex = null },
                    onDragCancel = { dragIndex = null },
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = RailTouchPadding),
        ) {
            letters.forEachIndexed { index, letter ->
                val distance = abs(index - highlightedIndex)
                val targetScale = when {
                    highlightedIndex < 0 -> 1f
                    distance == 0 -> 1.6f
                    distance == 1 -> 1.3f
                    distance == 2 -> 1.15f
                    else -> 1f
                }
                val targetShift = inward * maxShiftPx * (targetScale - 1f)
                val scale by animateFloatAsState(targetScale, waveSpec, label = "railScale")
                val shift by animateFloatAsState(targetShift, waveSpec, label = "railShift")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RailRowHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (index == highlightedIndex) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (railActive) 1f else RailInactiveAlpha,
                            )
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.graphicsLayer {
                            translationX = shift
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin.Center
                        },
                    )
                }
            }
        }
        if (draggingIndex != null) {
            letters.getOrNull(draggingIndex)?.let { popupLetter ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationX = inward * popupShiftPx
                            translationY = popupOffsetY
                        },
                ) {
                    Text(
                        text = popupLetter,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun AlphabetRailPreviewContent(darkTheme: Boolean, isActive: Boolean = false) {
    XypiTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 8.dp),
        ) {
            AlphabetRail(
                letters = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "K", "M"),
                activeLetter = "E",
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
    AlphabetRailPreviewContent(darkTheme = false, isActive = true)
}
