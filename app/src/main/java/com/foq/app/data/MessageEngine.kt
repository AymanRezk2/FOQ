package com.foq.app.data

import android.content.Context
import com.foq.app.R
import java.time.LocalDate

enum class MsgCategory(val labelRes: Int, val userEditable: Boolean) {
    FIRST_WARNING(R.string.cat_first, true),
    SECOND_WARNING(R.string.cat_second, true),
    THIRD_WARNING(R.string.cat_third, true),
    SUCCESS(R.string.cat_success, true),
    GOAL(R.string.cat_goal, false),
    DAILY(R.string.cat_daily, true),
    ROAST(R.string.cat_roast, false);

    val builtinArray: Int
        get() = when (this) {
            FIRST_WARNING -> R.array.msg_first
            SECOND_WARNING -> R.array.msg_second
            THIRD_WARNING -> R.array.msg_third
            SUCCESS -> R.array.msg_success
            GOAL -> R.array.msg_goal_75
            DAILY -> R.array.msg_daily
            ROAST -> R.array.msg_roast_1
        }
}

/**
 * Local, rule-based message picker (no AI / network):
 *  - escalates with the number of ignored warnings in the current session
 *  - Roast Mode swaps in sarcastic pools, capped at the chosen intensity
 *  - mixes in the user's own messages for the same category
 *  - skips disabled categories
 *  - avoids repeating the last ~14 messages
 */
class MessageEngine(private val ctx: Context) {
    private val s get() = FoqStore.current

    private fun enabled(c: MsgCategory) = c.name !in s.disabledCategories
    private fun builtin(res: Int) = ctx.resources.getStringArray(res).toList()
    private fun custom(c: MsgCategory) = s.customMessages.filter { it.category == c }.map { it.text }

    fun categoryForLevel(level: Int) = when {
        level <= 1 -> MsgCategory.FIRST_WARNING
        level == 2 -> MsgCategory.SECOND_WARNING
        else -> MsgCategory.THIRD_WARNING
    }

    fun roastPool(intensity: Int): List<String> = builtin(
        when (intensity) { 1 -> R.array.msg_roast_1; 2 -> R.array.msg_roast_2; else -> R.array.msg_roast_3 }
    )

    /** [level] = 1 for the first warning in a session, 2 after one ignore, etc. */
    fun warning(level: Int, durationText: String): String {
        val cat = categoryForLevel(level)
        if (s.roastMode && enabled(MsgCategory.ROAST)) {
            val intensity = minOf(s.roastLevel.coerceIn(1, 3), level.coerceAtLeast(1))
            return pick(roastPool(intensity) + custom(cat))
        }
        if (!enabled(cat)) return ctx.getString(R.string.warn_neutral, durationText)
        return pick(builtin(cat.builtinArray) + custom(cat))
    }

    fun success(): String =
        if (enabled(MsgCategory.SUCCESS)) pick(builtin(R.array.msg_success) + custom(MsgCategory.SUCCESS))
        else ctx.getString(R.string.success_neutral)

    fun goal(percent: Int): String? {
        if (!enabled(MsgCategory.GOAL)) return null
        return pick(builtin(if (percent >= 100) R.array.msg_goal_100 else R.array.msg_goal_75))
    }

    fun goalKept(): String = pick(builtin(R.array.msg_goal_kept))

    /** Stable for the whole day so Home doesn't flicker between messages. */
    fun dailyMessage(): String {
        if (!enabled(MsgCategory.DAILY)) return ctx.getString(R.string.daily_neutral)
        val pool = custom(MsgCategory.DAILY) + builtin(R.array.msg_daily)
        if (pool.isEmpty()) return ctx.getString(R.string.daily_neutral)
        return pool[LocalDate.now().dayOfYear % pool.size]
    }

    private fun pick(pool: List<String>): String {
        if (pool.isEmpty()) return ""
        val recent = FoqStore.recentMessages()
        val fresh = pool.filter { it !in recent }
        val choice = fresh.ifEmpty { pool.filter { it != recent.lastOrNull() }.ifEmpty { pool } }.random()
        FoqStore.pushRecent(choice)
        return choice
    }
}
