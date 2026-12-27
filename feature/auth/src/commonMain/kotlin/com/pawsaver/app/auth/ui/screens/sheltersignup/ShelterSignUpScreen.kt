package com.pawsaver.app.auth.ui.screens.sheltersignup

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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Phone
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
import com.pawsaver.app.auth.resources.auth_password
import com.pawsaver.app.auth.resources.auth_phone
import com.pawsaver.app.auth.resources.auth_register_shelter
import com.pawsaver.app.auth.resources.auth_shelter_name
import com.pawsaver.app.auth.resources.auth_shelter_reg_number
import com.pawsaver.app.auth.resources.auth_shelter_subtitle
import com.pawsaver.app.auth.resources.auth_shelter_title
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppPasswordInput
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ShelterSignUpScreen(viewState: ShelterSignUpViewModel.ViewState) {
    AppScaffold(
        title = stringResource(Res.string.auth_shelter_title),
        onNavigateBack = { viewState.onAction(ShelterSignUpViewModel.Action.NavigateBack) }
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
                    text = stringResource(Res.string.auth_shelter_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppTextInput(
                    value = viewState.name,
                    onValueChange = { viewState.onAction(ShelterSignUpViewModel.Action.UpdateName(it)) },
                    label = stringResource(Res.string.auth_shelter_name),
                    errorMessage = viewState.nameError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.HomeWork, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.registrationNumber,
                    onValueChange = { viewState.onAction(ShelterSignUpViewModel.Action.UpdateRegNumber(it)) },
                    label = stringResource(Res.string.auth_shelter_reg_number),
                    errorMessage = viewState.regError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Badge, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.email,
                    onValueChange = { viewState.onAction(ShelterSignUpViewModel.Action.UpdateEmail(it)) },
                    label = stringResource(Res.string.auth_email),
                    errorMessage = viewState.emailError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )
                AppTextInput(
                    value = viewState.phone,
                    onValueChange = { viewState.onAction(ShelterSignUpViewModel.Action.UpdatePhone(it)) },
                    label = stringResource(Res.string.auth_phone),
                    errorMessage = viewState.phoneError,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
                )
                AppPasswordInput(
                    value = viewState.password,
                    onValueChange = { viewState.onAction(ShelterSignUpViewModel.Action.UpdatePassword(it)) },
                    label = stringResource(Res.string.auth_password),
                    passwordVisible = viewState.passwordVisible,
                    onToggleVisibility = {
                        viewState.onAction(ShelterSignUpViewModel.Action.TogglePasswordVisibility)
                    },
                    errorMessage = viewState.passwordError,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = { if (viewState.canSubmit) viewState.onAction(ShelterSignUpViewModel.Action.Submit) }
                    )
                )
                Spacer(modifier = Modifier.height(AppSpacing.sm))
                AppButton(
                    text = stringResource(Res.string.auth_register_shelter),
                    onClick = { viewState.onAction(ShelterSignUpViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
            }
        }
    }
}
