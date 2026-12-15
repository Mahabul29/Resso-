package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/** Solid surface styling retained for existing call sites; frosted glass is disabled. */
fun Modifier.glass(
    shape: Shape,
    strength: Float = 1f
): Modifier = this
    .clip(shape)
    .background(EvaSurfaceElevated, shape)

/** Use the normal solid app background without decorative glows or translucent overlays. */
fun Modifier.glassPageBackground(): Modifier = this.background(EvaBackground)

/** Opaque sheet surface used instead of translucent glass. */
val EvaGlassSheet = EvaSurfaceElevated
