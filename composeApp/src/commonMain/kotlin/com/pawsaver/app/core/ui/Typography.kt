package com.pawsaver.app.core.ui

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pawsaver.app.resources.Nunito_Bold
import com.pawsaver.app.resources.Nunito_Medium
import com.pawsaver.app.resources.Nunito_Regular
import com.pawsaver.app.resources.Res
import org.jetbrains.compose.resources.Font

@Composable
fun NunitoFontFamily() = FontFamily(
    Font(Res.font.Nunito_Regular, FontWeight.Normal),
    Font(Res.font.Nunito_Medium, FontWeight.Medium),
    Font(Res.font.Nunito_Bold, FontWeight.Bold)
)

@Composable
fun AppTypography(): Typography {
    val fontFamily = NunitoFontFamily()

    return Typography().run {
        copy(
            displayLarge = displayLarge.copy(fontFamily = fontFamily),
            displayMedium = displayMedium.copy(fontFamily = fontFamily),
            displaySmall = displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = titleLarge.copy(fontFamily = fontFamily),
            titleMedium = titleMedium.copy(fontFamily = fontFamily),
            titleSmall = titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = bodySmall.copy(fontFamily = fontFamily),
            labelLarge = labelLarge.copy(fontFamily = fontFamily),
            labelMedium = labelMedium.copy(fontFamily = fontFamily),
            labelSmall = labelSmall.copy(fontFamily = fontFamily),
        )
    }
}
