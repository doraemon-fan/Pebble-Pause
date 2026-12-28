package com.pebblepause.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowWidthSizeClass
import com.pebblepause.app.core.design.PebblePauseTheme
import com.pebblepause.app.features.analytics.AnalyticsScreen
import com.pebblepause.app.features.app_selection.AppsAndConfigScreen
import com.pebblepause.app.features.dashboard.DashboardScreen
import com.pebblepause.app.features.journal.JournalScreen
import com.pebblepause.app.features.onboarding.OnboardingAndPermissionsScreen
import com.pebblepause.app.features.schedules.SchedulesScreen
import com.pebblepause.app.features.sessions.SessionFlowOverlay
import com.pebblepause.app.features.settings.SettingsScreen

enum class TopDestination(val label: String, val icon: ImageVector) {
    DASHBOARD("Home", Icons.Rounded.Home),
    APPS("Apps", Icons.Rounded.Apps),
    JOURNAL("Journal", Icons.Rounded.Book),
    ANALYTICS("Insights", Icons.Rounded.BarChart),
    SCHEDULES("Schedules", Icons.Rounded.Schedule),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PebblePauseTheme {
                PebblePauseRoot()
            }
        }
    }
}

@Composable
fun PebblePauseRoot(viewModel: PebbleViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isWideLayout = adaptiveInfo.windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
    var currentDest by rememberSaveable { mutableStateOf(TopDestination.DASHBOARD) }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        if (!state.settings.onboardingCompleted) {
            OnboardingAndPermissionsScreen(
                hasUsagePermission = state.hasUsagePermission,
                hasNotificationPermission = state.hasNotificationPermission,
                onRefreshPermissions = { viewModel.refreshEnvironment() },
                onComplete = { viewModel.completeOnboarding() }
            )
        } else if (state.activeSession.stage != SessionStage.IDLE) {
            SessionFlowOverlay(
                session = state.activeSession,
                onUpdateSetup = viewModel::updateSessionSetup,
                onBeginLaunch = viewModel::beginLaunchSequence,
                onProceedAfterPause = viewModel::launchTargetAndStartTimer,
                onExtend = viewModel::extendActiveSession,
                onEndForCheckIn = viewModel::endActiveSessionForCheckIn,
                onSubmitCheckIn = viewModel::submitCheckIn,
                onCancel = viewModel::cancelSessionFlow
            )
        } else {
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    TopDestination.entries.forEach { dest ->
                        item(
                            selected = currentDest == dest,
                            onClick = { currentDest = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            ) {
                when (currentDest) {
                    TopDestination.DASHBOARD -> DashboardScreen(
                        state = state,
                        isWideLayout = isWideLayout,
                        onLaunchApp = viewModel::startIntentFlow,
                        onOpenAppSelector = { currentDest = TopDestination.APPS },
                        onRefreshUsage = viewModel::refreshUsageStats
                    )
                    TopDestination.APPS -> AppsAndConfigScreen(
                        state = state,
                        onToggleApp = viewModel::toggleAppMonitoring,
                        onSaveConfig = viewModel::saveAppConfig
                    )
                    TopDestination.JOURNAL -> JournalScreen(state = state)
                    TopDestination.ANALYTICS -> AnalyticsScreen(state = state, isWideLayout = isWideLayout)
                    TopDestination.SCHEDULES -> SchedulesScreen(
                        state = state,
                        onSaveFocusWindow = viewModel::saveFocusWindow,
                        onDeleteFocusWindow = viewModel::deleteFocusWindow,
                        onSaveBedtime = viewModel::saveBedtimeRule,
                        onSaveGroup = viewModel::saveGroup,
                        onDeleteGroup = viewModel::deleteGroup
                    )
                    TopDestination.SETTINGS -> SettingsScreen(
                        state = state,
                        onRefreshPermissions = viewModel::refreshEnvironment,
                        onExportData = viewModel::exportData,
                        onClearExport = viewModel::clearExportPreview,
                        onDeleteAllData = viewModel::deleteAllData
                    )
                }
            }
        }
    }
}
