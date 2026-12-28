package com.pebblepause.app.features.sessions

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pebblepause.app.ActiveSessionState
import com.pebblepause.app.SessionStage
import com.pebblepause.app.core.design.MintContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.SkyBlueContainer
import com.pebblepause.app.core.design.SunshineContainer
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.domain.CheckInOutcome
import com.pebblepause.app.core.domain.FeelingOutcome
import com.pebblepause.app.core.domain.SessionIntention

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionFlowOverlay(
    session: ActiveSessionState,
    onUpdateSetup: (SessionIntention, String, Int) -> Unit,
    onBeginLaunch: () -> Unit,
    onProceedAfterPause: () -> Unit,
    onExtend: () -> Unit,
    onEndForCheckIn: () -> Unit,
    onSubmitCheckIn: (CheckInOutcome?, FeelingOutcome?, String?) -> Unit,
    onCancel: () -> Unit
) {
    val appConfig = session.app ?: return

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        when (session.stage) {
            SessionStage.INTENT_AND_PRESET -> {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("Opening ${appConfig.displayName}", style = MaterialTheme.typography.displaySmall)

                    PebbleCard(containerColor = SunshineContainer.copy(alpha = 0.45f)) {
                        Text("Why are you opening ${appConfig.displayName}?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SessionIntention.entries.forEach { intent ->
                                FilterChip(
                                    selected = session.intention == intent,
                                    onClick = { onUpdateSetup(intent, session.customIntentionText, session.plannedMinutes) },
                                    label = { Text(intent.label) }
                                )
                            }
                        }
                        if (session.intention == SessionIntention.CUSTOM) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = session.customIntentionText,
                                onValueChange = { onUpdateSetup(session.intention, it, session.plannedMinutes) },
                                label = { Text("Your intention") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    PebbleCard {
                        Text("Intended Session Duration", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            appConfig.sessionPresetsMinutes.forEach { mins ->
                                FilterChip(
                                    selected = session.plannedMinutes == mins,
                                    onClick = { onUpdateSetup(session.intention, session.customIntentionText, mins) },
                                    label = { Text("${mins}m") }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onBeginLaunch, modifier = Modifier.height(52.dp)) {
                            Text("Continue")
                        }
                        OutlinedButton(onClick = onCancel, modifier = Modifier.height(52.dp)) {
                            Text("Never mind")
                        }
                    }
                }
            }

            SessionStage.PAUSING -> {
                val totalPause = (session.decision?.pauseSeconds ?: 15).coerceAtLeast(1)
                val progress = 1f - (session.pauseRemainingSeconds.toFloat() / totalPause.toFloat())
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        session.decision?.reasonTitle ?: "Take a moment",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    CircularProgressIndicator(progress = { progress }, modifier = Modifier.padding(8.dp))
                    Text("${session.pauseRemainingSeconds}s", style = MaterialTheme.typography.displaySmall)

                    PebbleCard(containerColor = SkyBlueContainer.copy(alpha = 0.4f)) {
                        Text("Intention: ${session.intention.label}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(session.intention.reflectiveMessage, style = MaterialTheme.typography.bodyLarge)
                        session.decision?.let { dec ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                dec.reasonExplanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            dec.budgetWarning?.let { warn ->
                                Spacer(Modifier.height(6.dp))
                                Text(warn, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onProceedAfterPause,
                            enabled = session.pauseRemainingSeconds == 0,
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text(if (session.pauseRemainingSeconds == 0) "Open ${appConfig.displayName}" else "Wait ${session.pauseRemainingSeconds}s")
                        }
                        OutlinedButton(onClick = onCancel, modifier = Modifier.height(52.dp)) {
                            Text("Skip opening")
                        }
                    }
                }
            }

            SessionStage.ACTIVE -> {
                val totalPlannedSec = (session.plannedMinutes + session.extensionsUsed * appConfig.extensionStepMinutes) * 60L
                val remainingSec = (totalPlannedSec - session.elapsedSeconds).coerceAtLeast(0L)
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("${appConfig.displayName} Session Active", style = MaterialTheme.typography.displaySmall)
                    PebbleCard(containerColor = MintContainer.copy(alpha = 0.45f)) {
                        Text("Intention: ${session.intention.label}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Elapsed: ${session.elapsedSeconds / 60}m ${session.elapsedSeconds % 60}s",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            "Remaining: ${remainingSec / 60}m ${remainingSec % 60}s • Extensions used: ${session.extensionsUsed}/${appConfig.maxExtensions}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onExtend,
                            enabled = session.extensionsUsed < appConfig.maxExtensions,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Extend +${appConfig.extensionStepMinutes}m")
                        }
                        Button(onClick = onEndForCheckIn, modifier = Modifier.height(48.dp)) {
                            Text("End Session & Check-in")
                        }
                    }
                }
            }

            SessionStage.CHECK_IN -> {
                var accomplished by remember { mutableStateOf<CheckInOutcome?>(null) }
                var feeling by remember { mutableStateOf<FeelingOutcome?>(null) }
                var note by remember { mutableStateOf("") }

                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("Quick Check-in", style = MaterialTheme.typography.displaySmall)

                    PebbleCard {
                        Text("Did you accomplish what you intended?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CheckInOutcome.entries.forEach { opt ->
                                FilterChip(
                                    selected = accomplished == opt,
                                    onClick = { accomplished = opt },
                                    label = { Text(opt.label) }
                                )
                            }
                        }
                    }

                    PebbleCard {
                        Text("How do you feel now?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FeelingOutcome.entries.forEach { opt ->
                                FilterChip(
                                    selected = feeling == opt,
                                    onClick = { feeling = opt },
                                    label = { Text(opt.label) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Optional short note") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onSubmitCheckIn(accomplished, feeling, note) },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Save Reflection") }
                        OutlinedButton(
                            onClick = { onSubmitCheckIn(null, null, null) },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Dismiss") }
                    }
                }
            }

            SessionStage.IDLE -> Unit
        }
    }
}
