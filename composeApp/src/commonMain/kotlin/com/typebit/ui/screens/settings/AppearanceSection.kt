package com.typebit.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.typebit.data.AppSettings
import com.typebit.data.AppearanceSettings
import com.typebit.data.FontChoice
import com.typebit.data.NavigationGlass
import com.typebit.data.PaletteMode
import com.typebit.data.ThemeMode
import com.typebit.platform.Platform
import com.typebit.platform.rememberWallpaperPicker
import com.typebit.ui.theme.TypeBitMotion
import com.typebit.ui.wallpaper.LocalWallpaperPresentation
import com.typebit.ui.wallpaper.WallpaperLayer
import kotlin.math.roundToInt

internal fun LazyListScope.appearanceGroups(settings: AppSettings, onChange: (AppSettings) -> Unit) {
    val appearance = settings.appearance
    val update: (AppearanceSettings) -> Unit = { onChange(settings.copy(appearance = it)) }

    settingGroup("theme", "主题模式") {
        ThemeChoices(appearance.themeMode) { update(appearance.copy(themeMode = it)) }
        SettingDropdown("配色方案", PaletteMode.entries, appearance.paletteMode, { update(appearance.copy(paletteMode = it)) }) {
            when (it) {
                PaletteMode.SYSTEM -> "系统动态配色（Android 12+）"
                PaletteMode.MONET -> "Monet · Tonal Spot"
                PaletteMode.EXPRESSIVE_2021 -> "Expressive · 2021"
                PaletteMode.EXPRESSIVE_2025 -> "Expressive · 2025"
            }
        }
    }
    settingGroup("font", "字体") {
        SettingDropdown("界面字体", FontChoice.entries, appearance.fontChoice, { update(appearance.copy(fontChoice = it)) }) {
            when (it) {
                FontChoice.DEFAULT -> "Inter · 思源黑体"
                FontChoice.ROBOTO -> "Roboto · 思源黑体"
                FontChoice.OPEN_SANS -> "Open Sans · 思源黑体"
                FontChoice.NOTO_SANS -> "思源黑体"
                FontChoice.SYSTEM -> "系统默认字体"
            }
        }
    }
    if (!Platform.isDesktop) settingGroup("navigation", "导航栏") {
        SettingDropdown("背景效果", NavigationGlass.entries, appearance.navigationGlass, { update(appearance.copy(navigationGlass = it)) }) {
            when (it) {
                NavigationGlass.SOLID -> "纯色"
                NavigationGlass.AERO -> "AeroGlass"
                NavigationGlass.LIQUID -> "LiquidGlass"
                NavigationGlass.GAUSSIAN -> "高斯模糊"
            }
        }
        AnimatedVisibility(appearance.navigationGlass != NavigationGlass.SOLID,
            enter = TypeBitMotion.reveal, exit = TypeBitMotion.collapse) {
            CommitSlider("模糊半径", appearance.navigationBlurDp, 0f..32f, { "${it.roundToInt()} dp" }) {
                update(appearance.copy(navigationBlurDp = it))
            }
        }
    }
    settingGroup("wallpaper", "壁纸") { WallpaperSettings(appearance, update) }
    settingGroup("seed", "动态色彩 (Monet)") { SeedColorSettings(appearance.seedOverride) { update(appearance.copy(seedOverride = it)) } }
}

private data class ThemeChoice(val mode: ThemeMode, val label: String, val icon: ImageVector)

private val themeChoices = listOf(
    ThemeChoice(ThemeMode.SYSTEM, "跟随系统", Icons.Rounded.BrightnessAuto),
    ThemeChoice(ThemeMode.LIGHT, "浅色", Icons.Rounded.LightMode),
    ThemeChoice(ThemeMode.DARK, "深色", Icons.Rounded.DarkMode),
    ThemeChoice(ThemeMode.AMOLED, "AMOLED", Icons.Rounded.Nightlight),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeChoices(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = 2,
    ) {
        themeChoices.forEach { choice ->
            FilledTonalToggleButton(
                checked = selected == choice.mode,
                onCheckedChange = { if (it) onSelect(choice.mode) },
                modifier = Modifier.weight(1f),
                icon = { Icon(choice.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
            ) { Text(choice.label) }
        }
    }
}

@Composable
private fun WallpaperSettings(appearance: AppearanceSettings, update: (AppearanceSettings) -> Unit) {
    var preview by remember { mutableStateOf(false) }
    val pick = rememberWallpaperPicker(appearance.wallpaperPath) { path ->
        update(appearance.copy(wallpaperPath = path, wallpaperEnabled = true))
    }
    SettingSwitch("启用壁纸", "在主题表面后方显示本地图片。", appearance.wallpaperEnabled) {
        update(appearance.copy(wallpaperEnabled = it))
    }
    AnimatedVisibility(appearance.wallpaperEnabled, enter = TypeBitMotion.reveal, exit = TypeBitMotion.collapse) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val filename = appearance.wallpaperPath.substringAfterLast('/').substringAfterLast('\\')
            SettingNote(filename.ifBlank { "尚未选择壁纸" })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = pick) { Text("选择壁纸") }
                if (filename.isNotBlank()) {
                    FilledTonalButton(onClick = { preview = true }) { Text("预览") }
                    TextButton(onClick = { update(appearance.copy(wallpaperPath = "", wallpaperEnabled = false)) }) { Text("清除") }
                }
            }
            SettingDropdown("显示模式", listOf(false, true), appearance.wallpaperFit, { update(appearance.copy(wallpaperFit = it)) }) {
                if (it) "完整显示" else "填充窗口"
            }
            AnimatedVisibility(!appearance.wallpaperFit, enter = TypeBitMotion.reveal, exit = TypeBitMotion.collapse) {
                CommitSlider("垂直对齐", appearance.wallpaperOffsetY, -1f..1f, { "${(it * 100).roundToInt()}%" }) {
                    update(appearance.copy(wallpaperOffsetY = it))
                }
            }
            CommitSlider("模糊半径", appearance.blurRadiusPx, 0f..80f, { "${it.roundToInt()} px" }) {
                update(appearance.copy(blurRadiusPx = it))
            }
            CommitSlider("遮罩强度", appearance.dimAlpha, 0f..0.85f, { "${(it * 100).roundToInt()}%" }) {
                update(appearance.copy(dimAlpha = it))
            }
        }
    }
    if (preview && appearance.wallpaperEnabled) WallpaperPreview { preview = false }
}

@Composable
private fun CommitSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onCommit: (Float) -> Unit,
) {
    val slider = remember(value, range) { SliderState(value.coerceIn(range), trackRange = range) }
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(format(slider.value), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            state = slider,
            onValueChange = { slider.value = it },
            modifier = Modifier.semantics { contentDescription = label },
            onValueChangeFinished = { if (slider.value != value) onCommit(slider.value) },
        )
    }
}

private val seedPresets = listOf(
    "自动取色" to null, "蓝色" to 0xFF0061A4.toInt(), "红色" to 0xFFB3261E.toInt(),
    "橙色" to 0xFFB8490A.toInt(), "绿色" to 0xFF386A20.toInt(), "青色" to 0xFF006A6A.toInt(),
    "紫色" to 0xFF6750A4.toInt(), "粉色" to 0xFF9E315C.toInt(),
)

@Composable
private fun SeedColorSettings(seed: Int?, onSelect: (Int?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        seedPresets.forEach { (name, argb) ->
            val color = argb?.let { Color(it) } ?: colors.secondaryContainer
            val foreground = if (argb == null) colors.onSecondaryContainer else if (color.luminance() < 0.18f) Color.White else Color.Black
            Surface(
                selected = seed == argb,
                onClick = { onSelect(argb) },
                modifier = Modifier.size(48.dp).semantics { contentDescription = name },
                shape = if (seed == argb) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium,
                color = color,
                contentColor = foreground,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (seed == argb || argb == null) {
                        Icon(if (seed == argb) Icons.Rounded.Check else Icons.Rounded.BrightnessAuto, contentDescription = null)
                    }
                }
            }
        }
    }
    var hex by rememberSaveable(seed) {
        mutableStateOf(seed?.let { "#" + it.toUInt().toString(16).padStart(8, '0').uppercase() }.orEmpty())
    }
    val parsed = parseArgb(hex)
    SettingTextField("自定义种子色", hex, { hex = it }, placeholder = "#RRGGBB 或 #AARRGGBB", isError = hex.isNotBlank() && parsed == null)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("自动取色优先使用壁纸", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { onSelect(parsed) }, enabled = parsed != null && parsed != seed) { Text("应用颜色") }
    }
}

internal fun parseArgb(text: String): Int? {
    val value = text.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
    if (value.length != 6 && value.length != 8) return null
    val rgb = value.toUIntOrNull(16) ?: return null
    return (if (value.length == 6) 0xFF000000u or rgb else rgb).toInt()
}

@Composable
private fun WallpaperPreview(onDismiss: () -> Unit) {
    val wallpaper = LocalWallpaperPresentation.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("壁纸预览") },
        confirmButton = { TextButton(onClick = onDismiss) { Text("完成") } },
        text = {
            val message = when {
                wallpaper.bitmap != null -> null
                wallpaper.loading -> "正在准备壁纸…"
                else -> "无法加载此壁纸，请重新选择文件。"
            }
            if (message != null) Text(message) else {
                Box(Modifier.fillMaxWidth().height(260.dp).clip(MaterialTheme.shapes.extraLarge)) {
                    WallpaperLayer(wallpaper) {
                        Surface(
                            Modifier.align(Alignment.BottomStart).padding(12.dp),
                            shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Text("TypeBitTorrent", Modifier.padding(12.dp), style = MaterialTheme.typography.titleMediumEmphasized,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
    )
}
