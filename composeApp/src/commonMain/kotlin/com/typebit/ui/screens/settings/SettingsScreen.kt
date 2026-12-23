package com.typebit.ui.screens.settings

import androidx.compose.animation.AnimatedContent
import com.typebit.ui.theme.TypeBitMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.typebit.store.AppState
import com.typebit.store.AppStore
import com.typebit.ui.i18n.LocalStrings
import com.typebit.ui.i18n.TextKey

private enum class SettingsCategory {
    BEHAVIOR,
    APPEARANCE,
    DOWNLOADS,
    CONNECTION,
    SPEED,
    BIT_TORRENT,
    BACKGROUND,
    WEBUI,
    ADVANCED,
    RSS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: AppState,
    store: AppStore,
    onBack: () -> Unit,
    showBack: Boolean = true,
    listBottomPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val strings = LocalStrings.current
    var category by rememberSaveable { mutableIntStateOf(0) }
    val categories = SettingsCategory.entries
    val onChange: (com.typebit.data.AppSettings) -> Unit = store::updateSettings
    val leftToRight = LocalLayoutDirection.current == LayoutDirection.Ltr

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        strings[TextKey.SETTINGS],
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                },
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings[TextKey.BACK],
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            )
        },
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
        if (maxWidth >= 680.dp) {
            Row(Modifier.fillMaxSize().padding(12.dp)) {
                Column(
                    Modifier
                        .width(212.dp)
                        .fillMaxHeight()
                        .clip(MaterialTheme.shapes.extraLargeIncreased)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                ) {
                    Text(
                        strings[TextKey.CATEGORIES],
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    categories.forEachIndexed { i, c ->
                        NavigationDrawerItem(
                            label = { Text(categoryLabel(c, strings)) },
                            selected = category == i,
                            onClick = { category = i },
                            icon = { Icon(categoryIcon(c), contentDescription = null) },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
                SettingsCategoryPane(categories[category], state, store, onChange, leftToRight, listBottomPadding,
                    Modifier.weight(1f).fillMaxHeight().padding(start = 12.dp))
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                MobileCategoryBar(categories, category) { category = it }
                SettingsCategoryPane(categories[category], state, store, onChange, leftToRight, listBottomPadding,
                    Modifier.weight(1f).fillMaxWidth())
            }
        }
        }
    }
}

@Composable
private fun SettingsCategoryPane(
    selected: SettingsCategory,
    state: AppState,
    store: AppStore,
    onChange: (com.typebit.data.AppSettings) -> Unit,
    leftToRight: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier,
) {
    AnimatedContent(
        targetState = selected,
        modifier = modifier.clipToBounds(),
        transitionSpec = { TypeBitMotion.containerTransition(targetState.ordinal > initialState.ordinal, leftToRight) },
        label = "settingsCategory",
    ) { category ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 900.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp + bottomPadding)) {
                CategoryContent(category, state.settings, onChange, state, store)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MobileCategoryBar(
    categories: List<SettingsCategory>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        categories.forEachIndexed { i, c ->
            FilterChip(
                selected = selected == i,
                onClick = { onSelect(i) },
                label = { Text(categoryLabel(c, LocalStrings.current)) },
                leadingIcon = {
                    Icon(
                        categoryIcon(c),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                shape = MaterialTheme.shapes.large,
            )
        }
    }
}

@Composable
private fun CategoryContent(
    category: SettingsCategory,
    settings: com.typebit.data.AppSettings,
    onChange: (com.typebit.data.AppSettings) -> Unit,
    state: AppState,
    store: AppStore,
) {
    when (category) {
        SettingsCategory.BEHAVIOR -> BehaviorSection(settings, onChange)
        SettingsCategory.APPEARANCE -> AppearanceSection(settings, onChange)
        SettingsCategory.DOWNLOADS -> DownloadsSection(settings, onChange)
        SettingsCategory.CONNECTION -> ConnectionSection(settings, onChange)
        SettingsCategory.SPEED -> SpeedSection(settings, onChange)
        SettingsCategory.BIT_TORRENT -> BitTorrentSection(settings, onChange, state, store)
        SettingsCategory.BACKGROUND -> BackgroundSection(settings, onChange)
        SettingsCategory.WEBUI -> WebUiSection(settings, onChange)
        SettingsCategory.ADVANCED -> AdvancedSection(settings, onChange)
        SettingsCategory.RSS -> RssSection(settings, onChange)
    }
}

private fun categoryIcon(c: SettingsCategory): androidx.compose.ui.graphics.vector.ImageVector = when (c) {
    SettingsCategory.BEHAVIOR -> Icons.Default.Psychology
    SettingsCategory.APPEARANCE -> Icons.Default.Palette
    SettingsCategory.DOWNLOADS -> Icons.Default.Download
    SettingsCategory.CONNECTION -> Icons.Default.Dns
    SettingsCategory.SPEED -> Icons.Default.Speed
    SettingsCategory.BIT_TORRENT -> Icons.Default.Link
    SettingsCategory.BACKGROUND -> Icons.Default.Sync
    SettingsCategory.WEBUI -> Icons.Default.Language
    SettingsCategory.ADVANCED -> Icons.Default.Settings
    SettingsCategory.RSS -> Icons.Default.RssFeed
}

@Composable
private fun categoryLabel(
    category: SettingsCategory,
    strings: com.typebit.ui.i18n.Strings,
): String =
    when (category) {
        SettingsCategory.BEHAVIOR -> strings[TextKey.CATEGORY_BEHAVIOR]
        SettingsCategory.APPEARANCE -> strings[TextKey.CATEGORY_APPEARANCE]
        SettingsCategory.DOWNLOADS -> strings[TextKey.CATEGORY_DOWNLOADS]
        SettingsCategory.CONNECTION -> strings[TextKey.CATEGORY_CONNECTION]
        SettingsCategory.SPEED -> strings[TextKey.CATEGORY_SPEED]
        SettingsCategory.BIT_TORRENT -> strings[TextKey.CATEGORY_BITTORRENT]
        SettingsCategory.BACKGROUND -> strings[TextKey.CATEGORY_BACKGROUND]
        SettingsCategory.WEBUI -> strings[TextKey.CATEGORY_WEBUI]
        SettingsCategory.ADVANCED -> strings[TextKey.CATEGORY_ADVANCED]
        SettingsCategory.RSS -> strings[TextKey.CATEGORY_RSS]
    }
