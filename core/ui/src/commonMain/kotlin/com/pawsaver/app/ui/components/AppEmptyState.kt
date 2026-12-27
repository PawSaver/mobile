package com.pawsaver.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ComponentPreview

@Composable
fun AppEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.xxl, vertical = AppSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(AppIconSize.emptyEmblem)
                .clip(CircleShape)
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(AppIconSize.lg)
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.xl))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AppSpacing.sm))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = AppLayout.MaxFormWidth)
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(AppSpacing.xxl))
            AppButton(
                text = actionLabel,
                onClick = onAction,
                fullWidth = false
            )
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(AppSpacing.sm))
            AppTextButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction
            )
        }
    }
}

@Preview
@Composable
private fun AppEmptyStateLightPreview() {
    ComponentPreview {
        AppEmptyState(
            icon = Icons.Rounded.Pets,
            title = "No matching pets",
            description = "Adjust your search or clear active filters to see more companions.",
            actionLabel = "Clear filters",
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun AppEmptyStateDarkPreview() {
    ComponentPreview(darkTheme = true) {
        AppEmptyState(
            icon = Icons.Rounded.Pets,
            title = "No matching pets",
            description = "Adjust your search or clear active filters to see more companions.",
            actionLabel = "Clear filters",
            onAction = {}
        )
    }
}
