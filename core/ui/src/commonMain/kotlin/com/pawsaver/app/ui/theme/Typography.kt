package com.pawsaver.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pawsaver.app.ui.resources.Nunito_Bold
import com.pawsaver.app.ui.resources.Nunito_Medium
import com.pawsaver.app.ui.resources.Nunito_Regular
import com.pawsaver.app.ui.resources.Res
import org.jetbrains.compose.resources.Font

@Composable
fun NunitoFontFamily(): FontFamily = FontFamily(
    Font(Res.font.Nunito_Regular, FontWeight.Normal),
    Font(Res.font.Nunito_Medium, FontWeight.Medium),
    Font(Res.font.Nunito_Bold, FontWeight.Bold)
)

@Composable
fun AppTypography(): Typography {
    val fontFamily = NunitoFontFamily()
    return Typography().run {
        copy(
            displayLarge = displayLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            displayMedium = displayMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            displaySmall = displaySmall.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            headlineLarge = headlineLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            headlineMedium = headlineMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            headlineSmall = headlineSmall.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            titleLarge = titleLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
            titleMedium = titleMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            titleSmall = titleSmall.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = bodySmall.copy(fontFamily = fontFamily),
            labelLarge = labelLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            labelMedium = labelMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            labelSmall = labelSmall.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium)
        )
    }
}
