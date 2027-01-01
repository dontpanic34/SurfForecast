package com.surfcast.surfforecast

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Les couleurs des encarts de la vue Nouveau. En sombre, celles de la scène ; en clair, la « Brume marine » de la maquette
 * validée (`docs/refonte-suite/ecrans-restants`, capture clair-a). Ce qui est posé sur l'image reste blanc avec une ombre.
 */
internal class SceneTones(
    val light: Boolean,
    val page: Color, val card: Color, val hollow: Color, val ink: Color, val grey: Color, val border: Color,
    val blue: Color, val curve: Color, val fill: List<Color>, val night: Color
) {
    /** La couleur de la note, assombrie sur fond clair. */
    fun band(b: ScoreBand): Color = if (light) b.lightColor() else b.color()
    fun bandText(b: ScoreBand): Color = if (light) b.lightColor() else b.textColor()

    /** Les trois couleurs du vent, assombries sur fond clair. */
    fun wind(c: Color): Color = if (!light) c else when (c) {
        SurfUnitsHelper.WIND_YELLOW -> Color(0xFFA87700)
        SurfUnitsHelper.WIND_ORANGE -> Color(0xFFD35400)
        SurfUnitsHelper.WIND_RED -> Color(0xFFC62828)
        else -> c
    }
}

private val DARK_TONES = SceneTones(
    light = false, page = SCENE_DARK, card = SCENE_CARD, hollow = Color(0x880B1624), ink = Color.White, grey = Color(0xFF9FB1BD),
    border = Color.White.copy(alpha = 0.14f), blue = Color(0xFF92DCFB), curve = Color(0xFF8FDCFB),
    fill = listOf(Color(0x803AA9C4), Color(0x0A3AA9C4)), night = Color(0xFF1A2D38)
)

private val LIGHT_TONES = SceneTones(
    light = true, page = Color(0xFFC5D3E2), card = Color(0xFFD9E3EE), hollow = Color(0xFFC9D6E4), ink = Color(0xFF0C2433),
    grey = Color(0xFF45606F), border = Color(0xFFA9BCCD), blue = Color(0xFF134B73), curve = Color(0xFF1C6F9C),
    fill = listOf(Color(0x331C6F9C), Color(0x331C6F9C)), night = Color(0xFFB7C8D9)
)

@Composable
internal fun sceneTones(): SceneTones = if (isDarkSurfaceTheme()) DARK_TONES else LIGHT_TONES
