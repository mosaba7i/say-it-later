<div align="center">
  <img src="docs/icon.png" width="112" alt="Say It Later app icon" />

  <h1>Say It Later</h1>

  <p><strong>Your voice. Later.</strong><br/>
  Record a thought now. Hear it back when it matters.</p>

  <a href="https://play.google.com/store/apps/details?id=com.sayitlater">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="64" />
  </a>

  <br/><br/>

  ![Latest release](https://img.shields.io/badge/release-1.2%20(3)-EA8B80)
  ![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
  ![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
  ![Offline](https://img.shields.io/badge/offline--first-no%20account%20%C2%B7%20no%20cloud-242421)
  ![License](https://img.shields.io/badge/license-MIT-blue)
</div>

---

**Say It Later** is a simple, private voice-reminder app for Android. Record a thought in your own voice, pick a date and time, and your future self hears exactly what you said — as a real notification.

No account. No cloud. No ads. No analytics. Everything stays on your device.

## Download

- **Google Play:** https://play.google.com/store/apps/details?id=com.sayitlater
- **Latest release:** `1.2` (versionCode `3`), updated September 18, 2026
- **Package:** `com.sayitlater`
- **Privacy policy:** https://mohammedalsabahidev.github.io/sayitlater/

## Screenshots

Screenshots from the [Google Play listing](https://play.google.com/store/apps/details?id=com.sayitlater).

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/play-01-home.png" width="160" alt="Home screen" /><br/><sub>Home</sub></td>
    <td align="center"><img src="docs/screenshots/play-02-pick-time.png" width="160" alt="Pick a date and time" /><br/><sub>Pick a time</sub></td>
    <td align="center"><img src="docs/screenshots/play-03-compose.png" width="160" alt="Compose a voice reminder" /><br/><sub>Compose</sub></td>
    <td align="center"><img src="docs/screenshots/play-04-notification.png" width="160" alt="Voice reminder notification" /><br/><sub>Notification</sub></td>
    <td align="center"><img src="docs/screenshots/play-05-features.png" width="160" alt="Private, offline and lightweight" /><br/><sub>Private &amp; offline</sub></td>
  </tr>
</table>

## Features

- **Voice reminders** — record your thought and use your own voice as the reminder sound.
- **Flexible scheduling** — choose Today, Tomorrow, or any custom date and time.
- **Preview and replay** — listen before saving, and replay when the reminder arrives.
- **Reliable delivery** — exact alarms with an inexact fallback, plus restore after reboot and app updates.
- **Rescheduling** — change the date or time of any saved reminder.
- **Vibration control** — toggle notification vibration in Settings.
- **Simple organization** — see upcoming reminders on the home screen and manage everything in All Messages.
- **Offline and private** — recordings and reminders never leave your device.
- **No account, cloud, analytics, or ads.**

## How it works

1. Tap the microphone and record a reminder.
2. Add a title and choose when it should play.
3. Save it and forget about it.
4. At the scheduled time, Android shows a notification and plays your recording.

Because Android notification-channel sounds are immutable after creation, the app creates one notification channel per reminder, using that reminder's local recording as the channel sound. Deleting a reminder cancels its alarm, deletes its audio file, and removes its channel.

## Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Local database | Room |
| Scheduling | `AlarmManager` + broadcast receivers |
| Audio | `MediaRecorder` / `MediaPlayer` |
| Build | Gradle 8.9, Android Gradle Plugin, KSP |
| SDK | minSdk 26, compile/targetSdk 36 |

## Project structure

```text
SayItLater/
├── app/
│   ├── build.gradle.kts          # app module, signing config
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/sayitlater/
│       │   ├── App.kt            # Compose UI and screen state
│       │   ├── AudioManager.kt   # recording and playback
│       │   ├── Data.kt           # Room entities, DAO, repository
│       │   ├── MainActivity.kt   # entry activity
│       │   ├── SayItLaterApplication.kt
│       │   └── Scheduling.kt     # alarms, channels, notifications, receivers
│       └── res/                  # fonts, doodles, icon, theme
├── docs/                         # privacy policy, screenshots, release guide
├── scripts/build-release.sh      # loads .env, then runs Gradle
├── .env.example                  # signing variables template
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

## Build from source

**Requirements:** JDK 17 and Android SDK 36 (or Android Studio with a matching SDK).

```bash
git clone https://github.com/mosaba7i/say-it-later.git
cd say-it-later
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Release signing

Signing secrets are **never committed**. They live in `.env`, which is gitignored, or in environment variables.

1. Copy the template:

   ```bash
   cp .env.example .env
   ```

2. Fill in the four `SAYITLATER_*` values (keystore path, store password, key alias, key password).

3. Build a signed release bundle:

   ```bash
   ./scripts/build-release.sh
   ```

   The script loads `.env` and runs `./gradlew bundleRelease`. Output:

   ```text
   app/build/outputs/bundle/release/app-release.aab
   ```

   Without `.env`, the release build is unsigned and still suitable for local inspection.

See [docs/RELEASING.md](docs/RELEASING.md) for keystore creation, versioning, and Play Console upload steps.

> **Security:** never commit `.env`, `*.jks`, `app/signing.properties`, or `local.properties`. They are all covered by `.gitignore`.

## Permissions

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | Record your voice, requested only when you tap the mic. |
| `POST_NOTIFICATIONS` | Show reminders on Android 13+. |
| `SCHEDULE_EXACT_ALARM` | Deliver reminders on time; falls back to inexact. |
| `RECEIVE_BOOT_COMPLETED` | Restore future alarms after a reboot. |
| `VIBRATE` | Optional notification vibration. |

## Privacy

Say It Later collects nothing. There is no backend, no network dependency, no analytics, and no advertising SDK. Audio and reminder metadata stay in local storage on your device.

Read the full policy in [docs/privacy.html](docs/privacy.html) or at https://mohammedalsabahidev.github.io/sayitlater/.

## Contributing

Issues and pull requests are welcome. Please open an issue first for larger changes, keep the app offline-first, and avoid adding network permissions or third-party trackers.

## License

Released under the [MIT License](LICENSE).

Kalam font by Indian Type Foundry is licensed under the SIL Open Font License 1.1 — see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Contact

**Mohammed Hassan Yahya Alsabahi (Saweha)** — [mohammedalsabahi.dev@gmail.com](mailto:mohammedalsabahi.dev@gmail.com)

---

<div align="center"><sub>Say it now. Hear it later.</sub></div>
