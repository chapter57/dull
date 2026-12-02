package dev.dull.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dull.app.Bet
import dev.dull.app.Store
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(10_000)
        }
    }
    val pending = Store.pending()
    val day = Store.dayNumber()
    val today = Store.pickups[LocalDate.now().toString()]

    Column(
        Modifier.fillMaxSize().padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Muted(
            now.format(DateTimeFormatter.ofPattern("EEEE d MMMM")) +
                (if (today != null) " · $today pickups today" else "")
        )
        if (day in 4..10) {
            Note("Day $day: you may be checking more for a while. That's the extinction burst. It means it's working, and it usually eases within a week.")
        }
        if (pending != null) RateCard(pending)

        Spacer(Modifier.weight(1f))

        Text(
            "What brought you here?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Wide("Open an app") { Nav.screen = Screen.AppList }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { Nav.screen = Screen.Stats }) { Text("Your numbers") }
            TextButton(onClick = { Nav.screen = Screen.Settings }) { Text("Settings") }
        }
    }
}

@Composable
private fun RateCard(b: Bet) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("How was ${b.label}?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Muted("You bet ${b.expect}. Be honest. Only you see this.")
            Scale { Store.rate(b, it) }
            TextButton(onClick = { Store.rate(b, null) }) { Text("I didn't open it after all") }
        }
    }
}
