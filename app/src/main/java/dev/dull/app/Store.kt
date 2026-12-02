package dev.dull.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/** One check-in: the trigger, the bet before opening an app, and the rating after. */
data class Bet(
    val id: Long,
    val ts: Long,
    val day: String,
    val trigger: String,
    val pkg: String,
    val label: String,
    val expect: Int,
    val actual: Int? = null,
    val skipped: Boolean = false,
)

val TRIGGERS = listOf("Bored", "Anxious", "Avoiding something", "Lonely", "Actually need something")

/**
 * Everything Dull remembers, kept in one small JSON file on the phone.
 * Nothing leaves the device.
 */
object Store {
    private lateinit var file: File
    private var loaded = false

    val bets = mutableStateListOf<Bet>()
    val pickups = mutableStateMapOf<String, Int>()
    val scheduled = mutableStateListOf<String>()
    val windows = mutableStateListOf(12 * 60, 18 * 60)

    var firstDay by mutableStateOf(LocalDate.now().toString())
    var sampleEvery by mutableIntStateOf(4)
    var windowMinutes by mutableIntStateOf(20)
    var overrides by mutableIntStateOf(0)

    fun init(ctx: Context) {
        if (loaded) return
        file = File(ctx.filesDir, "dull.json")
        load()
        loaded = true
    }

    private fun load() {
        if (!file.exists()) {
            save()
            return
        }
        try {
            val o = JSONObject(file.readText())
            firstDay = o.optString("firstDay", firstDay)
            sampleEvery = o.optInt("sampleEvery", 4)
            windowMinutes = o.optInt("windowMinutes", 20)
            overrides = o.optInt("overrides", 0)
            o.optJSONArray("windows")?.let { a ->
                windows.clear()
                for (i in 0 until a.length()) windows.add(a.getInt(i))
            }
            o.optJSONArray("scheduled")?.let { a ->
                for (i in 0 until a.length()) scheduled.add(a.getString(i))
            }
            o.optJSONObject("pickups")?.let { p ->
                p.keys().forEach { k -> pickups[k] = p.getInt(k) }
            }
            o.optJSONArray("bets")?.let { a ->
                for (i in 0 until a.length()) {
                    val b = a.getJSONObject(i)
                    bets.add(
                        Bet(
                            id = b.getLong("id"),
                            ts = b.getLong("ts"),
                            day = b.getString("day"),
                            trigger = b.getString("trigger"),
                            pkg = b.getString("pkg"),
                            label = b.getString("label"),
                            expect = b.getInt("expect"),
                            actual = if (b.has("actual")) b.getInt("actual") else null,
                            skipped = b.optBoolean("skipped", false),
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Keep a copy of an unreadable file instead of losing it, then start fresh.
            file.copyTo(File(file.parentFile, "dull.unreadable.json"), overwrite = true)
        }
    }

    fun save() {
        val o = JSONObject()
        o.put("firstDay", firstDay)
        o.put("sampleEvery", sampleEvery)
        o.put("windowMinutes", windowMinutes)
        o.put("overrides", overrides)
        o.put("windows", JSONArray(windows.toList()))
        o.put("scheduled", JSONArray(scheduled.toList()))
        val p = JSONObject()
        pickups.forEach { (k, v) -> p.put(k, v) }
        o.put("pickups", p)
        val a = JSONArray()
        bets.forEach { b ->
            a.put(JSONObject().apply {
                put("id", b.id)
                put("ts", b.ts)
                put("day", b.day)
                put("trigger", b.trigger)
                put("pkg", b.pkg)
                put("label", b.label)
                put("expect", b.expect)
                b.actual?.let { put("actual", it) }
                put("skipped", b.skipped)
            })
        }
        o.put("bets", a)
        val tmp = File(file.parentFile, "dull.json.tmp")
        tmp.writeText(o.toString())
        tmp.renameTo(file)
    }

    // ---- check-ins ----

    fun pending(): Bet? = bets.lastOrNull { it.actual == null && !it.skipped }

    fun addBet(trigger: String, pkg: String, label: String, expect: Int) {
        val now = System.currentTimeMillis()
        bets.add(Bet(now, now, LocalDate.now().toString(), trigger, pkg, label, expect))
        save()
    }

    /** Rate a session. `actual == null` means the person didn't open the app after all. */
    fun rate(b: Bet, actual: Int?) {
        val i = bets.indexOfFirst { it.id == b.id }
        if (i < 0) return
        bets[i] = if (actual == null) b.copy(skipped = true) else b.copy(actual = actual)
        save()
    }

    fun dayNumber(): Int =
        ChronoUnit.DAYS.between(LocalDate.parse(firstDay), LocalDate.now()).toInt() + 1

    // ---- pickups ----

    /** Phones only keep a few days of history, so keep the highest count ever seen for each day. */
    fun mergePickups(counts: Map<String, Int>) {
        var changed = false
        counts.forEach { (day, n) ->
            if ((pickups[day] ?: -1) < n) {
                pickups[day] = n
                changed = true
            }
        }
        if (changed) save()
    }

    // ---- scheduled windows ----

    fun toggleScheduled(pkg: String) {
        if (pkg in scheduled) scheduled.remove(pkg) else scheduled.add(pkg)
        save()
    }

    fun isOpen(now: LocalTime = LocalTime.now()): Boolean {
        val m = now.hour * 60 + now.minute
        return windows.any { m >= it && m < it + windowMinutes }
    }

    /** Minute of the day when the next window opens. */
    fun nextOpening(now: LocalTime = LocalTime.now()): Int {
        val m = now.hour * 60 + now.minute
        val sorted = windows.sorted()
        return sorted.firstOrNull { it > m } ?: sorted.first()
    }

    fun setWindow(index: Int, minuteOfDay: Int) {
        if (index in windows.indices) {
            windows[index] = minuteOfDay
            save()
        }
    }

    fun setWindowLength(minutes: Int) {
        windowMinutes = minutes
        save()
    }

    fun setSampling(every: Int) {
        sampleEvery = every
        save()
    }

    fun addOverride() {
        overrides += 1
        save()
    }
}

fun clock(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)
