package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_cancel
import com.pawsaver.app.ui.resources.core_ok
import com.pawsaver.app.ui.resources.core_retry
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppDialog(
    content: @Composable () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    confirmText: String? = stringResource(Res.string.core_ok),
    dismissText: String? = stringResource(Res.string.core_cancel)
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = title?.let { dialogTitle ->
            {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = content,
        confirmButton = {
            if (confirmText != null) {
                AppButton(
                    text = confirmText,
                    onClick = onConfirm,
                    fullWidth = false
                )
            }
        },
        dismissButton = dismissText?.let { cancelLabel ->
            {
                AppTextButton(
                    text = cancelLabel,
                    onClick = onDismiss
                )
            }
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun AppInfoDialog(text: String, onDismiss: () -> Unit, buttonText: String = stringResource(Res.string.core_ok)) {
    AppDialog(
        content = {
            Text(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        },
        onConfirm = onDismiss,
        onDismiss = onDismiss,
        confirmText = buttonText,
        dismissText = null
    )
}

@Composable
fun AppErrorDialog(
    text: String,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
    retryText: String = stringResource(Res.string.core_retry),
    dismissText: String = stringResource(Res.string.core_cancel),
    okText: String = stringResource(Res.string.core_ok)
) {
    AppDialog(
        content = {
            Text(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        },
        onConfirm = onRetry ?: onDismiss,
        onDismiss = onDismiss,
        confirmText = if (onRetry != null) retryText else okText,
        dismissText = if (onRetry != null) dismissText else null
    )
}

@Preview
@Composable
private fun AppErrorDialogPreview() {
    ScreenPreview {
        AppErrorDialog(
            text = "Could not reach the PawSaver server. Check your connection.",
            onDismiss = {},
            onRetry = {}
        )
    }
}
