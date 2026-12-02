package com.foq.app.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import java.time.LocalDate
import java.time.ZoneId

/**
 * Reads REAL foreground time from Android's on-device UsageStats event log.
 * No network, no demo data: if permission is missing, results are empty.
 */
class UsageRepository(context: Context) {
    private val ctx = context.applicationContext
    private val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    companion object {
        const val RESUMED = 1          // ACTIVITY_RESUMED / MOVE_TO_FOREGROUND
        const val PAUSED = 2           // ACTIVITY_PAUSED / MOVE_TO_BACKGROUND
        const val SCREEN_OFF = 16      // SCREEN_NON_INTERACTIVE
        const val KEYGUARD_SHOWN = 17
        const val SHUTDOWN = 26

        fun startOfDay(date: LocalDate): Long =
            date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun hasPermission(): Boolean = Permissions.hasUsageAccess(ctx)

    /** Foreground milliseconds per package between [start] and [end]. */
    fun usage(start: Long, end: Long, packages: Set<String>): Map<String, Long> {
        if (packages.isEmpty() || end <= start || !hasPermission()) return emptyMap()
        val events = try { usm.queryEvents(start, end) } catch (e: Exception) { return emptyMap() } ?: return emptyMap()
        val totals = HashMap<String, Long>()
        val open = HashMap<String, Long>()
        val seen = HashSet<String>()
        val ev = UsageEvents.Event()

        fun add(pkg: String, ms: Long) {
            if (ms > 0) totals[pkg] = (totals[pkg] ?: 0L) + ms
        }
        fun closeAll(ts: Long) {
            open.forEach { (p, s) -> add(p, ts - s) }
            open.clear()
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            val pkg = ev.packageName ?: continue
            val ts = ev.timeStamp
            when (ev.eventType) {
                RESUMED -> {
                    // a different app came to front: close anything still open
                    val others = open.keys.filter { it != pkg }
                    others.forEach { p -> add(p, ts - (open.remove(p) ?: ts)) }
                    if (pkg in packages && !open.containsKey(pkg)) open[pkg] = ts
                    seen += pkg
                }
                PAUSED -> {
                    if (pkg in packages) {
                        val s = open.remove(pkg) ?: if (pkg !in seen) start else null
                        if (s != null) add(pkg, ts - s)
                    }
                    seen += pkg
                }
                SCREEN_OFF, KEYGUARD_SHOWN, SHUTDOWN -> closeAll(ts)
            }
        }
        closeAll(end)
        return totals
    }

    fun todayByApp(packages: Set<String>): Map<String, Long> =
        usage(startOfDay(LocalDate.now()), System.currentTimeMillis(), packages)

    fun todayTotal(packages: Set<String>): Long = todayByApp(packages).values.sum()

    fun dayTotal(date: LocalDate, packages: Set<String>): Long {
        val start = startOfDay(date)
        val end = minOf(startOfDay(date.plusDays(1)), System.currentTimeMillis())
        return usage(start, end, packages).values.sum()
    }

    /** Last 7 days (oldest first), each also saved to the local log. */
    fun week(packages: Set<String>): List<Pair<LocalDate, Long>> {
        val today = LocalDate.now()
        return (6 downTo 0).map { back ->
            val d = today.minusDays(back.toLong())
            val ms = dayTotal(d, packages)
            if (hasPermission()) FoqStore.updateDay(dayKey(d)) { it.copy(usageMs = ms) }
            d to ms
        }
    }

    /** Package currently in the foreground (scans recent events). */
    fun foregroundSince(previous: String?, from: Long, to: Long): String? {
        if (!hasPermission()) return null
        val events = try { usm.queryEvents(from, to) } catch (e: Exception) { return previous } ?: return previous
        var fg = previous
        val ev = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            when (ev.eventType) {
                RESUMED -> fg = ev.packageName
                PAUSED -> if (ev.packageName == fg) fg = null
                SCREEN_OFF, KEYGUARD_SHOWN, SHUTDOWN -> fg = null
            }
        }
        return fg
    }
}
