package com.foq.app.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.foq.app.R
import com.foq.app.data.FoqStore
import com.foq.app.data.Permissions
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val lang by FoqStore.settings.collectAsState()
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().padding(horizontal = FoqDimens.Gutter, vertical = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ar" to R.string.lang_ar, "en" to R.string.lang_en).forEach { (c, l) ->
                    FoqChip(stringResource(l), lang.language == c, {
                        if (lang.language != c) {
                            FoqStore.update { it.copy(language = c) }
                            (ctx as? Activity)?.let { a -> (a.application as com.foq.app.FoqApp).createChannels(); a.recreate() }
                        }
                    }, selectedColor = FoqColors.Lavender)
                }
            }
            if (step < 3) Text(
                stringResource(R.string.onb_skip), style = MaterialTheme.typography.labelMedium, color = FoqColors.InkSoft,
                modifier = Modifier.clip(CircleShape).clickable { step = 3 }.padding(10.dp),
            )
        }

        AnimatedContent(
            step, Modifier.weight(1f),
            transitionSpec = { (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut()) },
            label = "onb",
        ) { st ->
            if (st < 3) IntroPage(st) else PermissionPage()
        }

        if (step < 3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(3) { i ->
                    Box(
                        Modifier.padding(4.dp).size(if (i == step) 22.dp else 10.dp, 10.dp).clip(CircleShape)
                            .background(if (i == step) FoqColors.Sun else FoqColors.Line).border(1.dp, FoqColors.Ink, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            FoqButton(stringResource(R.string.onb_next), { step++ }, Modifier.fillMaxWidth())
        } else {
            FoqButton(stringResource(R.string.perm_continue), onDone, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun IntroPage(i: Int) {
    val (title, body) = when (i) {
        0 -> R.string.onb_1_title to R.string.onb_1_body
        1 -> R.string.onb_2_title to R.string.onb_2_body
        else -> R.string.onb_3_title to R.string.onb_3_body
    }
    val bg = listOf(FoqColors.SunSoft, FoqColors.LavenderSoft, FoqColors.MintSoft)[i]
    val mood = listOf(MascotMood.Happy, MascotMood.Cheeky, MascotMood.Celebrate)[i]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        FoqCard(Modifier.fillMaxWidth().height(260.dp), color = bg, sticker = true) {
            Box(Modifier.fillMaxSize()) {
                Doodle(DoodleKind.Star, Modifier.align(Alignment.TopStart).size(30.dp), spin = true)
                Doodle(DoodleKind.Sparkle, Modifier.align(Alignment.TopEnd).size(28.dp))
                Doodle(DoodleKind.Swirl, Modifier.align(Alignment.BottomEnd).size(36.dp))
                Doodle(DoodleKind.Heart, Modifier.align(Alignment.BottomStart).size(26.dp), fill = FoqColors.Coral)
                Mascot(mood, Modifier.align(Alignment.Center).size(170.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(stringResource(title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(stringResource(body), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = FoqColors.InkSoft)
    }
}

@Composable
private fun PermissionPage() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val usage = remember(tick) { Permissions.hasUsageAccess(ctx) }
    val overlay = remember(tick) { Permissions.canOverlay(ctx) }
    val notif = remember(tick) { Permissions.canNotify(ctx) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mascot(MascotMood.Happy, Modifier.size(72.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(stringResource(R.string.perm_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.perm_body), style = MaterialTheme.typography.bodySmall)
            }
        }
        PermRow(R.string.perm_usage_title, R.string.perm_usage_body, DoodleIconKind.Clock, usage, FoqColors.SunSoft) {
            ctx.startActivity(Permissions.usageSettings())
        }
        PermRow(R.string.perm_overlay_title, R.string.perm_overlay_body, DoodleIconKind.Apps, overlay, FoqColors.LavenderSoft) {
            ctx.startActivity(Permissions.overlaySettings(ctx))
        }
        PermRow(R.string.perm_notif_title, R.string.perm_notif_body, DoodleIconKind.Chat, notif, FoqColors.MintSoft) {
            if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else ctx.startActivity(Permissions.notificationSettings(ctx))
        }
    }
}

@Composable
private fun PermRow(title: Int, body: Int, icon: DoodleIconKind, granted: Boolean, color: androidx.compose.ui.graphics.Color, onGrant: () -> Unit) {
    FoqCard(color = color) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(FoqColors.Paper).border(1.2.dp, FoqColors.Ink, CircleShape), contentAlignment = Alignment.Center) {
                DoodleIcon(icon, Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(body), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.width(8.dp))
            if (granted) Text(stringResource(R.string.perm_granted), style = MaterialTheme.typography.labelMedium)
            else Box(Modifier.width(92.dp)) { FoqButton(stringResource(R.string.perm_grant), onGrant, Modifier.fillMaxWidth()) }
        }
    }
}
