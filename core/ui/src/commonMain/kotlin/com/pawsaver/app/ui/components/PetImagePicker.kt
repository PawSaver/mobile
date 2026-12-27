package com.pawsaver.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_add_image
import com.pawsaver.app.ui.resources.core_attach_image
import com.pawsaver.app.ui.resources.core_remove_image
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.theme.media
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.stringResource

private const val REMOVE_BUTTON_SCRIM_ALPHA = 0.6f

@Composable
fun PetImagePicker(
    image: PlatformFile?,
    onAddImage: () -> Unit,
    onRemoveImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AppLayout.HeroImageHeight)
            .clip(MaterialTheme.shapes.media)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (image != null) {
            AsyncImage(
                model = image,
                contentDescription = stringResource(Res.string.core_attach_image),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onRemoveImage,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(AppSpacing.sm)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = REMOVE_BUTTON_SCRIM_ALPHA))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(Res.string.core_remove_image),
                    tint = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.media)
                    .border(
                        width = AppLayout.HairlineBorder,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = MaterialTheme.shapes.media
                    )
                    .clickable(onClick = onAddImage),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = stringResource(Res.string.core_add_image),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSize.xl)
                    )
                    Text(
                        text = stringResource(Res.string.core_attach_image),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
