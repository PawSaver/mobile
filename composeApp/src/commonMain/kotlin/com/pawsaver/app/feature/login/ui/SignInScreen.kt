package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedButton
import com.pawsaver.app.core.ui.components.ThemedInputField
import com.pawsaver.app.core.ui.components.ThemedOutlinedButton
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.LoadingDialog
import com.pawsaver.app.core.utils.checkFieldErrors
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.email
import com.pawsaver.app.resources.forgot_password
import com.pawsaver.app.resources.guest
import com.pawsaver.app.resources.password
import com.pawsaver.app.resources.password_visibility
import com.pawsaver.app.resources.remember_me
import com.pawsaver.app.resources.sign_in
import com.pawsaver.app.resources.sign_up
import com.pawsaver.app.resources.sign_up_shelter
import com.pawsaver.app.resources.welcome_subtitle
import com.pawsaver.app.resources.welcome_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SignInScreen(
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToUserSignUp: () -> Unit,
    onNavigateToShelterSignUp: () -> Unit,
    onNavigateToHomeScreen: () -> Unit,
    viewModel: SignInScreenViewModel = koinViewModel()
) {
    val signInState by viewModel.signInState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val email = remember { mutableStateOf("") }
    val emailError = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val passwordError = remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val rememberMe = remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DefaultSpacer()

            Text(stringResource(Res.string.welcome_title))
            Text(stringResource(Res.string.welcome_subtitle))

            DefaultSpacer()

            ThemedInputField(
                value = email.value,
                onValueChange = { email.value = it },
                label = stringResource(Res.string.email),
                leadingIcon = {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = stringResource(Res.string.email)
                    )
                },
                isError = emailError.value.isNotBlank(),
                supportingText = emailError.value
            )

            Spacer(modifier = Modifier.height(8.dp))

            ThemedInputField(
                value = password.value,
                onValueChange = { password.value = it },
                label = stringResource(Res.string.password),
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = stringResource(Res.string.password)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = stringResource(Res.string.password_visibility),
                        modifier = Modifier
                            .clickable { showPassword = !showPassword }
                    )
                },
                isError = passwordError.value.isNotBlank(),
                supportingText = passwordError.value,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe.value,
                        onCheckedChange = { rememberMe.value = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    Text(stringResource(Res.string.remember_me))
                }

                TextButton(onClick = onNavigateToForgotPassword) {
                    Text(
                        stringResource(Res.string.forgot_password),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ThemedButton(
                text = stringResource(Res.string.sign_in),
                onClick = {
                    viewModel.signIn(email.value, password.value, rememberMe.value)
                }
            )

            Spacer(modifier = Modifier.weight(1.0f))

            ThemedButton(
                text = stringResource(Res.string.sign_up),
                onClick = onNavigateToUserSignUp
            )

            Spacer(modifier = Modifier.height(8.dp))

            ThemedButton(
                text = stringResource(Res.string.sign_up_shelter),
                onClick = onNavigateToShelterSignUp
            )

            Spacer(modifier = Modifier.height(8.dp))
            ThemedOutlinedButton(
                text = stringResource(Res.string.guest),
                onClick = {
                    viewModel.continuedAsGuest()
                    onNavigateToHomeScreen.invoke()
                }
            )

            DefaultSpacer()
        }

        when (val state = signInState) {
            SignInScreenViewModel.SignInScreenState.Idle -> Unit
            SignInScreenViewModel.SignInScreenState.Loading -> LoadingDialog()
            is SignInScreenViewModel.SignInScreenState.Error -> {
                emailError.value = ""
                passwordError.value = ""

                state.error.checkFieldErrors(
                    mapOf(
                        "email" to emailError,
                        "password" to passwordError,
                    )
                ) { message ->
                    scope.launch {
                        val result = snackbarHostState.showSnackbar(message)
                        if (result == SnackbarResult.Dismissed) {
                            viewModel.resetState()
                        }
                    }
                }
            }

            else -> {
                viewModel.resetState()
                onNavigateToHomeScreen()
            }
        }
    }
}