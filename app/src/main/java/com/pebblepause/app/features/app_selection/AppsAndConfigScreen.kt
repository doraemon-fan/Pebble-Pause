package com.pebblepause.app.features.app_selection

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.domain.FrictionMode
import com.pebblepause.app.core.domain.MonitoredAppConfig
import com.pebblepause.app.services.usage_tracking.LaunchableAppInfo

@Composable
fun AppsAndConfigScreen(
    state: MainUiState,
    onToggleApp: (LaunchableAppInfo, Boolean) -> Unit,
    onSaveConfig: (MonitoredAppConfig) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingApp by remember { mutableStateOf<MonitoredAppConfig?>(null) }

    val monitoredMap = state.monitoredApps.associateBy { it.packageName }
    val filteredInstalled = state.installedApps.filter {
        searchQuery.isBlank() || it.displayName.contains(searchQuery, ignoreCase = true) ||
            it.packageName.contains(searchQuery, ignoreCase = true)
    }

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Monitored Applications", style = MaterialTheme.typography.displaySmall)

            editingApp?.let { cfg ->
                AppConfigEditorCard(
                    initial = cfg,
                    onSave = {
                        onSaveConfig(it)
                        editingApp = null
                    },
                    onCancel = { editingApp = null }
                )
            }

            if (state.monitoredApps.isNotEmpty()) {
                Text("Configured Apps", style = MaterialTheme.typography.titleLarge)
                state.monitoredApps.forEach { cfg ->
                    PebbleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cfg.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Budget: ${cfg.dailyBudgetMinutes}m • Pause: ${cfg.pauseDurationSeconds}s (${cfg.frictionMode.label})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = { editingApp = cfg }, modifier = Modifier.height(48.dp)) {
                                Text("Configure")
                            }
                        }
                    }
                }
            }

            Text("Browse Installed Apps", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search apps by name or package") },
                modifier = Modifier.fillMaxWidth()
            )

            filteredInstalled.take(40).forEach { info ->
                val isMonitored = info.packageName in monitoredMap
                PebbleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(info.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                info.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isMonitored,
                            onCheckedChange = { checked -> onToggleApp(info, checked) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppConfigEditorCard(
    initial: MonitoredAppConfig,
    onSave: (MonitoredAppConfig) -> Unit,
    onCancel: () -> Unit
) {
    var budget by remember(initial) { mutableIntStateOf(initial.dailyBudgetMinutes) }
    var pauseSec by remember(initial) { mutableIntStateOf(initial.pauseDurationSeconds) }
    var maxExt by remember(initial) { mutableIntStateOf(initial.maxExtensions) }
    var frictionMode by remember(initial) { mutableStateOf(initial.frictionMode) }

    PebbleCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
        Text("Configure ${initial.displayName}", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Text("Daily Budget: ${budget}m")
        Slider(value = budget.toFloat(), onValueChange = { budget = it.toInt() }, valueRange = 10f..180f)

        Text("Intentional Pause: ${pauseSec}s")
        Slider(value = pauseSec.toFloat(), onValueChange = { pauseSec = it.toInt() }, valueRange = 0f..45f)

        Text("Max Extensions per Session: $maxExt")
        Slider(value = maxExt.toFloat(), onValueChange = { maxExt = it.toInt() }, valueRange = 0f..5f)

        Text("Friction Mode", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrictionMode.entries.forEach { mode ->
                FilterChip(
                    selected = frictionMode == mode,
                    onClick = { frictionMode = mode },
                    label = { Text(mode.label) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            dailyBudgetMinutes = budget,
                            pauseDurationSeconds = pauseSec,
                            maxExtensions = maxExt,
                            frictionMode = frictionMode
                        )
                    )
                },
                modifier = Modifier.height(48.dp)
            ) { Text("Save") }
            Button(onClick = onCancel, modifier = Modifier.height(48.dp)) { Text("Cancel") }
        }
    }
}
