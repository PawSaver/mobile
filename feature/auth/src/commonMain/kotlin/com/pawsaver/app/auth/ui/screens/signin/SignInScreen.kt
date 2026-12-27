package com.pawsaver.app.auth.ui.screens.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.auth.resources.Res
import com.pawsaver.app.auth.resources.auth_continue_guest
import com.pawsaver.app.auth.resources.auth_create_account
import com.pawsaver.app.auth.resources.auth_email
import com.pawsaver.app.auth.resources.auth_forgot_password
import com.pawsaver.app.auth.resources.auth_password
import com.pawsaver.app.auth.resources.auth_register_shelter
import com.pawsaver.app.auth.resources.auth_remember_me
import com.pawsaver.app.auth.resources.auth_sign_in
import com.pawsaver.app.auth.resources.auth_welcome_subtitle
import com.pawsaver.app.auth.resources.auth_welcome_title
import com.pawsaver.app.ui.adaptive.TwoPaneLayout
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppOutlinedButton
import com.pawsaver.app.ui.components.AppPasswordInput
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextButton
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SignInScreenCompact(viewState: SignInViewModel.ViewState) {
    AppScaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(AppSpacing.xxl))
                BrandHeader()
                Spacer(modifier = Modifier.height(AppSpacing.xxxl))
                SignInForm(viewState = viewState)
            }
            Spacer(modifier = Modifier.height(AppSpacing.xxl))
            SecondaryAuthActions(viewState = viewState)
        }
    }
}

@Composable
internal fun SignInScreenExtended(viewState: SignInViewModel.ViewState) {
    AppScaffold { padding ->
        TwoPaneLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(AppSpacing.xxxl),
            primaryPaneRatio = AppLayout.TWO_PANE_SPLIT_PRIMARY,
            hingeGutter = AppLayout.HingeGutterWide,
            primaryPane = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    BrandHeader()
                }
            },
            secondaryPane = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = AppLayout.MaxFormWidth)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl)
                    ) {
                        SignInForm(viewState = viewState)
                        SecondaryAuthActions(viewState = viewState)
                    }
                }
            }
        )
    }
}

@Composable
private fun BrandHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(AppIconSize.brandEmblem)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(AppIconSize.lg)
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        Text(
            text = stringResource(Res.string.auth_welcome_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.auth_welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = AppLayout.MaxFormWidth)
        )
    }
}

@Composable
private fun SignInForm(viewState: SignInViewModel.ViewState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        AppTextInput(
            value = viewState.email,
            onValueChange = { viewState.onAction(SignInViewModel.Action.UpdateEmail(it)) },
            label = stringResource(Res.string.auth_email),
            errorMessage = viewState.emailError,
            leadingIcon = { Icon(imageVector = Icons.Rounded.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        AppPasswordInput(
            value = viewState.password,
            onValueChange = { viewState.onAction(SignInViewModel.Action.UpdatePassword(it)) },
            label = stringResource(Res.string.auth_password),
            passwordVisible = viewState.passwordVisible,
            onToggleVisibility = { viewState.onAction(SignInViewModel.Action.TogglePasswordVisibility) },
            errorMessage = viewState.passwordError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = { if (viewState.canSubmit) viewState.onAction(SignInViewModel.Action.Submit) }
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = AppLayout.ButtonHeight)
                    .clip(MaterialTheme.shapes.small)
                    .toggleable(
                        value = viewState.rememberMe,
                        role = Role.Checkbox,
                        onValueChange = { viewState.onAction(SignInViewModel.Action.ToggleRememberMe) }
                    )
                    .padding(end = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewState.rememberMe,
                    onCheckedChange = null
                )
                Text(
                    text = stringResource(Res.string.auth_remember_me),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = AppSpacing.xs)
                )
            }
            AppTextButton(
                text = stringResource(Res.string.auth_forgot_password),
                onClick = { viewState.onAction(SignInViewModel.Action.NavigateToForgotPassword) }
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        AppButton(
            text = stringResource(Res.string.auth_sign_in),
            onClick = { viewState.onAction(SignInViewModel.Action.Submit) },
            enabled = viewState.canSubmit
        )
    }
}

@Composable
private fun SecondaryAuthActions(viewState: SignInViewModel.ViewState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        AppOutlinedButton(
            text = stringResource(Res.string.auth_create_account),
            onClick = { viewState.onAction(SignInViewModel.Action.NavigateToUserSignUp) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AppTextButton(
                text = stringResource(Res.string.auth_register_shelter),
                onClick = { viewState.onAction(SignInViewModel.Action.NavigateToShelterSignUp) }
            )
            AppTextButton(
                text = stringResource(Res.string.auth_continue_guest),
                onClick = { viewState.onAction(SignInViewModel.Action.ContinueAsGuest) }
            )
        }
    }
}

@Preview
@Composable
private fun SignInLightPreview() {
    ScreenPreview { SignInScreenCompact(viewState = SignInViewModel.ViewState()) }
}

@Preview
@Composable
private fun SignInDarkPreview() {
    ScreenPreview(darkTheme = true) { SignInScreenCompact(viewState = SignInViewModel.ViewState()) }
}
