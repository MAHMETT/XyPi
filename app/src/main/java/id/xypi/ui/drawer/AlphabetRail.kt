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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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

private val InwardShift = 12.dp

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

    val activeIndex = letters.indexOf(activeLetter)
    val haptic = LocalHapticFeedback.current
    val latestOnSelected by rememberUpdatedState(onLetterSelected)
    val latestHaptic by rememberUpdatedState(haptic)
    val description = stringResource(R.string.rail_slider_description)
    val maxShiftPx = with(LocalDensity.current) { InwardShift.toPx() }
    val inward = if (side == AlphabetRailSide.Right) -1f else 1f

    BoxWithConstraints(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                // Compose versi ini belum punya Role.Slider; rangeInfo + setProgress membuat TalkBack membacanya sebagai SeekBar/penggeser.
                contentDescription = description
                stateDescription = activeLetter.orEmpty()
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
            .pointerInput(letters) {
                detectTapGestures { position ->
                    val index = railLetterIndexForOffset(position.y, size.height.toFloat(), letters.size)
                    if (index >= 0) latestOnSelected(letters[index])
                }
            }
            .pointerInput(letters) {
                var lastIndex = -1
                fun select(y: Float) {
                    val index = railLetterIndexForOffset(y, size.height.toFloat(), letters.size)
                    if (index < 0 || index == lastIndex) return
                    lastIndex = index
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
                )
            },
    ) {
        // Huruf diletakkan di tengah pita setinggi rail / jumlah huruf, sama dengan pembagian railLetterIndexForOffset.
        val bandHeight = maxHeight / letters.size
        letters.forEachIndexed { index, letter ->
            val distance = abs(index - activeIndex)
            val targetScale = when {
                activeIndex < 0 -> 1f
                distance == 0 -> 2f
                distance == 1 -> 1.5f
                distance == 2 -> 1.25f
                else -> 1f
            }
            val targetShift = inward * maxShiftPx * (targetScale - 1f)
            val scale by animateFloatAsState(targetScale, waveSpec, label = "railScale")
            val shift by animateFloatAsState(targetShift, waveSpec, label = "railShift")
            Box(
                modifier = Modifier
                    .offset(y = bandHeight * index)
                    .fillMaxWidth()
                    .height(bandHeight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == activeIndex) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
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
}

@Composable
private fun AlphabetRailPreviewContent(darkTheme: Boolean) {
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
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
                    .width(40.dp),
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
