package com.example.ui.theme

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

/** Frosted-glass look: a light translucent fill with a soft bright edge. */
fun Modifier.glass(
    shape: Shape,
    strength: Float = 1f
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.16f * strength),
                Color.White.copy(alpha = 0.06f * strength)
            )
        ),
        shape
    )
    .border(
        1.dp,
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.38f),
                Color.White.copy(alpha = 0.08f)
            )
        ),
        shape
    )

/** Dark page background with soft coloured glows, so glass surfaces have something to frost. */
fun Modifier.glassPageBackground(): Modifier = this
    .background(EvaBackground)
    .drawBehind {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x73FF2D5F), Color.Transparent),
                center = Offset(size.width * 0.1f, size.height * 0.08f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.1f, size.height * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x59FF7A45), Color.Transparent),
                center = Offset(size.width * 0.95f, size.height * 0.62f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.95f, size.height * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x474B6BFF), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.98f),
                radius = size.width * 0.8f
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.2f, size.height * 0.98f)
        )
        // Frosted veil over the whole page.
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.02f))
            )
        )
    }

/** Translucent tint for bottom sheets and dialogs so the page behind shows through softly. */
val EvaGlassSheet = androidx.compose.ui.graphics.Color(0xD91E1A2B)
