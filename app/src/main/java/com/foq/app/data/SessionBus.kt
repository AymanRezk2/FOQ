package com.foq.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveState(
    val running: Boolean = false,
    val currentPkg: String? = null,
    val sessionMs: Long = 0L,
    val msToWarning: Long? = null,
    val warningOnScreen: Boolean = false,
    val todayMs: Long = -1L,
)

/** In-process bridge between MonitorService, WarningActivity and the UI. */
object SessionBus {
    @Volatile var snoozeRequested = false
    @Volatile var leaveRequested = false
    @Volatile var warningShowing = false

    private val _live = MutableStateFlow(LiveState())
    val live: StateFlow<LiveState> = _live.asStateFlow()

    fun publish(state: LiveState) { _live.value = state }
}
