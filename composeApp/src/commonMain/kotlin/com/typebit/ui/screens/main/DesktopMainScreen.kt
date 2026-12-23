package com.typebit.ui.screens.main

import androidx.compose.animation.AnimatedContent
import com.typebit.ui.theme.TypeBitMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.typebit.ui.components.AddTorrentFab
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.app.Route
import com.typebit.model.TorrentFilter
import com.typebit.model.TorrentStatus
import com.typebit.model.Torrent
import com.typebit.store.AppState
import com.typebit.store.AppStore
import com.typebit.ui.components.EmptyState
import com.typebit.ui.components.StatsDialog
import com.typebit.ui.components.TorrentGrid
import com.typebit.ui.screens.detail.DetailPanel
import com.typebit.ui.util.Format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopMainScreen(
    state: AppState,
    store: AppStore,
    onRoute: (Route) -> Unit,
) {
    var gridMode by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var showStats by remember { mutableStateOf(false) }
    val transferState = rememberSaveableStateHolder()

    var actionsFor by remember { mutableStateOf<com.typebit.model.Torrent?>(null) }
    var renameFor by remember { mutableStateOf<com.typebit.model.Torrent?>(null) }
    var deleteFor by remember { mutableStateOf<com.typebit.model.Torrent?>(null) }

    val selected = state.selectedTorrent
    val visibleCategory = category?.takeIf { it in state.categories }
    val filtered = remember(state.torrents, state.filter, state.searchQuery, visibleCategory) {
        val matches = state.filteredTorrents
        if (visibleCategory == null) matches else matches.filter { it.category.ifBlank { UNCATEGORIZED } == visibleCategory }
    }
    val requestDelete: (Torrent) -> Unit = { torrent ->
        if (state.settings.behavior.confirmOnDelete) deleteFor = torrent
        else store.remove(torrent.hash)
    }

    Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Sidebar(state, store, visibleCategory) { category = it }
        Column(Modifier.weight(1f).fillMaxHeight()) {
            AppTopBar(
                state = state,
                store = store,
                onRoute = onRoute,
                category = visibleCategory,
                visibleCount = filtered.size,
                gridMode = gridMode,
                onToggleGrid = { gridMode = !gridMode },
                onStats = { showStats = true },
                onDelete = { selected?.let(requestDelete) },
            )

            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                AnimatedContent(
                    targetState = when {
                        filtered.isEmpty() -> TransferView.EMPTY
                        gridMode -> TransferView.GRID
                        else -> TransferView.LIST
                    },
                    transitionSpec = { TypeBitMotion.fade() },
                    label = "mainContent",
                    modifier = Modifier.fillMaxSize(),
                ) { view ->
                    when (view) {
                        TransferView.EMPTY -> EmptyState(
                            title = if (state.torrents.isEmpty()) "暂无种子" else "没有匹配的种子",
                            subtitle = if (state.torrents.isEmpty()) "支持 .torrent 文件和磁力链接"
                                else "试试其他筛选条件或搜索词",
                        )
                        TransferView.GRID -> transferState.SaveableStateProvider(view.name) { TorrentGrid(
                            torrents = filtered,
                            onSelect = store::select,
                            modifier = Modifier.fillMaxSize(),
                            selectedHash = state.selectedHash,
                            onActions = { actionsFor = it },
                        ) }
                        TransferView.LIST -> transferState.SaveableStateProvider(view.name) { TorrentTable(
                            torrents = filtered,
                            selectedHash = state.selectedHash,
                            onSelect = store::select,
                            onActions = { actionsFor = it },
                        ) }
                    }
                }
                AddTorrentFab({ onRoute(Route.ADD) }, Modifier.align(Alignment.BottomEnd).padding(16.dp))
            }
            AnimatedContent(
                targetState = selected?.hash,
                transitionSpec = { TypeBitMotion.panel() },
                label = "selectedTorrent",
                modifier = Modifier.fillMaxWidth(),
            ) { hash ->
                val live = state.torrents.firstOrNull { it.hash == hash }
                val initial = remember(hash) { live }
                (live ?: initial)?.let { t ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        DetailPanel(torrent = t, store = store, onClose = { store.select(null) })
                    }
                }
            }

            StatusBar(state = state, store = store)
        }
    }

    if (showStats) {
        StatsDialog(state, store) { showStats = false }
    }

    actionsFor?.let { t ->
        com.typebit.ui.components.TorrentActionsSheet(
            torrent = t,
            actions =
                    com.typebit.ui.components.TorrentActions(
                            onRename = {
                                actionsFor = null
                                renameFor = t
                            },
                            onShare = {
                                actionsFor = null
                                com.typebit.platform.shareText(
                                        t.name,
                                        store.magnetLink(t.hash, t.name),
                                )
                            },
                            onTogglePause = {
                                actionsFor = null
                                if (t.status == TorrentStatus.PAUSED) store.resume(t.hash)
                                else store.pause(t.hash)
                            },
                            onDelete = {
                                actionsFor = null
                                requestDelete(t)
                            },
                    ),
            onDismiss = { actionsFor = null },
        )
    }

    renameFor?.let { t ->
        com.typebit.ui.components.RenameTorrentDialog(
            initial = t.name,
            onConfirm = { name ->
                store.renameTorrent(t.hash, name)
                renameFor = null
            },
            onDismiss = { renameFor = null },
        )
    }

    deleteFor?.let { t ->
        com.typebit.ui.components.DeleteTorrentDialog(
            torrent = t,
            onConfirm = {
                store.remove(t.hash)
                deleteFor = null
            },
            onDismiss = { deleteFor = null },
        )
    }
}

private enum class TransferView { EMPTY, GRID, LIST }

private const val UNCATEGORIZED = "未分类"

@Composable
private fun Sidebar(
    state: AppState,
    store: AppStore,
    category: String?,
    onCategory: (String?) -> Unit,
) {
    val filterCounts = remember(state.torrents) {
        TorrentFilter.entries.associateWith { filter -> state.torrents.count { it.matchesFilter(filter) } }
    }
    val categoryCounts = remember(state.torrents) { state.torrents.groupingBy { it.category.ifBlank { UNCATEGORIZED } }.eachCount() }
    Column(
        Modifier.fillMaxHeight().width(212.dp)
            .clip(MaterialTheme.shapes.extraLargeIncreased)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(10.dp),
    ) {
        // Brand header on an OPAQUE surface so it keeps contrast on any wallpaper.
        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "TypeBitTorrent",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "BitTorrent 客户端",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .padding(top = 10.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            GroupLabel("筛选")
            TorrentFilter.entries.forEach { filter ->
                NavigationDrawerItem(
                    label = { Text(filter.labelRes, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    selected = state.filter == filter,
                    onClick = { store.setFilter(filter) },
                    icon = { Icon(filterIcon(filter), contentDescription = null) },
                    badge = { CountBadge(filterCounts.getValue(filter)) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            GroupLabel("分类")
            NavigationDrawerItem(
                label = { Text("全部分类") }, selected = category == null, onClick = { onCategory(null) },
                icon = { Icon(Icons.Default.AllInbox, contentDescription = null) },
            )
            state.categories.forEach { cat ->
                NavigationDrawerItem(
                    label = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    selected = category == cat,
                    onClick = { onCategory(cat) },
                    icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                    badge = { CountBadge(categoryCounts[cat] ?: 0) },
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.engineRunning) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.engineRunning) "引擎运行中" else "引擎未启动",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
private fun CountBadge(count: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Text(
            "$count",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

private fun filterIcon(f: TorrentFilter): ImageVector = when (f) {
    TorrentFilter.ALL -> Icons.Default.AllInbox
    TorrentFilter.DOWNLOADING -> Icons.Default.ArrowDownward
    TorrentFilter.SEEDING -> Icons.Default.ArrowUpward
    TorrentFilter.COMPLETED -> Icons.Default.CheckCircle
    TorrentFilter.RESUME -> Icons.Default.PlayCircle
    TorrentFilter.PAUSED -> Icons.Default.PauseCircle
    TorrentFilter.ACTIVE -> Icons.Default.Bolt
    TorrentFilter.INACTIVE -> Icons.Default.RemoveCircle
    TorrentFilter.STOPPED -> Icons.Default.Stop
    TorrentFilter.STOPPED_UPLOAD -> Icons.Default.StopCircle
    TorrentFilter.STOPPED_DOWNLOAD -> Icons.Default.StopCircle
    TorrentFilter.CHECKING -> Icons.Default.Sync
    TorrentFilter.ERROR -> Icons.Default.ErrorOutline
}

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun AppTopBar(
    state: AppState,
    store: AppStore,
    onRoute: (Route) -> Unit,
    category: String?,
    visibleCount: Int,
    gridMode: Boolean,
    onToggleGrid: () -> Unit,
    onStats: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.extraLargeIncreased, color = colors.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "传输任务",
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        maxLines = 1,
                    )
                    Text(
                        listOfNotNull(state.filter.labelRes, category, "$visibleCount 个种子").joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { onRoute(Route.SEARCH) }) {
                    Icon(Icons.Default.Search, contentDescription = "搜索种子")
                }
                IconButton(onClick = { onRoute(Route.RSS) }) {
                    Icon(Icons.Default.RssFeed, contentDescription = "RSS")
                }
                IconButton(onClick = onStats) {
                    Icon(Icons.Default.BarChart, contentDescription = "统计")
                }
                IconButton(onClick = { onRoute(Route.SETTINGS) }) {
                    Icon(Icons.Default.Settings, contentDescription = "设置")
                }
                FilledTonalIconButton(onClick = { onRoute(Route.CREATE) }) {
                    Icon(Icons.Default.Build, contentDescription = "制作种子")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = store::setSearch,
                    placeholder = { Text("搜索名称或哈希…") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surfaceContainerHigh,
                        unfocusedContainerColor = colors.surfaceContainerHigh,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    trailingIcon = if (state.searchQuery.isEmpty()) null else {{
                        IconButton(onClick = { store.setSearch("") }) {
                            Icon(Icons.Default.Close, contentDescription = "清空搜索")
                        }
                    }},
                    modifier = Modifier.weight(1f),
                )
                FilledTonalIconButton(
                    enabled = state.torrents.isNotEmpty(),
                    onClick = { state.torrents.filter { it.status != TorrentStatus.SEEDING }.forEach { store.start(it.hash) } },
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "全部开始")
                }
                FilledTonalIconButton(enabled = state.torrents.isNotEmpty(), onClick = {
                    state.torrents.forEach { store.pause(it.hash) }
                }) {
                    Icon(Icons.Default.Pause, contentDescription = "全部暂停")
                }
                FilledTonalIconButton(enabled = state.selectedHash != null, onClick = {
                    state.selectedHash?.let { store.recheck(it) }
                }) {
                    Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = "校验本地数据（做种）")
                }
                IconButton(enabled = state.selectedHash != null, onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除所选")
                }
                FilledTonalIconToggleButton(checked = gridMode, onCheckedChange = { onToggleGrid() }) {
                    Icon(
                        if (gridMode) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                        contentDescription = if (gridMode) "列表视图" else "网格视图",
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBar(state: AppState, store: AppStore) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "已选 ${if (state.selectedHash != null) 1 else 0} / 共 ${state.torrents.size}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("DHT ${state.dhtNodes} 节点", style = MaterialTheme.typography.labelMedium)
                Text("↓ ${Format.speed(state.globalDownRate)}", style = MaterialTheme.typography.labelMedium)
                Text("↑ ${Format.speed(state.globalUpRate)}", style = MaterialTheme.typography.labelMedium)
                if (state.antiLeechCount > 0 && state.settings.bitTorrent.antiLeechEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "反吸血 ${state.antiLeechCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }
            state.lastError?.let { error ->
                Text(error, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 200.dp))
                IconButton(onClick = store::clearError) { Icon(Icons.Default.Close, contentDescription = "关闭") }
            }
        }
    }
}
