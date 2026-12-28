package com.pebblepause.app.features.analytics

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.LavenderContainer
import com.pebblepause.app.core.design.MintContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.SkyBlueContainer
import com.pebblepause.app.core.design.TabletMaxWidthContainer

@Composable
fun AnalyticsScreen(state: MainUiState, isWideLayout: Boolean) {
    val entries = state.journalEntries
    val avgDurationSec = if (entries.isEmpty()) 0L else entries.map { it.actualDurationSeconds }.average().toLong()
    val exceeded = entries.count { it.actualDurationSeconds > it.plannedDurationMinutes * 60L }

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Analytics & Insights", style = MaterialTheme.typography.displaySmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PebbleCard(
                    modifier = Modifier.weight(1f),
                    containerColor = SkyBlueContainer.copy(alpha = 0.45f)
                ) {
                    Text("Avg Session", style = MaterialTheme.typography.titleMedium)
                    Text("${avgDurationSec / 60}m ${avgDurationSec % 60}s", style = MaterialTheme.typography.headlineMedium)
                }
                PebbleCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MintContainer.copy(alpha = 0.45f)
                ) {
                    Text("Exceeded Planned", style = MaterialTheme.typography.titleMedium)
                    Text("$exceeded / ${entries.size}", style = MaterialTheme.typography.headlineMedium)
                }
                if (isWideLayout) {
                    PebbleCard(
                        modifier = Modifier.weight(1f),
                        containerColor = LavenderContainer.copy(alpha = 0.45f)
                    ) {
                        Text("7-Day Measured", style = MaterialTheme.typography.titleMedium)
                        Text("${state.weeklyTotalMillis / 60_000L}m", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }

            PebbleCard {
                Text("Intention Breakdown", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                if (entries.isEmpty()) {
                    Text("No sessions logged yet.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val counts = entries.groupingBy { it.intention }.eachCount()
                    counts.forEach { (intent, count) ->
                        val ratio = count.toFloat() / entries.size.toFloat()
                        Text("${intent.label}: $count", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).height(8.dp)
                        )
                    }
                }
            }

            PebbleCard {
                Text("Personal Insights", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                state.insights.forEach { insight ->
                    Text("• $insight", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
