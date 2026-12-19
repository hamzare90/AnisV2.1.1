# Adhan audio

The recordings ship in `app/src/main/res/raw` and are referenced directly as `R.raw.adhan` and
`R.raw.adhan_fajr`:

| File | Plays for |
| --- | --- |
| `app/src/main/res/raw/adhan.mp3` | Dhuhr, Asr, Maghrib, Isha |
| `app/src/main/res/raw/adhan_fajr.mp3` | Fajr |

## What is shipped

Both files are the same recording today: "Beautiful adhan", Adam-synagda, Wikimedia Commons, CC0 1.0
(see ATTRIBUTIONS.md). Mono 44.1 kHz, 64 kbps MP3, 2:34, 1.23 MB each, loudness-normalised to
-16 LUFS with a true peak of -1.5 dB. A licensed Fajr adhan with "الصلاة خير من النوم" was not
available under a licence that allows redistribution, so Fajr plays the standard call for now. The
two resources are separate, so replacing `adhan_fajr.mp3` with a licensed dawn recording is the
whole change.

## If you replace them

- Use a recording you have the right to ship in the app. Check that the licence covers redistribution
  inside an application, not just personal listening.
- Mono or stereo, 44.1 kHz, 64-96 kbps is plenty: it plays through the alarm stream, not headphones.
- Keep each file under about 3 MB and update ATTRIBUTIONS.md with the source and licence.

## After adding them

Run `AdhanScheduler` once (any location change does it) and confirm on a device: set a prayer a couple
of minutes ahead, lock the phone, and check that the sound plays over the lock screen, that the stop
action silences it, and that the next day's alarms are still booked afterwards.
