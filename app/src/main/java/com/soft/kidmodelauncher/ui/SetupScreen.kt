package com.soft.kidmodelauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.soft.kidmodelauncher.R
import com.soft.kidmodelauncher.data.AppEntry

/** Where the parent chooses which apps appear in kid mode. */
@Composable
fun SetupScreen(
    state: LauncherUiState,
    onSetAllowed: (AppEntry, Boolean) -> Unit,
    onChangePin: () -> Unit,
    onDone: () -> Unit
) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                stringResource(R.string.setup_title),
                Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                stringResource(R.string.setup_hint),
                Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyColumn(Modifier.weight(1f)) {
                items(state.selectableApps, key = { it.packageName }) { app ->
                    val allowed = state.isAllowed(app)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .toggleable(allowed, role = Role.Switch) { onSetAllowed(app, it) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(app.icon, contentDescription = null, Modifier.size(40.dp))
                        Text(app.label, Modifier.weight(1f))
                        Switch(checked = allowed, onCheckedChange = null)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onChangePin) { Text(stringResource(R.string.change_pin)) }
                Button(onClick = onDone) { Text(stringResource(R.string.done)) }
            }
        }
    }
}
