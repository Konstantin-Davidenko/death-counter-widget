# Death Counter

An Android home-screen widget that counts how many people have died worldwide since you last
tapped it.

<p align="center">
  <img src="docs/states.png" width="760" alt="The widget in its three states: running, frozen and switched off">
</p>

## Why

The point is to see the time you spend from another perspective.

About two people die every second. As a statistic that is hard to feel. Next to a stopwatch it is
not: start the counter when you open a feed, join a queue or sit down in a meeting, and look at
it again when you are done.

| Time you spent | People who died meanwhile |
|---|---|
| a minute | about 121 |
| a 45-minute episode | about 5,400 |
| an hour | about 7,260 |
| eight hours of sleep | about 58,000 |
| a day | about 174,000 |

It is not meant to be gloomy. The design borrows from Día de Muertos, the holiday that remembers
the dead with colour: a papel picado garland, a sugar skull, marigolds and candles.

## What it does

- Shows the number of deaths since the counter was started, and the time that has passed.
- The number grows by one at every death, about twice a second, while you look at it.
- It counts deaths only: no births, no population, no other statistics.
- It fills its cell at every size, from 2×1 upwards.

<p align="center">
  <img src="docs/sizes.png" width="900" alt="The widget at four sizes, after three seconds, a minute, an hour and a day">
</p>

A tap moves the counter to its next state:

| State | What you see | What runs |
|---|---|---|
| Running | warm yellow digits, "deaths since last tap", the time ticks | a background service redraws the number |
| Frozen | cold white digits, "paused", the number and the time stand still | nothing |
| Off | dull digits struck through, "off · tap to start" | nothing; the app leaves memory |

The next tap after "off" starts again from zero.

The app itself (the Death Counter icon) shows the same counter as the widget, and a tap there
does the same. Below it is a status readout of the background service, for troubleshooting.

## Background work, notifications, privacy

- While a counter is running and the screen is on, a foreground service redraws the widget at
  every death. With the screen off nothing is redrawn.
- The app never asks for the notification permission, so it never puts anything into the
  notification shade. Android still lists it under "Active apps" in Quick Settings while the
  service runs.
- A frozen or switched-off counter needs no service. Once every widget is switched off, the app
  ends its own process, and the next tap starts it again.
- The app has no internet permission. It collects nothing and sends nothing.

## Where the numbers come from

Annual deaths worldwide from the UN World Population Prospects 2024, medium variant:

| Year | Deaths |
|---|---|
| 2025 | 63,135,984 |
| 2026 | 63,637,314 |
| 2027 | 64,625,684 |
| 2028 | 65,677,933 |

The rate is the figure of the current year divided by the length of a year (365.2425 days), which
gives about 2.02 deaths per second in 2026. Years outside the table use its first or last year.
The count is that rate multiplied by the elapsed time, rounded down.

This is an average, not a live feed: the widget knows nothing about any actual death.

## Install

1. Download the APK from the
   [latest release](https://github.com/Konstantin-Davidenko/death-counter-widget/releases/latest)
   to the phone and open it. Android asks once for permission to install apps from that source.
   The same file is kept in [`apk/`](apk/).
2. Touch and hold an empty spot on the home screen, open **Widgets** and pick **Death Counter**.

It needs Android 8.0 or newer. It was made for a Motorola ThinkPhone running Android 16; other
phones are untested. The APK is a debug build signed with a debug key.

## Build

You need a JDK (17 or newer; 21 is used here) and the Android SDK with platform 36 and build-tools
36.0.0. Android Studio is not required. Point Gradle at the SDK with `ANDROID_HOME` or a
`local.properties` file containing `sdk.dir=...`, then run:

```
./gradlew testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. `build.cmd` runs the same with
the toolchain paths of the machine the app was written on.

If `keystore/debug.keystore` exists, debug builds are signed with it, so that every build installs
over the previous one. That file is not in the repository; without it the default debug key of
the Android SDK is used.

The app uses only the Android framework: no AndroidX, Compose, Material or Glance.

## Project layout

| Path | What it is |
|---|---|
| `app/src/main/kotlin/…/DeathStats.kt` | the figures and the count math, free of Android classes |
| `…/Timers.kt` | the three states of a counter and where they are stored |
| `…/DeathWidgetProvider.kt` | the widget: taps, updates, boot |
| `…/TickService.kt` | the foreground service that redraws at every death |
| `…/WidgetRenderer.kt` | builds what the widget shows, one layout per size |
| `…/CountPainter.kt` | draws the number in the festive font |
| `…/MainActivity.kt` | the app screen |
| `app/src/test/` | unit tests of the count math and of the states |
| `tools/` | scripts that build the vector drawables, and the desktop preview |
| `assets-src/` | the original artwork and font, unmodified |
| `apk/`, `docs/releases/` | the built APK and the release notes of each version |
| `.github/workflows/release.yml` | publishes a release with that APK when a `v…` tag is pushed |
| `death-counter-widget-spec.md` | the original brief; parts of it have since been changed |

The pictures on this page are not phone screenshots. `tools/Preview.java` renders them on a
desktop from the app's own drawables and font, so small details differ from a real phone.

## Licence

You may use Death Counter, change it and share it, with or without your changes, for any
noncommercial purpose. You may not sell it or use it commercially. The terms are the PolyForm
Noncommercial License 1.0.0, in [LICENSE.md](LICENSE.md).

That covers what was made for this project. The artwork, the font and the Gradle wrapper are the
work of others and keep their own licences.

## Artwork and licences

All artwork and the font are existing, freely licensed works: the sugar skull and the papel
picado flag from Openclipart (CC0), the flowers, candle, butterfly and sparkles from Microsoft
Fluent Emoji (MIT), and the font Lilita One (SIL Open Font License 1.1). Authors, sources and
licence texts are listed in [ASSETS.md](ASSETS.md).
