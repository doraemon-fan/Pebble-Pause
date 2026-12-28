package com.pebblepause.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.CoralContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.permissions.PermissionHelper

@Composable
fun SettingsScreen(
    state: MainUiState,
    onRefreshPermissions: () -> Unit,
    onExportData: () -> Unit,
    onClearExport: () -> Unit,
    onDeleteAllData: () -> Unit
) {
    val context = LocalContext.current

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Settings & Privacy", style = MaterialTheme.typography.displaySmall)

            PebbleCard {
                Text("Permissions", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Usage Access: ${if (state.hasUsagePermission) "Granted" else "Not granted"} • " +
                        "Notifications: ${if (state.hasNotificationPermission) "Granted" else "Not granted"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { PermissionHelper.openUsageAccessSettings(context) },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Usage Access Settings") }
                    OutlinedButton(onClick = onRefreshPermissions, modifier = Modifier.height(48.dp)) {
                        Text("Refresh")
                    }
                }
            }

            PebbleCard {
                Text("Privacy & Local Data", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "All session records, intentions, and reflections are stored locally on your device. " +
                        "PebblePause does not require an account or upload personal usage data.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onExportData, modifier = Modifier.height(48.dp)) {
                        Text("Export Journal JSON")
                    }
                    OutlinedButton(onClick = onDeleteAllData, modifier = Modifier.height(48.dp)) {
                        Text("Delete All Journal Data")
                    }
                }
            }

            state.exportedJsonPreview?.let { json ->
                PebbleCard(containerColor = CoralContainer.copy(alpha = 0.2f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Exported JSON Preview", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = onClearExport) { Text("Close") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(json, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
