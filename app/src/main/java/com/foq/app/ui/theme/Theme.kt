package com.foq.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalView
import android.app.Activity
import android.graphics.drawable.ColorDrawable
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foq.app.R

/** FOQ design tokens — every screen pulls colors, spacing and radii from here. */
object FoqColors {
    /** Current mode; set by FoqTheme. Reading it inside composition/draw makes UI update on change. */
    var dark by mutableStateOf(false)

    private fun pick(light: Long, darkC: Long) = Color(if (dark) darkC else light)

    val Cream get() = pick(0xFFFFF8E7, 0xFF1B1814)        // primary background
    val Paper get() = pick(0xFFFFFDF8, 0xFF27231D)        // card surface
    val Ink get() = pick(0xFF1F1B16, 0xFFF5EEDD)          // text + outlines
    val InkSoft get() = pick(0xFF6B6256, 0xFFB7AD9B)
    val InkFaint get() = pick(0xFFB9AE9C, 0xFF6B6256)
    val Line get() = pick(0xFFEDE3CF, 0xFF3A342B)
    val Shadow get() = pick(0xFF1F1B16, 0xFF000000)       // sticker shadow
    val OnAccent = Color(0xFF1F1B16)                      // text/lines drawn on yellow/mint/coral fills
    val Sun = Color(0xFFFFD45C)
    val SunSoft get() = pick(0xFFFFF0B8, 0xFF4A4120)
    val Lavender = Color(0xFFB7AAF0)
    val LavenderSoft get() = pick(0xFFECE8FB, 0xFF383360)
    val Mint = Color(0xFF7FCFA8)
    val MintSoft get() = pick(0xFFDDF4E8, 0xFF244438)
    val Coral = Color(0xFFF28B7D)
    val CoralSoft get() = pick(0xFFFDE4DF, 0xFF502F2B)
    val Sky = Color(0xFF9CCFE6)
    val SkySoft get() = pick(0xFFE2F1F8, 0xFF27404D)
}

object FoqDimens {
    val Radius = 24.dp
    val RadiusSmall = 16.dp
    val Stroke = 1.5.dp
    val Gutter = 20.dp
    val Gap = 16.dp
    val GapSmall = 10.dp
    val Sticker = 3.dp
}

private val HandArabic = FontFamily(Font(R.font.marhey, FontWeight.Normal))
private val HandLatin = FontFamily(
    Font(R.font.mali_semibold, FontWeight.SemiBold),
    Font(R.font.mali_bold, FontWeight.Bold),
)
private val Body = FontFamily(
    Font(R.font.plex_arabic_regular, FontWeight.Normal),
    Font(R.font.plex_arabic_semibold, FontWeight.SemiBold),
)

fun foqTypography(arabic: Boolean): Typography {
    val hand = if (arabic) HandArabic else HandLatin
    val handWeight = if (arabic) FontWeight.Normal else FontWeight.Bold
    val ink = FoqColors.Ink
    return Typography(
        displaySmall = TextStyle(fontFamily = hand, fontWeight = handWeight, fontSize = 34.sp, lineHeight = 46.sp, color = ink),
        headlineMedium = TextStyle(fontFamily = hand, fontWeight = handWeight, fontSize = 26.sp, lineHeight = 38.sp, color = ink),
        headlineSmall = TextStyle(fontFamily = hand, fontWeight = handWeight, fontSize = 22.sp, lineHeight = 32.sp, color = ink),
        titleLarge = TextStyle(fontFamily = hand, fontWeight = handWeight, fontSize = 19.sp, lineHeight = 28.sp, color = ink),
        titleMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, color = ink),
        bodyLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp, color = ink),
        bodyMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, color = ink),
        bodySmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, color = FoqColors.InkSoft),
        labelLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, color = ink),
        labelMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = ink),
        labelSmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 15.sp, color = FoqColors.InkSoft),
    )
}

@Composable
fun FoqTheme(language: String, themeMode: String = "light", content: @Composable () -> Unit) {
    val arabic = language == "ar"
    val dark = when (themeMode) { "dark" -> true; "system" -> isSystemInDarkTheme(); else -> false }
    FoqColors.dark = dark
    val colors = lightColorScheme(
        primary = FoqColors.Sun,
        onPrimary = FoqColors.OnAccent,
        secondary = FoqColors.Lavender,
        onSecondary = FoqColors.OnAccent,
        tertiary = FoqColors.Mint,
        background = FoqColors.Cream,
        onBackground = FoqColors.Ink,
        surface = FoqColors.Paper,
        onSurface = FoqColors.Ink,
        surfaceVariant = FoqColors.SunSoft,
        onSurfaceVariant = FoqColors.InkSoft,
        outline = FoqColors.Ink,
        error = FoqColors.Coral,
    )
    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let { w ->
            w.setBackgroundDrawable(ColorDrawable(FoqColors.Cream.toArgb()))
            w.statusBarColor = FoqColors.Cream.toArgb()
            w.navigationBarColor = FoqColors.Cream.toArgb()
            val c = WindowCompat.getInsetsController(w, view)
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        MaterialTheme(colorScheme = colors, typography = foqTypography(arabic), content = content)
    }
}
