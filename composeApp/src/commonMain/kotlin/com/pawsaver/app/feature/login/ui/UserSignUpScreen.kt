package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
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
import com.pawsaver.app.core.utils.LoadingDialog
import com.pawsaver.app.core.utils.checkFieldErrors
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.back_arrow
import com.pawsaver.app.resources.email
import com.pawsaver.app.resources.first_name
import com.pawsaver.app.resources.last_name
import com.pawsaver.app.resources.password
import com.pawsaver.app.resources.password_mismatch
import com.pawsaver.app.resources.password_visibility
import com.pawsaver.app.resources.phone
import com.pawsaver.app.resources.sign_up
import com.pawsaver.app.resources.signup_subtitle
import com.pawsaver.app.resources.verify_password
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSignUpScreen(
    onNavigateBack: () -> Unit,
    onNavigateVerifyEmail: (email: String) -> Unit,
    viewModel: UserSignUpScreenViewModel = koinViewModel()
) {
    val signUpState by viewModel.userSignUpState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val firstName = remember { mutableStateOf("") }
    val firstNameError = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val lastNameError = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val emailError = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val phoneError = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val passwordError = remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val verifyPassword = remember { mutableStateOf("") }
    val verifyPasswordError = remember { mutableStateOf("") }
    var showVerifyPassword by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.sign_up),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_arrow)
                        )
                    }
                }
            )
        },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(stringResource(Res.string.signup_subtitle))

            ThemedInputField(
                value = firstName.value,
                onValueChange = { firstName.value = it },
                label = stringResource(Res.string.first_name),
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(Res.string.first_name)
                    )
                },
                isError = firstNameError.value.isNotBlank(),
                supportingText = firstNameError.value,
            )

            ThemedInputField(
                value = lastName.value,
                onValueChange = { lastName.value = it },
                label = stringResource(Res.string.last_name),
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(Res.string.last_name)
                    )
                },
                isError = lastNameError.value.isNotBlank(),
                supportingText = lastNameError.value,
            )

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
                supportingText = emailError.value,
            )

            ThemedInputField(
                value = "+${phone.value}",
                onValueChange = { newInput ->
                    phone.value = newInput.filter { it.isDigit() }
                },
                label = stringResource(Res.string.phone),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = stringResource(Res.string.phone)
                    )
                },
                isError = phoneError.value.isNotBlank(),
                supportingText = phoneError.value,
            )

            ThemedInputField(
                value = password.value,
                onValueChange = {
                    password.value = it
                    coroutineScope.launch {
                        if (verifyPasswordError.value == getString(Res.string.password_mismatch)) {
                            verifyPasswordError.value = ""

                        }
                    }
                },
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

            ThemedInputField(
                value = verifyPassword.value,
                onValueChange = {
                    verifyPassword.value = it
                    coroutineScope.launch {
                        verifyPasswordError.value = if (password.value != it) {
                            getString(Res.string.password_mismatch)
                        } else {
                            ""
                        }
                    }
                },
                label = stringResource(Res.string.verify_password),
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = stringResource(Res.string.password)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (showVerifyPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (showVerifyPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = stringResource(Res.string.password_visibility),
                        modifier = Modifier
                            .clickable { showVerifyPassword = !showVerifyPassword }
                    )
                },
                isError = verifyPasswordError.value.isNotBlank(),
                supportingText = verifyPasswordError.value,
            )

            ThemedButton(
                text = stringResource(Res.string.sign_up),
                onClick = {
                    viewModel.userSignUp(
                        firstName.value,
                        lastName.value,
                        email.value,
                        password.value,
                        phone.value
                    )
                },
                enabled = firstName.value.isNotBlank() && lastName.value.isNotBlank()
                        && email.value.isNotBlank() && phone.value.isNotBlank()
                        && password.value.isNotBlank() && verifyPasswordError.value.isBlank()
            )
        }

        when (val state = signUpState) {
            UserSignUpScreenViewModel.UserSignUpScreenState.Idle -> Unit
            UserSignUpScreenViewModel.UserSignUpScreenState.Loading -> LoadingDialog()

            is UserSignUpScreenViewModel.UserSignUpScreenState.Error -> {

                firstNameError.value = ""
                lastNameError.value = ""
                emailError.value = ""
                phoneError.value = ""
                passwordError.value = ""

                state.error.checkFieldErrors(
                    mapOf(
                        "first_name" to firstNameError,
                        "last_name" to lastNameError,
                        "email" to emailError,
                        "phone" to phoneError,
                        "password" to passwordError
                    )
                ) { message ->
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(message)
                        if (result == SnackbarResult.Dismissed) {
                            viewModel.resetState()
                        }
                    }
                }
            }

            is UserSignUpScreenViewModel.UserSignUpScreenState.Success -> {
                viewModel.resetState()
                onNavigateVerifyEmail(email.value)
            }
        }
    }
}