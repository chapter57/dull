package dev.dull.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.dull.app.AppEntry
import dev.dull.app.Apps
import dev.dull.app.Store
import dev.dull.app.clock
import java.time.LocalTime

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListScreen() {
    val ctx = LocalContext.current
    val apps = remember { Apps.load(ctx) }
    var query by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf<AppEntry?>(null) }
    val open = Store.isOpen(LocalTime.now())
    val next = clock(Store.nextOpening(LocalTime.now()))

    Column(Modifier.fillMaxSize().padding(top = 16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search") },
            singleLine = true,
        )
        Muted("Long-press an app to put it on a schedule.", Modifier.padding(vertical = 10.dp))
        LazyColumn(Modifier.fillMaxSize()) {
            items(apps.filter { it.label.contains(query, ignoreCase = true) }, key = { it.pkg }) { app ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { Gate.choose(ctx, app) },
                            onLongClick = { confirm = app },
                        )
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(app.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    if (app.pkg in Store.scheduled) {
                        Muted(if (open) "open now" else "opens $next")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }

    confirm?.let { app ->
        val on = app.pkg in Store.scheduled
        val times = Store.windows.sorted().joinToString(" and ") { clock(it) }
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(app.label) },
            text = {
                Text(
                    if (on) "Take ${app.label} off its schedule?"
                    else "Let ${app.label} open only at $times, for ${Store.windowMinutes} minutes each time? You can still open it at other times if you really need to."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    Store.toggleScheduled(app.pkg)
                    confirm = null
                }) { Text(if (on) "Take off schedule" else "Put on schedule") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancel") } },
        )
    }
}
