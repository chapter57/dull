package dev.dull.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import dev.dull.app.ui.DullApp
import dev.dull.app.ui.DullTheme
import dev.dull.app.ui.Nav
import dev.dull.app.ui.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Dull's only screen host. It doubles as the phone's home screen once the person chooses it. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.init(this)
        setContent { DullTheme { DullApp() } }
    }

    override fun onResume() {
        super.onResume()
        // Coming back from another app, or pressing Home, always lands on the home screen.
        // Settings and Stats stay put, so returning from the phone's Settings app works.
        val s = Nav.screen
        if (s !is Screen.Settings && s !is Screen.Stats) Nav.screen = Screen.Home
        lifecycleScope.launch {
            val counts = withContext(Dispatchers.IO) { Pickups.countByDay(this@MainActivity) }
            Store.mergePickups(counts)
        }
    }
}
