package com.foq.app.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.foq.app.MainActivity
import com.foq.app.R
import com.foq.app.WarningActivity
import com.foq.app.data.*
import kotlinx.coroutines.*

class MonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    companion object {
        const val SNOOZE_MS = 3 * 60_000L

        fun sync(ctx: Context) {
            val s = FoqStore.current
            val i = Intent(ctx, MonitorService::class.java)
            if (s.monitoringEnabled && s.monitoredApps.isNotEmpty() && Permissions.hasUsageAccess(ctx)) {
                ContextCompat.startForegroundService(ctx, i)
            } else {
                ctx.stopService(i)
                SessionBus.publish(LiveState(running = false))
            }
        }

        fun postNotice(ctx: Context, id: Int, title: String, text: String) {
            if (!Permissions.canNotify(ctx)) return
            val pi = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = NotificationCompat.Builder(ctx, "foq_alerts")
                .setSmallIcon(R.drawable.ic_notif).setContentTitle(title).setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pi).setAutoCancel(true).build()
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(id, n)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val loc = LocaleHelper.wrap(this)
        val n: Notification = NotificationCompat.Builder(this, "foq_monitor")
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(loc.getString(R.string.notif_running))
            .setOngoing(true)
            .setContentIntent(
                PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            ).build()
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        try { ServiceCompat.startForeground(this, 1, n, type) } catch (e: Exception) { stopSelf(); return START_NOT_STICKY }
        if (job?.isActive != true) job = scope.launch { loop() }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        SessionBus.publish(LiveState(running = false))
        super.onDestroy()
    }

    private suspend fun loop() {
        val repo = UsageRepository(this)
        var fg: String? = null
        var lastQuery = System.currentTimeMillis() - 60_000L
        var sessionStart: Long? = null
        var sessionPkg: String? = null
        var nextWarnAt = 0L
        var level = 0
        var warned = false
        var graceUntil = 0L
        var todayMs = -1L
        var lastToday = 0L

        while (currentCoroutineContext().isActive) {
            val now = System.currentTimeMillis()
            val s = FoqStore.current
            if (!s.monitoringEnabled || s.monitoredApps.isEmpty()) { stopSelf(); return }
            val loc = LocaleHelper.wrap(this)

            fg = repo.foregroundSince(fg, lastQuery, now)
            lastQuery = now - 1000

            if (SessionBus.snoozeRequested) {
                SessionBus.snoozeRequested = false
                nextWarnAt = now + SNOOZE_MS
                graceUntil = now + 5000
                FoqStore.updateDay { it.copy(ignored = it.ignored + 1) }
            }

            val inMonitored = fg != null && fg in s.monitoredApps
            val ours = fg == packageName
            val keep = ours && (SessionBus.warningShowing || now < graceUntil)

            if (inMonitored) {
                if (sessionStart == null) {
                    sessionStart = now
                    nextWarnAt = now + s.warnIntervalMin * 60_000L
                    level = 0
                    warned = false
                }
                sessionPkg = fg
                if (now >= nextWarnAt && !SessionBus.warningShowing) {
                    level++
                    warned = true
                    FoqStore.updateDay { it.copy(warnings = it.warnings + 1) }
                    val dur = formatDuration(loc, now - sessionStart)
                    val msg = MessageEngine(loc).warning(level, dur)
                    SessionBus.warningShowing = true
                    nextWarnAt = now + SNOOZE_MS
                    try {
                        startActivity(
                            Intent(this, WarningActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                .putExtra("pkg", sessionPkg).putExtra("msg", msg)
                                .putExtra("level", level).putExtra("sessionMs", now - sessionStart)
                        )
                    } catch (_: Exception) { SessionBus.warningShowing = false }
                }
            } else if (!keep && sessionStart != null) {
                if (warned) {
                    FoqStore.updateDay { it.copy(stops = it.stops + 1) }
                    postNotice(this, 3, MessageEngine(loc).success(), "")
                }
                sessionStart = null; sessionPkg = null; level = 0; warned = false
            }

            if (now - lastToday > 20_000L) {
                lastToday = now
                todayMs = repo.todayTotal(s.monitoredApps)
                FoqStore.updateDay { it.copy(usageMs = todayMs) }
                checkGoal(loc, s, todayMs)
            }

            SessionBus.publish(
                LiveState(
                    running = true, currentPkg = sessionPkg,
                    sessionMs = sessionStart?.let { now - it } ?: 0L,
                    msToWarning = sessionStart?.let { (nextWarnAt - now).coerceAtLeast(0) },
                    warningOnScreen = SessionBus.warningShowing, todayMs = todayMs,
                )
            )
            delay(2000)
        }
    }

    private fun checkGoal(loc: Context, s: FoqSettings, todayMs: Long) {
        if (!s.goalNotifications || s.dailyGoalMin <= 0) return
        val pct = (todayMs * 100 / (s.dailyGoalMin * 60_000L)).toInt()
        val d = dayKey()
        val title = loc.getString(R.string.notif_today, formatDuration(loc, todayMs), formatDuration(loc, s.dailyGoalMin * 60_000L))
        if (pct >= 100 && !FoqStore.flag("g100_$d")) {
            FoqStore.setFlag("g100_$d"); FoqStore.setFlag("g75_$d")
            MessageEngine(loc).goal(100)?.let { postNotice(this, 2, it, title) }
        } else if (pct in 75..99 && !FoqStore.flag("g75_$d")) {
            FoqStore.setFlag("g75_$d")
            MessageEngine(loc).goal(75)?.let { postNotice(this, 2, it, title) }
        }
    }
}
