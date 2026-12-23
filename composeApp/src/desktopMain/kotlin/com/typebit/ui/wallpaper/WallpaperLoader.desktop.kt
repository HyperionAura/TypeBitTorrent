package com.typebit.ui.wallpaper

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

actual fun loadWallpaperBitmap(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    return runCatching {
        val src = ImageIO.createImageInputStream(File(path))?.use { input ->
            val reader = ImageIO.getImageReaders(input).asSequence().firstOrNull() ?: return@use null
            try {
                reader.setInput(input, true, true)
                val longEdge = maxOf(reader.getWidth(0), reader.getHeight(0))
                val sample = (longEdge / MAX_WALLPAPER_EDGE).coerceAtLeast(1)
                val params = reader.defaultReadParam.apply { setSourceSubsampling(sample, sample, 0, 0) }
                reader.read(0, params)
            } finally {
                reader.dispose()
            }
        } ?: return@runCatching null
        val w = src.width
        val h = src.height
        if (maxOf(w, h) <= MAX_WALLPAPER_EDGE) {
            return@runCatching src.toComposeImageBitmap()
        }
        val scale = MAX_WALLPAPER_EDGE.toFloat() / maxOf(w, h)
        val tw = (w * scale).toInt().coerceAtLeast(1)
        val th = (h * scale).toInt().coerceAtLeast(1)
        val out = BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB)
        val graphics = out.createGraphics()
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            graphics.drawImage(src, 0, 0, tw, th, null)
        } finally {
            graphics.dispose()
        }
        out.toComposeImageBitmap()
    }.getOrNull()
}
