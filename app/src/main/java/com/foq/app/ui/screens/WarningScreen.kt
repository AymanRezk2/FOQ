package com.foq.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.data.AppCatalog
import com.foq.app.data.formatDuration
import com.foq.app.service.MonitorService
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens

@Composable
fun WarningScreen(
    pkg: String?, message: String, level: Int, sessionMs: Long, preview: Boolean,
    onLeave: () -> Unit, onSnooze: () -> Unit,
) {
    val ctx = LocalContext.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val pop by animateFloatAsState(if (shown) 1f else 0.85f, spring(Spring.DampingRatioMediumBouncy), label = "pop")
    val mood = when { level <= 1 -> MascotMood.Happy; level == 2 -> MascotMood.Cheeky; else -> MascotMood.Worried }
    val bg = when { level <= 1 -> FoqColors.SunSoft; level == 2 -> FoqColors.LavenderSoft; else -> FoqColors.CoralSoft }

    Column(
        Modifier.fillMaxSize().background(FoqColors.Cream).systemBarsPadding().padding(FoqDimens.Gutter),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        FoqCard(Modifier.fillMaxWidth().scale(pop), color = bg, sticker = true, contentPadding = PaddingValues(22.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(150.dp)) {
                    Doodle(DoodleKind.Sparkle, Modifier.align(Alignment.TopStart).size(26.dp))
                    Doodle(DoodleKind.Squiggle, Modifier.align(Alignment.TopEnd).width(44.dp).height(14.dp))
                    Doodle(DoodleKind.Dots, Modifier.align(Alignment.BottomEnd).size(30.dp))
                    Mascot(mood, Modifier.align(Alignment.Center).size(140.dp))
                }
                if (pkg != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(pkg, 30.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.warn_session, formatDuration(ctx, sessionMs), AppCatalog.label(ctx, pkg)),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(message, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.warn_count, level), style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(22.dp))
        FoqButton(stringResource(R.string.warn_leave), onLeave, Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        FoqButton(
            stringResource(R.string.warn_snooze, MonitorService.SNOOZE_MS.div(60_000L).toInt()), onSnooze,
            Modifier.fillMaxWidth(), FoqButtonStyle.Secondary,
        )
        if (preview) {
            Spacer(Modifier.height(10.dp))
            CenterNote(stringResource(R.string.warn_preview))
        }
    }
}
