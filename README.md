# Dull

Dull is a phone-habit app that makes the phone boring instead of forbidden. It doesn't block apps. It takes the surprise out of them, so checking slowly stops feeling worth it.

This folder holds the **Android** version. The iPhone version will come later, in its own folder.

## What version 0.1 does

- **Home screen.** Dull can replace your phone's home screen, so every unlock lands on Dull first: the time, "What brought you here?", and one button to open an app.
- **A plain app list.** Apps are listed by name only, with no icons or badges.
- **Trigger tap and bet.** About 1 in 4 times you open an app (you can change this), Dull asks what brought you here and how good you expect the app to feel.
- **Urge surfing.** If you tap "anxious" or "avoiding something", Dull offers a 60-second pause first. You can skip it.
- **Rating afterward.** When you come back to the home screen, Dull asks how good it really was.
- **Scheduled apps.** Long-press an app to let it open only at set times (12:00 and 18:00 for 20 minutes, by default). Outside those times Dull says when it opens next. You can still open it if you really need to, and Dull counts that.
- **Pickup counting.** With Usage access turned on, Dull counts how many times a day you unlock the phone.
- **Your numbers.** Pickups per day, expected vs. actual ratings, your most common triggers, and recent check-ins.
- **Burst warning.** On days 4 to 10, Dull warns that checking may rise for a while before it falls.

Everything stays on the phone. Nothing is sent anywhere.

## Trying it on a Mac

1. Install **Android Studio** (free) from developer.android.com/studio.
2. In Android Studio, choose **Open** and pick this `dull` folder.
3. Wait for it to finish setting up. The first time takes several minutes.
4. Make a pretend phone: **Tools › Device Manager › +** (pick any recent Pixel).
5. Press the green **Run** button (▶).

## Not in this version yet

- Coached setup for the phone's own notification and badge settings
- News and email digests
- A 6-week guided plan (Dull currently shows the day number and the burst warning only)
- The iPhone version

## Known limits

- Pickups are counted as unlocks. If the phone has no lock screen at all, Dull can't count them.
- Android keeps only a few days of unlock history, so Dull saves each day's count as it goes. Days before Dull was installed won't show up.
