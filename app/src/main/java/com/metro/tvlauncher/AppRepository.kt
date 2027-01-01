package com.metro.tvlauncher

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

data class MetroApp(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val banner: Drawable?,
    val launchIntent: Intent?,
    val tileSpanCols: Int = 1
)

object AppRepository {
    fun loadInstalledApps(context: Context): List<MetroApp> {
        val pm = context.packageManager
        val appMap = linkedMapOf<String, MetroApp>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val mobileIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveList = pm.queryIntentActivities(leanbackIntent, 0) +
                pm.queryIntentActivities(mobileIntent, 0)

        for (info in resolveList) {
            val pkg = info.activityInfo.packageName
            if (pkg == context.packageName || appMap.containsKey(pkg)) continue

            val label = info.loadLabel(pm).toString()
            val icon = info.loadIcon(pm)
            val banner = try {
                info.activityInfo.loadBanner(pm)
            } catch (_: Exception) {
                null
            }

            val launchIntent = pm.getLeanbackLaunchIntentForPackage(pkg)
                ?: pm.getLaunchIntentForPackage(pkg)

            appMap[pkg] = MetroApp(
                label = label,
                packageName = pkg,
                icon = icon,
                banner = banner,
                launchIntent = launchIntent
            )
        }
        return appMap.values.sortedBy { it.label.lowercase() }
    }
}
