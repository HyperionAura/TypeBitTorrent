package com.typebit.ui.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.typebit.data.AppSettings
import com.typebit.platform.PlatformBackHandler
import com.typebit.store.AppState
import com.typebit.store.AppStore
import com.typebit.ui.i18n.LocalStrings
import com.typebit.ui.i18n.Strings
import com.typebit.ui.i18n.TextKey
import com.typebit.ui.theme.TypeBitMotion

private enum class SettingsCategory(val label: TextKey, val description: TextKey, val icon: ImageVector) {
    APPEARANCE(TextKey.CATEGORY_APPEARANCE, TextKey.SETTINGS_APPEARANCE_SUMMARY, Icons.Rounded.Palette),
    BEHAVIOR(TextKey.CATEGORY_BEHAVIOR, TextKey.SETTINGS_BEHAVIOR_SUMMARY, Icons.Rounded.Tune),
    BACKGROUND(TextKey.CATEGORY_BACKGROUND, TextKey.SETTINGS_BACKGROUND_SUMMARY, Icons.Rounded.Bolt),
    DOWNLOADS(TextKey.CATEGORY_DOWNLOADS, TextKey.SETTINGS_DOWNLOADS_SUMMARY, Icons.Rounded.Download),
    SPEED(TextKey.CATEGORY_SPEED, TextKey.SETTINGS_SPEED_SUMMARY, Icons.Rounded.Speed),
    CONNECTION(TextKey.CATEGORY_CONNECTION, TextKey.SETTINGS_CONNECTION_SUMMARY, Icons.Rounded.Wifi),
    BIT_TORRENT(TextKey.CATEGORY_BITTORRENT, TextKey.SETTINGS_BITTORRENT_SUMMARY, Icons.Rounded.Cloud),
    RSS(TextKey.CATEGORY_RSS, TextKey.SETTINGS_RSS_SUMMARY, Icons.Rounded.RssFeed),
    WEBUI(TextKey.CATEGORY_WEBUI, TextKey.SETTINGS_WEBUI_SUMMARY, Icons.Rounded.Language),
    ADVANCED(TextKey.CATEGORY_ADVANCED, TextKey.SETTINGS_ADVANCED_SUMMARY, Icons.Rounded.Settings),
}

private data class CategoryGroup(val label: TextKey, val entries: List<SettingsCategory>)

private val categoryGroups = listOf(
    CategoryGroup(TextKey.SETTINGS_APP_GROUP, listOf(SettingsCategory.APPEARANCE, SettingsCategory.BEHAVIOR, SettingsCategory.BACKGROUND)),
    CategoryGroup(TextKey.SETTINGS_TRANSFER_GROUP, listOf(SettingsCategory.DOWNLOADS, SettingsCategory.SPEED, SettingsCategory.CONNECTION, SettingsCategory.BIT_TORRENT)),
    CategoryGroup(TextKey.SETTINGS_SERVICES_GROUP, listOf(SettingsCategory.RSS, SettingsCategory.WEBUI, SettingsCategory.ADVANCED)),
)

@Composable
fun SettingsScreen(
    state: AppState,
    store: AppStore,
    onBack: () -> Unit,
    showBack: Boolean = true,
    listBottomPadding: Dp = 0.dp,
    active: Boolean = true,
) {
    var category by rememberSaveable { mutableStateOf<SettingsCategory?>(null) }
    val strings = LocalStrings.current
    val leftToRight = LocalLayoutDirection.current == LayoutDirection.Ltr
    val pages = rememberSaveableStateHolder()
    val update: (AppSettings) -> Unit = remember(store) { store::updateSettings }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 680.dp) {
            val selected = category ?: SettingsCategory.BEHAVIOR
            SettingsPageBar(strings[TextKey.SETTINGS], if (showBack) onBack else null) { padding ->
                Row(
                    Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SettingsSidebar(selected, { category = it }, listBottomPadding)
                    AnimatedContent(
                        targetState = selected,
                        modifier = Modifier.weight(1f).fillMaxHeight().clipToBounds(),
                        transitionSpec = { TypeBitMotion.containerTransition(targetState.ordinal > initialState.ordinal, leftToRight) },
                        label = "settingsCategory",
                    ) { page ->
                        pages.SaveableStateProvider(page.name) {
                            SettingsCategoryPage(page, state, store, update, listBottomPadding)
                        }
                    }
                }
            }
        } else {
            PlatformBackHandler(enabled = active && category != null) { category = null }
            SharedTransitionLayout {
                AnimatedContent(
                    targetState = category,
                    modifier = Modifier.fillMaxSize().clipToBounds(),
                    transitionSpec = { TypeBitMotion.containerTransition(targetState != null, leftToRight) },
                    label = "settingsPage",
                ) { page ->
                    val visibility = this
                    val sharedIcon: @Composable (SettingsCategory) -> Modifier = { item ->
                        Modifier.sharedBounds(
                            rememberSharedContentState(item.name), visibility,
                            boundsTransform = { _, _ -> TypeBitMotion.sharedBounds },
                        )
                    }
                    pages.SaveableStateProvider(page?.name ?: "overview") {
                        if (page == null) {
                            SettingsPageBar(strings[TextKey.SETTINGS], if (showBack) onBack else null, showTitle = showBack) { padding ->
                                SettingsDirectory(
                                    onSelect = { category = it },
                                    bottomPadding = listBottomPadding,
                                    modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                                    showHeading = !showBack,
                                    iconModifier = sharedIcon,
                                )
                            }
                        } else {
                            SettingsPageBar(strings[page.label], { category = null }) { padding ->
                                SettingsCategoryPage(
                                    page, state, store, update, listBottomPadding,
                                    modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                                    iconModifier = sharedIcon(page),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPageBar(
    title: String,
    onBack: (() -> Unit)?,
    showTitle: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical),
        topBar = {
            if (showTitle) {
                TopAppBar(
                    title = { Text(title, style = MaterialTheme.typography.titleLargeEmphasized) },
                    navigationIcon = {
                        if (onBack != null) {
                            FilledTonalIconButton(onClick = onBack, modifier = Modifier.padding(start = 6.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, LocalStrings.current[TextKey.BACK])
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            }
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsDirectory(
    onSelect: (SettingsCategory) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier,
    showHeading: Boolean,
    iconModifier: @Composable (SettingsCategory) -> Modifier,
) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding + 16.dp),
    ) {
        if (showHeading) item(key = "title", contentType = "heading") {
            Text(
                strings[TextKey.SETTINGS],
                modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 16.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineLargeEmphasized,
            )
        }
        categoryGroups.forEach { group ->
            item(key = group.label.name, contentType = "heading") {
                Text(
                    strings[group.label], Modifier.padding(start = 12.dp, top = 12.dp, bottom = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.labelLargeEmphasized, color = MaterialTheme.colorScheme.primary,
                )
            }
            items(group.entries.size, key = { group.entries[it].name }, contentType = { "category" }) { index ->
                val category = group.entries[index]
                SegmentedListItem(
                    onClick = { onSelect(category) },
                    shapes = ListItemDefaults.segmentedShapes(index, group.entries.size),
                    modifier = Modifier.fillMaxWidth().padding(bottom = ListItemDefaults.SegmentedGap),
                    colors = ListItemDefaults.segmentedColors(containerColor = colors.surfaceContainerLow),
                    leadingContent = { CategoryIcon(category, iconModifier(category)) },
                    supportingContent = { Text(strings[category.description]) },
                    trailingContent = { Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) { Text(strings[category.label], style = MaterialTheme.typography.titleMediumEmphasized) }
            }
        }
    }
}

@Composable
private fun SettingsSidebar(selected: SettingsCategory, onSelect: (SettingsCategory) -> Unit, bottomPadding: Dp) {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier.width(218.dp).fillMaxHeight().padding(bottom = 12.dp),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        LazyColumn(contentPadding = PaddingValues(start = 8.dp, top = 8.dp, end = 8.dp, bottom = bottomPadding + 8.dp)) {
            items(SettingsCategory.entries, key = SettingsCategory::name) { category ->
                NavigationDrawerItem(
                    label = { Text(strings[category.label]) },
                    selected = selected == category,
                    onClick = { onSelect(category) },
                    icon = { Icon(category.icon, contentDescription = null) },
                )
            }
        }
    }
}

@Composable
private fun SettingsCategoryPage(
    page: SettingsCategory,
    state: AppState,
    store: AppStore,
    update: (AppSettings) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = bottomPadding + 16.dp),
    ) {
        item(key = "summary", contentType = "summary") {
            val colors = MaterialTheme.colorScheme
            Surface(
                Modifier.widthIn(max = SettingsContentWidth).fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLargeIncreased,
                color = colors.secondaryContainer,
            ) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    CategoryIcon(page, iconModifier, 48.dp)
                    Text(strings[page.description], style = MaterialTheme.typography.titleMediumEmphasized)
                }
            }
        }
        categoryGroups(page, state, strings, store, update)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryIcon(category: SettingsCategory, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val colors = MaterialTheme.colorScheme
    val shape: Shape = if (category == SettingsCategory.APPEARANCE) MaterialShapes.Cookie6Sided.toShape() else MaterialTheme.shapes.large
    Surface(modifier.size(size), shape = shape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            Icon(category.icon, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

private fun LazyListScope.categoryGroups(
    category: SettingsCategory,
    state: AppState,
    strings: Strings,
    store: AppStore,
    update: (AppSettings) -> Unit,
) {
    val settings = state.settings
    when (category) {
        SettingsCategory.BEHAVIOR -> behaviorGroups(settings, strings, update)
        SettingsCategory.APPEARANCE -> appearanceGroups(settings, update)
        SettingsCategory.DOWNLOADS -> downloadGroups(settings, update)
        SettingsCategory.CONNECTION -> connectionGroups(settings, update)
        SettingsCategory.SPEED -> speedGroups(settings, update)
        SettingsCategory.BIT_TORRENT -> bitTorrentGroups(settings, update, state, store)
        SettingsCategory.BACKGROUND -> item("background", "settingsGroup") { BackgroundSection(settings, update) }
        SettingsCategory.WEBUI -> webUiGroups(settings, update)
        SettingsCategory.ADVANCED -> advancedGroups(settings, update)
        SettingsCategory.RSS -> rssGroups(settings, update)
    }
}
