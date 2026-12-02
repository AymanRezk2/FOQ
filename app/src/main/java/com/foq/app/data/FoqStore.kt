package com.foq.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class CustomMessage(val id: Long, val text: String, val category: MsgCategory)

data class FoqSettings(
    val onboardingDone: Boolean = false,
    val language: String = "ar",
    val themeMode: String = "light",
    val monitoredApps: Set<String> = emptySet(),
    val dailyGoalMin: Int = 30,
    val warnIntervalMin: Int = 10,
    val monitoringEnabled: Boolean = false,
    val goalNotifications: Boolean = true,
    val roastMode: Boolean = false,
    val roastLevel: Int = 1,
    val disabledCategories: Set<String> = emptySet(),
    val customMessages: List<CustomMessage> = emptyList(),
)

/** One locally-recorded day. usageMs is -1 until measured from UsageStats. */
data class DayRecord(
    val date: String,
    val stops: Int = 0,
    val warnings: Int = 0,
    val ignored: Int = 0,
    val usageMs: Long = -1L,
)

fun dayKey(date: LocalDate = LocalDate.now()): String = date.toString()

/**
 * Single local store (SharedPreferences) shared by UI, service and the warning screen.
 * Exposes StateFlows so every screen updates live.
 */
object FoqStore {
    const val PREFS = "foq_prefs"
    const val KEY_LANG = "language"

    private lateinit var sp: SharedPreferences
    @Volatile private var ready = false

    private val _settings = MutableStateFlow(FoqSettings())
    val settings: StateFlow<FoqSettings> = _settings.asStateFlow()

    private val _log = MutableStateFlow<Map<String, DayRecord>>(emptyMap())
    val log: StateFlow<Map<String, DayRecord>> = _log.asStateFlow()

    val current: FoqSettings get() = _settings.value

    fun init(context: Context) {
        if (ready) return
        synchronized(this) {
            if (ready) return
            sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            _settings.value = loadSettings()
            _log.value = loadLog()
            ready = true
        }
    }

    @Synchronized
    fun update(block: (FoqSettings) -> FoqSettings) {
        val next = block(_settings.value)
        writeSettings(next)
        _settings.value = next
    }

    @Synchronized
    fun updateDay(date: String = dayKey(), block: (DayRecord) -> DayRecord) {
        val map = _log.value.toMutableMap()
        map[date] = block(map[date] ?: DayRecord(date))
        // keep ~3 months
        val trimmed = map.toSortedMap().entries.toList().takeLast(90).associate { it.key to it.value }
        _log.value = trimmed
        writeLog(trimmed)
    }

    fun today(): DayRecord = _log.value[dayKey()] ?: DayRecord(dayKey())

    fun flag(key: String): Boolean = sp.getBoolean("flag_$key", false)
    fun setFlag(key: String) = sp.edit().putBoolean("flag_$key", true).apply()

    fun recentMessages(): List<String> {
        val raw = sp.getString("recent_msgs", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        } catch (e: Exception) { emptyList() }
    }

    @Synchronized
    fun pushRecent(text: String) {
        val list = (recentMessages() + text).takeLast(14)
        sp.edit().putString("recent_msgs", JSONArray(list).toString()).apply()
    }

    // ------------------------------------------------------------- persistence

    private fun loadSettings(): FoqSettings {
        val msgs = mutableListOf<CustomMessage>()
        sp.getString("custom_msgs", null)?.let { raw ->
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val cat = runCatching { MsgCategory.valueOf(o.getString("c")) }.getOrNull() ?: continue
                    msgs += CustomMessage(o.getLong("id"), o.getString("t"), cat)
                }
            } catch (_: Exception) {}
        }
        return FoqSettings(
            onboardingDone = sp.getBoolean("onboarding_done", false),
            language = sp.getString(KEY_LANG, null) ?: LocaleHelper.defaultLanguage(),
            themeMode = sp.getString("theme_mode", "light") ?: "light",
            monitoredApps = sp.getStringSet("apps", emptySet())?.toSet() ?: emptySet(),
            dailyGoalMin = sp.getInt("goal_min", 30),
            warnIntervalMin = sp.getInt("interval_min", 10),
            monitoringEnabled = sp.getBoolean("monitoring", false),
            goalNotifications = sp.getBoolean("goal_notifs", true),
            roastMode = sp.getBoolean("roast", false),
            roastLevel = sp.getInt("roast_level", 1),
            disabledCategories = sp.getStringSet("disabled_cats", emptySet())?.toSet() ?: emptySet(),
            customMessages = msgs,
        )
    }

    private fun writeSettings(s: FoqSettings) {
        val arr = JSONArray()
        s.customMessages.forEach {
            arr.put(JSONObject().put("id", it.id).put("t", it.text).put("c", it.category.name))
        }
        sp.edit()
            .putBoolean("onboarding_done", s.onboardingDone)
            .putString(KEY_LANG, s.language)
            .putString("theme_mode", s.themeMode)
            .putStringSet("apps", HashSet(s.monitoredApps))
            .putInt("goal_min", s.dailyGoalMin)
            .putInt("interval_min", s.warnIntervalMin)
            .putBoolean("monitoring", s.monitoringEnabled)
            .putBoolean("goal_notifs", s.goalNotifications)
            .putBoolean("roast", s.roastMode)
            .putInt("roast_level", s.roastLevel)
            .putStringSet("disabled_cats", HashSet(s.disabledCategories))
            .putString("custom_msgs", arr.toString())
            .commit()
    }

    private fun loadLog(): Map<String, DayRecord> {
        val raw = sp.getString("day_log", null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val out = HashMap<String, DayRecord>()
            o.keys().forEach { k ->
                val d = o.getJSONObject(k)
                out[k] = DayRecord(k, d.optInt("s"), d.optInt("w"), d.optInt("i"), d.optLong("u", -1L))
            }
            out
        } catch (_: Exception) { emptyMap() }
    }

    private fun writeLog(map: Map<String, DayRecord>) {
        val o = JSONObject()
        map.forEach { (k, d) ->
            o.put(k, JSONObject().put("s", d.stops).put("w", d.warnings).put("i", d.ignored).put("u", d.usageMs))
        }
        sp.edit().putString("day_log", o.toString()).apply()
    }
}
