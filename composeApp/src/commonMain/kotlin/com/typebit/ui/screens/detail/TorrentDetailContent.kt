package com.typebit.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.model.Torrent
import com.typebit.store.AppStore
import com.typebit.ui.theme.TypeBitMotion
import kotlinx.coroutines.launch

private enum class DetailTab(val label: String) {
    INFO("信息"),
    FILES("文件"),
    TRACKERS("Tracker"),
    PEERS("Peers"),
    PIECES("分块"),
    RECEIPTS("回执"),
}

/** Tabbed detail: bottom panel on desktop, full-screen page on mobile, with a scrollable
 * tab row driving a pager (swipe or tap to switch tabs). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TorrentDetailContent(
    torrent: Torrent,
    store: AppStore,
    modifier: Modifier = Modifier,
) {
    val tabs = DetailTab.entries
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
    val tabsState = rememberLazyListState()
    LaunchedEffect(pagerState.settledPage) {
        val selected = pagerState.settledPage
        val layout = tabsState.layoutInfo
        val visible = layout.visibleItemsInfo.any {
            it.index == selected && it.offset >= layout.viewportStartOffset && it.offset + it.size <= layout.viewportEndOffset
        }
        if (!visible) tabsState.animateScrollToItem(selected)
    }

    Column(modifier.fillMaxSize()) {
        LazyRow(
            state = tabsState,
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(tabs, key = { _, tab -> tab.name }) { index, tab ->
                FilledTonalToggleButton(
                    checked = pagerState.currentPage == index,
                    onCheckedChange = { selected ->
                        if (selected) scope.launch { pagerState.animateScrollToPage(index, animationSpec = TypeBitMotion.expressive) }
                    },
                ) { Text(tab.label) }
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (tabs[page]) {
                DetailTab.INFO -> InfoTab(torrent)
                DetailTab.FILES -> FilesTab(torrent, store)
                DetailTab.TRACKERS -> TrackersTab(torrent, store)
                DetailTab.PEERS -> PeersTab(torrent, store)
                DetailTab.PIECES -> PiecesTab(torrent)
                DetailTab.RECEIPTS -> ReceiptsTab(torrent, store)
            }
        }
    }
}

@Composable
internal fun DetailPanel(
    torrent: Torrent,
    store: AppStore,
    onClose: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(torrent.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "关闭详情") }
        }
        TorrentDetailContent(torrent = torrent, store = store, modifier = Modifier.weight(1f))
    }
}
