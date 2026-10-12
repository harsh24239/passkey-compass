package com.passkeycompass.ui.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun VaultScreen(viewModel: VaultViewModel, onLock: () -> Unit, onAddAccount: () -> Unit, onOpenAccount: (VaultEntryId) -> Unit) {
    val state by viewModel.state.collectAsState()
    // One scroll container keeps search/actions reachable on short or large-text screens.
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Your vault", style = MaterialTheme.typography.displaySmall, modifier = Modifier.semantics { heading() })
            Text("${state.summaries.size} ${if (state.query.isBlank()) "saved" else "matching"} ${if (state.summaries.size == 1) "account" else "accounts"}", color = CompassMuted)
        }
        item {
            OutlinedTextField(
                value = state.query, onValueChange = viewModel::setQuery, modifier = Modifier.fillMaxWidth(), singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) }, label = { Text("Search accounts") },
            )
        }
        item {
            CompassOutlineButton("Add account", icon = Icons.Outlined.AddCircleOutline, modifier = Modifier.fillMaxWidth(), onClick = onAddAccount)
            CompassPrimaryButton("Lock vault", icon = Icons.Outlined.Lock, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), onClick = onLock)
        }
        when {
            state.isLoading -> item { Text("Opening encrypted vault…", color = CompassMuted) }
            state.errorMessage != null -> item { CompassNote(checkNotNull(state.errorMessage), error = true) }
            state.summaries.isEmpty() -> item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompassIconTile(Icons.Outlined.Key, large = true)
                    Text(if (state.query.isBlank()) "Your vault is empty" else "No matching accounts", style = MaterialTheme.typography.titleLarge)
                    Text(if (state.query.isBlank()) "Add your first account to the encrypted local vault." else "Try a different search or clear the search field.", color = CompassMuted)
                }
            }
            else -> items(state.summaries, key = { it.id.value }) { summary ->
                CompassCard(Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpenAccount(summary.id) }) {
                    Text(summary.title, style = MaterialTheme.typography.titleMedium)
                    Text(summary.username, style = MaterialTheme.typography.bodyMedium, color = CompassMuted)
                }
            }
        }
    }
}
