package dev.dull.app.ui

import android.app.TimePickerDialog
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dull.app.Pickups
import dev.dull.app.Store
import dev.dull.app.clock

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Title("Settings")

        Heading("Home screen")
        Muted("Make Dull the screen you see every time you unlock. You can switch back anytime in the same place.")
        OutlinedButton(onClick = { ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }) {
            Text("Choose Dull as home app")
        }

        Heading("Pickup counting")
        Muted(if (Pickups.hasAccess(ctx)) "On. Dull counts each time you unlock." else "Off. Turn on Usage access for Dull.")
        OutlinedButton(onClick = { ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) {
            Text("Open Usage access")
        }

        Heading("Scheduled app times")
        Muted("Apps you put on a schedule open at these times. Long-press an app in the list to schedule it.")
        Store.windows.forEachIndexed { i, start ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Window ${i + 1}", Modifier.weight(1f))
                OutlinedButton(onClick = {
                    TimePickerDialog(ctx, { _, h, m -> Store.setWindow(i, h * 60 + m) }, start / 60, start % 60, true).show()
                }) { Text(clock(start)) }
            }
        }
        Muted("Each window lasts")
        Choices(listOf(10, 20, 30), Store.windowMinutes, { "$it min" }) { Store.setWindowLength(it) }

        Heading("How often Dull asks")
        Muted("When you open an app, Dull asks its questions about this often. Asking every time turns into nagging.")
        Choices(listOf(2, 3, 4, 5), Store.sampleEvery, { "1 in $it" }) { Store.setSampling(it) }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { Nav.screen = Screen.Home }) { Text("Done") }
    }
}

@Composable
private fun Heading(text: String) {
    Spacer(Modifier.height(6.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Choices(options: List<Int>, current: Int, label: (Int) -> String, onPick: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            if (o == current) {
                Button(onClick = { onPick(o) }) { Text(label(o)) }
            } else {
                OutlinedButton(onClick = { onPick(o) }) { Text(label(o)) }
            }
        }
    }
}
