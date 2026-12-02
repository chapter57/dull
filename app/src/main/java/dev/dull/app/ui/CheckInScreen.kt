package dev.dull.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.dull.app.AppEntry
import dev.dull.app.Store
import dev.dull.app.TRIGGERS
import dev.dull.app.clock
import kotlinx.coroutines.delay

@Composable
fun CheckInScreen(s: Screen.CheckIn) {
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxSize().padding(vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        when (s.step) {
            Step.Trigger -> {
                Title("What brought you here?")
                Muted("One tap, then you're through.")
                TRIGGERS.forEach { t ->
                    OutlinedButton(
                        onClick = {
                            val needsSurf = t == "Anxious" || t == "Avoiding something"
                            Nav.screen = s.copy(trigger = t, step = if (needsSurf) Step.Surf else Step.Bet)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text(t) }
                }
                TextButton(onClick = { Gate.open(ctx, s.app) }) { Text("Skip") }
            }

            Step.Surf -> Surf(s.trigger ?: "") { Nav.screen = s.copy(step = Step.Bet) }

            Step.Bet -> {
                Title("Your bet")
                Muted("How good do you expect ${s.app.label} to feel?")
                Scale { n ->
                    Store.addBet(s.trigger ?: "Skipped", s.app.pkg, s.app.label, n)
                    Gate.open(ctx, s.app)
                }
                Muted("When you come back, Dull will ask how it really was.")
            }
        }
    }
}

/** A 60-second urge-surfing pause: the wave rises, peaks and falls on its own. */
@Composable
private fun Surf(trigger: String, onDone: () -> Unit) {
    var left by remember { mutableIntStateOf(60) }
    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(1000)
            left -= 1
        }
    }
    val t = (60 - left) / 60f
    // Rises to a peak about a third of the way in, then falls away.
    val target = if (t < 0.35f) 0.12f + (t / 0.35f) * 0.73f else 0.85f - ((t - 0.35f) / 0.65f) * 0.77f
    val level by animateFloatAsState(target, animationSpec = tween(1000), label = "wave")
    val fill = MaterialTheme.colorScheme.primary
    val ground = MaterialTheme.colorScheme.surfaceVariant

    Title("Want to watch the urge for a minute?")
    Muted("You tapped \"${trigger.lowercase()}\". Urges rise, peak and fall on their own. Just notice where you feel it.")
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        drawRect(ground)
        val h = size.height * level
        drawRect(fill.copy(alpha = 0.55f), topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
    }
    Text(
        if (left > 0) "${left}s" else "The wave passed.",
        fontFamily = FontFamily.Monospace,
        style = MaterialTheme.typography.titleMedium,
    )
    Spacer(Modifier.height(8.dp))
    Wide("Continue", onDone)
    TextButton(onClick = onDone) { Text("Skip") }
}

/** Shown when a scheduled app is tapped outside its window. Not a block: it can still be opened. */
@Composable
fun ClosedScreen(app: AppEntry) {
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxSize().padding(vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Title("${app.label} opens at ${clock(Store.nextOpening())}")
        Muted(
            "Today's times: " + Store.windows.sorted().joinToString(", ") {
                "${clock(it)}–${clock((it + Store.windowMinutes) % (24 * 60))}"
            } + ". There's nothing to chase in between."
        )
        Spacer(Modifier.weight(1f))
        Wide("OK") { Nav.screen = Screen.Home }
        TextButton(onClick = {
            Store.addOverride()
            Gate.open(ctx, app)
        }) { Text("I really need it now") }
    }
}
