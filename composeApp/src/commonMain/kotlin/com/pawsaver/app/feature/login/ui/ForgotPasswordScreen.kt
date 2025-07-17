package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedButton
import com.pawsaver.app.core.ui.components.ThemedInputField
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.LoadingDialog
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.back_arrow
import com.pawsaver.app.resources.email
import com.pawsaver.app.resources.forgot_password_subtitle
import com.pawsaver.app.resources.forgot_password_title
import com.pawsaver.app.resources.get_reset_code_button
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    onNavigateToResetPassword: (encodedPk: String) -> Unit,
    viewModel: ForgotPasswordScreenViewModel = koinViewModel()
) {
    val forgotPasswordState by viewModel.forgotPasswordState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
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
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.weight(1f))

            Text(stringResource(Res.string.forgot_password_subtitle))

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
            )

            DefaultSpacer()

            ThemedButton(
                text = stringResource(Res.string.get_reset_code_button),
                onClick = { viewModel.forgotPassword(email.value) },
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        when (val state = forgotPasswordState) {
            ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Idle -> Unit
            ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Loading -> LoadingDialog()

            is ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Error -> {
                coroutineScope.launch {
                    val result = snackbarHostState.showSnackbar(state.error.message)
                    if (result == SnackbarResult.Dismissed) {
                        viewModel.resetState()
                    }
                }
            }

            is ForgotPasswordScreenViewModel.ForgotPasswordScreenState.Success -> {
                onNavigateToResetPassword(state.response.identifier)
                viewModel.resetState()
            }
        }
    }
}