package com.pebblepause.app.services.usage_tracking

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

data class LaunchableAppInfo(
    val packageName: String,
    val displayName: String
)

/**
 * Discovers launchable user applications using Intent.ACTION_MAIN + CATEGORY_LAUNCHER
 * without requiring broad QUERY_ALL_PACKAGES permission.
 */
class PackageDiscoveryService(private val context: Context) {

    fun getLaunchableApps(): List<LaunchableAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        return resolved
            .asSequence()
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                LaunchableAppInfo(packageName = pkg, displayName = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.displayName.lowercase() }
            .toList()
    }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }
}
