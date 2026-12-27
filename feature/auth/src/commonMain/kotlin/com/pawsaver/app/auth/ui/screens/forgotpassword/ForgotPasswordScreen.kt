package com.pawsaver.app.auth.ui.screens.forgotpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.pawsaver.app.auth.resources.Res
import com.pawsaver.app.auth.resources.auth_email
import com.pawsaver.app.auth.resources.auth_forgot_subtitle
import com.pawsaver.app.auth.resources.auth_forgot_title
import com.pawsaver.app.auth.resources.auth_get_reset_code
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ForgotPasswordScreen(viewState: ForgotPasswordViewModel.ViewState) {
    AppScaffold(
        title = stringResource(Res.string.auth_forgot_title),
        onNavigateBack = { viewState.onAction(ForgotPasswordViewModel.Action.NavigateBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = AppLayout.MaxFormWidth)
                    .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                Text(
                    text = stringResource(Res.string.auth_forgot_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppTextInput(
                    value = viewState.email,
                    onValueChange = { viewState.onAction(ForgotPasswordViewModel.Action.UpdateEmail(it)) },
                    label = stringResource(Res.string.auth_email),
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (viewState.canSubmit) viewState.onAction(ForgotPasswordViewModel.Action.Submit) }
                    )
                )
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                AppButton(
                    text = stringResource(Res.string.auth_get_reset_code),
                    onClick = { viewState.onAction(ForgotPasswordViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
            }
        }
    }
}
