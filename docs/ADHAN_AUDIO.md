# Adhan audio

The adhan itself is a licensed recording, so it is not in this repository. Two files belong here:

| File | Plays for |
| --- | --- |
| `app/src/main/res/raw/adhan.mp3` | Dhuhr, Asr, Maghrib, Isha |
| `app/src/main/res/raw/adhan_fajr.mp3` | Fajr (the longer dawn call, with the fajr wording) |

## What to supply

- An MP3 (or OGG) you have the right to ship in the app, from a muezzin or a recording you have
  licensed. Check the licence covers redistribution inside an application, not just personal use.
- Mono or stereo, 44.1 kHz, around 64-96 kbps is plenty: the file is played through the alarm stream,
  not on headphones.
- Keep each file under about 3 MB. The whole APK is currently around 23 MB and these two files are
  the only large assets the app needs before the Quran.

## What happens without them

`AdhanService` looks the files up by name at runtime (`resources.getIdentifier(name, "raw", packageName)`),
so nothing has to be rebuilt or re-referenced when they arrive: dropping the two files in and rebuilding
is the whole change. Until then the alarm still fires, the notification still appears with its stop
action, and the service stands down after a minute instead of playing silence.

## After adding them

Run `AdhanScheduler` once (any location change does it) and confirm on a device: set a prayer a couple
of minutes ahead, lock the phone, and check that the sound plays over the lock screen, that the stop
action silences it, and that the next day's alarms are still booked afterwards.
