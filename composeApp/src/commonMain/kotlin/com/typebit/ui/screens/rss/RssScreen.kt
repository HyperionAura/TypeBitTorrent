package com.typebit.ui.screens.rss

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.data.RssFeed
import com.typebit.data.RssItem
import com.typebit.data.RssRepository
import com.typebit.data.fetchRssFeed
import com.typebit.platform.openInBrowser
import com.typebit.ui.theme.TypeBitMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ARTICLES_PER_FEED = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RssScreen(
    onBack: () -> Unit,
    showBack: Boolean = true,
    listBottomPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val scope = rememberCoroutineScope()
    val repo = remember { RssRepository() }
    var feedUrls by remember { mutableStateOf(repo.loadFeedUrls().distinct()) }
    var feeds by remember { mutableStateOf<Map<String, RssFeed>>(emptyMap()) }
    var newUrl by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var refreshJob by remember { mutableStateOf<Job?>(null) }

    fun reload() {
        val urls = feedUrls
        if (urls.isEmpty()) return
        refreshJob?.cancel()
        loading = true
        refreshJob = scope.launch {
            val result = withContext(Dispatchers.IO) {
                urls.mapNotNull { url ->
                    ensureActive()
                    fetchRssFeed(url, 15_000)?.let { it.copy(items = it.items.take(ARTICLES_PER_FEED)) }
                }.associateBy { it.url }
            }
            feeds = result.filterKeys { it in feedUrls }
            loading = false
        }
    }

    fun addFeed() {
        val url = newUrl.trim()
        if (url.isEmpty() || url in feedUrls) return
        feedUrls = feedUrls + url
        repo.saveFeedUrls(feedUrls)
        newUrl = ""
        reload()
    }

    fun removeFeed(url: String) {
        feedUrls = feedUrls - url
        repo.saveFeedUrls(feedUrls)
        feeds = feeds - url
        if (feedUrls.isEmpty()) {
            refreshJob?.cancel()
            loading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RSS 阅读器", style = MaterialTheme.typography.titleLargeEmphasized) },
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { reload() }, enabled = feedUrls.isNotEmpty() && !loading) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            OutlinedTextField(
                value = newUrl,
                onValueChange = { newUrl = it },
                label = { Text("RSS / Atom 地址") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = ::addFeed,
                enabled = newUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("订阅")
            }
            Spacer(Modifier.height(8.dp))
            if (loading) {
                Text("正在刷新…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (feedUrls.isEmpty()) {
                Text(
                    "还没有订阅的源。输入一个 RSS/Atom 地址开始。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = listBottomPadding + 8.dp)) {
                feedUrls.forEach { url ->
                    val feed = feeds[url]
                    val articles = feed?.items.orEmpty()
                    item(key = "feed:$url", contentType = "feed") {
                        FeedHeader(
                            title = feed?.title.orEmpty().ifBlank { url },
                            unavailable = feed == null && !loading,
                            onRemove = { removeFeed(url) },
                            modifier = Modifier.animateItem(TypeBitMotion.emphasized, TypeBitMotion.listPlacement, TypeBitMotion.emphasized),
                        )
                    }
                    items(articles.size, key = { "article:$url\u0000$it" }, contentType = { "article" }) { index ->
                        FeedArticle(
                            article = articles[index], index = index, count = articles.size,
                            modifier = Modifier.animateItem(TypeBitMotion.emphasized, TypeBitMotion.listPlacement, TypeBitMotion.emphasized),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedHeader(title: String, unavailable: Boolean, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.RssFeed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (unavailable) {
                    Text("订阅源暂不可用", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "取消订阅")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FeedArticle(article: RssItem, index: Int, count: Int, modifier: Modifier = Modifier) {
    val link = article.link
    val supportedLink = link.startsWith("https://", ignoreCase = true) || link.startsWith("http://", ignoreCase = true) ||
        link.startsWith("magnet:?", ignoreCase = true)
    SegmentedListItem(
        onClick = { openInBrowser(link) },
        enabled = supportedLink,
        modifier = modifier.fillMaxWidth().padding(bottom = ListItemDefaults.SegmentedGap).heightIn(min = 48.dp),
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        supportingContent = article.pubDate.takeIf { it.isNotBlank() }?.let { date ->
            { Text(date, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
    ) {
        Text(article.title.ifBlank { "（无标题）" }, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
