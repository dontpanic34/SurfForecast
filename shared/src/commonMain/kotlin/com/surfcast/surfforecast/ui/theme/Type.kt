package com.surfcast.surfforecast.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.surfcast.surfforecast.resources.Res
import com.surfcast.surfforecast.resources.barlow_bold
import com.surfcast.surfforecast.resources.barlow_extrabold
import com.surfcast.surfforecast.resources.barlow_medium
import com.surfcast.surfforecast.resources.barlow_regular
import org.jetbrains.compose.resources.Font

// Police Barlow (licence OFL : composeResources/files/licences/barlow_OFL.txt), embarquée via les ressources
// Compose Multiplatform (qui ne se chargent que depuis une fonction @Composable).
val AppFontFamily: FontFamily
    @Composable get() = FontFamily(
        Font(Res.font.barlow_regular, FontWeight.Normal),
        Font(Res.font.barlow_medium, FontWeight.Medium),
        Font(Res.font.barlow_bold, FontWeight.Bold),
        Font(Res.font.barlow_extrabold, FontWeight.ExtraBold)
    )

val NumericTextStyle: TextStyle
    @Composable get() = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum"
)

val AppTypography: Typography
    @Composable get() {
        val police = AppFontFamily
        val base = Typography()
        // Tous les styles prennent la police, y compris ceux des boîtes de dialogue et des menus.
        return base.copy(
            displayLarge = base.displayLarge.copy(fontFamily = police),
            displayMedium = base.displayMedium.copy(fontFamily = police),
            displaySmall = base.displaySmall.copy(fontFamily = police),
            headlineLarge = base.headlineLarge.copy(fontFamily = police),
            headlineMedium = base.headlineMedium.copy(fontFamily = police),
            headlineSmall = base.headlineSmall.copy(fontFamily = police),
            titleMedium = base.titleMedium.copy(fontFamily = police),
            titleSmall = base.titleSmall.copy(fontFamily = police),
            bodySmall = base.bodySmall.copy(fontFamily = police),
            labelMedium = base.labelMedium.copy(fontFamily = police),
            labelSmall = base.labelSmall.copy(fontFamily = police),
            bodyLarge = TextStyle(fontFamily = police, fontWeight = FontWeight.Normal, fontSize = 15.sp),
            bodyMedium = TextStyle(fontFamily = police, fontWeight = FontWeight.Normal, fontSize = 13.sp),
            titleLarge = TextStyle(fontFamily = police, fontWeight = FontWeight.Bold, fontSize = 22.sp, fontFeatureSettings = "tnum"),
            labelLarge = TextStyle(fontFamily = police, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        )
    }
