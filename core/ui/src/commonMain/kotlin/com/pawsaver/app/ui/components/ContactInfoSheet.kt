package com.pawsaver.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pawsaver.app.data.model.ContactInfo
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_contact_address
import com.pawsaver.app.ui.resources.core_contact_call_hint
import com.pawsaver.app.ui.resources.core_contact_email
import com.pawsaver.app.ui.resources.core_contact_email_hint
import com.pawsaver.app.ui.resources.core_contact_name
import com.pawsaver.app.ui.resources.core_contact_phone
import com.pawsaver.app.ui.resources.core_contact_website
import com.pawsaver.app.ui.resources.core_contact_website_hint
import com.pawsaver.app.ui.resources.core_shelter_badge
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInfoBottomSheet(title: String, contact: ContactInfo, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.xxl)
                .padding(bottom = AppSpacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                modifier = Modifier.padding(bottom = AppSpacing.sm)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (contact.isShelter) {
                    AppStatusBadge(label = stringResource(Res.string.core_shelter_badge))
                }
            }
            ContactRow(
                icon = Icons.Rounded.Person,
                text = stringResource(Res.string.core_contact_name, contact.fullName)
            )
            ContactRow(
                icon = Icons.Rounded.Email,
                text = stringResource(Res.string.core_contact_email, contact.email),
                actionHint = stringResource(Res.string.core_contact_email_hint),
                onClick = { openUriSafely(uriHandler, "mailto:${contact.email.trim()}") }
            )
            if (contact.phone.isNotBlank()) {
                val dialable = contact.phone.filter { it.isDigit() || it == '+' }
                ContactRow(
                    icon = Icons.Rounded.Call,
                    text = stringResource(Res.string.core_contact_phone, contact.phone),
                    actionHint = stringResource(Res.string.core_contact_call_hint),
                    onClick = { openUriSafely(uriHandler, "tel:$dialable") }
                )
            }
            contact.address?.takeIf { it.isNotBlank() }?.let { address ->
                ContactRow(
                    icon = Icons.Rounded.LocationOn,
                    text = stringResource(Res.string.core_contact_address, address)
                )
            }
            contact.website?.takeIf { it.isNotBlank() }?.let { website ->
                val normalized = if (website.startsWith("http://") || website.startsWith("https://")) {
                    website
                } else {
                    "https://$website"
                }
                ContactRow(
                    icon = Icons.Rounded.Language,
                    text = stringResource(Res.string.core_contact_website, website),
                    actionHint = stringResource(Res.string.core_contact_website_hint),
                    onClick = { openUriSafely(uriHandler, normalized) }
                )
            }
            Spacer(modifier = Modifier.height(AppSpacing.sm))
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, text: String, actionHint: String? = null, onClick: (() -> Unit)? = null) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = AppLayout.ButtonHeight)
        .clip(MaterialTheme.shapes.medium)
        .then(
            if (onClick != null) {
                Modifier
                    .clickable(role = Role.Button, onClick = onClick)
                    .semantics {
                        if (actionHint != null) {
                            contentDescription = "$actionHint: $text"
                        }
                    }
            } else {
                Modifier
            }
        )
        .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.sm)
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = actionHint,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(AppIconSize.sm)
            )
        }
    }
}

private fun openUriSafely(uriHandler: UriHandler, uri: String) {
    try {
        uriHandler.openUri(uri)
    } catch (_: IllegalArgumentException) {
        return
    } catch (_: UnsupportedOperationException) {
        return
    }
}
