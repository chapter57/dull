package dev.dull.app.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.dull.app.AppEntry
import dev.dull.app.Apps
import dev.dull.app.Store
import java.time.LocalTime
import kotlin.random.Random

sealed interface Screen {
    data object Home : Screen
    data object AppList : Screen
    data object Stats : Screen
    data object Settings : Screen
    data class CheckIn(val app: AppEntry, val step: Step, val trigger: String? = null) : Screen
    data class Closed(val app: AppEntry) : Screen
}

enum class Step { Trigger, Surf, Bet }

object Nav {
    var screen by mutableStateOf<Screen>(Screen.Home)
}

/** What happens when someone taps an app in Dull's list. */
object Gate {
    fun choose(ctx: Context, app: AppEntry) {
        when {
            app.pkg in Store.scheduled && !Store.isOpen(LocalTime.now()) ->
                Nav.screen = Screen.Closed(app)
            Random.nextInt(Store.sampleEvery) == 0 ->
                Nav.screen = Screen.CheckIn(app, Step.Trigger)
            else -> open(ctx, app)
        }
    }

    fun open(ctx: Context, app: AppEntry) {
        Nav.screen = Screen.Home
        Apps.launch(ctx, app.pkg)
    }
}

@Composable
fun DullApp() {
    // As a home screen, Back never leaves Dull; it just returns to the home view.
    BackHandler { Nav.screen = Screen.Home }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
        ) {
            when (val s = Nav.screen) {
                Screen.Home -> HomeScreen()
                Screen.AppList -> AppListScreen()
                Screen.Stats -> StatsScreen()
                Screen.Settings -> SettingsScreen()
                is Screen.CheckIn -> CheckInScreen(s)
                is Screen.Closed -> ClosedScreen(s.app)
            }
        }
    }
}
