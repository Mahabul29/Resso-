package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EvaBackground
import com.example.ui.theme.EvaOrange
import com.example.ui.theme.EvaPinkRed

/** Translucent colour for places that only accept a colour (text fields, buttons). */
val EvaGlassFill = Color.White.copy(alpha = 0.08f)
val EvaGlassOutline = Color.White.copy(alpha = 0.16f)

private val GlassViolet = Color(0xFF7C4DFF)

/** Dark page with soft colour glows, so that the glass panels have something to show through. */
fun Modifier.glassPageBackground(): Modifier = drawBehind {
    drawRect(EvaBackground)
    fun glow(color: Color, x: Float, y: Float) {
        drawRect(
            Brush.radialGradient(
                colors = listOf(color, Color.Transparent),
                center = Offset(size.width * x, size.height * y),
                radius = size.width * 0.95f
            )
        )
    }
    glow(EvaPinkRed.copy(alpha = 0.30f), 1f, 0.08f)
    glow(GlassViolet.copy(alpha = 0.28f), 0f, 0.48f)
    glow(EvaOrange.copy(alpha = 0.20f), 0.95f, 0.92f)
}

/** Frosted-glass panel: see-through fill with a light edge that is brightest at the top. */
fun Modifier.glass(shape: Shape): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.11f), Color.White.copy(alpha = 0.05f))
        ),
        shape
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.07f))
        ),
        shape = shape
    )
