package com.surfcast.surfforecast

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ModelsIcon(color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; val sw = h * 0.13f
        listOf(0.25f to 0.78f, 0.5f to 0.55f, 0.75f to 0.92f).forEach { (y, len) ->
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.08f, h * y), androidx.compose.ui.geometry.Offset(w * (0.08f + 0.84f * len), h * y), sw, androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}
