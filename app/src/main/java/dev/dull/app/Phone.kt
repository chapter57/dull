package dev.dull.app

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class AppEntry(val pkg: String, val label: String)

/** The installed apps a person can open, sorted by name. No icons: Dull is meant to look plain. */
object Apps {
    fun load(ctx: Context): List<AppEntry> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        return pm.queryIntentActivities(intent, 0)
            .map { AppEntry(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.pkg != ctx.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    fun launch(ctx: Context, pkg: String): Boolean {
        val intent = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return true
    }
}

/**
 * Counts unlocks per day from Android's usage history.
 * Needs "Usage access", which the person turns on in Settings.
 */
object Pickups {
    fun hasAccess(ctx: Context): Boolean {
        val ops = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        return ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            ctx.packageName,
        ) == AppOpsManager.MODE_ALLOWED
    }

    fun countByDay(ctx: Context, days: Long = 14): Map<String, Int> {
        if (!hasAccess(ctx)) return emptyMap()
        val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val zone = ZoneId.systemDefault()
        val start = LocalDate.now().minusDays(days - 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val events = usm.queryEvents(start, System.currentTimeMillis())
        val e = UsageEvents.Event()
        val out = HashMap<String, Int>()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.KEYGUARD_HIDDEN) {
                val day = Instant.ofEpochMilli(e.timeStamp).atZone(zone).toLocalDate().toString()
                out[day] = (out[day] ?: 0) + 1
            }
        }
        return out
    }
}
