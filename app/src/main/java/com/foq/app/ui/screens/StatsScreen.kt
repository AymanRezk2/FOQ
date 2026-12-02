package com.foq.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.StatsState
import com.foq.app.data.AppCatalog
import com.foq.app.data.FoqStore
import com.foq.app.data.dayKey
import com.foq.app.data.formatDuration
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens

@Composable
fun StatsScreen(stats: StatsState) {
    val ctx = LocalContext.current
    val s by FoqStore.settings.collectAsState()
    val log by FoqStore.log.collectAsState()
    val today = log[dayKey()]
    val stops = today?.stops ?: 0
    val goalMs = s.dailyGoalMin * 60_000L
    val progress = if (goalMs > 0) stats.totalMs.toFloat() / goalMs else 0f
    // Estimated saved time: every successful stop ≈ one more warning interval not spent scrolling.
    val savedMs = stops * s.warnIntervalMin * 60_000L
    val mood = when { progress > 1f -> MascotMood.Worried; stats.totalMs == 0L -> MascotMood.Celebrate; progress < 0.75f -> MascotMood.Happy; else -> MascotMood.Cheeky }
    val moodText = stringResource(when { progress > 1f -> R.string.stats_mood_over; progress < 0.75f -> R.string.stats_mood_great; else -> R.string.stats_mood_ok })

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = FoqDimens.Gutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(FoqDimens.Gap),
    ) {
        ScreenHeader(stringResource(R.string.stats_header))

        if (stats.loaded && !stats.hasPermission) {
            MessageCard(stringResource(R.string.stats_no_permission), color = FoqColors.CoralSoft, mood = MascotMood.Sleepy)
        }

        // 1. Hero
        FoqCard(color = FoqColors.SunSoft, sticker = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.stats_total_today), style = MaterialTheme.typography.bodySmall)
                    Text(formatDuration(ctx, stats.totalMs), style = MaterialTheme.typography.displaySmall)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(FoqColors.MintSoft)
                            .border(1.2.dp, FoqColors.Ink, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DoodleIcon(DoodleIconKind.Bolt, Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.stats_saved, formatDuration(ctx, savedMs)), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Mascot(mood, Modifier.size(92.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(moodText, style = MaterialTheme.typography.bodyMedium)
        }

        // 2. Daily goal
        FoqCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(progress, Modifier.size(84.dp), stroke = 11.dp, color = if (progress > 1f) FoqColors.Coral else FoqColors.Mint) {
                    Text(stringResource(R.string.stats_goal_pct, (progress * 100).toInt()), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.stats_goal_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.home_of_goal, formatDuration(ctx, goalMs)).let { formatDuration(ctx, stats.totalMs) + " " + it },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        // 3. Week
        FoqCard {
            Text(stringResource(R.string.stats_week_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            if (stats.week.isEmpty()) {
                CenterNote(stringResource(R.string.stats_no_permission))
            } else {
                val names = stringArrayResource(R.array.week_short)
                val maxMs = maxOf(goalMs, stats.week.maxOf { it.second }, 1L)
                Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    stats.week.forEach { (date, ms) ->
                        val within = ms <= goalMs
                        val frac = (ms.toFloat() / maxMs).coerceIn(0.04f, 1f)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Box(
                                Modifier.width(22.dp).fillMaxHeight(frac * 0.8f).clip(RoundedCornerShape(10.dp))
                                    .background(if (within) FoqColors.Mint else FoqColors.Coral)
                                    .border(1.2.dp, FoqColors.Ink, RoundedCornerShape(10.dp)),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(names[date.dayOfWeek.value - 1], style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Legend(FoqColors.Mint, stringResource(R.string.stats_within))
                    Legend(FoqColors.Coral, stringResource(R.string.stats_over))
                }
            }
        }

        // 4. App breakdown
        FoqCard {
            Text(stringResource(R.string.stats_apps_title), style = MaterialTheme.typography.titleLarge)
            val rows = stats.byApp.entries.sortedByDescending { it.value }.filter { it.value >= 30_000L }
            if (rows.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                CenterNote(stringResource(R.string.stats_apps_empty))
            } else {
                val top = rows.first().value.toFloat()
                val colors = listOf(FoqColors.Sun, FoqColors.Lavender, FoqColors.Mint, FoqColors.Coral, FoqColors.Sky)
                rows.take(6).forEachIndexed { i, (pkg, ms) ->
                    AppUsageRow(pkg, AppCatalog.label(ctx, pkg), formatDuration(ctx, ms), ms / top, colors[i % colors.size])
                }
            }
        }

        // 5. Achievements
        SectionHeader(stringResource(R.string.stats_achievements))
        Row(horizontalArrangement = Arrangement.spacedBy(FoqDimens.GapSmall)) {
            StatTile(stops.toString(), stringResource(R.string.stats_stops), DoodleIconKind.Trophy, FoqColors.LavenderSoft, Modifier.weight(1f))
            StatTile(stats.streak.toString(), stringResource(R.string.stats_streak), DoodleIconKind.Fire, FoqColors.CoralSoft, Modifier.weight(1f))
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun Legend(color: androidx.compose.ui.graphics.Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(color).border(1.dp, FoqColors.Ink, RoundedCornerShape(4.dp)))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}
