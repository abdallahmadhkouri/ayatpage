# AyatPage

A mushaf-page hifz companion that runs in the browser — one HTML file, no build step.

Live: **https://abdallahmadhkouri.github.io/ayatpage/** · Report a bug: **[open an issue](https://github.com/abdallahmadhkouri/ayatpage/issues/new/choose)**

## Get AyatPage

- **Web — any phone (iPhone too):** open **https://abdallahmadhkouri.github.io/ayatpage/**
  in the browser. "Add to Home Screen" gives it an icon. Nothing to install.
- **Android app (adds the Memorize + Revision home-screen widgets):** download
  **https://github.com/abdallahmadhkouri/ayatpage/releases/latest/download/ayatpage.apk**
  on the phone and open it (allow "install unknown apps" when the phone asks). The link always
  serves the newest version — install it over the old one to update, your data stays.
- Progress lives on the device only (browser/local storage): no account, nothing uploaded.
  Each person picks their own memorized pages in the Welcome sheet.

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
  A **fixed action bar** sits above the bottom tabs: a joined `▶ Listen | ↻ ×N` group
  (long-press ↻ to set how many times it repeats — or ∞), then three icon buttons: hide all
  (crossed eye), show next (green chevron), show all (eye). Tap an ayah — or its ayah number — to hide
  or show it; a first-use yellow tip explains it and disappears after the first tap.
  Below the page: the page arrows (‹ = next page, › = previous — the mushaf reads right to
  left) with the surah/page/juz chip. A page you have never opened shows only its first ayah —
  the rest waits hidden (Blur or Blank, Menu → Settings). Listen plays the shown ayahs.
  Tapping the chip opens the surah picker: tap a surah to unfold its **page numbers** and tap
  the page — or simply **swipe left/right** on the page to flip pages. **Show all / Hide all**
  stays in effect as you change page (a fresh page otherwise shows only its first ayah).
- **Revision** — the date (editable — log a past day), then **Today's revision**: the app
  cuts your memorized pages into daily parts (5 a day by default, Menu → Pages a day) and
  shows **Part i of n** with a small strip and the line "Your N memorized pages are split
  into T parts — one part a day." The From/To fields read **Page 562 / Al-Mulk** and open the
  page picker. Each page of the part is a tick chip (**Page 565 / Page 566 / …**): tick them
  one by one as you revise them — when the last page is ticked the day is logged and the
  wheel moves to the next part. The bottom bar offers **Tick page N** for the next unticked
  page. When the teacher set a range for next time, the card shows that range ("set by
  teacher") instead. Tap any logged entry to edit
  (range, date) or delete it. **Focus** lists only the teacher's mistakes inside today's
  range (empty text otherwise); marks from other pages go to an **Other mistakes** card
  after the last-7-days list.
- **Teacher** — **New page evaluation** = the page open in the student's Memorize tab, shown
  as the mushaf: tap a word to flag it temporarily while listening (amber, not saved), then
  pick Good / Average / Needs work **under the page**. **Revision evaluation** is the same
  range as the student's Revision tab (editable there too, same picker), page by page with
  ‹ › arrows inside it: tap a word to underline a mistake (red, saved — the student sees it
  in Memorize and in the Focus list), then grade Good / Average / Weak. Under **Memorization
  quality** sits the **Repetition** counter (0–30, `−`/`+1`, `✕` to clear) for the page being
  evaluated — no validation needed. **Next revision**
  sets the range the student will get for next time. **History** lists the past sessions at
  the bottom (#no, date, page + grade, revision + grade, next range).
- **Menu** (last tab) — **Revision pages** first (the pages you revise — *murajaa*). It
  opens the page selector: a **By surah / By Juz** switch, then a folded list — each row has
  a **tick box** (select the whole surah or juz) and a chevron; tap the row to unfold it and
  see its **page numbers as tiles** to pick single pages. **Whole Quran** selects all, and
  selections merge into one or several ranges (`21 pages selected · 2 ranges`). Then **Pages
  a day** (any number 1–60), then Progress, Settings (theme, accent colour, mushaf print, reciter,
  hidden ayahs, language), About, credits.
- **First run** — a welcome sheet explains how it works (hide the ayahs → recite from memory →
  reveal & check), then asks **Which pages have you memorized?** (opens the page selector; nothing
  is pre-selected) and **Pages to revise per day** (defaults to 5, editable), then Start.
  Everything stays editable in Menu → Revision pages. Menu → About → **Reset all data** brings the
  welcome sheet back (Back up / Restore move your data as a text code).
- **Look & language** — Theme defaults to Light (Menu → Theme: System / Light / Dark), accent colour
  (5 choices), Mushaf print: Clear (Madinah 1421 print — the current print, default) or Classic
  (Madinah 1405 print). Language follows the phone unless set in the Menu.

Pages 582–584 are embedded so the app starts offline-ish; any other page is fetched on
demand automatically. Page fonts, extra pages and audio need an internet connection.

## Android app (APK + widgets)

An Android wrapper of the same page lives in [`android/`](android/): same `index.html` (shared HTML),
plus two interactive 4×2 home-screen widgets:

- **Memorize** — your new page (surah · juz), the **first ayah of the page** in Arabic (large), and
  `‹ ›` to change the page.
- **Revision** — today's range and part, with a **tappable chip per page** (`565`, `566`, …): tap
  a chip to tick it (`✓ 565`, green), tap again to untick. When every page is ticked the day is logged.
- Both widgets rearrange themselves when resized — dragged small they switch to a compact layout.

Release builds are signed (`v0.2.0` is the first public release — download link above; source and
build notes: `android/README.md`).

## Data & credits

- Mushaf page layout + QPC glyphs: [zonetecde/mushaf-layout](https://github.com/zonetecde/mushaf-layout)
  (`v2` branch — QPC1 1405H and QPC2 1421H editions). QPC fonts © King Fahd Glorious Qur'an Printing Complex.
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
