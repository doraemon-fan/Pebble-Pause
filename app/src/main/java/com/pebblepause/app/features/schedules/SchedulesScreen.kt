package com.pebblepause.app.features.schedules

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.LavenderContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.domain.AppGroup
import com.pebblepause.app.core.domain.BedtimeRule
import com.pebblepause.app.core.domain.FocusWindow
import java.util.UUID

@Composable
fun SchedulesScreen(
    state: MainUiState,
    onSaveFocusWindow: (FocusWindow) -> Unit,
    onDeleteFocusWindow: (String) -> Unit,
    onSaveBedtime: (BedtimeRule) -> Unit,
    onSaveGroup: (AppGroup) -> Unit,
    onDeleteGroup: (String) -> Unit
) {
    var newWindowName by remember { mutableStateOf("Morning Focus") }

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Focus, Bedtime & Groups", style = MaterialTheme.typography.displaySmall)

            // Bedtime Guard
            PebbleCard(containerColor = LavenderContainer.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bedtime Guard", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${state.bedtimeRule.startHour}:${state.bedtimeRule.startMinute.toString().padStart(2, '0')} – " +
                                "${state.bedtimeRule.endHour}:${state.bedtimeRule.endMinute.toString().padStart(2, '0')} • ${state.bedtimeRule.pauseSeconds}s pause",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = state.bedtimeRule.enabled,
                        onCheckedChange = { onSaveBedtime(state.bedtimeRule.copy(enabled = it)) }
                    )
                }
            }

            // Focus Windows
            PebbleCard {
                Text("Focus Windows", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newWindowName,
                        onValueChange = { newWindowName = it },
                        label = { Text("Window name") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSaveFocusWindow(
                                FocusWindow(
                                    id = UUID.randomUUID().toString(),
                                    name = newWindowName.ifBlank { "Focus Window" },
                                    startHour = 9,
                                    startMinute = 0,
                                    endHour = 12,
                                    endMinute = 0,
                                    daysOfWeek = setOf(1, 2, 3, 4, 5),
                                    enabled = true,
                                    pauseSeconds = 15
                                )
                            )
                        },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Add 9–12") }
                }
                Spacer(Modifier.height(12.dp))
                state.focusWindows.forEach { fw ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fw.name, style = MaterialTheme.typography.titleMedium)
                            Text("${fw.startHour}:00 – ${fw.endHour}:00 (${fw.pauseSeconds}s pause)", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Switch(checked = fw.enabled, onCheckedChange = { onSaveFocusWindow(fw.copy(enabled = it)) })
                            OutlinedButton(onClick = { onDeleteFocusWindow(fw.id) }) { Text("Remove") }
                        }
                    }
                }
            }

            // App Groups
            PebbleCard {
                Text("Application Groups (Combined Budgets)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val pkgs = state.monitoredApps.take(2).map { it.packageName }.toSet()
                        onSaveGroup(
                            AppGroup(
                                id = UUID.randomUUID().toString(),
                                name = "Short-form content",
                                packageNames = pkgs,
                                combinedDailyBudgetMinutes = 60
                            )
                        )
                    },
                    enabled = state.monitoredApps.isNotEmpty(),
                    modifier = Modifier.height(48.dp)
                ) { Text("Create Group from Selected Apps") }
                Spacer(Modifier.height(10.dp))
                state.appGroups.forEach { group ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.name, style = MaterialTheme.typography.titleMedium)
                            Text("${group.packageNames.size} apps • ${group.combinedDailyBudgetMinutes}m combined budget", style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedButton(onClick = { onDeleteGroup(group.id) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}
