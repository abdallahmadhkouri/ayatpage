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

- **Memorize** — the real Madinah page (15 lines, per-page mushaf font) fills the screen. A thin
  accent line on the spine edge — left for an odd page, right for an even page — shows whether the
  page sits on the right or on the left in the printed book. **Swipe the page** to turn it: drag
  it to the right and the next page slides in from the left under your finger; release past a
  quarter of the page (or flick) and the turn completes, otherwise it snaps back. Below the page
  sit the arrows (‹ = next page, › = previous — the mushaf reads right to left) with the
  surah/page/juz chip; tapping the chip opens the surah picker with the page numbers. The fixed
  action bar has two rows: the top row holds a compact play button (▶ / ❚❚) with the repeat button
  (↻ ×N — long-press to set the count, or ∞) on the left and the **Ayahs shown: 1/7** counter on
  the right; the bottom row holds three buttons that name what they act on — **Show all ayahs**,
  **Hide all ayahs**, **Show next ayah**. Tap an ayah — or its ayah number — to hide or show it;
  on first use a yellow tip explains the controls and disappears after the first tap. A page you have never opened shows only its first ayah —
  the rest waits hidden (Blur or Blank, Menu → Settings). Listen plays the shown ayahs.
  **Show all / Hide all** stays in effect as you change page.
- **Revision** — at the top, **Today's revision**: the **Pages** field shows the pages chosen for
  today (5 pages · 16–20 — prefilled from what follows your last revision) and a tick chip per
  page — each chip shows the page number and the page's first two words (e.g. 16 · إِنَّ لِلْمُتَّقِينَ)
  so you recognize the page without knowing its number. The page pill under the mushaf also
  shows the first words of the page. **Long-press** a page chip (or the page pill) to peek at the
  page itself — a miniature of the real mushaf page opens with its surah, juz and ayah range,
  and an **Open this page** button. Tap the field to open the page picker — it only offers the pages you have memorized, in
  the same surah/Juz list as the selector — and pick exactly the pages you want to revise today,
  anywhere in the Quran (several ranges are fine: e.g. 1–5 and 300–302). Tick the pages one by
  one as you revise them — when the last page is ticked the day is logged (the bottom bar offers
  **Tick page N** for the next unticked page). Once today's revision is logged the card shows the
  logged entry; tap it to edit the pages or the date, or delete it. **Common mistakes** lists
  every word the teacher underlined, grouping successive words of the same verse into one phrase;
  tap a row to open its page in the mushaf. **History** sits at the bottom and lists every past
  day — each entry is editable (tap it) and the **＋** of any day, even an empty one, adds a
  revision for that day.
- **Teacher** — **New page evaluation** = the page open in the student's Memorize tab, shown
  as the mushaf: tap a word to flag it temporarily while listening (amber, not saved), then
  pick Good / Average / Needs work **under the page**. Under **Memorization quality** sits the
  **Repetition** counter (0–30, `−`/`+1`, `✕` to clear) for the page being evaluated — no
  validation needed. **Revision evaluation** covers the range the student recited: From/To
  pickers, the page with ‹ › arrows and a centre **Page X · Page i of n** button that opens the
  page picker; tap a word to underline a mistake (red, saved — the student sees it in Memorize
  and in Common mistakes), then grade Good / Average / Weak. **Next revision** records the range
  for next session. **History** lists the past sessions at the bottom; tap a session to see its
  details and edit it (date, page, grades, ranges) or delete it.
- **Menu** (last tab) — **Revision pages** first (the pages you revise — *murajaa*). It
  opens the page selector: a **By surah / By Juz** switch, then a folded list — each row has
  a **tick box** (select the whole surah or juz) and a chevron; tap the row to unfold it and
  see its **page numbers as tiles** to pick single pages. **Whole Quran** selects all, and
  selections merge into one or several ranges (`21 pages selected · 2 ranges`). Then **Pages
  a day** (any number 1–60), **Revision schedule** (custom parts), Progress, Settings (theme,
  accent colour, mushaf print, reciter, recitation speed, hidden ayahs, language), About, credits.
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
