package com.foq.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import com.foq.app.data.FoqStore
import com.foq.app.data.LocaleHelper
import com.foq.app.data.SessionBus
import com.foq.app.ui.screens.WarningScreen
import com.foq.app.ui.theme.FoqTheme

class WarningActivity : ComponentActivity() {
    private var preview = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preview = intent.getBooleanExtra("preview", false)
        if (!preview) SessionBus.warningShowing = true
        val pkg = intent.getStringExtra("pkg")
        val msg = intent.getStringExtra("msg") ?: ""
        val level = intent.getIntExtra("level", 1)
        val sessionMs = intent.getLongExtra("sessionMs", 0L)

        setContent {
            FoqTheme(FoqStore.current.language, FoqStore.current.themeMode) {
                BackHandler { snooze() }
                WarningScreen(
                    pkg = pkg, message = msg, level = level, sessionMs = sessionMs,
                    preview = preview,
                    onLeave = { leave() },
                    onSnooze = { snooze() },
                )
            }
        }
    }

    private fun leave() {
        if (!preview) {
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            SessionBus.warningShowing = false
            startActivity(home)
        }
        finish()
    }

    private fun snooze() {
        if (!preview) SessionBus.snoozeRequested = true
        finish()
    }

    override fun onDestroy() {
        if (!preview) SessionBus.warningShowing = false
        super.onDestroy()
    }
}
