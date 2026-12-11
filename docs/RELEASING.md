# Releasing Say It Later

This guide covers signing and uploading a new version to Google Play. Secrets belong in `.env` (gitignored) or environment variables — never in tracked files.

## 1. Keystore

The release keystore is **not** in this repository. Keep it backed up in at least two private places.

To create one (only for a brand-new app):

```bash
keytool -genkey -v \
  -keystore ~/sayitlater.jks \
  -alias sayitlater \
  -keyalg RSA -keysize 2048 -validity 10000
```

Use a strong password and store it in a password manager.

## 2. Configure `.env`

```bash
cp .env.example .env
chmod 600 .env
```

Then edit `.env`:

```dotenv
SAYITLATER_STORE_FILE=/absolute/path/to/sayitlater.jks
SAYITLATER_STORE_PASSWORD=<store password>
SAYITLATER_KEY_ALIAS=sayitlater
SAYITLATER_KEY_PASSWORD=<key password>
```

`.env` and `*.jks` are gitignored. Verify with:

```bash
git check-ignore -v .env app/signing.properties local.properties
```

`app/signing.properties` is still supported as a legacy fallback, but it is also gitignored. Prefer `.env`.

## 3. Bump the version

In `app/build.gradle.kts`:

```kotlin
versionCode = 3      // increment by 1 for every Play upload
versionName = "1.2"  // user-facing version
```

## 4. Build

```bash
./scripts/build-release.sh
```

This loads `.env` and runs `./gradlew bundleRelease`. The signed bundle is:

```text
app/build/outputs/bundle/release/app-release.aab
```

To build other tasks through the same environment loader:

```bash
./scripts/build-release.sh assembleRelease
```

## 5. Upload to Play Console

1. Open [Google Play Console](https://play.google.com/console) → **Say It Later**.
2. Go to **Release → Production → Create new release**.
3. Upload `app-release.aab`.
4. Add release notes and roll out.

## 6. Verify before publishing

1. Record, preview, title, and save a reminder.
2. Schedule one at least a minute ahead and confirm the notification plays the recording.
3. Create several reminders, delete one, restart the app, and confirm the rest persist.
4. Deny microphone and notification permissions and confirm the app does not crash.
5. Confirm the AAB is signed with the same certificate as the previous release:

   ```bash
   keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab | head
   ```

## Recovery

If the keystore is lost, you cannot update the existing Play listing under the same identity. Restore it from your private backup; do not generate a replacement and expect Play to accept it.
