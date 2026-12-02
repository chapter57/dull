package dev.dull.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dull.app.Pickups
import dev.dull.app.Store
import dev.dull.app.TRIGGERS
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen() {
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Label("Day ${Store.dayNumber()} of 14")
        Title("Your numbers")

        // ---- pickups ----
        Section("Pickups per day")
        if (!Pickups.hasAccess(ctx)) {
            Muted("Dull needs Usage access to count how often you unlock your phone.")
            OutlinedButton(onClick = {
                ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }) { Text("Allow pickup counting") }
        }
        val days = Store.pickups.entries.sortedBy { it.key }.takeLast(14)
        if (days.isEmpty()) {
            Muted("No days counted yet.")
        } else {
            val max = days.maxOf { it.value }.coerceAtLeast(1)
            val fmt = DateTimeFormatter.ofPattern("EEE d MMM")
            days.forEachIndexed { i, (day, n) ->
                Bar(LocalDate.parse(day).format(fmt), n / max.toFloat(), n.toString(), muted = i == 0)
            }
            if (days.size > 1) {
                val first = days.first().value
                val last = days.last().value
                if (first > 0) {
                    val change = Math.round(100f * (last - first) / first)
                    Muted("Latest vs. first day: ${if (change > 0) "+" else ""}$change%. Today's count keeps growing until midnight.")
                }
            }
        }

        // ---- wanting vs liking ----
        Section("Wanting vs. liking")
        val rated = Store.bets.filter { it.actual != null }
        if (rated.isEmpty()) {
            Muted("Rate a few sessions to see the gap.")
        } else {
            val e = rated.map { it.expect }.average()
            val a = rated.mapNotNull { it.actual }.average()
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Big("Expected", "%.1f".format(e))
                Big("Got", "%.1f".format(a))
            }
            Muted(
                "${rated.size} rated sessions. " + when {
                    e > a + 0.2 -> "You usually expect more than you get."
                    a > e + 0.2 -> "You usually get more than you expect."
                    else -> "Expectations and results are close."
                }
            )
        }
        val skipped = Store.bets.count { it.skipped }
        if (skipped > 0) Muted("$skipped times you bet, then didn't open the app.")
        if (Store.overrides > 0) Muted("${Store.overrides} times you opened a scheduled app outside its window.")

        // ---- triggers ----
        Section("What sends you to your phone")
        val counts = Store.bets.groupingBy { it.trigger }.eachCount()
        val total = counts.values.sum()
        if (total == 0) {
            Muted("No check-ins yet.")
        } else {
            TRIGGERS.filter { (counts[it] ?: 0) > 0 }
                .sortedByDescending { counts[it] }
                .forEach { t ->
                    val n = counts[t] ?: 0
                    Bar(t, n / total.toFloat(), "${Math.round(100f * n / total)}%")
                }
        }

        // ---- recent ----
        Section("Recent check-ins")
        val recent = Store.bets.takeLast(10).reversed()
        if (recent.isEmpty()) Muted("No check-ins yet.")
        val time = DateTimeFormatter.ofPattern("EEE HH:mm")
        recent.forEach { b ->
            val at = Instant.ofEpochMilli(b.ts).atZone(ZoneId.systemDefault()).format(time)
            val result = b.actual?.toString() ?: if (b.skipped) "didn't open" else "?"
            Text(
                "$at  ${b.label} · ${b.trigger} · ${b.expect} → $result",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
            )
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { Nav.screen = Screen.Home }) { Text("Back") }
    }
}

@Composable
private fun Section(text: String) {
    Spacer(Modifier.height(6.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Big(label: String, value: String) {
    Column {
        Label(label)
        Text(value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}
