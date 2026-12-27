package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_loading
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ComponentPreview
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppBlockingLoader(text: String = stringResource(Res.string.core_loading), onDismissRequest: () -> Unit = {}) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(AppSpacing.xxl)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(AppIconSize.md),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = AppLayout.ProgressStroke
                )
                Spacer(modifier = Modifier.width(AppSpacing.lg))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun AppCircularLoader(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = color,
            strokeWidth = AppLayout.ProgressStroke
        )
    }
}

@Preview
@Composable
private fun AppBlockingLoaderPreview() {
    ComponentPreview {
        AppBlockingLoader(text = "Loading...")
    }
}
