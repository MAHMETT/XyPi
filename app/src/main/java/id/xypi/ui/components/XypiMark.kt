package id.xypi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme
import id.xypi.ui.theme.XypiWordmarkStyle

// Mark XyPi: dua busur cermin dalam viewport 108 di atas tile ink.
// Busur digambar di Canvas karena warnanya harus ikut token tema (putih di terang, hitam di gelap).
@Composable
fun XypiMark(modifier: Modifier = Modifier, tileSize: Dp = 96.dp) {
    val arcColor = MaterialTheme.colorScheme.inverseOnSurface
    Box(
        modifier = modifier
            .size(tileSize)
            .clip(XypiShapes.markTile)
            .background(MaterialTheme.colorScheme.inverseSurface),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.width / 108f
            val stroke = Stroke(width = 6f * s, cap = StrokeCap.Round)
            // Referensi: M30 30C54 42 54 66 30 78 dan cerminnya M78 30C54 42 54 66 78 78.
            drawPath(
                Path().apply {
                    moveTo(30f * s, 30f * s)
                    cubicTo(54f * s, 42f * s, 54f * s, 66f * s, 30f * s, 78f * s)
                },
                color = arcColor,
                style = stroke,
            )
            drawPath(
                Path().apply {
                    moveTo(78f * s, 30f * s)
                    cubicTo(54f * s, 42f * s, 54f * s, 66f * s, 78f * s, 78f * s)
                },
                color = arcColor,
                style = stroke,
            )
        }
    }
}

@Composable
fun XypiWordmark(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.app_wordmark),
        style = XypiWordmarkStyle,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier,
    )
}

@Composable
private fun XypiMarkPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            XypiMark(tileSize = 96.dp)
            Spacer(Modifier.height(Space.sm))
            XypiWordmark()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun XypiMarkPreviewLight() {
    XypiMarkPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun XypiMarkPreviewDark() {
    XypiMarkPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun XypiMarkPreviewLargeFont() {
    XypiMarkPreviewContent(darkTheme = false)
}
