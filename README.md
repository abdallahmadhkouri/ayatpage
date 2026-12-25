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

- **Memorize** — the real Madinah page (15 lines, per-page mushaf font) fills the screen.
  A **fixed action bar** sits above the bottom tabs: ▶ Listen · ↻ ×10 · Next · All · Hide
  (the same row in every language). Tap an ayah — or its ayah number — to hide or show it.
  Below the page: the page arrows (‹ = next page, › = previous — the mushaf reads right to
  left) with the surah/page/juz chip. Hidden ayahs render as Blur or Blank (Menu →
  Settings). Listen plays the shown ayahs. Tapping the chip opens the surah picker: tap a
  surah to unfold its **page numbers** and tap the page.
- **Revision** — the date (editable — log a past day), then the **revision part**: the app
  cuts the memorized pages into daily parts (3 pages a day by default, see Menu → Settings
  → Pages a day) and shows **Part i of n** with a small strip; log it and the wheel moves to
  the next part. When the teacher set a range for next time, the card shows that range
  ("set by teacher") instead. From / To / Reps stay editable (the picker gives the page
  numbers). Tap any logged entry to edit (range, reps, date) or delete it. **Focus** lists
  the teacher's underlined mistakes; the last 7 days sit below.
- **Teacher** — **New page** = the page open in the student's Memorize tab, shown as the
  mushaf: tap a word to flag it temporarily while listening (amber, not saved), then pick
  Good / Average / Needs work **under the page**. **Revision** is the same range as the
  student's Revision tab (editable there too, same picker), page by page with ‹ › arrows
  inside it: tap a word to underline a mistake (red, saved — the student sees it in Memorize
  and in the Focus list), then grade Good / Average / Weak. **Next revision** sets the range
  the student will get for next time. **History** lists the past sessions at the bottom
  (#no, date, page + grade, revision + grade, next range).
- **Menu** (last tab) — Progress (pages memorized / 604, juz, day streak, this week,
  memorized ranges), **Memorized pages** (edit your ranges: from/to fields, add a range,
  remove one — the wheel, Progress and the new page all follow them), Settings (reciter,
  hidden-ayah style, pages a day, language: English · Français · العربية — Arabic switches
  the UI to right-to-left), credits.
- **First run** — a small Welcome sheet asks for the memorized pages (From → To) and the
  pages-a-day pace; Skip leaves things as they are. Everything stays editable in Menu →
  Memorized pages.

Pages 582–584 are embedded so the app starts offline-ish; any other page is fetched on
demand automatically. Page fonts, extra pages and audio need an internet connection.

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
