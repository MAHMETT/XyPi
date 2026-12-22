package id.xypi.ui.drawer

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.zIndex
import id.xypi.R
import id.xypi.ui.theme.XypiTheme
import kotlin.math.exp
import kotlin.math.roundToInt

enum class AlphabetRailSide { Left, Right }

private val RailRowHeight = 20.dp
private val RailTouchPadding = 24.dp
private val RailInactiveAlpha = 0.45f
private val RailCircleSize = 36.dp
private val RailActiveScale = 1.3f
private val RailMaxBulge = 44.dp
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

    var dragY by remember { mutableStateOf<Float?>(null) }
    var dragIndex by remember { mutableStateOf<Int?>(null) }
    val activeIndex = dragIndex ?: letters.indexOf(activeLetter)
    val activeLetterText = letters.getOrNull(activeIndex).orEmpty()
    val railActive = dragIndex != null || isActive
    val haptic = LocalHapticFeedback.current
    val latestOnSelected by rememberUpdatedState(onLetterSelected)
    val latestHaptic by rememberUpdatedState(haptic)
    val description = stringResource(R.string.rail_slider_description)
    val density = LocalDensity.current
    val rowHeightPx = with(density) { RailRowHeight.toPx() }
    val topPaddingPx = with(density) { RailTouchPadding.toPx() }
    val contentHeightPx = rowHeightPx * letters.size
    val maxBulgePx = with(density) { RailMaxBulge.toPx() }
    val sigmaPx = rowHeightPx * RailWaveSigmaRows
    val inwardSign = if (side == AlphabetRailSide.Right) -1f else 1f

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
                    val offsetY = y - topPaddingPx
                    val index = railLetterIndexForOffset(offsetY, contentHeightPx, letters.size)
                    if (index < 0) return
                    dragY = offsetY
                    if (index == lastIndex) return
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
                    onDragEnd = {
                        dragY = null
                        dragIndex = null
                    },
                    onDragCancel = {
                        dragY = null
                        dragIndex = null
                    },
                )
            }
            .padding(
                start = if (side == AlphabetRailSide.Left) RailEdgeInset else 0.dp,
                end = if (side == AlphabetRailSide.Right) RailEdgeInset else 0.dp,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = RailTouchPadding),
        ) {
            letters.forEachIndexed { index, letter ->
                val isActiveLetter = railActive && index == activeIndex
                val centerY = index * rowHeightPx + rowHeightPx / 2f
                val letterScale = if (isActiveLetter) RailActiveScale else 1f
                val bulge = if (dragY != null && animationsEnabled) {
                    val delta = centerY - dragY!!
                    val distance = (maxBulgePx * exp(-(delta * delta) / (2f * sigmaPx * sigmaPx)))
                        .coerceIn(0f, maxBulgePx)
                    inwardSign * distance
                } else {
                    0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RailRowHeight)
                        .zIndex(if (isActiveLetter) 1f else 0f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = bulge
                                scaleX = letterScale
                                scaleY = letterScale
                                transformOrigin = TransformOrigin.Center
                            }
                            .requiredSize(RailCircleSize)
                            .then(
                                if (isActiveLetter) {
                                    Modifier.border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        shape = CircleShape,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActiveLetter) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = if (railActive) 1f else RailInactiveAlpha,
                                )
                            },
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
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
                activeLetter = activeLetter,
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
