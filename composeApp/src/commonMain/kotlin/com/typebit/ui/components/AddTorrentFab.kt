package com.typebit.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun AddTorrentFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    MediumExtendedFloatingActionButton(
        onClick = onClick, modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        icon = { Icon(Icons.Rounded.Add, contentDescription = "添加种子") },
        text = { Text("添加种子") },
    )
}
