package com.pawsaver.app.auth.ui.screens.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.auth.resources.Res
import com.pawsaver.app.auth.resources.auth_create_account
import com.pawsaver.app.auth.resources.auth_email
import com.pawsaver.app.auth.resources.auth_first_name
import com.pawsaver.app.auth.resources.auth_last_name
import com.pawsaver.app.auth.resources.auth_password
import com.pawsaver.app.auth.resources.auth_password_mismatch
import com.pawsaver.app.auth.resources.auth_phone
import com.pawsaver.app.auth.resources.auth_signup_subtitle
import com.pawsaver.app.auth.resources.auth_signup_title
import com.pawsaver.app.auth.resources.auth_verify_password
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppPasswordInput
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun UserSignUpScreen(viewState: UserSignUpViewModel.ViewState) {
    AppScaffold(
        title = stringResource(Res.string.auth_signup_title),
        onNavigateBack = { viewState.onAction(UserSignUpViewModel.Action.NavigateBack) }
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                Text(
                    text = stringResource(Res.string.auth_signup_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppTextInput(
                    value = viewState.firstName,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdateFirstName(it)) },
                    label = stringResource(Res.string.auth_first_name),
                    errorMessage = viewState.firstNameError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.lastName,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdateLastName(it)) },
                    label = stringResource(Res.string.auth_last_name),
                    errorMessage = viewState.lastNameError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.email,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdateEmail(it)) },
                    label = stringResource(Res.string.auth_email),
                    errorMessage = viewState.emailError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.phone,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdatePhone(it)) },
                    label = stringResource(Res.string.auth_phone),
                    errorMessage = viewState.phoneError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
                )
                AppPasswordInput(
                    value = viewState.password,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdatePassword(it)) },
                    label = stringResource(Res.string.auth_password),
                    passwordVisible = viewState.passwordVisible,
                    onToggleVisibility = {
                        viewState.onAction(UserSignUpViewModel.Action.TogglePasswordVisibility)
                    },
                    errorMessage = viewState.passwordError,
                    imeAction = ImeAction.Next
                )
                AppPasswordInput(
                    value = viewState.confirmPassword,
                    onValueChange = { viewState.onAction(UserSignUpViewModel.Action.UpdateConfirmPassword(it)) },
                    label = stringResource(Res.string.auth_verify_password),
                    passwordVisible = viewState.confirmPasswordVisible,
                    onToggleVisibility = {
                        viewState.onAction(UserSignUpViewModel.Action.ToggleConfirmPasswordVisibility)
                    },
                    errorMessage = if (viewState.passwordMismatch) {
                        stringResource(Res.string.auth_password_mismatch)
                    } else {
                        null
                    },
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = { if (viewState.canSubmit) viewState.onAction(UserSignUpViewModel.Action.Submit) }
                    )
                )
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                AppButton(
                    text = stringResource(Res.string.auth_create_account),
                    onClick = { viewState.onAction(UserSignUpViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
            }
        }
    }
}

@Preview
@Composable
private fun UserSignUpPreview() {
    ScreenPreview { UserSignUpScreen(viewState = UserSignUpViewModel.ViewState()) }
}
