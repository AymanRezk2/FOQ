package com.foq.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.foq.app.data.FoqStore
import com.foq.app.data.UsageRepository
import com.foq.app.data.dayKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class StatsState(
    val loaded: Boolean = false,
    val hasPermission: Boolean = false,
    val byApp: Map<String, Long> = emptyMap(),
    val totalMs: Long = 0L,
    val week: List<Pair<LocalDate, Long>> = emptyList(),
    val streak: Int = 0,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = UsageRepository(app)
    private val _stats = MutableStateFlow(StatsState())
    val stats: StateFlow<StatsState> = _stats

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            val s = FoqStore.current
            val perm = repo.hasPermission()
            val by = repo.todayByApp(s.monitoredApps)
            val total = by.values.sum()
            val week = if (perm) repo.week(s.monitoredApps) else emptyList()
            if (perm) FoqStore.updateDay { it.copy(usageMs = total) }
            // streak: consecutive days (ending today) with real measured usage within goal
            val goalMs = s.dailyGoalMin * 60_000L
            var streak = 0
            var d = LocalDate.now()
            while (true) {
                val ms = if (d == LocalDate.now()) total else FoqStore.log.value[dayKey(d)]?.usageMs ?: -1L
                if (!perm || ms < 0 || ms > goalMs) break
                streak++
                d = d.minusDays(1)
                if (streak > 90) break
            }
            _stats.value = StatsState(true, perm, by, total, week, streak)
        }
    }
}
