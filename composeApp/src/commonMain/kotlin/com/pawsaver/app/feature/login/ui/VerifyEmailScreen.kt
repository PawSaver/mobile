package com.pawsaver.app.feature.login.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.utils.LoadingDialog
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.back_arrow
import com.pawsaver.app.resources.verify_email_button
import com.pawsaver.app.resources.verify_email_check
import com.pawsaver.app.resources.verify_email_confirm
import com.pawsaver.app.resources.verify_email_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyEmailScreen(
    email: String,
    onNavigateBack: () -> Unit,
    onNavigateToHomeScreen: () -> Unit,
    viewModel: VerifyEmailScreenViewModel = koinViewModel()
) {
    val verifyState by viewModel.verifyState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val verificationCode = remember { mutableStateOf("") }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.verify_email_title),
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
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                stringResource(Res.string.verify_email_check),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(Res.string.verify_email_confirm, email),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(80.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val boxSize = (maxWidth - 32.dp) / 6
                    val focusManager = LocalFocusManager.current

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (i in 0 until 6) {
                            val char = if (verificationCode.value.length > i) {
                                verificationCode.value[i].toString()
                            } else ""

                            val isFocused = remember { mutableStateOf(false) }

                            BasicTextField(
                                value = char,
                                onValueChange = { newValue ->
                                    if (newValue.length == 6) {
                                        verificationCode.value = newValue.take(6)
                                    } else if (newValue.length <= 1) {
                                        val newCode = verificationCode.value.toMutableList()
                                        if (newValue.isEmpty()) {
                                            if (i < newCode.size) newCode.removeAt(i)
                                            if (i > 0) focusRequesters[i - 1].requestFocus()
                                        } else {
                                            if (i < newCode.size) {
                                                newCode[i] = newValue[0]
                                            } else {
                                                newCode.add(newValue[0])
                                            }
                                            if (i < 5) focusRequesters[i + 1].requestFocus()
                                        }
                                        verificationCode.value = newCode.joinToString("")
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                modifier = Modifier
                                    .size(boxSize)
                                    .focusRequester(focusRequesters[i])
                                    .onFocusChanged { focusState ->
                                        isFocused.value = focusState.isFocused
                                    }
                                    .pointerInput(Unit) {
                                        detectTapGestures { focusRequesters[i].requestFocus() }
                                    }
                                    .onKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyUp && keyEvent.key == Key.Backspace) {
                                            if (char.isEmpty() && i > 0) {
                                                focusRequesters[i - 1].requestFocus()
                                            } else if (i == 0 && char.isNotEmpty()) {
                                                verificationCode.value =
                                                    verificationCode.value.dropLast(1)
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                ),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier
                                            .border(
                                                width = 1.dp,
                                                color = if (isFocused.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.surface,
                                                RoundedCornerShape(4.dp)
                                            )
                                            .fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.verifyEmail(email, verificationCode.value)
                },
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(stringResource(Res.string.verify_email_button))
            }
        }
    }

    when (val state = verifyState) {
        VerifyEmailScreenViewModel.VerifyScreenState.Idle -> Unit
        VerifyEmailScreenViewModel.VerifyScreenState.Loading -> LoadingDialog()
        is VerifyEmailScreenViewModel.VerifyScreenState.Error -> {
            scope.launch {
                val result = snackbarHostState.showSnackbar(state.error.message)
                if (result == SnackbarResult.Dismissed) {
                    viewModel.resetState()
                }
            }
        }

        is VerifyEmailScreenViewModel.VerifyScreenState.Success -> {
            scope.launch {
                snackbarHostState.showSnackbar(state.response.message)
            }
            viewModel.resetState()
            onNavigateToHomeScreen()
        }
    }
}