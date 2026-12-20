# Where the audio comes from, and on what terms

## Recitation

The recitation files are served by mp3quran.net's CDN (`cdn.mp3quran.net`). The app streams them and,
when the listener asks, downloads them to its own private storage for offline listening. Nothing is
re-hosted or redistributed by this project: the device fetches each file directly from the host that
publishes it.

The reciters wired in the app, each checked surah by surah (all 114 return audio for every one):

| Reciter | Arabic | Server |
| --- | --- | --- |
| Mishary Rashid Alafasy | مشاري راشد العفاسي | `https://cdn.mp3quran.net/audio/mishary-alafasy/r1/` |
| Mahmoud Khalil Al-Husary | محمود خليل الحصري | `https://cdn.mp3quran.net/audio/mahmoud-husary/r1/` |
| Muhammad Siddiq Al-Minshawi | محمد صديق المنشاوي | `https://cdn.mp3quran.net/audio/muhammad-minshawi/r1/` |
| Abdulbasit Abdulsamad | عبدالباسط عبدالصمد | `https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r3/` |

The basis relied on, as read on the site on 20 December 2026:

- mp3quran.net publishes a developer API for its recitations (https://mp3quran.net/ar/api). The page
  says the API serves the audio file of every recitation, that it needs no key ("لا تحتاج الواجهة إلى
  مفتاح"), and that the fourth version should be used in every new project. That is an invitation to
  build clients against these files, which is what this app does.
- The same API is where the reciter list and the server path for each reciter came from.
- The site has no separate licence or terms-of-use page: its footer carries an about page and a
  privacy policy, and neither grants or restricts redistribution. Because of that, this project
  re-hosts nothing. The device fetches each file from mp3quran's own server, and the app credits
  mp3quran.net in Settings.

If this project is ever published commercially, re-read that API page at that time and, if a licence is
offered then, record it here before shipping.

## Adhan

`res/raw/adhan.mp3` and `res/raw/adhan_fajr.mp3` are the CC0 recording "Beautiful adhan" by
Adam-synagda, from Wikimedia Commons. CC0 needs no attribution, and the app credits it anyway.

## Quran text

The Uthmani text is bundled from the alquran.cloud `quran-uthmani` edition, fetched once at build time
and shipped as an asset.
