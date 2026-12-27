package com.pawsaver.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.theme.button
import com.pawsaver.app.ui.utils.ComponentPreview

private const val DISABLED_BORDER_ALPHA = 0.4f

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fullWidth: Boolean = true,
    shape: Shape = MaterialTheme.shapes.button,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val sizedModifier = if (fullWidth) {
        modifier.fillMaxWidth().height(AppLayout.ButtonHeight)
    } else {
        modifier.height(AppLayout.ButtonHeight)
    }
    Button(
        onClick = onClick,
        modifier = sizedModifier,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        ButtonContent(text = text, icon = icon, isLoading = isLoading, tint = contentColor)
    }
}

@Composable
fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fullWidth: Boolean = true,
    shape: Shape = MaterialTheme.shapes.button,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color = MaterialTheme.colorScheme.outline
) {
    val sizedModifier = if (fullWidth) {
        modifier.fillMaxWidth().height(AppLayout.ButtonHeight)
    } else {
        modifier.height(AppLayout.ButtonHeight)
    }
    OutlinedButton(
        onClick = onClick,
        modifier = sizedModifier,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        border = BorderStroke(
            AppLayout.HairlineBorder,
            if (enabled) borderColor else borderColor.copy(alpha = DISABLED_BORDER_ALPHA)
        )
    ) {
        ButtonContent(text = text, icon = icon, isLoading = isLoading, tint = contentColor)
    }
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.primary
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = contentColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

@Composable
private fun ButtonContent(text: String, icon: ImageVector?, isLoading: Boolean, tint: Color) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(AppIconSize.md),
            color = tint,
            strokeWidth = AppLayout.ProgressStroke
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                androidx.compose.material3.Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(AppIconSize.sm)
                )
                Spacer(modifier = Modifier.width(AppSpacing.sm))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

@Preview
@Composable
private fun AppButtonPreview() {
    ComponentPreview {
        AppButton(text = "Adopt Luna", onClick = {})
    }
}

@Preview
@Composable
private fun AppOutlinedButtonPreview() {
    ComponentPreview {
        AppOutlinedButton(text = "Create account", onClick = {})
    }
}
