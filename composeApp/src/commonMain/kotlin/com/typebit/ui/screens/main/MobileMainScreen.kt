@file:Suppress("OVERLOAD_RESOLUTION_AMBIGUITY")
// OverloadResolutionAmbiguity is an IDE false positive from Kotlin Multiplatform expect/actual

package com.typebit.ui.screens.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import com.typebit.ui.theme.TypeBitMotion

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.typebit.ui.components.GlassNavigationBar
import com.typebit.ui.components.GridTorrentCard
import com.typebit.ui.components.usesNavigationBackdrop
import com.typebit.ui.components.AddTorrentFab
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.app.Route
import com.typebit.model.Torrent
import com.typebit.model.TorrentStatus
import com.typebit.platform.PlatformBackHandler
import com.typebit.platform.shareText
import com.typebit.store.AppState
import com.typebit.store.AppStore
import com.typebit.ui.components.DeleteTorrentDialog
import com.typebit.ui.components.EmptyState
import com.typebit.ui.components.RenameTorrentDialog
import com.typebit.ui.components.SpeedPair
import com.typebit.ui.components.StatsDialog
import com.typebit.ui.components.StatusBadge
import com.typebit.ui.components.TorrentActions
import com.typebit.ui.components.TorrentActionsSheet
import com.typebit.ui.components.TorrentProgressBar
import com.typebit.ui.screens.rss.RssScreen
import com.typebit.ui.screens.search.SearchScreen
import com.typebit.ui.screens.settings.SettingsScreen
import com.typebit.ui.util.Format

private enum class MobileSort(val label: String) {
    NAME("按名称"),
    AVAILABILITY("按可用性"),
    DOWN("按下载速度"),
    UP("按上传速度"),
    RATIO("按分享率");

    val comparator: Comparator<Torrent> by lazy {
        when (this) {
            NAME -> compareBy { it.name.lowercase() }
            AVAILABILITY -> compareBy<Torrent> { it.seeds }.thenBy { it.peers }
            DOWN -> compareBy { it.downSpeed }
            UP -> compareBy { it.upSpeed }
            RATIO -> compareBy { it.ratio }
        }
    }
}

/** Destinations in the persistent mobile navigation bar. */
enum class MobileSection(val label: String) {
    TORRENTS("种子"),
    SEARCH("搜索"),
    RSS("RSS"),
    SETTINGS("设置"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MobileMainScreen(
    state: AppState,
    store: AppStore,
    onRoute: (Route) -> Unit,
) {
    var detailHash by rememberSaveable { mutableStateOf<String?>(null) }
    var section by rememberSaveable { mutableStateOf(MobileSection.TORRENTS) }
    var deleteFor by remember { mutableStateOf<Torrent?>(null) }
    val requestDelete: (Torrent) -> Unit = { torrent ->
        if (state.settings.behavior.confirmOnDelete) deleteFor = torrent else store.remove(torrent.hash)
    }

    // Back closes an open detail page (one level up) instead of leaving the app; this
    // handler wins over the route-level one. On a section, back returns to Torrents.
    PlatformBackHandler(enabled = detailHash != null) { detailHash = null }
    PlatformBackHandler(enabled = detailHash == null && section != MobileSection.TORRENTS) {
        section = MobileSection.TORRENTS
    }

    val selected = state.torrents.firstOrNull { it.hash == detailHash }
    LaunchedEffect(detailHash, selected?.hash, state.engineRunning) {
        if (state.engineRunning && selected == null) detailHash = null
    }
    val savedState = rememberSaveableStateHolder()
    val leftToRight = LocalLayoutDirection.current == LayoutDirection.Ltr
    SharedTransitionLayout {
        AnimatedContent(
            targetState = selected?.hash,
            modifier = Modifier.fillMaxSize().clipToBounds(),
            transitionSpec = { TypeBitMotion.containerTransition(targetState != null, leftToRight) },
            label = "torrentDetail",
        ) { hash ->
            val page = this
            val bounds: @Composable (String) -> Modifier = { id ->
                Modifier.sharedBounds(rememberSharedContentState(id), page,
                    boundsTransform = { _, _ -> TypeBitMotion.sharedBounds })
            }
            if (hash == null) {
                savedState.SaveableStateProvider("home") {
                    MobileSections(state, store, onRoute, section, { section = it }, { detailHash = it }, requestDelete, bounds)
                }
            } else {
                val live = state.torrents.firstOrNull { it.hash == hash }
                val initial = remember(hash) { live }
                (live ?: initial)?.let { torrent ->
                    TorrentDetailPage(torrent, store, { detailHash = null }, { requestDelete(torrent) }, bounds(hash))
                }
            }
        }
    }
    deleteFor?.let { torrent ->
        DeleteTorrentDialog(
            torrent = torrent,
            onConfirm = {
                store.remove(torrent.hash)
                deleteFor = null
            },
            onDismiss = { deleteFor = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MobileSections(
    state: AppState,
    store: AppStore,
    onRoute: (Route) -> Unit,
    section: MobileSection,
    onSection: (MobileSection) -> Unit,
    onDetail: (String) -> Unit,
    onDelete: (Torrent) -> Unit,
    bounds: @Composable (String) -> Modifier,
) {
    var gridMode by rememberSaveable { mutableStateOf(false) }
    val appearance = state.settings.appearance
    val backdrop = if (appearance.usesNavigationBackdrop) rememberHazeState() else null
    val sectionState = rememberSaveableStateHolder()
    var showStats by remember { mutableStateOf(false) }

    var sortKey by rememberSaveable { mutableStateOf(MobileSort.NAME) }
    var sortDesc by rememberSaveable { mutableStateOf(false) }

    var actionsFor by remember { mutableStateOf<Torrent?>(null) }
    var renameFor by remember { mutableStateOf<Torrent?>(null) }

    Scaffold(
        floatingActionButton = {
            AnimatedVisibility(
                visible = section == MobileSection.TORRENTS,
                enter = fadeIn(TypeBitMotion.emphasized) + scaleIn(TypeBitMotion.expressive),
                exit = fadeOut(TypeBitMotion.emphasized) + scaleOut(TypeBitMotion.expressive),
            ) {
                AddTorrentFab(onClick = { onRoute(Route.ADD) })
            }
        },
        topBar = {
            // Only Torrents owns the global toolbar; other sections render their own top bar.
            if (section == MobileSection.TORRENTS) {
                TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "TypeBitTorrent",
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showStats = true }) {
                        Icon(Icons.Default.BarChart, contentDescription = "统计")
                    }
                    IconButton(onClick = { onRoute(Route.CREATE) }) {
                        Icon(Icons.Default.Build, contentDescription = "制作种子")
                    }
                    IconButton(onClick = { gridMode = !gridMode }) {
                        Icon(
                            if (gridMode) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (gridMode) "列表视图" else "网格视图",
                        )
                    }
                    var sortMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { sortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "排序")
                        }
                        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            MobileSort.entries.forEach { key ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            key.label,
                                            fontWeight = if (sortKey == key) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    trailingIcon = {
                                        if (sortKey == key) {
                                            Text(if (sortDesc) "↓" else "↑")
                                        }
                                    },
                                    onClick = {
                                        if (sortKey == key) sortDesc = !sortDesc
                                        else {
                                            sortKey = key
                                            sortDesc = false
                                        }
                                        sortMenu = false
                                    },
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("取消排序") },
                                onClick = {
                                    sortKey = MobileSort.NAME
                                    sortDesc = false
                                    sortMenu = false
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            )
            }
        },
        bottomBar = {
            GlassNavigationBar(backdrop, appearance) {
                MobileSection.entries.forEach { s ->
                    ShortNavigationBarItem(
                        selected = section == s,
                        onClick = { onSection(s) },
                        icon = {
                            Icon(
                                when (s) {
                                    MobileSection.TORRENTS -> Icons.Default.Download
                                    MobileSection.SEARCH -> Icons.Default.Search
                                    MobileSection.RSS -> Icons.Default.RssFeed
                                    MobileSection.SETTINGS -> Icons.Default.Settings
                                },
                                contentDescription = null,
                            )
                        },
                        label = { Text(s.label) },
                    )
                }
            }
        },
    ) { padding ->
        val direction = LocalLayoutDirection.current
        val navigationHeight = padding.calculateBottomPadding()
        val overlayPadding = if (backdrop == null) 0.dp else navigationHeight
        val outer = PaddingValues(
            start = padding.calculateStartPadding(direction),
            top = padding.calculateTopPadding(),
            end = padding.calculateEndPadding(direction),
            bottom = navigationHeight - overlayPadding,
        )
        val source = if (backdrop == null) Modifier else Modifier.hazeSource(backdrop)
        AnimatedContent(section, Modifier.fillMaxSize().then(source).clipToBounds().padding(outer)
            .consumeWindowInsets(outer).consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            transitionSpec = { TypeBitMotion.containerTransition(targetState.ordinal > initialState.ordinal, direction == LayoutDirection.Ltr) },
            label = "mobileSection",
        ) { active ->
            sectionState.SaveableStateProvider(active.name) {
            when (active) {
                MobileSection.SEARCH ->
                    SearchScreen(
                        listBottomPadding = overlayPadding,
                        state = state,
                        store = store,
                        onBack = { onSection(MobileSection.TORRENTS) },
                        showBack = false,
                    )
                MobileSection.RSS ->
                    RssScreen(
                        listBottomPadding = overlayPadding,
                        onBack = { onSection(MobileSection.TORRENTS) },
                        showBack = false,
                    )
                MobileSection.SETTINGS ->
                    SettingsScreen(
                        listBottomPadding = overlayPadding,
                        state = state,
                        store = store,
                        onBack = { onSection(MobileSection.TORRENTS) },
                        showBack = false,
                        active = section == MobileSection.SETTINGS,
                    )
                MobileSection.TORRENTS -> {
                    if (state.torrents.isEmpty()) {
                        EmptyState(
                            title = "暂无种子",
                            subtitle = "通过「添加种子」导入 .torrent 或磁力链接",
                            modifier = Modifier.padding(bottom = overlayPadding),
                        )
                    } else {
                        val sorted = remember(state.torrents, sortKey, sortDesc) {
                            val list = state.torrents.sortedWith(sortKey.comparator)
                            if (sortDesc) list.asReversed() else list
                        }
                        LazyVerticalGrid(
                            columns = if (gridMode) GridCells.Adaptive(176.dp) else GridCells.Fixed(1),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = if (gridMode) 12.dp else 0.dp,
                                end = if (gridMode) 12.dp else 0.dp, top = if (gridMode) 12.dp else 0.dp,
                                bottom = overlayPadding + 88.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(if (gridMode) 12.dp else 0.dp),
                        ) {
                            items(sorted, key = { it.hash }) { t ->
                                val item = Modifier.animateItem(TypeBitMotion.emphasized, TypeBitMotion.listPlacement, TypeBitMotion.emphasized)
                                    .then(bounds(t.hash))
                                val open = { onDetail(t.hash) }
                                val actions = { actionsFor = t }
                                if (gridMode) GridTorrentCard(t, open, item, onLongPress = actions)
                                else TorrentCard(t, item, open, actions)
                            }
                        }
                    }
                }
            }
            }
        }
    }

    actionsFor?.let { t ->
        TorrentActionsSheet(
            torrent = t,
            actions =
                    TorrentActions(
                            onRename = {
                                actionsFor = null
                                renameFor = t
                            },
                            onShare = {
                                actionsFor = null
                                shareText(t.name, store.magnetLink(t.hash, t.name))
                            },
                            onTogglePause = {
                                actionsFor = null
                                if (t.status == TorrentStatus.PAUSED) store.resume(t.hash)
                                else store.pause(t.hash)
                            },
                            onDelete = {
                                actionsFor = null
                                onDelete(t)
                            },
                    ),
            onDismiss = { actionsFor = null },
        )
    }

    renameFor?.let { t ->
        RenameTorrentDialog(
            initial = t.name,
            onConfirm = { name ->
                store.renameTorrent(t.hash, name)
                renameFor = null
            },
            onDismiss = { renameFor = null },
        )
    }

    if (showStats) {
        StatsDialog(state, store) { showStats = false }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TorrentCard(
    torrent: Torrent,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val shape = MaterialTheme.shapes.largeIncreased
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    torrent.name,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusBadge(torrent.status)
            }
            Spacer(Modifier.height(8.dp))
            TorrentProgressBar(torrent.progress.toFloat(), torrent.status)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${Format.percent(torrent.progress)} · ${Format.targetSize(torrent.selectedBytes, torrent.sizeBytes)} · Tracker ${torrent.trackers.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                SpeedPair(down = torrent.downSpeed, up = torrent.upSpeed)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TorrentDetailPage(
    torrent: Torrent,
    store: AppStore,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier,
) {
    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).padding(horizontal = 12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraLarge,
            ) {
            Column(modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)) {
            TopAppBar(
                title = {
                    Column {
                        Text(torrent.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${Format.percent(torrent.progress)} · ${Format.eta(torrent.etaSeconds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                windowInsets = WindowInsets(0),
            )
            TorrentProgressBar(torrent.progress.toFloat(), torrent.status,
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp))
            }
            }
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.material3.Button(onClick = {
                    if (torrent.status == com.typebit.model.TorrentStatus.PAUSED) store.resume(torrent.hash) else store.pause(torrent.hash)
                }, Modifier.weight(1f)) {
                    Text(if (torrent.status == com.typebit.model.TorrentStatus.PAUSED) "继续" else "暂停")
                }
                androidx.compose.material3.OutlinedButton(
                    onClick = onDelete,
                    Modifier.weight(1f),
                ) {
                    Text("删除")
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            com.typebit.ui.screens.detail.TorrentDetailContent(torrent = torrent, store = store)
        }
    }
}
