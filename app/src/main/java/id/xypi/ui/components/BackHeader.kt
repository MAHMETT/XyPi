package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun BackHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(Sizes.touch),
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = stringResource(R.string.limit_back),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(Sizes.icon),
            )
        }
        Spacer(Modifier.width(Space.xs))
        SectionTitle(title)
    }
}

@Composable
private fun BackHeaderPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            BackHeader(title = "Pengaturan", onBack = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BackHeaderPreviewLight() {
    BackHeaderPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun BackHeaderPreviewDark() {
    BackHeaderPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun BackHeaderPreviewLargeFont() {
    BackHeaderPreviewContent(darkTheme = false)
}
