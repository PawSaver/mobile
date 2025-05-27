package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.checkFieldErrors
import com.pawsaver.app.core.utils.inputFieldPaddings
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.core.utils.toErrorText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.email
import pawsaver.composeapp.generated.resources.forgot_password
import pawsaver.composeapp.generated.resources.guest
import pawsaver.composeapp.generated.resources.password
import pawsaver.composeapp.generated.resources.password_visibility
import pawsaver.composeapp.generated.resources.remember_me
import pawsaver.composeapp.generated.resources.sign_in
import pawsaver.composeapp.generated.resources.sign_up
import pawsaver.composeapp.generated.resources.sign_up_shelter
import pawsaver.composeapp.generated.resources.welcome_subtitle
import pawsaver.composeapp.generated.resources.welcome_title

@Composable
fun SignInScreen(
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToUserSignUp: () -> Unit,
    onNavigateToShelterSignUp: () -> Unit,
    onNavigateToHomeScreen: () -> Unit,
    viewModel: SignInScreenViewModel = koinViewModel()
) {
    val signInState by viewModel.signInState.collectAsState()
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
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DefaultSpacer()

            Text(stringResource(Res.string.welcome_title))
            Text(stringResource(Res.string.welcome_subtitle))

            DefaultSpacer()

            OutlinedTextField(
                value = email.value,
                onValueChange = { email.value = it },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.email)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = stringResource(Res.string.email)
                    )
                },
                singleLine = true,
                isError = emailError.value.isNotBlank(),
                supportingText = { emailError.value.toErrorText() },
            )

            OutlinedTextField(
                value = password.value,
                onValueChange = { password.value = it },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.password)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = stringResource(Res.string.password)
                    )
                },
                singleLine = true,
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
                supportingText = { passwordError.value.toErrorText() },
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe.value,
                        onCheckedChange = { rememberMe.value = it }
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

            Button(
                onClick = { viewModel.signIn(email.value, password.value, rememberMe.value) },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text(stringResource(Res.string.sign_in))
            }

            Spacer(modifier = Modifier.weight(1.0f))

            Button(
                onClick = onNavigateToUserSignUp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.sign_up))
            }

            DefaultSpacer()

            Button(
                onClick = onNavigateToShelterSignUp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.sign_up_shelter))
            }

            DefaultSpacer()

            OutlinedButton(
                onClick = onNavigateToHomeScreen,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.guest))
            }

            DefaultSpacer()
        }

        when (signInState) {
            SignInScreenViewModel.SignInScreenState.Idle -> Unit
            SignInScreenViewModel.SignInScreenState.Loading -> Loading()
            is SignInScreenViewModel.SignInScreenState.Error -> {
                val error = (signInState as SignInScreenViewModel.SignInScreenState.Error).error

                emailError.value = ""
                passwordError.value = ""

                error.checkFieldErrors(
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

            is SignInScreenViewModel.SignInScreenState.Success -> {
                viewModel.resetState()
                onNavigateToHomeScreen()
            }

            is SignInScreenViewModel.SignInScreenState.SuccessToken -> {
                viewModel.resetState()
                onNavigateToHomeScreen()
            }
        }
    }
}