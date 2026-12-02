package com.foq.app.data

import android.content.Context
import com.foq.app.R

fun formatDuration(ctx: Context, ms: Long): String {
    val totalMin = (ms.coerceAtLeast(0) / 60_000L).toInt()
    return if (totalMin < 60) ctx.getString(R.string.dur_min, totalMin)
    else ctx.getString(R.string.dur_hm, totalMin / 60, totalMin % 60)
}

/** Countdown text: minutes, or seconds in the last minute. */
fun formatCountdown(ctx: Context, ms: Long): String {
    val sec = (ms.coerceAtLeast(0) / 1000L).toInt()
    return if (sec < 60) ctx.getString(R.string.dur_sec, sec)
    else formatDuration(ctx, ms + 59_999L)
}
