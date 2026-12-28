package com.pebblepause.app.features.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pebblepause.app.core.design.MintContainer
import com.pebblepause.app.core.design.PebbleCard
import com.pebblepause.app.core.design.PebbleMascotBanner
import com.pebblepause.app.core.design.PebblePauseLogo
import com.pebblepause.app.core.design.SkyBlueContainer
import com.pebblepause.app.core.design.TabletMaxWidthContainer
import com.pebblepause.app.core.permissions.PermissionHelper

@Composable
fun OnboardingAndPermissionsScreen(
    hasUsagePermission: Boolean,
    hasNotificationPermission: Boolean,
    onRefreshPermissions: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefreshPermissions() }

    TabletMaxWidthContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PebblePauseLogo(size = 56.dp)
                Column {
                    Text("Welcome to PebblePause", style = MaterialTheme.typography.displaySmall)
                    Text(
                        "Spend your time in a way you don't regret.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PebbleMascotBanner(
                title = "A friendly companion, not a strict gatekeeper",
                message = "PebblePause helps you notice why you're opening an app, take a brief pause when you want one, and reflect afterwards.",
                accentColor = SkyBlueContainer
            )

            PebbleCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                Text("How PebblePause Works (Quick Tour)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("1. Apps Tab — Pick Instagram, YouTube, Reddit, or any app and set daily budgets & pause rules.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("2. Home Tab — Tap Open on an app to choose your intention, set a timer preset, and take a 15s pause.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("3. Live Session & Check-in — Track your session, use finite extensions if needed, and log a 2-tap reflection.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("4. Schedules & Insights — Configure Focus Windows, Bedtime Guard, Group Budgets, and review local patterns.", style = MaterialTheme.typography.bodyMedium)
            }

            PebbleCard(containerColor = MaterialTheme.colorScheme.surface) {
                Text("1. Usage Access (Recommended)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Used locally via Android UsageStatsManager to measure foreground sessions and daily budgets. " +
                        "Note: Android reports package-level foreground time; launching apps through PebblePause provides the full intentional pause.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { PermissionHelper.openUsageAccessSettings(context) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (hasUsagePermission) "Usage Access Granted" else "Grant Usage Access")
                    }
                    OutlinedButton(onClick = onRefreshPermissions, modifier = Modifier.height(48.dp)) {
                        Text("Refresh Status")
                    }
                }
            }

            PebbleCard(containerColor = MintContainer.copy(alpha = 0.35f)) {
                Text("2. Gentle Notifications", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Allows PebblePause to send quiet session-end, budget, and bedtime reminders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onRefreshPermissions()
                        }
                    },
                    enabled = !hasNotificationPermission,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (hasNotificationPermission) "Notifications Enabled" else "Allow Notifications")
                }
            }

            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Continue to Dashboard")
            }
        }
    }
}
