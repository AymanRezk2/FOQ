package com.foq.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.data.*
import com.foq.app.service.MonitorService
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens

@Composable
fun SettingsScreen(onEditApps: () -> Unit, onMessages: () -> Unit) {
    val ctx = LocalContext.current
    val s by FoqStore.settings.collectAsState()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = FoqDimens.Gutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(FoqDimens.Gap),
    ) {
        ScreenHeader(stringResource(R.string.settings_title), subtitle = stringResource(R.string.settings_subtitle))

        // Daily goal
        FoqCard(color = FoqColors.SunSoft) {
            Text(stringResource(R.string.settings_goal), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundStep("−") { FoqStore.update { it.copy(dailyGoalMin = (it.dailyGoalMin - 5).coerceAtLeast(5)) } }
                Text(
                    stringResource(R.string.settings_goal_value, s.dailyGoalMin),
                    style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                )
                RoundStep("+") { FoqStore.update { it.copy(dailyGoalMin = (it.dailyGoalMin + 5).coerceAtMost(600)) } }
            }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.settings_interval), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.settings_interval_hint), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 20, 30).forEach { m ->
                    FoqChip(stringResource(R.string.settings_min_short, m), s.warnIntervalMin == m, { FoqStore.update { it.copy(warnIntervalMin = m) } })
                }
            }
        }

        // Language
        FoqCard {
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ar" to R.string.lang_ar, "en" to R.string.lang_en).forEach { (code, label) ->
                    FoqChip(stringResource(label), s.language == code, {
                        if (s.language != code) {
                            FoqStore.update { it.copy(language = code) }
                            (ctx as? Activity)?.let { a -> (a.application as com.foq.app.FoqApp).createChannels(); a.recreate() }
                        }
                    }, selectedColor = FoqColors.Lavender)
                }
            }
        }

        // Theme
        FoqCard {
            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("light" to R.string.theme_light, "dark" to R.string.theme_dark, "system" to R.string.theme_system).forEach { (m, label) ->
                    FoqChip(stringResource(label), s.themeMode == m, { FoqStore.update { it.copy(themeMode = m) } }, selectedColor = FoqColors.Sun)
                }
            }
        }

        // Roast
        FoqCard(color = if (s.roastMode) FoqColors.CoralSoft else FoqColors.Paper) {
            FoqToggleRow(
                stringResource(R.string.settings_roast), s.roastMode, { v -> FoqStore.update { it.copy(roastMode = v) } },
                subtitle = stringResource(R.string.settings_roast_hint),
            )
            if (s.roastMode) {
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_roast_level), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to R.string.roast_level_1, 2 to R.string.roast_level_2, 3 to R.string.roast_level_3).forEach { (lv, label) ->
                        FoqChip(stringResource(label), s.roastLevel == lv, { FoqStore.update { it.copy(roastLevel = lv) } }, selectedColor = FoqColors.Coral)
                    }
                }
            }
        }

        // Monitoring
        FoqCard {
            FoqToggleRow(
                stringResource(R.string.settings_monitoring), s.monitoringEnabled,
                { v -> FoqStore.update { it.copy(monitoringEnabled = v) }; MonitorService.sync(ctx) },
                subtitle = stringResource(R.string.settings_monitoring_hint),
            )
            SoftDivider()
            FoqToggleRow(
                stringResource(R.string.settings_goal_notifs), s.goalNotifications,
                { v -> FoqStore.update { it.copy(goalNotifications = v) } },
                subtitle = stringResource(R.string.settings_goal_notifs_hint),
            )
            SoftDivider()
            FoqNavRow(
                stringResource(R.string.settings_apps), onEditApps,
                subtitle = stringResource(R.string.settings_apps_count, s.monitoredApps.size), icon = DoodleIconKind.Apps,
            )
            FoqNavRow(
                stringResource(R.string.settings_messages), onMessages,
                subtitle = stringResource(R.string.settings_messages_hint), icon = DoodleIconKind.Chat,
            )
            FoqNavRow(
                stringResource(R.string.settings_permissions), { ctx.startActivity(Permissions.usageSettings()) },
                icon = DoodleIconKind.Shield,
            )
        }

        // Message categories
        FoqCard(color = FoqColors.LavenderSoft) {
            Text(stringResource(R.string.settings_categories), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.settings_categories_hint), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            MsgCategory.values().forEach { c ->
                FoqToggleRow(
                    stringResource(c.labelRes), c.name !in s.disabledCategories,
                    { on -> FoqStore.update { it.copy(disabledCategories = if (on) it.disabledCategories - c.name else it.disabledCategories + c.name) } },
                )
            }
        }

        CenterNote(stringResource(R.string.settings_about))
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun RoundStep(label: String, onClick: () -> Unit) {
    Box(Modifier.width(56.dp)) { FoqButton(label, onClick, Modifier.fillMaxWidth(), FoqButtonStyle.Secondary, horizontalPadding = 0.dp) }
}
