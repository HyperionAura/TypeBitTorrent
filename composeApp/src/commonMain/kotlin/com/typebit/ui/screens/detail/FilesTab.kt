@file:Suppress("OVERLOAD_RESOLUTION_AMBIGUITY")

package com.typebit.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.typebit.model.FileEntry
import com.typebit.model.Torrent
import com.typebit.platform.isMediaFile
import com.typebit.platform.isVideoFile
import com.typebit.platform.playMediaFile
import com.typebit.store.AppStore
import com.typebit.ui.components.EmptyState
import com.typebit.ui.components.FileTreeView
import com.typebit.ui.components.TreeLeaf
import com.typebit.ui.components.buildFileTree
import com.typebit.ui.components.findNodeByKey

@Composable
fun FilesTab(torrent: Torrent, store: AppStore, modifier: Modifier = Modifier) {
    val files = torrent.files
    val priorities = torrent.filePriorities
    val hash = torrent.hash
    val saveDir = torrent.saveDir
    val complete = torrent.isComplete
    if (files.isEmpty()) {
        EmptyState(
            title = "暂无文件列表",
            subtitle = if (torrent.metadataReady) "该引擎版本不暴露文件明细" else "磁力链接元数据尚未获取",
        )
        return
    }
    var renamingIndex by remember { mutableStateOf<Int?>(null) }
    var filterText by remember { mutableStateOf("") }
    var previewMsg by remember { mutableStateOf<String?>(null) }
    val renamingFile = renamingIndex?.let(files::getOrNull)

    // While downloading, preview plays the staged ".part" file — the engine verifies
    // pieces head-first, so the head of a video is playable early.
    val previewPath: (FileEntry) -> String = { f ->
        val base = saveDir.trimEnd('/', '\\') + "/" + f.effectivePath
        if (complete) base else "$base.part"
    }
    val previewFile: (Int) -> Unit = { i ->
        val f = files.getOrNull(i)
        if (f != null) {
            previewMsg = null
            val opened = playMediaFile(previewPath(f))
            previewMsg =
                if (opened) null else "暂无可播放数据：文件头尚未下载完成（下载中自动边下边播）"
        }
    }

    if (renamingFile != null) {
        RenameFileDialog(
            file = renamingFile,
            onDismiss = { renamingIndex = null },
            onConfirm = { name ->
                renamingIndex?.let { store.renameFile(hash, it, name) }
                renamingIndex = null
            },
        )
    }

    val fileTree = remember(files) {
        buildFileTree(files.mapIndexed { i, f -> TreeLeaf(i, f.path, f.length) })
    }

    val selectedFiles = remember(files, priorities) {
        files.indices.count { (priorities.getOrNull(it) ?: 1) != 0 }
    }
    val selectionSize = remember(files, priorities, torrent.sizeBytes) { torrent.selectedBytes }
    val hasVideo = remember(files) { files.any { isVideoFile(it.effectivePath) } }

    Column(modifier.fillMaxSize()) {
        Surface(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.largeIncreased,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                "已选 $selectedFiles / ${files.size} 文件 · " +
                        com.typebit.ui.util.Format.targetSizeFull(
                                selectionSize, torrent.sizeBytes
                        ),
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
        }
        if (hasVideo && !complete) {
            Text(
                "▶ 视频支持边下边播：分块按文件顺序下载，文件头完成后即可播放（ts / avi / rmvb / wmv / mp4 / mkv…）",
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
        previewMsg?.let {
            Text(
                it,
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 2,
            )
        }
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            label = { Text("筛选文件") },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        )
        FileTreeView(
            roots = fileTree,
            isSelected = { true },
            priority = { priorities.getOrElse(it) { 1 }.coerceIn(0, 2) },
            onToggleLeaf = { _, _ -> },
            onToggleDir = { _, _ -> },
            onPriorityLeaf = { i, p -> store.setFilePriority(hash, i, p) },
            onPriorityDir = { dirKey, p ->
                // One bulk commit per directory: the engine releases the magnet hold and
                // re-plans the scheduler ONCE instead of once per file.
                val indices = findNodeByKey(fileTree, dirKey)?.leafIndices ?: emptyList()
                store.setFilePriorities(
                    hash,
                    indices.associateWith { p },
                )
            },
            onRename = { renamingIndex = it },
            filter = filterText,
            showSelection = false,
            onPreview = previewFile,
            isVideo = { i -> files.getOrNull(i)?.let { isMediaFile(it.effectivePath) } == true },
            modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp),
        )
    }
}

@Composable
private fun RenameFileDialog(
    file: FileEntry,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember(file) { mutableStateOf(file.effectivePath) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重命名文件") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("新名称") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (file.renamed != null) "原路径：${file.displayPath}" else "下载期间仍写入原名 .part，完成后以新名称保存。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                enabled = text.isNotBlank(),
            ) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

