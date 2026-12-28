package com.pebblepause.app.features.journal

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.PebbleMascotBanner
import com.pebblepause.app.core.design.SunshineContainer
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun JournalScreen(state: MainUiState) {
    val formatter = DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault())

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Usage Trigger Journal", style = MaterialTheme.typography.displaySmall)
            Text(
                "Review why you opened apps, how long you stayed, and how you felt afterwards.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (state.journalEntries.isEmpty()) {
                PebbleMascotBanner(
                    title = "No journal entries yet",
                    message = "Open an app through PebblePause and complete a quick check-in to build your reflection log.",
                    accentColor = SunshineContainer
                )
            } else {
                state.journalEntries.forEach { entry ->
                    PebbleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(entry.appDisplayName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                formatter.format(Instant.ofEpochMilli(entry.startedAtMillis)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Intention: ${entry.intention.label}", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Planned: ${entry.plannedDurationMinutes}m • Actual: ${entry.actualDurationSeconds / 60}m ${entry.actualDurationSeconds % 60}s • Extensions: ${entry.extensionsUsed}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (entry.accomplishedOutcome != null || entry.feelingOutcome != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Outcome: ${entry.accomplishedOutcome?.label ?: "-"} • Feeling: ${entry.feelingOutcome?.label ?: "-"}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        entry.note?.let { note ->
                            Spacer(Modifier.height(4.dp))
                            Text("\"$note\"", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
