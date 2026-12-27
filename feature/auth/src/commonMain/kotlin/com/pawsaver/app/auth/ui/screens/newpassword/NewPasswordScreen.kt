package com.pawsaver.app.auth.ui.screens.newpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pawsaver.app.auth.resources.Res
import com.pawsaver.app.auth.resources.auth_new_password_subtitle
import com.pawsaver.app.auth.resources.auth_new_password_title
import com.pawsaver.app.auth.resources.auth_password
import com.pawsaver.app.auth.resources.auth_password_mismatch
import com.pawsaver.app.auth.resources.auth_save_password
import com.pawsaver.app.auth.resources.auth_verify_password
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppPasswordInput
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NewPasswordScreen(encodedPk: String, resetToken: String, viewState: NewPasswordViewModel.ViewState) {
    LaunchedEffect(encodedPk, resetToken) {
        viewState.onAction(NewPasswordViewModel.Action.SetArgs(encodedPk, resetToken))
    }

    AppScaffold(
        title = stringResource(Res.string.auth_new_password_title),
        onNavigateBack = { viewState.onAction(NewPasswordViewModel.Action.NavigateBack) }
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
                    text = stringResource(Res.string.auth_new_password_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppPasswordInput(
                    value = viewState.password,
                    onValueChange = { viewState.onAction(NewPasswordViewModel.Action.UpdatePassword(it)) },
                    label = stringResource(Res.string.auth_password),
                    passwordVisible = viewState.passwordVisible,
                    onToggleVisibility = {
                        viewState.onAction(NewPasswordViewModel.Action.TogglePasswordVisibility)
                    }
                )
                AppPasswordInput(
                    value = viewState.confirmPassword,
                    onValueChange = { viewState.onAction(NewPasswordViewModel.Action.UpdateConfirmPassword(it)) },
                    label = stringResource(Res.string.auth_verify_password),
                    passwordVisible = viewState.passwordVisible,
                    onToggleVisibility = {
                        viewState.onAction(NewPasswordViewModel.Action.TogglePasswordVisibility)
                    },
                    errorMessage = if (viewState.passwordMismatch) {
                        stringResource(Res.string.auth_password_mismatch)
                    } else {
                        null
                    }
                )
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                AppButton(
                    text = stringResource(Res.string.auth_save_password),
                    onClick = { viewState.onAction(NewPasswordViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
            }
        }
    }
}
