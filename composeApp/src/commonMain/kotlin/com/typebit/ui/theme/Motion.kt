package com.typebit.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/** Material motion specs run on the owning Compose scene's frame clock. */
internal object TypeBitMotion {
    val scheme: MotionScheme = MotionScheme.expressive()
    val emphasized = scheme.fastEffectsSpec<Float>()
    val expressive = scheme.defaultSpatialSpec<Float>()
    private val displacement = scheme.defaultSpatialSpec<IntOffset>()
    val listPlacement = scheme.fastSpatialSpec<IntOffset>()
    val sharedBounds = scheme.defaultSpatialSpec<Rect>()
    val color = scheme.fastEffectsSpec<Color>()
    private val expansion = scheme.fastSpatialSpec<IntSize>()
    val reveal = fadeIn(emphasized) + expandVertically(expansion)
    val collapse = fadeOut(emphasized) + shrinkVertically(expansion)

    fun containerTransition(forward: Boolean, leftToRight: Boolean = true): ContentTransform {
        val direction = if (forward) 1 else -1
        val offset = if (leftToRight) direction else -direction
        return ContentTransform(
            fadeIn(emphasized) + slideInHorizontally(displacement) { offset * it / 16 },
            fadeOut(emphasized) + slideOutHorizontally(displacement) { -offset * it / 24 },
            sizeTransform = null,
        )
    }

    fun fade(): ContentTransform = ContentTransform(fadeIn(emphasized), fadeOut(emphasized), sizeTransform = null)

    fun panel(): ContentTransform = ContentTransform(
        fadeIn(emphasized), fadeOut(emphasized),
        sizeTransform = SizeTransform { _, _ -> scheme.fastSpatialSpec() },
    )
}
