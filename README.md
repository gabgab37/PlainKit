# Plainkit

Plainkit is a home-screen launcher and suite of keypad-first apps for the Qin F21 Pro on Dumber OS.
It recognises the Qin keypad, opens Dumber OS's own apps in its design, follows Android 14's
Material You theme (plus Qin white and Qin black) and lets you choose the interface size. Every app
works with the keypad, the D-pad and the touchscreen.

Plainkit is a fork of [Sidekit](https://github.com/HarlenPostill/Sidekit) by Harlen Postill.

![Plainkit launcher](app/screenshots/launcher_grid_53-1129.png)

## Install

You need a phone running Android 12 (API 31) or later.

1. Build the `.apk` (see below) and install it from a computer with `adb install -r <file>.apk`.
2. Go home and choose **Plainkit** as the Home app.
3. In Accessibility, turn on **Plainkit keypad** and **Plainport projection**.

First launch opens a short setup that covers the Home app, theme, layout, permissions and the
keypad. [docs/onboarding.md](docs/onboarding.md) describes each step.

## What's inside

| | |
| --- | --- |
| Communication | Messages (SMS/MMS), Phonebook, Mail (IMAP/SMTP) |
| Productivity | Notes, Reminders, Calendar, Calculator, Clock, Files, Vault |
| Out and about | Maps, Trip Planning, Weather, Compass, Translate, Web browser |
| Media | Photos, Camera, Music, Video |
| More | Banking (Up, read-only), Health, Settings, Apps, Plainport |

On Dumber OS, Messages, Phonebook and Clock open the system apps, and Camera and Photos open Aperture
and Glimpse. Plainport opens other Android apps, such as Telegram, inside Plainkit's design.
Accounts are optional: every app works without one, and Mail and Banking only connect when you add
your own details.

## Build from source

Requirements: JDK 21 and the Android SDK (compile SDK 37). Android Studio sets up both.

```bash
git clone https://github.com/gabgab37/PlainKit.git
cd PlainKit
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. It installs as
`io.github.gabgab37.plainkit.dev` next to a release build.

### Project layout

| Path | What it holds |
| --- | --- |
| `app/` | The launcher and every built-in app (`app/src/main/java/hrln/interactive/sidekit/apps/`) |
| `sidekit/` | The shared design system: theme, components, action bar, keypad input and the T9 dictionary |
| `app/screenshots/` | Roborazzi screenshots of each screen at a 480x640 canvas |
| `docs/` | Setup, keypad mapping, service integrations and CI notes |
| `tools/`, `scripts/` | The T9 word-list builder and a transit API probe |

Kotlin packages and module names keep Sidekit's names so upstream changes can still be merged.

### Checks

```bash
./gradlew testDebugUnitTest             # JVM, Robolectric and screenshot tests
./gradlew lintDebug
./gradlew :app:assembleDebug :app:assembleRelease
```

The unit tests re-record the screenshots in `app/screenshots/`.

## Docs

- [Setup and launcher search](docs/onboarding.md)
- [Keypad mapping](docs/keypad-mapping.md)
- [Service integrations](docs/integrations.md)

## License

[MIT](LICENSE), from Sidekit. The T9 word list is derived from FrequencyWords (CC BY-SA 4.0); see
[sidekit/src/main/assets/t9/NOTICE](sidekit/src/main/assets/t9/NOTICE).
