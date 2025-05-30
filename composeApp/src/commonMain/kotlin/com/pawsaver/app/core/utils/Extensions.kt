package com.pawsaver.app.core.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.ui.components.MinimalDialog
import dev.jordond.compass.Place
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.currentKoinScope
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.loading


@Composable
fun Modifier.inputFieldPaddings(isSupportingTextEnabled: Boolean = true): Modifier =
    this.padding(
        PaddingValues(
            start = 16.dp,
            top = 0.dp,
            end = 16.dp,
            bottom = if (isSupportingTextEnabled) 0.dp else 16.dp,
        ),
    )

@Composable
inline fun <reified T : ViewModel> koinViewModel(): T {
    val scope = currentKoinScope()
    return viewModel {
        scope.get<T>()
    }
}

fun ApiData.Error.checkFieldErrors(
    identifiers: Map<String, MutableState<String>>,
    showSnackbar: (message: String) -> Unit
) {
    var hasFieldError = false
    identifiers.forEach { (identifier, state) ->
        apiErrors.find { it.identifier == identifier }?.let { error ->
            state.value = error.message
            hasFieldError = true
        }
    }
    if (!hasFieldError) {
        val message = apiErrors.joinToString(", ") { it.message }
        showSnackbar.invoke(message)
    }
}

@Composable
fun String?.toErrorText() {
    if (!this.isNullOrBlank()) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = this,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
fun Loading() = MinimalDialog(stringResource(Res.string.loading), true)

@Composable
fun LoadingV2() = Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
) {
    CircularProgressIndicator(
        modifier = Modifier.width(64.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}

@Composable
fun DefaultSpacer() = Spacer(modifier = Modifier.height(16.dp))

fun getStringBlocking(key: StringResource) = runBlocking { getString(key) }

fun getStringArrayBlocking(key: StringArrayResource) = runBlocking { getStringArray(key) }

fun Place?.formattedAddress(): String {
    this?.let {
        return listOfNotNull(
            subThoroughfare,
            thoroughfare,
            subLocality,
            locality,
            subAdministrativeArea,
            administrativeArea,
            postalCode,
            country,
        ).joinToString(", ")
    }
    return ""
}

fun String.getInitials(): String =
    this
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

@Composable
expect fun calculateWindowSizeClass(): WindowSizeClass