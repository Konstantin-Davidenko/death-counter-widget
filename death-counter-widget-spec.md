# Build spec: "World Death Counter" Android home-screen widget

This file is a brief for an AI coding agent (e.g. Claude Code) running on the user's computer.
Read it fully before doing anything.

## 0. Target device and fixed decisions

- **Phone:** Motorola ThinkPhone (XT2309-2), **Android 16** (API 36). Test everything there.
- **No notifications. Ever.** The user rejected a permanent notification, even a silent one.
  The app must never request `POST_NOTIFICATIONS` and must never show anything in the
  notification shade (see §3).

## 0.1 Before you start — ask the user

1. Which OS is the computer you are running on (Windows / macOS / Linux)? Is a JDK 17+ already
   installed?
2. How much free disk space is there, and on which drive? (Budget below.)
3. Package name / app name preferences (defaults: `lv.konst.deathcounter`, "Мировой счётчик").

Do not download the SDK until the user has confirmed the disk budget.

## 1. What the user wants

A native Android home-screen widget that shows **how many people have died worldwide since the
widget was last tapped**. It must **tick live, about 2 per second, while the user looks at it**,
like a stopwatch. Tapping the widget resets the count to 0.

Tone: **not gloomy**. Visual theme: **Día de Muertos** (festive, colourful; see §5).

### Already tried and rejected — do not propose these again
- Claude app widgets: code runs only on a schedule (5-minute steps at best); only clocks,
  chronometers and progress bars tick on their own. The count cannot tick.
- KWGT (Kustom Widget Maker): per-second updates are disabled for home-screen widgets
  (official FAQ); real refresh is about once a minute. KLWP (live wallpaper) was also rejected.
- Home Assistant widgets: work, but the user does not like their design.

## 2. The numbers

Source: UN World Population Prospects 2024, medium variant (annual deaths, worldwide):

| Year | Deaths |
|---|---|
| 2025 | 63,135,984 |
| 2026 | 63,637,314 |
| 2027 | 64,625,684 |
| 2028 | 65,677,933 |

- `deathsPerSecond(year) = deaths[year] / (365.2425 * 86400)` → about 2.017/s in 2026.
  Use the current year's value; clamp to the first/last year in the table.
- `count = floor((nowMillis - lastResetMillis) / 1000.0 * deathsPerSecond)`, as a `Long`.
- **Deaths only.** No births, no population growth, no other statistics — the user explicitly
  wants just the death counter.

## 3. How to make it tick every second (the core technical problem)

A widget is a `RemoteViews` snapshot. Only `Chronometer`, `TextClock`, `AnalogClock` and
auto-flipping `ViewFlipper`/`AdapterViewFlipper` change by themselves. A number that changes every
second must be pushed by the app with `AppWidgetManager.updateAppWidget()` every second.

The hard constraint is **no notifications** (§0). Two candidate approaches; tell the user the
trade-off of each before building, and let them choose.

### Option A: foreground service whose notification is never shown
- A foreground service with a `Handler` that ticks aligned to whole seconds and pushes a
  partial update (`partiallyUpdateAppWidget`) to every placed widget instance.
- Tick only while the screen is on: register `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` (and
  `ACTION_USER_PRESENT`) dynamically inside the service; stop the handler on screen off, resume
  and immediately redraw on screen on.
- Never declare or request `POST_NOTIFICATIONS`. On Android 13+ a foreground service still runs
  without that permission, but its notification is not shown in the shade. **Caveat to tell
  the user up front:** Android still lists the app under "active apps" (the foreground-service
  task manager at the bottom of Quick Settings). If the user does not accept even that, use
  Option B. Verify on the ThinkPhone (Android 16) that the shade stays empty.
- Android 14+ (targetSdk 34+): `android:foregroundServiceType="specialUse"` plus the
  `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` property; permissions `FOREGROUND_SERVICE` and
  `FOREGROUND_SERVICE_SPECIAL_USE`. Check the current foreground-service rules for API 36
  (time limits, start-from-boot restrictions) instead of assuming older behaviour.
- Starting a foreground service from the background is restricted (Android 12+). A tap on the
  widget is an allowed start. Design so that the widget is still correct when the service is
  not running: every update computes the count from the stored timestamp, and a tap
  (re)starts the service. If a restart after reboot is not allowed, the first tap starts it.
- Stop the service in `onDisabled()` (last widget removed).

### Option B: no service at all — pre-rendered flipper (experimental)
- A `ViewFlipper` with `autoStart="true"` and `flipInterval="1000"`, filled with ~60 children,
  each holding the count for one upcoming second; an inexact repeating alarm refreshes the batch
  about once a minute. Nothing runs between refreshes; the launcher flips by itself.
- Known risk: the launcher pauses the flipper when the screen is off or the page is not visible,
  so after that the shown number lags until the next refresh (up to about a minute). Prototype
  this first and measure the lag on the ThinkPhone before polishing.

In both options the elapsed time is a `Chronometer` (`setChronometer(base, null, true)`), which
ticks by itself in the launcher at no cost.

## 4. Behaviour

- Tap anywhere on the widget → reset that widget's timestamp to now (per `appWidgetId`, stored in
  `SharedPreferences`), redraw immediately, ensure the service runs. `PendingIntent` must be
  `FLAG_IMMUTABLE`.
- First placement: the timestamp starts at the moment the widget is added.
- Number format: Russian grouping (`1 234 567`, narrow no-break space) via `NumberFormat` for
  `Locale("ru")`. Use Android `plurals` for the noun: one = «смерть», few = «смерти»,
  many = «смертей», other = «смерти».
- Several widget instances work independently.
- `updatePeriodMillis` may stay at the minimum (30 min); it is only a fallback.

## 5. Design: Día de Muertos, festive, not gloomy

- **It must fill its cell edge to edge at every size.** The user's earlier widget was a wide
  rectangle floating inside a square 2×2 cell. Use Android 12+ responsive layouts
  (`RemoteViews(Map<SizeF, RemoteViews>)`), `targetCellWidth/Height = 2`, `resizeMode` both ways,
  root background with `android:id="@android:id/background"` and the system widget corner radius.
  Test in a square 2×2 cell, a 4×2 cell and a 2×1 cell.
- Palette (adjust for contrast): night ground deep purple `#2B0A3D`; marigold orange `#FF8F00`,
  marigold yellow `#FFC107`, hot pink `#E91E63`, turquoise `#00BFA5`, bone white `#FFF8E1`.
- Elements:
  - a **papel picado** garland along the top edge (a row of small coloured paper flags with
    cut-out patterns);
  - a **sugar skull (calavera)** with flower details, colourful and friendly, not scary;
  - **marigolds (cempasúchil)** as accents;
  - the **counter as the hero**: large, bold, festive digits;
  - a small line with the elapsed time (`Chronometer`) and a short label.
- Small (2×2): papel picado strip, skull small at one side, big number, label. Larger sizes show
  the same content with more room for the decoration — never extra statistics.
- Custom fonts in `RemoteViews`: check whether a `res/font` font set via `android:fontFamily` in the
  widget layout renders on the user's Android version. If not, draw the number into a `Bitmap`
  with that `Typeface` and set it on an `ImageView` (watch the RemoteViews bitmap memory limit).
- UI language: Russian. All user-visible text lives in `res/values/strings.xml`:
  label «Смертей с последнего нажатия» (short form «С нажатия»).

## 6. Assets — policy (important to the user)

- Always prefer **existing, commercially usable** assets over drawing them from scratch.
- Candidate sources (check the licence of each file and record it in `ASSETS.md`):
  - Microsoft Fluent Emoji (MIT, commercial use allowed): blossom / sunflower / candle etc. —
    https://github.com/microsoft/fluentui-emoji
  - Openclipart (CC0) or SVG Repo (only items marked CC0/MIT) for a sugar skull and papel picado.
  - Google Fonts (OFL) for the digits, e.g. "Lilita One", "Bungee", "Chela One", "Sancreek".
- Convert SVGs to Android vector drawables where possible (small APK, sharp at any size).
- **If you cannot download an asset yourself:** give the user a concrete checklist — what,
  exact URL, which file(s), exact destination path in the project — use only a trivial
  placeholder meanwhile, and wait for the user to report which items they could not get. Only
  those may then be generated procedurally, after discussing it with the user.

## 7. Build setup with little disk space

- **No Android Studio, no emulator, no system images, no NDK.** Command line only.
- Expected footprint: JDK 17 (~300 MB if missing) + Android command-line tools, one
  `platforms;android-<current>` and one `build-tools;<current>` (~400–500 MB) + Gradle and its
  cache (~1–1.5 GB). Total about 2–2.5 GB. Check free space first; if needed, point
  `ANDROID_HOME` and `GRADLE_USER_HOME` to a drive with more room.
- Keep dependencies minimal: Kotlin + framework APIs only. **No AndroidX, no Compose, no
  Material, no Glance** — they bloat the Gradle cache. (Lean alternative if space is very tight:
  plain Java and a manual `aapt2` + `javac` + `d8` + `apksigner` build, about 1 GB total.)
- Use the latest stable AGP/Gradle/Kotlin versions that are compatible with each other and with
  the installed JDK; check this instead of guessing.
- `minSdk 26`, `targetSdk` = the current stable API level.
- Output: a debug-signed APK (`./gradlew assembleDebug`). Keep the same debug keystore so later
  builds install as updates.
- Install on the phone: either USB + `adb install -r` (platform-tools, ~40 MB) or copy the APK to
  the phone and allow "Install unknown apps" for the file manager.

## 8. Code rules

- Code comments in **English only**; no Cyrillic in source code (Russian text only in
  `strings.xml`).
- Small and readable: one `AppWidgetProvider`, one service, one renderer, one constants file.
- JVM unit tests for the count math (rate per year, clamping, floor, reset).

## 9. Acceptance checklist (on the user's phone)

- [ ] Fills a square 2×2 cell completely; also looks right at 4×2 and 2×1.
- [ ] While the screen is on, the number visibly grows by about 2 every second.
- [ ] The elapsed time ticks every second.
- [ ] A tap resets to 0 and the count restarts.
- [ ] After screen off → on, the number jumps to the correct value at once.
- [ ] After a reboot the number is correct; ticking resumes (or after the first tap, if Android
      does not allow an automatic start — tell the user which).
- [ ] No notification ever appears in the shade; the user knows about any "active apps" entry.
- [ ] Only the death count is shown — no births or other statistics.
- [ ] Battery: no ticking while the screen is off.
- [ ] Every asset has its licence recorded in `ASSETS.md`.
