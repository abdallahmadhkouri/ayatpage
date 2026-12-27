# AyatPage Android app (APK + 2 home-screen widgets)

Native Android wrapper around the **same** `index.html` as the web app (shared HTML: `android/www/index.html`
is a copy of the repo-root `index.html`, written by `amc-demo/build.py`).

- **App** — one `WebView` (`MainActivity`) loading `www/index.html` via `WebViewAssetLoader`
  (origin `https://appassets.androidplatform.net` so localStorage + fetch work normally),
  plus a JS bridge `window.AyatNative.update(json)` called from the page's `render()`
  (snapshot → SharedPreferences `widget_data`/`snap` → widgets refresh) and `window.__gotoTab(tab)`.
- **Widgets** — **Memorize** (`MEMORIZE / Page 582 / An-Naba · Juz 30`, green title, opens the Memorize tab)
  and **Revision** (`TODAY'S REVISION / Page 562 → Page 564 / Part 1 of 7`, gold title, opens the Review tab;
  adds `✓` when today's revision is logged). Both 3×1, resizable. Sources:
  `app/src/main/java/net/ayatpage/app/` (`MainActivity`, `WidgetBridge`, `WidgetData`, `Widgets`,
  `MemorizeWidget`, `RevisionWidget`), layouts in `app/src/main/res/layout/widget_card*.xml`.
- Package `net.ayatpage.app`, minSdk 26, target 34, `versionName 0.1.0`.

## Build (on the Mac — the VPS has no Android SDK)

```bash
export PATH=/opt/homebrew/bin:$PATH
export ANDROID_HOME=$HOME/Library/Android/sdk
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
~/gradle/gradle-8.7/bin/gradle assembleDebug --no-daemon
# → app/build/outputs/apk/debug/app-debug.apk
```
(Gradle 8.7 is unpacked at `~/gradle/gradle-8.7`; AGP 8.5.2; dependency `androidx.webkit:webkit:1.11.0`.)

## Install on the phone (wireless debugging over Tailscale)

The S24 is reachable over Tailscale; enable Wireless debugging on the phone (Developer options) and note
the **port** shown there (it changes every time wireless debugging restarts):

```bash
adb connect 100.74.192.95:<PORT>          # from the VPS — works directly
adb -s 100.74.192.95:<PORT> install -r app-debug.apk
```

The debug APK is signed with the Mac's debug key, so `install -r` updates over an existing install
(same signature) and keeps the app's data.

## Release build (shared APK)

`assembleRelease` signs with the AyatPage **release key** — `ayatpage-release.jks`, alias `ayatpage`.
The key and its password live **outside the repo**:

| Where | What |
|---|---|
| Mac `~/src/ayatpage-signing/ayatpage-release.jks` | the keystore (RSA 2048, valid 10000 days, CN=AyatPage) |
| Mac `~/src/ayatpage-signing/keystore.properties` | password properties |
| VPS `~/.hermes/profiles/projects/workspace/ayatpage-signing/` | backup copy of both |
| `android/keystore.properties` (gitignored) | points `storeFile` at the Mac path; gradle reads it |

```bash
~/gradle/gradle-8.7/bin/gradle assembleRelease --no-daemon
# → app/build/outputs/apk/release/app-release.apk  (signed, not debuggable)
```

**Publish a release** so friends can install/update from one stable link:

```bash
cp app/build/outputs/apk/release/app-release.apk ayatpage.apk
gh release create vX.Y.Z ayatpage.apk --repo abdallahmadhkouri/ayatpage --title "AyatPage X.Y.Z (Android)" --notes "..."
# stable download: https://github.com/abdallahmadhkouri/ayatpage/releases/latest/download/ayatpage.apk
```

The debug APK (`assembleDebug`) is signed with the Mac debug key and is for local testing only —
it cannot install over the release build (different signature). Bump `versionCode`/`versionName`
in `app/build.gradle` before every published release.
