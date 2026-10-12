package com.passkeycompass.ui.vault

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.passkeycompass.domain.vault.VaultEntryId

private enum class VaultWorkspaceScreen { LIST, DETAIL, EDITOR }

@Composable
fun VaultWorkspace(
    vaultViewModel: VaultViewModel,
    editorViewModel: VaultEditorViewModel,
    onLock: () -> Unit,
    onCopyPassword: (String) -> Boolean,
) {
    var screen by remember { mutableStateOf(VaultWorkspaceScreen.LIST) }

    DisposableEffect(Unit) {
        onDispose { editorViewModel.clear() }
    }
    BackHandler(enabled = screen != VaultWorkspaceScreen.LIST) {
        editorViewModel.clear()
        screen = VaultWorkspaceScreen.LIST
    }

    fun returnToList() {
        editorViewModel.clear()
        vaultViewModel.refresh()
        screen = VaultWorkspaceScreen.LIST
    }

    when (screen) {
        VaultWorkspaceScreen.LIST -> VaultScreen(
            viewModel = vaultViewModel,
            onLock = onLock,
            onAddAccount = {
                editorViewModel.beginNew()
                screen = VaultWorkspaceScreen.EDITOR
            },
            onOpenAccount = { id: VaultEntryId ->
                editorViewModel.beginDetail(id)
                screen = VaultWorkspaceScreen.DETAIL
            },
        )
        VaultWorkspaceScreen.DETAIL -> AccountDetailScreen(
            viewModel = editorViewModel,
            onBack = { returnToList() },
            onEdit = {
                editorViewModel.beginEdit()
                screen = VaultWorkspaceScreen.EDITOR
            },
            onDeleted = { returnToList() },
            onCopyPassword = onCopyPassword,
        )
        VaultWorkspaceScreen.EDITOR -> AccountEditorScreen(
            viewModel = editorViewModel,
            onBack = { returnToList() },
            onSaved = { returnToList() },
        )
    }
}
