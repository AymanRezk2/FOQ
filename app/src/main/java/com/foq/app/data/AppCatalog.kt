package com.foq.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.concurrent.ConcurrentHashMap

data class AppInfo(val pkg: String, val label: String)

object AppCatalog {
    /** Common social / video apps, shown first when installed. */
    val suggested = listOf(
        "com.facebook.katana", "com.facebook.lite", "com.instagram.android", "com.instagram.barcelona",
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.google.android.youtube",
        "com.twitter.android", "com.snapchat.android", "com.reddit.frontpage", "com.pinterest",
        "com.linkedin.android", "org.telegram.messenger", "com.facebook.orca", "com.whatsapp",
    )

    private val icons = ConcurrentHashMap<String, ImageBitmap>()
    private val labels = ConcurrentHashMap<String, String>()

    fun launcherApps(ctx: Context): List<AppInfo> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val list = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return list.asSequence()
            .map { AppInfo(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.pkg != ctx.packageName }
            .distinctBy { it.pkg }
            .onEach { labels[it.pkg] = it.label }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun label(ctx: Context, pkg: String): String = labels.getOrPut(pkg) {
        try {
            val pm = ctx.packageManager
            @Suppress("DEPRECATION")
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (e: Exception) { pkg.substringAfterLast('.') }
    }

    fun cachedIcon(pkg: String): ImageBitmap? = icons[pkg]

    fun icon(ctx: Context, pkg: String, sizePx: Int): ImageBitmap? = icons[pkg] ?: try {
        val bmp = ctx.packageManager.getApplicationIcon(pkg).toBitmap(sizePx.coerceAtLeast(24), sizePx.coerceAtLeast(24)).asImageBitmap()
        icons[pkg] = bmp
        bmp
    } catch (e: Exception) { null }
}
