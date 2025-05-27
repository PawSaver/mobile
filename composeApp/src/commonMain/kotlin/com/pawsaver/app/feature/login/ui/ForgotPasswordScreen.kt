package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.inputFieldPaddings
import com.pawsaver.app.core.utils.koinViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.back_arrow
import pawsaver.composeapp.generated.resources.email
import pawsaver.composeapp.generated.resources.forgot_password_subtitle
import pawsaver.composeapp.generated.resources.forgot_password_title
import pawsaver.composeapp.generated.resources.get_reset_code_button

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    onNavigateToResetPassword: (encodedPk: String) -> Unit,
    viewModel: ForgotPasswordScreenViewModel = koinViewModel()
) {
    val forgotPasswordState by viewModel.forgotPasswordState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val email = remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.forgot_password_title),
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
                },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.weight(1f))

            Text(stringResource(Res.string.forgot_password_subtitle))

            Spacer(modifier = Modifier.height(16.dp))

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
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.forgotPassword(email.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(stringResource(Res.string.get_reset_code_button))
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        when (forgotPasswordState) {
            ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Idle -> Unit
            ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Loading -> Loading()

            is ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Error -> {
                val error =
                    (forgotPasswordState as ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Error).error
                scope.launch {
                    val result = snackbarHostState.showSnackbar(error.apiErrors.first().message)
                    if (result == SnackbarResult.Dismissed) {
                        viewModel.resetState()
                    }
                }
            }

            is ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Success -> {
                val encodedPk =
                    (forgotPasswordState as ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Success).response.identifier
                onNavigateToResetPassword(encodedPk)
                viewModel.resetState()
            }
        }
    }
}