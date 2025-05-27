package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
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
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.back_arrow
import pawsaver.composeapp.generated.resources.new_password_subtitle
import pawsaver.composeapp.generated.resources.new_password_title
import pawsaver.composeapp.generated.resources.password
import pawsaver.composeapp.generated.resources.password_mismatch
import pawsaver.composeapp.generated.resources.password_visibility
import pawsaver.composeapp.generated.resources.reset_password_title
import pawsaver.composeapp.generated.resources.set_new_password
import pawsaver.composeapp.generated.resources.verify_password

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPasswordScreen(
    encodedPk: String,
    resetToken: String,
    onNavigateBack: () -> Unit,
    viewModel: NewPasswordScreenViewModel = koinViewModel()
) {
    val newPasswordState by viewModel.newPasswordState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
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
                        text = stringResource(Res.string.new_password_title),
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
            Spacer(modifier = Modifier.weight(1f))

            Text(stringResource(Res.string.new_password_subtitle))

            DefaultSpacer()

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
                        contentDescription = stringResource(Res.string.verify_password)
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
                        imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = stringResource(Res.string.password_visibility),
                        modifier = Modifier
                            .clickable { showPassword = !showPassword }
                    )
                },
                isError = verifyPasswordError.value.isNotBlank(),
                supportingText = { verifyPasswordError.value.toErrorText() },
            )

            DefaultSpacer()

            Button(
                onClick = {
                    if (verifyPasswordError.value.isBlank()) {
                        viewModel.setNewPassword(
                            password.value,
                            encodedPk,
                            resetToken
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.set_new_password))
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        when (newPasswordState) {

            NewPasswordScreenViewModel.NewPasswordScreenState.Idle -> Unit
            NewPasswordScreenViewModel.NewPasswordScreenState.Loading -> Loading()

            is NewPasswordScreenViewModel.NewPasswordScreenState.Error -> {
                val error =
                    (newPasswordState as NewPasswordScreenViewModel.NewPasswordScreenState.Error).error

                passwordError.value = ""

                error.checkFieldErrors(
                    mapOf(
                        "new_password" to passwordError,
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

            is NewPasswordScreenViewModel.NewPasswordScreenState.Success -> {
                viewModel.resetState()
                onNavigateBack()
            }
        }
    }
}