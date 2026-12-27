package com.pawsaver.app.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.theme.PawSaverTheme

@Composable
fun ComponentPreview(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    PawSaverTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(AppSpacing.lg)
        ) {
            content()
        }
    }
}

@Composable
fun ScreenPreview(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    PawSaverTheme(darkTheme = darkTheme) {
        content()
    }
}
