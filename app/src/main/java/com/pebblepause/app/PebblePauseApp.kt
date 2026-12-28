package com.pebblepause.app

import android.app.Application
import com.pebblepause.app.core.data.PebbleRepository
import com.pebblepause.app.core.data.PreferencesStore
import com.pebblepause.app.core.database.PebbleDatabase
import com.pebblepause.app.services.notifications.NotificationHelper
import com.pebblepause.app.services.usage_tracking.PackageDiscoveryService
import com.pebblepause.app.services.usage_tracking.UsageStatsTracker

class PebblePauseApp : Application() {
    lateinit var repository: PebbleRepository
        private set
    lateinit var usageTracker: UsageStatsTracker
        private set
    lateinit var packageDiscovery: PackageDiscoveryService
        private set

    override fun onCreate() {
        super.onCreate()
        val db = PebbleDatabase.getInstance(this)
        val prefs = PreferencesStore(this)
        repository = PebbleRepository(db, prefs)
        usageTracker = UsageStatsTracker(this)
        packageDiscovery = PackageDiscoveryService(this)
        NotificationHelper.ensureChannels(this)
    }
}
