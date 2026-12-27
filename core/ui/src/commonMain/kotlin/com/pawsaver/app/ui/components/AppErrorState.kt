package com.pawsaver.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_error_title
import com.pawsaver.app.ui.resources.core_retry
import com.pawsaver.app.ui.utils.ComponentPreview
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.core_error_title)
) {
    AppEmptyState(
        icon = Icons.Rounded.WifiOff,
        title = title,
        description = message,
        modifier = modifier,
        iconContainerColor = MaterialTheme.colorScheme.errorContainer,
        iconTint = MaterialTheme.colorScheme.onErrorContainer,
        actionLabel = stringResource(Res.string.core_retry),
        onAction = onRetry
    )
}

@Preview
@Composable
private fun AppErrorStatePreview() {
    ComponentPreview {
        AppErrorState(
            message = "Could not reach the PawSaver server. Check your connection and try again.",
            onRetry = {}
        )
    }
}
