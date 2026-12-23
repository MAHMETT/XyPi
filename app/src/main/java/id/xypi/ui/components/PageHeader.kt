package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun PageHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Sizes.touch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(Sizes.touch),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.onboarding_back),
                    tint = Link,
                    modifier = Modifier.size(Sizes.icon),
                )
            }
        } else {
            Spacer(Modifier.size(Sizes.touch))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Space.xs)
                .semantics { heading() },
        )
        Spacer(Modifier.size(Sizes.touch))
    }
}

@Composable
private fun PageHeaderPreviewContent(
    title: String,
    onBack: (() -> Unit)?,
) {
    XypiTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            PageHeader(
                title = title,
                onBack = onBack,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun PageHeaderPreviewBack() {
    PageHeaderPreviewContent(title = "Batas aplikasi", onBack = {})
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun PageHeaderPreviewNoBack() {
    PageHeaderPreviewContent(title = "Jadikan xypi launcher default", onBack = null)
}

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun PageHeaderPreviewLongTitle() {
    PageHeaderPreviewContent(title = "Aplikasi tersembunyi", onBack = {})
}

@Preview(showBackground = true, widthDp = 320, fontScale = 2f)
@Composable
private fun PageHeaderPreviewLargeFont() {
    PageHeaderPreviewContent(title = "Aplikasi tersembunyi", onBack = {})
}
