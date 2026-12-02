package com.foq.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.foq.app.data.LocaleHelper
import com.foq.app.service.MonitorService
import com.foq.app.data.FoqStore
import com.foq.app.ui.FoqNavHost
import com.foq.app.ui.theme.FoqTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    vm.refresh()
                    MonitorService.sync(this@MainActivity)
                    delay(15_000)
                }
            }
        }
        setContent {
            val settings by FoqStore.settings.collectAsState()
            FoqTheme(settings.language, settings.themeMode) {
                FoqNavHost(vm)
            }
        }
    }
}
