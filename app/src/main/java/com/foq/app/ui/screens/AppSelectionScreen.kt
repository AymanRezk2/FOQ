package com.foq.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.data.*
import com.foq.app.service.MonitorService
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppSelectionScreen(onFinished: (first: Boolean) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val initial = remember { FoqStore.current }
    val selected = remember { mutableStateListOf<String>().also { it.addAll(initial.monitoredApps) } }
    var apps by remember { mutableStateOf<List<AppInfo>?>(null) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { apps = withContext(Dispatchers.IO) { AppCatalog.launcherApps(ctx) } }

    val list = apps
    val filtered = remember(list, query) {
        list?.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) } ?: emptyList()
    }
    val suggested = filtered.filter { it.pkg in AppCatalog.suggested }
    val rest = filtered.filter { it.pkg !in AppCatalog.suggested }

    Column(Modifier.fillMaxSize().padding(horizontal = FoqDimens.Gutter, vertical = 12.dp)) {
        if (initial.onboardingDone) {
            Text(
                "‹ " + stringResource(R.string.back), style = MaterialTheme.typography.labelMedium, color = FoqColors.InkSoft,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onBack).padding(vertical = 6.dp, horizontal = 4.dp),
            )
        }
        ScreenHeader(stringResource(R.string.apps_title), subtitle = stringResource(R.string.apps_subtitle))
        Spacer(Modifier.height(12.dp))

        val shape = RoundedCornerShape(16.dp)
        Box(Modifier.fillMaxWidth().clip(shape).background(FoqColors.Paper).border(FoqDimens.Stroke, FoqColors.Ink, shape).padding(14.dp)) {
            if (query.isEmpty()) Text(stringResource(R.string.apps_search), style = MaterialTheme.typography.bodyLarge, color = FoqColors.InkFaint)
            BasicTextField(query, { query = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyLarge, cursorBrush = SolidColor(FoqColors.Ink), modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(10.dp))

        Box(Modifier.weight(1f)) {
            if (list == null) {
                CenterNote(stringResource(R.string.apps_loading), Modifier.align(Alignment.Center))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (suggested.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.apps_suggested), Modifier.padding(vertical = 6.dp)) }
                        items(suggested, key = { "s" + it.pkg }) { AppPickRow(it, selected) }
                    }
                    item { SectionHeader(stringResource(R.string.apps_all), Modifier.padding(vertical = 6.dp)) }
                    items(rest, key = { it.pkg }) { AppPickRow(it, selected) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        FoqButton(stringResource(R.string.apps_save, selected.size), {
            val first = !initial.onboardingDone
            FoqStore.update {
                it.copy(
                    monitoredApps = selected.toSet(),
                    onboardingDone = true,
                    monitoringEnabled = if (first) selected.isNotEmpty() else it.monitoringEnabled && selected.isNotEmpty(),
                )
            }
            MonitorService.sync(ctx)
            onFinished(first)
        }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun AppPickRow(app: AppInfo, selected: SnapshotStateList<String>) {
    val on = app.pkg in selected
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (on) FoqColors.SunSoft else FoqColors.Cream)
            .clickable { if (on) selected.remove(app.pkg) else selected.add(app.pkg) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app.pkg, 42.dp)
        Spacer(Modifier.width(12.dp))
        Text(app.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1)
        Box(
            Modifier.size(26.dp).clip(CircleShape).background(if (on) FoqColors.Mint else FoqColors.Paper).border(FoqDimens.Stroke, FoqColors.Ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (on) Text("✓", style = MaterialTheme.typography.labelMedium, color = FoqColors.OnAccent) }
    }
}
