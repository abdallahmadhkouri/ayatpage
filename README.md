# AyatPage

A mushaf-page hifz companion that runs in the browser — one HTML file, no build step.

Live: **https://abdallahmadhkouri.github.io/ayatpage/** · Report a bug: **[open an issue](https://github.com/abdallahmadhkouri/ayatpage/issues/new/choose)**

Open a page of the Madinah mushaf exactly as it looks in the book. Recite from memory:
hide the ayahs, reveal what you need one at a time, listen to what you revealed, and keep
a light log of your daily revision. A simple teacher view grades the new page and the
weekly revision.

## Try it

- Open `index.html` in a browser (phone or desktop), or
- `python3 -m http.server 8765` → http://localhost:8765

Optional progress sync: `python3 server.py` serves the app **and** a tiny `/api/state`
endpoint. The app then saves your progress under a device code — add `?s=<code>` to the
URL to share the same progress between devices. Without `server.py` everything still
works; progress just stays in the browser (localStorage).

## What's inside (mini version)

- **Memorize** — the real Madinah page (15 lines, per-page mushaf font).
  Tap an ayah — or its ayah number — to hide or show it. Reveal next / Reveal all / Hide all.
  Hidden ayahs render as **Blur** (default) or **Blank**; the counter shows `n of m revealed`.
- **Listen** — plays the revealed ayahs only, ayah by ayah; repeat ×1/×2/×3; 7 reciters
  (Yasser Ad-Dussary default).
- **Page & surah navigation** — ‹ › arrows, and a "Go to" sheet with a page number and the
  full 114-surah index (search by name, number or page).
- **Revision** — a pre-filled daily review form (from the last session's portion), the
  **Focus** list of mistakes your teacher underlined, and the last 7 days. The From/To fields
  show the surah name — tap it to pick from the surah index (or type a page number); every
  logged entry can be edited or deleted (tap it).
- **Progress** — pages memorised / 604, juz, day streak, this week, memorised ranges.
- **Teacher** — weekly session: **New page = the page the student has open in the Memorize
  tab**, new-page quality (Good / Average / Needs work), a 7-day
  revision check and a revision grade. Save session advances the memorised range and the
  review portion. While listening to the revision, **✎ Underline mistakes** opens the
  revision pages: tap a word to draw a red line under it (tap again to remove, or ✕ in the
  Focus list). The line stays on the mushaf so the student sees what to work on.

Pages 582–584 are embedded so the app starts offline-ish; any other page is fetched on
demand. Page fonts, extra pages and audio need an internet connection.

## Data & credits

- Mushaf page layout + QPC glyphs: [zonetecde/mushaf-layout](https://github.com/zonetecde/mushaf-layout)
  (QPC2, `v2` branch). QPC fonts © King Fahd Glorious Qur'an Printing Complex.
- Surah index: [risan/quran-json](https://github.com/risan/quran-json) (CC BY-SA 4.0) and
  [Mushaf-Learning/quran-text](https://github.com/Mushaf-Learning/quran-text) (MIT).
- Recitation audio: [everyayah.com](https://everyayah.com) (per-ayah MP3, streamed).

Not affiliated with the King Fahd Complex or any of the projects above. This is an early
prototype and a study aid — it does not replace a teacher.

## Licence

Code: MIT (see `LICENSE`). Quranic text, page layout data and fonts remain with their
sources and are not relicensed here.

## Found a bug?

Open an issue here: https://github.com/abdallahmadhkouri/ayatpage/issues/new — tell us what page
of the mushaf you were on and what you expected.
