package com.passkeycompass.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.theme.CompassMuted

/** Public read-only packaged information; no vault/session/provider access. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).let {
            "Version ${it.versionName} (${it.longVersionCode})"
        }
    }
    val documents = remember {
        listOf(
            "Local data and privacy" to "privacy.txt",
            "Geist fonts · SIL Open Font License" to "geist-ofl.txt",
            "Apache License 2.0" to "apache-2.0.txt",
            "Protocol Buffers · BSD-3-Clause" to "protobuf-license.txt",
            "Resolved dependency notices" to "runtime-notices.txt",
        ).map { (title, name) ->
            title to runCatching { context.assets.open(name).bufferedReader().use { it.readText() } }
                .getOrDefault("Packaged information is unavailable. Rebuild this development app before distribution.").split(Regex("\\n\\s*\\n"))
        }
    }
    BackHandler(onBack = onBack)
    LazyColumn(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { CompassOutlineButton("Back", modifier = Modifier.fillMaxWidth(), onClick = onBack) }
        item { Text("Privacy and open-source notices", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item { Text("Passkey Compass · $version", style = MaterialTheme.typography.bodyMedium, color = CompassMuted) }
        documents.forEach { (title, paragraphs) ->
            item { Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() }) }
            items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium, color = CompassMuted) }
        }
    }
}
