package com.typebit.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.typebit.ui.i18n.LocalStrings
import com.typebit.ui.i18n.TextKey

internal val SettingsContentWidth = 760.dp

internal fun LazyListScope.settingGroup(key: String, title: String, content: @Composable () -> Unit) {
    item(key, contentType = "settingsGroup") { SectionCard(title, content = content) }
}

@Composable
internal fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.widthIn(max = SettingsContentWidth).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}
@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun SettingSwitch(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shapes = MaterialTheme.shapes
    val colors = MaterialTheme.colorScheme
    SegmentedListItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = ListItemDefaults.shapes(shape = shapes.large, pressedShape = shapes.medium),
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Switch },
        colors = ListItemDefaults.segmentedColors(
            containerColor = colors.surfaceContainer, selectedContainerColor = colors.secondaryContainer,
            selectedContentColor = colors.onSecondaryContainer, selectedSupportingContentColor = colors.onSecondaryContainer,
        ),
        supportingContent = if (description.isNotEmpty()) ({ Text(description) }) else null,
        trailingContent = {
            Switch(checked = checked, onCheckedChange = null, thumbContent = if (checked) ({
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
            }) else null)
        },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) { Text(label, style = MaterialTheme.typography.bodyLarge) }
}

@Composable
fun SettingTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    secret: Boolean = false,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) {{ Text(placeholder) }} else null,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        isError = isError,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun SettingNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String = "",
) {
    var draft by remember { mutableStateOf(value) }
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inline = maxWidth >= 460.dp
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (inline) Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            OutlinedTextField(
                value = if (focused) draft else value,
                onValueChange = {
                    draft = it
                    val input = it.trim()
                    if (input != value && input.toDoubleOrNull()?.isFinite() == true) onValueChange(input)
                },
                label = if (inline) null else ({ Text(label) }),
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = (if (inline) Modifier.width(164.dp).semantics { contentDescription = label } else Modifier.fillMaxWidth())
                    .onFocusChanged { focus ->
                        if (focus.isFocused && !focused) draft = value
                        focused = focus.isFocused
                    },
                suffix = if (suffix.isNotEmpty()) {{ Text(suffix) }} else null,
            )
        }
    }
}
@Composable
fun SettingNote(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> SettingDropdown(
    label: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelOf: (T) -> String,
) {
    var expanded by remember { mutableStateOf(false) }
    val shapes = MaterialTheme.shapes
    SegmentedListItem(
        onClick = { expanded = true },
        shapes = ListItemDefaults.shapes(shape = shapes.large, pressedShape = shapes.medium),
        modifier = Modifier.fillMaxWidth(),
        supportingContent = { Text(labelOf(selected)) },
        trailingContent = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) { Text(label, style = MaterialTheme.typography.bodyLarge) }
    if (expanded) {
        AlertDialog(
            onDismissRequest = { expanded = false },
            title = { Text(label) },
            text = {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    items(options.size) { index ->
                        val option = options[index]
                        SegmentedListItem(
                            selected = option == selected,
                            onClick = {
                                expanded = false
                                if (option != selected) onSelect(option)
                            },
                            shapes = ListItemDefaults.segmentedShapes(index, options.size),
                            leadingContent = { RadioButton(selected = option == selected, onClick = null) },
                        ) { Text(labelOf(option)) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { expanded = false }) { Text(LocalStrings.current[TextKey.CANCEL]) } },
        )
    }
}

/** Fixed-width dropdown for tight rows: unlike a full-width ExposedDropdownMenuBox,
 * it never squeezes its siblings into a sliver that wraps one character per line. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CompactDropdown(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelOf: (T) -> String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.width(84.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
            Text(
                labelOf(selected),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
            Spacer(Modifier.width(2.dp))
            Icon(
                Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(labelOf(opt)) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    },
                )
            }
        }
    }
}
