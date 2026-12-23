package com.typebit.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentDetailContent(
    torrent: Torrent,
    store: AppStore,
    modifier: Modifier = Modifier,
) {
    val tabs = DetailTab.entries
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }

    Column(modifier.fillMaxSize()) {
        SecondaryScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            edgePadding = 4.dp,
        ) {
            tabs.forEachIndexed { i, t ->
                Tab(
                    selected = pagerState.currentPage == i,
                    onClick = { scope.launch { pagerState.animateScrollToPage(i, animationSpec = TypeBitMotion.expressive) } },
                    text = { Text(t.label) },
                )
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
