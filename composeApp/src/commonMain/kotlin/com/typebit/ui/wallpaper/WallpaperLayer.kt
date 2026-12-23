package com.typebit.ui.wallpaper

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale

@Immutable
internal data class WallpaperPresentation(
    val bitmap: ImageBitmap? = null,
    val dimAmount: Float = 0f,
    val scrimColor: Color = Color.Black,
    val backgroundColor: Color = Color.Transparent,
    val contentScale: ContentScale = ContentScale.Crop,
    val verticalOffsetRatio: Float = 0f,
    val loading: Boolean = false,
)

internal val LocalWallpaperPresentation = compositionLocalOf { WallpaperPresentation() }

@Composable
internal fun WallpaperLayer(
    presentation: WallpaperPresentation,
    content: @Composable BoxScope.() -> Unit,
) {
    val (bitmap, dimAmount, scrimColor, backgroundColor, contentScale, verticalOffsetRatio) = presentation
    Box(Modifier.fillMaxSize().background(backgroundColor)) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                alignment = if (contentScale == ContentScale.Crop) {
                    BiasAlignment(0f, verticalOffsetRatio.coerceIn(-1f, 1f))
                } else Alignment.Center,
                contentScale = contentScale,
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = dimAmount.coerceIn(0f, 1f))),
            )
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
            content()
        }
    }
}
