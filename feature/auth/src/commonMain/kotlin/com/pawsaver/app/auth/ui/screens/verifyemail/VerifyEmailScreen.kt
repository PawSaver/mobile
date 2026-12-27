package com.pawsaver.app.auth.ui.screens.verifyemail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.pawsaver.app.auth.resources.Res
import com.pawsaver.app.auth.resources.auth_code
import com.pawsaver.app.auth.resources.auth_verify_email_action
import com.pawsaver.app.auth.resources.auth_verify_email_heading
import com.pawsaver.app.auth.resources.auth_verify_email_subtitle
import com.pawsaver.app.auth.resources.auth_verify_email_title
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VerifyEmailScreen(email: String, viewState: VerifyEmailViewModel.ViewState) {
    LaunchedEffect(email) {
        viewState.onAction(VerifyEmailViewModel.Action.SetEmail(email))
    }

    AppScaffold(
        title = stringResource(Res.string.auth_verify_email_title),
        onNavigateBack = { viewState.onAction(VerifyEmailViewModel.Action.NavigateBack) }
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
                    text = stringResource(Res.string.auth_verify_email_heading),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(Res.string.auth_verify_email_subtitle, email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppTextInput(
                    value = viewState.code,
                    onValueChange = { viewState.onAction(VerifyEmailViewModel.Action.UpdateCode(it)) },
                    label = stringResource(Res.string.auth_code),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                AppButton(
                    text = stringResource(Res.string.auth_verify_email_action),
                    onClick = { viewState.onAction(VerifyEmailViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
            }
        }
    }
}
