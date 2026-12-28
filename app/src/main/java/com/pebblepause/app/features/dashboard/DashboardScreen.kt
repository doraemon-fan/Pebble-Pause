package com.pebblepause.app.features.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.MainUiState
import com.pebblepause.app.core.design.CoralContainer
import com.pebblepause.app.core.design.LavenderContainer
import com.pebblepause.app.core.design.MintContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.PebbleMascotBanner
import com.pebblepause.app.core.design.SkyBlueContainer
import com.pebblepause.app.core.design.SunshineContainer
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.domain.MonitoredAppConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: MainUiState,
    isWideLayout: Boolean,
    onLaunchApp: (MonitoredAppConfig) -> Unit,
    onOpenAppSelector: () -> Unit,
    onRefreshUsage: () -> Unit
) {
    val totalTodayMinutes = state.todayUsageMillisByPackage.values.sum() / 60_000L
    val totalBudgetMinutes = state.monitoredApps.filter { it.isEnabled }.sumOf { it.dailyBudgetMinutes }

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Today's Balance", style = MaterialTheme.typography.displaySmall)
                    Text(
                        if (state.hasUsagePermission) "Measured locally via UsageStatsManager"
                        else "Grant Usage Access in Settings to measure foreground time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onRefreshUsage, modifier = Modifier.height(48.dp)) {
                    Text("Refresh")
                }
            }

            if (state.monitoredApps.isEmpty()) {
                PebbleMascotBanner(
                    title = "Choose apps you'd like to use more intentionally",
                    message = "Add Instagram, YouTube, Reddit, or any other app to start tracking sessions and daily budgets.",
                    accentColor = SunshineContainer
                )
                Button(onClick = onOpenAppSelector, modifier = Modifier.height(48.dp)) {
                    Text("Select Applications")
                }
            } else {
                // Multi-column summary cards on tablet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PebbleCard(
                        modifier = Modifier.weight(1f),
                        containerColor = SkyBlueContainer.copy(alpha = 0.45f)
                    ) {
                        Text("Today's Usage", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("${totalTodayMinutes}m", style = MaterialTheme.typography.displaySmall)
                        Text(
                            "of ${totalBudgetMinutes}m combined budgets",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    PebbleCard(
                        modifier = Modifier.weight(1f),
                        containerColor = MintContainer.copy(alpha = 0.45f)
                    ) {
                        Text("Logged Sessions", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("${state.journalEntries.size}", style = MaterialTheme.typography.displaySmall)
                        Text("Intentional check-ins recorded", style = MaterialTheme.typography.bodyMedium)
                    }

                    if (isWideLayout) {
                        PebbleCard(
                            modifier = Modifier.weight(1f),
                            containerColor = LavenderContainer.copy(alpha = 0.45f)
                        ) {
                            Text("7-Day Total", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("${state.weeklyTotalMillis / 60_000L}m", style = MaterialTheme.typography.displaySmall)
                            Text("Across monitored apps", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Text("Open Intentionally", style = MaterialTheme.typography.headlineSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    maxItemsInEachRow = if (isWideLayout) 2 else 1
                ) {
                    state.monitoredApps.filter { it.isEnabled }.forEach { appConfig ->
                        val usedMin = (state.todayUsageMillisByPackage[appConfig.packageName] ?: 0L) / 60_000L
                        val progress = (usedMin.toFloat() / appConfig.dailyBudgetMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
                        PebbleCard(
                            modifier = if (isWideLayout) Modifier.fillMaxWidth(0.48f) else Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(appConfig.displayName, style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "${usedMin}m used • ${appConfig.dailyBudgetMinutes}m daily budget",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onLaunchApp(appConfig) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Open")
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                        }
                    }
                }

                PebbleCard(containerColor = CoralContainer.copy(alpha = 0.28f)) {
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
}
