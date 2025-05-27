package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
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
import com.pawsaver.app.core.ui.components.MinimalDialog
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.checkFieldErrors
import com.pawsaver.app.core.utils.getStringBlocking
import com.pawsaver.app.core.utils.inputFieldPaddings
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.core.utils.toErrorText
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.back_arrow
import pawsaver.composeapp.generated.resources.email
import pawsaver.composeapp.generated.resources.first_name
import pawsaver.composeapp.generated.resources.last_name
import pawsaver.composeapp.generated.resources.password
import pawsaver.composeapp.generated.resources.password_mismatch
import pawsaver.composeapp.generated.resources.password_visibility
import pawsaver.composeapp.generated.resources.phone
import pawsaver.composeapp.generated.resources.sign_up
import pawsaver.composeapp.generated.resources.signup_subtitle
import pawsaver.composeapp.generated.resources.signup_title
import pawsaver.composeapp.generated.resources.verify_password

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSignUpScreen(
    onNavigateBack: () -> Unit,
    onNavigateVerifyEmail: (email: String) -> Unit,
    viewModel: UserSignUpScreenViewModel = koinViewModel()
) {
    val signUpState by viewModel.userSignUpState.collectAsState()
    val scope = rememberCoroutineScope()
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
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            DefaultSpacer()

            Text(stringResource(Res.string.signup_subtitle))

            OutlinedTextField(
                value = firstName.value,
                onValueChange = { firstName.value = it },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.first_name)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(Res.string.first_name)
                    )
                },
                singleLine = true,
                isError = firstNameError.value.isNotBlank(),
                supportingText = { firstNameError.value.toErrorText() },
            )

            OutlinedTextField(
                value = lastName.value,
                onValueChange = { lastName.value = it },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.last_name)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(Res.string.last_name)
                    )
                },
                singleLine = true,
                isError = lastNameError.value.isNotBlank(),
                supportingText = { lastNameError.value.toErrorText() },
            )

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
                value = "+${phone.value}",
                onValueChange = { newInput ->
                    phone.value = newInput.filter { it.isDigit() }
                },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.phone)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = stringResource(Res.string.phone)
                    )
                },
                singleLine = true,
                isError = phoneError.value.isNotBlank(),
                supportingText = { phoneError.value.toErrorText() },
            )

            OutlinedTextField(
                value = password.value,
                onValueChange = {
                    password.value = it
                    if (verifyPasswordError.value == getStringBlocking(Res.string.password_mismatch)) {
                        verifyPasswordError.value = ""
                    }
                },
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

            OutlinedTextField(
                value = verifyPassword.value,
                onValueChange = {
                    verifyPassword.value = it
                    verifyPasswordError.value = if (password.value != it) {
                        getStringBlocking(Res.string.password_mismatch)
                    } else {
                        ""
                    }
                },
                modifier = Modifier.fillMaxWidth().inputFieldPaddings(),
                label = { Text(stringResource(Res.string.verify_password)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = stringResource(Res.string.password)
                    )
                },
                singleLine = true,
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
                supportingText = { verifyPasswordError.value.toErrorText() },
            )

            Button(
                onClick = {
                    if (verifyPasswordError.value.isBlank()) {
                        viewModel.userSignUp(
                            firstName.value,
                            lastName.value,
                            email.value,
                            password.value,
                            phone.value
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(stringResource(Res.string.sign_up))
            }
        }

        when (signUpState) {
            UserSignUpScreenViewModel.UserSignUpScreenState.Idle -> Unit
            UserSignUpScreenViewModel.UserSignUpScreenState.Loading -> Loading()

            is UserSignUpScreenViewModel.UserSignUpScreenState.Error -> {
                val error =
                    (signUpState as UserSignUpScreenViewModel.UserSignUpScreenState.Error).error

                firstNameError.value = ""
                lastNameError.value = ""
                emailError.value = ""
                phoneError.value = ""
                passwordError.value = ""

                error.checkFieldErrors(
                    mapOf(
                        "first_name" to firstNameError,
                        "last_name" to lastNameError,
                        "email" to emailError,
                        "phone" to phoneError,
                        "password" to passwordError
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

            is UserSignUpScreenViewModel.UserSignUpScreenState.Success -> {
                viewModel.resetState()
                onNavigateVerifyEmail(email.value)
            }
        }
    }
}