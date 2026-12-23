package com.typebit.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.model.Torrent
import com.typebit.model.TorrentStatus
import com.typebit.ui.theme.TypeBitThemeColors
import com.typebit.ui.theme.TypeBitMotion
import com.typebit.ui.util.Format

@Composable
fun TorrentGrid(
    torrents: List<Torrent>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedHash: String? = null,
    onActions: ((Torrent) -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(240.dp),
        modifier = modifier,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(torrents, key = { it.hash }) { t ->
            GridTorrentCard(
                torrent = t,
                onClick = { onSelect(t.hash) },
                modifier = Modifier.animateItem(TypeBitMotion.emphasized, TypeBitMotion.listPlacement, TypeBitMotion.emphasized),
                isSelected = selectedHash?.let { it == t.hash },
                onLongPress = onActions?.let { { it(t) } },
            )
        }
    }
}

@Composable
internal fun GridTorrentCard(
    torrent: Torrent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean? = null,
    onLongPress: (() -> Unit)? = null,
) {
    val shape = MaterialTheme.shapes.largeIncreased
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth().clip(shape)
            .semantics { isSelected?.let { selected = it } }
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected == true) colors.secondaryContainer else colors.surfaceContainerLow,
        ),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = MaterialTheme.shapes.medium, color = colors.primaryContainer) {
                    Icon(Icons.AutoMirrored.Filled.InsertDriveFile, contentDescription = null,
                        modifier = Modifier.padding(9.dp).size(18.dp))
                }
                StatusBadge(torrent.status)
            }
            Spacer(Modifier.height(8.dp))
            Text(torrent.name, style = MaterialTheme.typography.titleSmallEmphasized,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            TorrentProgressBar(torrent.progress.toFloat(), torrent.status)
            Spacer(Modifier.height(6.dp))
            Text(
                "${Format.percent(torrent.progress)} · ${Format.targetSize(torrent.selectedBytes, torrent.sizeBytes)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "↓ ${Format.speed(torrent.downSpeed)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TypeBitThemeColors.status.download,
                )
                Text(
                    "↑ ${Format.speed(torrent.upSpeed)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TypeBitThemeColors.status.seed,
                )
            }
            if (torrent.status == TorrentStatus.SEEDING) {
                Text(
                    "做种 · 分享率 ${Format.ratio(torrent.ratio)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TypeBitThemeColors.status.seed,
                )
            }
        }
    }
}
