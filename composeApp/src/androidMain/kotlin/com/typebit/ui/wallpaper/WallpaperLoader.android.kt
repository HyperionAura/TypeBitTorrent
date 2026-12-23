package com.typebit.ui.wallpaper

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

actual fun loadWallpaperBitmap(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(File(path))
            return@runCatching ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val (width, height) = info.size.let { it.width to it.height }
                val longEdge = maxOf(width, height)
                if (longEdge > MAX_WALLPAPER_EDGE) {
                    val scale = MAX_WALLPAPER_EDGE.toDouble() / longEdge
                    decoder.setTargetSize((width * scale).toInt().coerceAtLeast(1), (height * scale).toInt().coerceAtLeast(1))
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }.asImageBitmap()
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        val options = BitmapFactory.Options().apply {
            val edge = maxOf(bounds.outWidth, bounds.outHeight)
            inSampleSize = 1
            while ((edge - 1) / inSampleSize >= MAX_WALLPAPER_EDGE) inSampleSize *= 2
        }
        BitmapFactory.decodeFile(path, options)?.asImageBitmap()
    }.getOrNull()
}
