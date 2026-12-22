package id.xypi.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val IndonesianLocale = Locale.forLanguageTag("id-ID")
private val DateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM", IndonesianLocale)
private val SwipeUpThreshold = 120.dp

internal fun formatClockId(hour: Int, minute: Int): String =
    "${hour.toString().padStart(2, '0')}.${minute.toString().padStart(2, '0')}"

@Composable
fun HomeScreen(
    favorites: List<AppEntry>,
    customLabels: Map<String, String>,
    onFavoriteClick: (AppEntry) -> Unit,
    onFavoriteLongPress: (AppEntry) -> Unit,
    onSwipeUp: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val currentOnSwipeUp by rememberUpdatedState(onSwipeUp)

    LaunchedEffect(Unit) {
        while (true) {
            delay(20_000L)
            now = LocalDateTime.now()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            // Pengamat saja: tidak consume agar verticalScroll tetap menerima gerakan.
            .pointerInput(Unit) {
                val threshold = SwipeUpThreshold.toPx()
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (down.position.y - change.position.y >= threshold) {
                                    currentOnSwipeUp()
                                }
                                break
                            }
                        }
                    }
                }
            }
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 64.dp, end = 32.dp, bottom = 32.dp),
    ) {
        Text(
            text = formatClockId(now.hour, now.minute),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = now.format(DateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(64.dp))
        if (favorites.isEmpty()) {
            Text(
                text = stringResource(R.string.home_favorites_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            favorites.forEach { entry ->
                FavoriteRow(
                    label = AppListLogic.displayLabel(entry, customLabels),
                    onClick = { onFavoriteClick(entry) },
                    onLongClick = { onFavoriteLongPress(entry) },
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        TextButton(
            onClick = onOpenSettings,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteRow(
    label: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewFavorites = listOf(
    previewEntry("WhatsApp"),
    previewEntry("Kamera"),
    previewEntry("Catatan"),
)

private val PreviewCustomLabels = mapOf(
    PreviewFavorites[1].identityKey() to "Kamera depan",
)

@Composable
private fun HomePreviewContent(favorites: List<AppEntry>) {
    HomeScreen(
        favorites = favorites,
        customLabels = PreviewCustomLabels,
        onFavoriteClick = {},
        onFavoriteLongPress = {},
        onSwipeUp = {},
        onOpenSettings = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    XypiTheme(darkTheme = false) {
        HomePreviewContent(PreviewFavorites)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreviewDark() {
    XypiTheme(darkTheme = true) {
        HomePreviewContent(PreviewFavorites)
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun HomeScreenPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        HomePreviewContent(PreviewFavorites)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreviewEmpty() {
    XypiTheme(darkTheme = false) {
        HomePreviewContent(emptyList())
    }
}
