package id.xypi.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import id.xypi.R

@Composable
fun PartialAppsBanner(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StateMessage(
        text = stringResource(R.string.common_partial_apps_warning),
        actionLabel = stringResource(R.string.common_retry),
        onAction = onRetry,
        modifier = modifier,
    )
}
