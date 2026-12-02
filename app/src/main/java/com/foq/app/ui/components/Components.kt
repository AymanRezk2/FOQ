package com.foq.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.data.AppCatalog
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Flat ink "sticker" shadow offset straight down, like the reference illustration. */
fun Modifier.sticker(radius: Dp, offset: Dp = FoqDimens.Sticker, color: Color = FoqColors.Shadow): Modifier =
    drawBehind {
        drawRoundRect(
            color = color,
            topLeft = Offset(0f, offset.toPx()),
            size = size,
            cornerRadius = CornerRadius(radius.toPx()),
        )
    }

/** Standard card used on every screen. */
@Composable
fun FoqCard(
    modifier: Modifier = Modifier,
    color: Color = FoqColors.Paper,
    sticker: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(FoqDimens.Radius)
    var m = modifier
    if (sticker) m = m.sticker(FoqDimens.Radius)
    m = m.clip(shape).background(color).border(FoqDimens.Stroke, FoqColors.Ink, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(contentPadding), content = content)
}

enum class FoqButtonStyle { Primary, Secondary, Soft }

@Composable
fun FoqButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FoqButtonStyle = FoqButtonStyle.Primary,
    enabled: Boolean = true,
    horizontalPadding: Dp = 20.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "btnScale")
    val shape = RoundedCornerShape(18.dp)
    val bg = when (style) {
        FoqButtonStyle.Primary -> FoqColors.Sun
        FoqButtonStyle.Secondary -> FoqColors.Paper
        FoqButtonStyle.Soft -> FoqColors.LavenderSoft
    }
    var m = modifier.scale(scale).height(54.dp)
    if (style != FoqButtonStyle.Soft && enabled) m = m.sticker(18.dp)
    Box(
        m.clip(shape)
            .background(if (enabled) bg else FoqColors.Line)
            .border(FoqDimens.Stroke, if (enabled) FoqColors.Ink else FoqColors.InkFaint, shape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (!enabled) FoqColors.InkSoft else if (style == FoqButtonStyle.Primary) FoqColors.OnAccent else FoqColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Big handwritten screen title with a little squiggle under it. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Doodle(DoodleKind.Squiggle, Modifier.width(64.dp).height(10.dp), color = FoqColors.Sun)
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = FoqColors.InkSoft)
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                action,
                style = MaterialTheme.typography.labelMedium,
                color = FoqColors.InkSoft,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .background(FoqColors.SunSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun FoqChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, selectedColor: Color = FoqColors.Sun) {
    val bg by animateColorAsState(if (selected) selectedColor else FoqColors.Paper, label = "chip")
    Box(
        modifier
            .clip(CircleShape)
            .background(bg)
            .border(FoqDimens.Stroke, if (selected) FoqColors.Ink else FoqColors.InkFaint, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (selected) FoqColors.OnAccent else FoqColors.InkSoft)
    }
}

@Composable
fun FoqToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier, subtitle: String? = null) {
    Row(
        modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = FoqColors.Paper,
                checkedTrackColor = FoqColors.Mint,
                checkedBorderColor = FoqColors.Ink,
                uncheckedThumbColor = FoqColors.InkSoft,
                uncheckedTrackColor = FoqColors.Line,
                uncheckedBorderColor = FoqColors.InkFaint,
            ),
        )
    }
}

@Composable
fun FoqNavRow(title: String, onClick: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, icon: DoodleIconKind? = null) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(FoqColors.SunSoft),
                contentAlignment = Alignment.Center,
            ) { DoodleIcon(icon, Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Text(if (LocalLayoutDirection.current == LayoutDirection.Rtl) "‹" else "›", style = MaterialTheme.typography.headlineSmall, color = FoqColors.InkSoft)
    }
}

/** Thin divider used inside cards. */
@Composable
fun SoftDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(vertical = 4.dp).height(1.dp).background(FoqColors.Line))
}

// ---------------------------------------------------------------- Progress

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    stroke: Dp = 13.dp,
    color: Color = FoqColors.Sun,
    track: Color = FoqColors.Paper,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val anim by animateFloatAsState(
        progress.coerceIn(0f, 1f),
        tween(900, easing = FastOutSlowInEasing),
        label = "ring",
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val s = stroke.toPx()
            val line = 1.3.dp.toPx()
            val inset = s / 2 + line
            val d = size.minDimension - inset * 2
            val tl = Offset((size.width - d) / 2, (size.height - d) / 2)
            val arc = androidx.compose.ui.geometry.Size(d, d)
            drawArc(track, 0f, 360f, false, tl, arc, style = Stroke(s))
            if (anim > 0f) drawArc(color, -90f, 360f * anim, false, tl, arc, style = Stroke(s, cap = StrokeCap.Round))
            drawCircle(FoqColors.Ink, d / 2 + s / 2, style = Stroke(line))
            drawCircle(FoqColors.Ink, d / 2 - s / 2, style = Stroke(line))
        }
        content()
    }
}

@Composable
fun SketchProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = FoqColors.Mint,
    track: Color = FoqColors.Paper,
    height: Dp = 14.dp,
) {
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing), label = "bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
            .border(FoqDimens.Stroke, FoqColors.Ink, CircleShape),
    ) {
        if (anim > 0.001f) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(anim).clip(CircleShape).background(color))
        }
    }
}

// ---------------------------------------------------------------- Apps

@Composable
fun AppIcon(pkg: String, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bmp by produceState<ImageBitmap?>(initialValue = AppCatalog.cachedIcon(pkg), pkg) {
        if (value == null) value = withContext(Dispatchers.IO) { AppCatalog.icon(ctx, pkg, px) }
    }
    val shape = RoundedCornerShape(size * 0.3f)
    Box(
        modifier.size(size).clip(shape).background(FoqColors.Paper).border(1.2.dp, FoqColors.Ink, shape),
        contentAlignment = Alignment.Center,
    ) {
        bmp?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize().padding(3.dp)) }
    }
}

@Composable
fun AppUsageRow(pkg: String, label: String, time: String, progress: Float, color: Color, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(pkg, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(time, style = MaterialTheme.typography.labelMedium, color = FoqColors.InkSoft)
            }
            Spacer(Modifier.height(6.dp))
            SketchProgressBar(progress, color = color, height = 10.dp)
        }
    }
}

// ---------------------------------------------------------------- Messages

@Composable
fun MessageCard(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = FoqColors.LavenderSoft,
    mood: MascotMood? = null,
    tag: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        if (mood != null) {
            Mascot(mood, Modifier.size(52.dp), animate = false)
            Spacer(Modifier.width(8.dp))
        }
        FoqCard(Modifier.weight(1f), color = color, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (tag != null) {
                        Text(tag, style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                }
                if (trailing != null) trailing()
            }
        }
    }
}

/** Small stat tile used for achievements and the home mini cards. */
@Composable
fun StatTile(
    value: String,
    label: String,
    icon: DoodleIconKind,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    FoqCard(modifier, color = color, onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(FoqColors.Paper).border(1.2.dp, FoqColors.Ink, CircleShape), contentAlignment = Alignment.Center) {
            DoodleIcon(icon, Modifier.size(20.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 2)
    }
}

// ---------------------------------------------------------------- Navigation

data class FoqTab(val route: String, val labelRes: Int, val icon: DoodleIconKind)

val FoqTabs = listOf(
    FoqTab("home", R.string.nav_home, DoodleIconKind.Home),
    FoqTab("stats", R.string.nav_stats, DoodleIconKind.Stats),
    FoqTab("messages", R.string.nav_messages, DoodleIconKind.Chat),
    FoqTab("settings", R.string.nav_settings, DoodleIconKind.Settings),
)

@Composable
fun FoqBottomBar(current: String?, onSelect: (String) -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Box(Modifier.fillMaxWidth().background(FoqColors.Cream).padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp)) {
        Row(
            Modifier.fillMaxWidth().sticker(28.dp).clip(shape).background(FoqColors.Paper)
                .border(FoqDimens.Stroke, FoqColors.Ink, shape).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FoqTabs.forEach { tab ->
                val selected = current == tab.route
                val bg by animateColorAsState(if (selected) FoqColors.Sun else Color.Transparent, label = "tab")
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(bg)
                        .clickable { onSelect(tab.route) }.padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DoodleIcon(tab.icon, Modifier.size(22.dp), color = if (selected) FoqColors.OnAccent else FoqColors.InkSoft)
                    AnimatedVisibility(selected) {
                        Text(
                            androidx.compose.ui.res.stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = FoqColors.OnAccent,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Pill showing on/off state with a coloured dot. */
@Composable
fun StatusDot(on: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.size(10.dp).clip(CircleShape).background(if (on) FoqColors.Mint else FoqColors.Coral).border(1.dp, FoqColors.Ink, CircleShape))
}

@Composable
fun CenterNote(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = FoqColors.InkSoft, textAlign = TextAlign.Center, modifier = modifier.fillMaxWidth(), fontWeight = FontWeight.Normal)
}
