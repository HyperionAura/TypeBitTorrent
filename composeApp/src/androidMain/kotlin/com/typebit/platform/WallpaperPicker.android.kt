package com.typebit.platform

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberWallpaperPicker(currentPath: String, onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestPath by rememberUpdatedState(currentPath)
    val latestOnPicked by rememberUpdatedState(onPicked)
    var copyJob by remember { mutableStateOf<Job?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val path = latestPath
            copyJob = scope.launch {
                val saved = withContext(Dispatchers.IO) { copyToAppData(context, uri, path) }
                if (saved != null && latestPath == path) latestOnPicked(saved)
            }
        }
    }
    return remember {
        { if (copyJob?.isActive != true) launcher.launch("image/*") }
    }
}

// Copy into app-private storage: a SAF content URI expires, so the wallpaper path must stay valid
// across launches.
private fun copyToAppData(context: Context, uri: Uri, currentPath: String): String? {
    return runCatching {
        val dir = File(Platform.appDataDir(), "wallpaper")
        // Keep the active image readable while replacing the other file.
        val primary = File(dir, "wallpaper")
        val target = if (currentPath == primary.absolutePath) File(dir, "wallpaper-alt") else primary
        val file = AtomicFile(target)
        context.contentResolver.openInputStream(uri)?.use { input ->
            val output = file.startWrite()
            try {
                input.copyTo(output)
                file.finishWrite(output)
            } catch (failure: Exception) {
                file.failWrite(output)
                throw failure
            }
        } ?: return null
        target.absolutePath
    }.getOrNull()
}
