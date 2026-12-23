package com.typebit.ui.screens.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.typebit.model.Torrent
import com.typebit.ui.components.EmptyState
import com.typebit.ui.theme.TypeBitThemeColors

/** Piece heat-grid: colors come from the engine's verified bitfield, never inferred. */
@Composable
fun PiecesTab(torrent: Torrent, modifier: Modifier = Modifier) {
    val pieceCount = torrent.pieceCount
    if (pieceCount <= 0) {
        EmptyState(
            title = "无分块信息",
            subtitle = if (torrent.metadataReady) "该种子没有分块数据" else "元数据未获取",
        )
        return
    }

    val verified = torrent.havePieces.coerceIn(0, pieceCount)
    val hex = torrent.haveBitsHex
    val status = TypeBitThemeColors.status
    val pending = status.download.copy(alpha = 0.25f)
    val corner = MaterialTheme.shapes.extraSmall.topStart
    val cellSize = 14.dp
    val gap = 2.dp

    Column(modifier.fillMaxSize().padding(12.dp)) {
        Surface(
            Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.largeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "已验证 $verified / $pieceCount 分块 (${verified * 100L / pieceCount}%)",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(status.seed)
                    Spacer(Modifier.width(4.dp))
                    Text("已验证", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(12.dp))
                    LegendDot(pending)
                    Spacer(Modifier.width(4.dp))
                    Text("待下载", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val columns = ((maxWidth + gap) / (cellSize + gap)).toInt().coerceAtLeast(1)
            val rows = 1 + (pieceCount - 1) / columns
            LazyColumn(verticalArrangement = Arrangement.spacedBy(gap)) {
                items(rows) { row ->
                    val first = row * columns
                    val count = minOf(columns, pieceCount - first)
                    Canvas(Modifier.fillMaxWidth().height(cellSize)) {
                        val cell = cellSize.toPx()
                        val step = cell + gap.toPx()
                        val shapeSize = Size(cell, cell)
                        val radius = CornerRadius(corner.toPx(shapeSize, this))
                        for (column in 0 until count) {
                            drawRoundRect(
                                color = if (isVerified(hex, first + column)) status.seed else pending,
                                topLeft = Offset(column * step, 0f),
                                size = shapeSize,
                                cornerRadius = radius,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(
        Modifier
            .size(10.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(color),
    )
}

private fun isVerified(hex: String, piece: Int): Boolean {
    val digit = hex.getOrNull(piece / 4)?.digitToIntOrNull(16) ?: return false
    return digit and (1 shl (3 - piece % 4)) != 0
}
