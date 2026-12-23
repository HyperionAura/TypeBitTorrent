package com.typebit.ui.wallpaper

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale

/**
 * Wallpaper backdrop: the bitmap arrives pre-blurred (blurring here would re-blur every
 * frame). [scrimColor] dims it. In Crop mode, [verticalOffsetRatio] aligns the image
 * within the available crop range. A null [bitmap] paints
 * [backgroundColor] — desktop windows are transparent by default.
 */
@Composable
fun WallpaperLayer(
    bitmap: ImageBitmap?,
    dimAmount: Float,
    scrimColor: Color = Color.Black,
    backgroundColor: Color = Color.Transparent,
    contentScale: ContentScale = ContentScale.Crop,
    verticalOffsetRatio: Float = 0f,
    content: @Composable BoxScope.() -> Unit,
) {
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
                    .background(scrimColor.copy(alpha = dimAmount.coerceIn(0.0f, 0.85f))),
            )
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
            content()
        }
    }
}
