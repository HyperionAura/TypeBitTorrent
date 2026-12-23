package com.typebit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.model.Torrent
import com.typebit.model.TorrentStatus
import com.typebit.ui.i18n.LocalStrings
import com.typebit.ui.i18n.TextKey
import com.typebit.ui.util.Format

data class TorrentActions(
    val onRename: () -> Unit,
    val onShare: () -> Unit,
    val onTogglePause: () -> Unit,
    val onDelete: () -> Unit,
)

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun TorrentActionsList(
    torrent: Torrent,
    actions: TorrentActions,
) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val paused = torrent.status == TorrentStatus.PAUSED
    val entries = listOf(
        Triple(TextKey.ACTION_RENAME, Icons.Default.DriveFileRenameOutline, actions.onRename),
        Triple(TextKey.ACTION_SHARE_MAGNET, Icons.Default.Share, actions.onShare),
        Triple(if (paused) TextKey.ACTION_RESUME else TextKey.ACTION_PAUSE,
            if (paused) Icons.Default.PlayArrow else Icons.Default.Pause, actions.onTogglePause),
        Triple(TextKey.ACTION_DELETE, Icons.Default.Delete, actions.onDelete),
    )
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        entries.forEachIndexed { index, (label, icon, onClick) ->
            val color = if (label == TextKey.ACTION_DELETE) colors.error else colors.onSurface
            SegmentedListItem(
                onClick = onClick,
                shapes = ListItemDefaults.segmentedShapes(index, entries.size),
                colors = ListItemDefaults.segmentedColors(containerColor = colors.surfaceContainerLow),
                leadingContent = { Icon(icon, contentDescription = null, tint = color) },
            ) { Text(strings[label], color = color) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentActionsSheet(
    torrent: Torrent,
    actions: TorrentActions,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss, shape = MaterialTheme.shapes.extraLargeIncreased) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text(
                torrent.name,
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            Text(
                "${Format.percent(torrent.progress)} · ${Format.bytes(torrent.sizeBytes)} · " +
                    strings[TextKey.TORRENT_ACTION_SUMMARY]
                        .replace("{seeds}", torrent.seeds.toString())
                        .replace("{peers}", torrent.peers.toString()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(12.dp))
            TorrentActionsList(torrent = torrent, actions = actions)
        }
    }
}

@Composable
fun RenameTorrentDialog(
    initial: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings[TextKey.RENAME_TORRENT]) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                label = { Text(strings[TextKey.NEW_TORRENT_NAME]) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.trim().isNotEmpty()) onConfirm(text.trim()) },
                enabled = text.trim().isNotEmpty(),
            ) { Text(strings[TextKey.CONFIRM]) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings[TextKey.CANCEL]) }
        },
    )
}

@Composable
fun DeleteTorrentDialog(
    torrent: Torrent,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings[TextKey.DELETE_TORRENT]) },
        text = {
            Text(
                strings[TextKey.DELETE_TORRENT_CONFIRMATION]
                    .replace("{name}", torrent.name),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(strings[TextKey.ACTION_DELETE]) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings[TextKey.CANCEL]) }
        },
    )
}
