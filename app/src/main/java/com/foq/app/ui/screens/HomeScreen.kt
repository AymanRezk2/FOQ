package com.foq.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foq.app.MainViewModel
import com.foq.app.R
import com.foq.app.StatsState
import com.foq.app.data.*
import com.foq.app.service.MonitorService
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens
import java.time.LocalTime

@Composable
fun HomeScreen(stats: StatsState, onEditApps: () -> Unit, onOpenStats: () -> Unit) {
    val ctx = LocalContext.current
    val s by FoqStore.settings.collectAsState()
    val live by SessionBus.live.collectAsState()
    val goalMs = s.dailyGoalMin * 60_000L
    val used = if (live.todayMs >= 0 && live.running) maxOf(live.todayMs, stats.totalMs) else stats.totalMs
    val progress = if (goalMs > 0) used.toFloat() / goalMs else 0f
    val over = used > goalMs
    val hour = LocalTime.now().hour
    val greeting = stringResource(if (hour < 12) R.string.home_morning else if (hour < 18) R.string.home_afternoon else R.string.home_evening)
    val daily = remember(s.language, s.disabledCategories, s.customMessages) { MessageEngine(ctx).dailyMessage() }
    val ringColor = when { progress >= 1f -> FoqColors.Coral; progress >= 0.75f -> FoqColors.Sun; else -> FoqColors.Mint }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = FoqDimens.Gutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(FoqDimens.Gap),
    ) {
        Text(greeting, style = MaterialTheme.typography.bodyMedium, color = FoqColors.InkSoft)
        ScreenHeader(stringResource(R.string.home_title))

        if (stats.loaded && !stats.hasPermission) {
            FoqCard(color = FoqColors.CoralSoft, onClick = { ctx.startActivity(Permissions.usageSettings()) }) {
                Text(stringResource(R.string.home_permission), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                FoqButton(stringResource(R.string.home_fix), { ctx.startActivity(Permissions.usageSettings()) }, Modifier.fillMaxWidth())
            }
        }

        // Hero: ring + mascot + goal
        FoqCard(color = FoqColors.SunSoft, sticker = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(progress, Modifier.size(132.dp), color = ringColor) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatDuration(ctx, used), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.home_of_goal, formatDuration(ctx, goalMs)), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Mascot(
                        when { over -> MascotMood.Worried; progress < 0.75f && used > 0 -> MascotMood.Happy; progress >= 0.75f -> MascotMood.Cheeky; else -> MascotMood.Happy },
                        Modifier.size(84.dp),
                    )
                    Text(
                        if (over) stringResource(R.string.home_over, formatDuration(ctx, used - goalMs))
                        else stringResource(R.string.home_remaining, formatDuration(ctx, goalMs - used)),
                        style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            SketchProgressBar(progress, color = ringColor)
        }

        // Status + next reminder
        Row(horizontalArrangement = Arrangement.spacedBy(FoqDimens.GapSmall)) {
            FoqCard(Modifier.weight(1f), color = if (s.monitoringEnabled) FoqColors.MintSoft else FoqColors.Paper, onClick = {
                FoqStore.update { it.copy(monitoringEnabled = !it.monitoringEnabled) }
                MonitorService.sync(ctx)
            }, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot(s.monitoringEnabled)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_status), style = MaterialTheme.typography.labelSmall)
                }
                Text(stringResource(if (s.monitoringEnabled) R.string.home_status_on else R.string.home_status_off), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(if (s.monitoringEnabled) R.string.home_tap_off else R.string.home_tap_on), style = MaterialTheme.typography.bodySmall)
            }
            FoqCard(Modifier.weight(1f), color = FoqColors.LavenderSoft, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DoodleIcon(DoodleIconKind.Clock, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.home_next_warning), style = MaterialTheme.typography.labelSmall)
                }
                val text = when {
                    !s.monitoringEnabled || !live.running -> stringResource(R.string.home_paused)
                    live.warningOnScreen -> stringResource(R.string.home_next_waiting)
                    live.msToWarning != null -> stringResource(R.string.home_next_in, formatCountdown(ctx, live.msToWarning!!))
                    else -> stringResource(R.string.home_next_idle, formatDuration(ctx, s.warnIntervalMin * 60_000L))
                }
                Text(text, style = MaterialTheme.typography.titleLarge)
            }
        }

        // Monitored apps
        SectionHeader(stringResource(R.string.home_apps_title), action = stringResource(R.string.home_apps_edit), onAction = onEditApps)
        if (s.monitoredApps.isEmpty()) {
            FoqCard(onClick = onEditApps) {
                Text(stringResource(R.string.home_apps_empty), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                FoqButton(stringResource(R.string.home_apps_choose), onEditApps, Modifier.fillMaxWidth())
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(s.monitoredApps.toList()) { pkg -> AppIcon(pkg, 52.dp) }
            }
        }

        // Daily message
        MessageCard(daily, color = FoqColors.MintSoft, mood = MascotMood.Happy)
        Spacer(Modifier.height(4.dp))
    }
}
