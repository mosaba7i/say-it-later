# Say It Later

## What the App Does

**Say It Later** is an offline Android voice-reminder app.

The user can:

1. Record a voice message.
2. Listen to the recording.
3. Add a title.
4. Choose a date and time.
5. Receive an Android notification that plays the recording later.SAY IT LATER - PROJECT EXPLANATION
===================================

WHAT THE APP DOES
-----------------
Say It Later is an offline Android voice-reminder app. The user records a
short voice message, listens to it, gives it a title, chooses a date and time,
and saves it. At the scheduled time Android shows a notification and plays the
user's recording.

The app is local-first:
- No account or sign-in
- No server or backend
- No cloud database
- No required internet connection
- Audio and reminder data stay on the device


LANGUAGES USED
--------------

1. Kotlin (.kt files)
   Kotlin is the main programming language. It implements the Android screens,
   recording and playback, database access, scheduling, notifications,
   permissions, and application startup.

   Important Kotlin files:
   - MainActivity.kt: Android entry activity. It loads the Compose app.
   - App.kt: Most of the user interface and screen state. It contains the home,
     recording, new message, all messages, detail, and settings screens.
   - AudioManager.kt: Starts/stops MediaRecorder and controls MediaPlayer.
   - Data.kt: Defines the Reminder data model, Room DAO, database, and repository.
   - Scheduling.kt: Creates alarms, notification channels, notifications, and
     broadcast receivers.
   - SayItLaterApplication.kt: Creates the shared repository and scheduler when
     the app starts.

   Kotlin also uses Android and Jetpack libraries. Kotlin coroutines allow slow
   work, such as database and audio-file operations, to run without blocking
   the UI. Kotlin Flow continuously sends updated reminder lists to the screen.

2. Kotlin DSL (.gradle.kts files)
   Kotlin DSL is Kotlin syntax used as build configuration, not app runtime
   code. It tells Gradle which Android/Kotlin plugins, SDK versions, libraries,
   and build options to use.

   - settings.gradle.kts: Names the project, configures repositories, and
     includes the app module.
   - build.gradle.kts: Declares plugin versions shared by the project.
   - app/build.gradle.kts: Configures the Android app, SDK levels, Java/Kotlin
     target, Compose, and dependencies.

3. XML (.xml files)
   XML is used for Android platform configuration and simple resources.

   - AndroidManifest.xml: Declares the app, launcher activity, receivers, and
     permissions such as microphone, notifications, exact alarms, and boot
     completion.
   - res/values/strings.xml: Stores the app name.
   - res/values/styles.xml: Defines the Android theme.
   - res/drawable/*.xml: Contains drawable and launcher/notification icons.

4. Java compatibility and generated Java
   The app is written in Kotlin, but Kotlin runs on the JVM and targets Java 17.
   Android and Room generate/use Java bytecode behind the scenes. Java is not a
   separate hand-written app language in this project.

5. Shell and Windows batch scripts
   - gradlew: Unix/Linux/macOS Gradle wrapper script.
   - gradlew.bat: Windows Gradle wrapper script.
   These scripts let developers run the exact Gradle version required by the
   project without installing Gradle globally.

6. Binary resources
   PNG files provide the paper/doodle artwork and TTF files provide the Kalam
   handwritten font. These are resources, not programming languages.


TOOLS AND FRAMEWORKS
--------------------

- Android Studio: Main IDE for editing, running, debugging, and using an
  emulator or physical Android device.
- Android SDK: Provides Android API 36 for compiling and targeting the app.
- Gradle: Builds the project, resolves libraries, runs tests, and produces APKs.
- Gradle Wrapper: The project-local ./gradlew command.
- Kotlin compiler: Compiles Kotlin source to Android/JVM bytecode.
- JDK 17: Required by the project's Java and Kotlin compilation settings.
- Jetpack Compose: Declarative UI toolkit. Kotlin composable functions describe
  what each screen looks like, and state changes cause the UI to update.
- Material 3: Provides Compose UI components, icons, color schemes, and theme
  support. The app customizes it with paper, coral, ink, and handwritten styles.
- AndroidX Activity Compose: Connects the Android activity lifecycle to Compose.
- AndroidX Lifecycle Compose/ViewModel Compose: Supports lifecycle-aware UI
  state patterns and Compose integration.
- Room: SQLite abstraction used to store reminder metadata safely. KSP generates
  the database implementation from the Kotlin annotations.
- Kotlin Coroutines: Runs asynchronous database, file, and media work.
- Kotlin Flow: Streams the current reminder list from Room to the UI.
- MediaRecorder: Records microphone audio into a local 3GP file.
- MediaPlayer: Plays recordings in the app and when a reminder fires.
- AlarmManager: Schedules the future reminder event, using an exact alarm when
  Android permits it and an idle-tolerant inexact alarm otherwise.
- NotificationManager: Creates channels and displays Android notifications.
- BroadcastReceiver: Receives alarm, replay, boot, and app-replacement events.
- MediaStore: On Android 10 and newer, publishes saved recordings to the
  device's Music/Say It Later folder and returns a content URI.


HOW THE APP IS BUILT
--------------------

1. Gradle reads settings.gradle.kts and the root build.gradle.kts.
2. The app module applies the Android application, Kotlin Android, Compose, and
   KSP plugins.
3. Gradle downloads the declared AndroidX, Compose, Room, and coroutine
   dependencies from Google Maven and Maven Central.
4. Kotlin source is compiled with JDK 17. Compose compiler support processes the
   composable UI, while KSP generates Room database code.
5. Android resources are processed and merged with the manifest.
6. Android packages the compiled code and resources into an APK.

Useful commands from the project directory:
- ./gradlew assembleDebug       Build a debug APK.
- ./gradlew test                Run JVM unit tests, if tests exist.
- ./gradlew lint                Run Android lint checks.
- ./gradlew clean               Remove generated build output.

The debug APK is normally created at:
app/build/outputs/apk/debug/app-debug.apk


RUNTIME FLOW
------------

STARTUP
SayItLaterApplication creates a ReminderRepository and ReminderScheduler.
The repository opens the Room database named say-it-later.db. It also performs
notification-channel migration work. MainActivity then calls setContent and
loads SayItLaterApp, the Compose root.

RECORDING
1. The user taps the microphone button.
2. The app checks RECORD_AUDIO permission and requests it only when needed.
3. AudioManager creates a file in the app's private files directory.
4. MediaRecorder captures microphone audio into that file.
5. The user can pause/resume or stop the recording.
6. The app previews the recording with MediaPlayer.

SAVING A REMINDER
1. The user enters a title and picks today, tomorrow, or a custom date/time.
2. On Android 10+, AudioManager.publish copies the local file to
   Music/Say It Later through MediaStore and stores the resulting content URI.
   Older Android versions keep the private file path.
3. Room saves a Reminder containing the title, audio location, schedule,
   duration, status, and notification channel ID.
4. ReminderScheduler registers an AlarmManager alarm.
5. On Android 13+, POST_NOTIFICATIONS permission is requested so delivery can
   appear in the notification shade.

REMINDER DELIVERY
1. AlarmManager sends an intent to ReminderReceiver at the scheduled time.
2. The receiver loads the reminder from Room and verifies that its audio exists.
3. NotificationManagerHelper creates/configures the notification channel and
   creates the notification with a Play action.
4. Android displays the notification while MediaPlayer plays the recording.
5. The reminder is marked PAST in Room after delivery.

DELETE AND RESTART BEHAVIOR
Deleting a reminder cancels its alarm, deletes its audio file or content URI,
removes its notification channel, and removes its Room row. BootReceiver listens
for device boot and app replacement, then schedules all future reminders again.


DATA AND ARCHITECTURE
---------------------

- UI layer: Compose functions in App.kt hold screen state and respond to taps.
- Audio layer: AudioManager owns MediaRecorder and MediaPlayer instances.
- Data layer: Reminder is the Room entity; ReminderDao executes SQL; the
  repository exposes a Flow and performs save/update/delete operations.
- Scheduling layer: ReminderScheduler owns alarms. Broadcast receivers handle
  delivery, replay, boot, and app replacement.
- Resource layer: XML values, icons, PNG doodles, and TTF fonts style the app.

The design is intentionally a small single-module Android app. It has no
network layer because all required behavior happens on the device.


PERMISSIONS
-----------

- RECORD_AUDIO: needed to capture voice recordings.
- POST_NOTIFICATIONS: needed on Android 13+ to show notifications.
- SCHEDULE_EXACT_ALARM: allows precise scheduling where Android grants access.
- RECEIVE_BOOT_COMPLETED: lets the app restore future alarms after reboot.

The app remains usable when microphone or notification permission is denied, but
recording or notification delivery will not work until the relevant permission
is enabled.


PROJECT SETTINGS
----------------

- Namespace/application ID: com.sayitlater
- Compile SDK: Android API 36
- Target SDK: Android API 36
- Minimum SDK: Android API 26
- Java/Kotlin JVM target: 17
- Version: 1.0, versionCode 1
- Database version: Room version 1
- Primary UI style: warm paper, coral ink, doodles, thin borders, and Kalam font

Note: the settings screen labels the recording option as "AAC", but the current
AudioManager implementation records a 3GP container with AMR-NB or AMR-WB. The
actual encoder is selected by the Standard/High quality setting in code.

The app does not use an account, backend, cloud storage, AI, or required
internet connection.

---

## Technology Stack

| Technology | Purpose |
| --- | --- |
| **Kotlin** | Main programming language |
| **Jetpack Compose** | Builds the user interface |
| **Material 3** | Android UI components and theming |
| **Room** | Stores reminder information in SQLite |
| **Kotlin Coroutines** | Runs background work without freezing the UI |
| **Kotlin Flow** | Sends database updates to the UI |
| **MediaRecorder** | Records microphone audio |
| **MediaPlayer** | Plays recordings |
| **AlarmManager** | Schedules future reminders |
| **NotificationManager** | Creates and displays notifications |
| **BroadcastReceiver** | Responds to alarms, reboot, and app updates |
| **MediaStore** | Saves recordings in `Music/Say It Later` |
| **Gradle** | Builds the Android project |
| **KSP** | Generates Room database code |
| **JDK 17** | Compiles the project |
| **Android Studio** | Main development environment |

---

## Languages and File Types

### Kotlin: `.kt`

Kotlin is the main app language. It controls the screens, database, audio,
permissions, alarms, and notifications.

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SayItLaterApp() }
    }
}
```

Main Kotlin files:

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Starts the Compose UI |
| `App.kt` | Contains the screens and UI state |
| `AudioManager.kt` | Records and plays audio |
| `Data.kt` | Defines the Room entity, DAO, database, and repository |
| `Scheduling.kt` | Handles alarms, notifications, and receivers |
| `SayItLaterApplication.kt` | Initializes shared app services |

### Kotlin DSL: `.gradle.kts`

Kotlin DSL is used to configure Gradle. It is not code that runs inside the
app. It tells Android how to compile and package the project.

```kotlin
android {
    namespace = "com.sayitlater"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        targetSdk = 36
    }
}
```

- `settings.gradle.kts` names the project and includes the `app` module.
- `build.gradle.kts` defines shared plugin versions.
- `app/build.gradle.kts` defines the Android SDK, dependencies, and build rules.

### XML: `.xml`

XML configures Android and stores simple resources.

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

- `AndroidManifest.xml` declares permissions, activities, and receivers.
- `res/values/strings.xml` stores text such as the app name.
- `res/values/styles.xml` defines the Android theme.
- `res/drawable/*.xml` contains icons and drawable resources.

### Java and Generated Code

The project is written in Kotlin, but Kotlin runs on the Java Virtual Machine.
The project targets Java 17. Android and Room can generate Java bytecode and
source files behind the scenes. There are no separate hand-written Java files
in the app.

### Shell and Batch Scripts

- `gradlew` is the Gradle wrapper for Linux and macOS.
- `gradlew.bat` is the Gradle wrapper for Windows.

These scripts run the project's required Gradle version without requiring a
global Gradle installation.

### Images and Fonts

- `.png` files provide the doodles and background artwork.
- `.ttf` files provide the Kalam handwritten font.

These are app resources, not programming languages.

---

## How the App Is Built

```text
Gradle configuration
        |
        v
Kotlin compiler + Compose compiler + KSP
        |
        v
Android resources and manifest processing
        |
        v
Debug or release APK
```

The build process is:

1. Gradle reads the project configuration.
2. Gradle downloads Compose, AndroidX, Room, and coroutine libraries.
3. Kotlin is compiled using JDK 17.
4. Compose processes the UI functions.
5. KSP generates Room database implementations.
6. Android processes XML and other resources.
7. Everything is packaged into an APK.

Build commands:

```bash
# Build a debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Run Android lint checks
./gradlew lint

# Remove generated build files
./gradlew clean
```

The debug APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## App Architecture

```text
Compose UI
    |
    v
ReminderRepository <----> Room database
    |
    +----> AudioManager
    |
    +----> ReminderScheduler
                 |
                 v
        Android AlarmManager
                 |
                 v
          BroadcastReceiver
                 |
                 v
          Android notification
```

### UI Layer

`App.kt` contains the Compose screens:

- Home
- Recording
- New Message
- All Messages
- Message Details
- Settings

Compose is declarative. The screen is described using Kotlin functions, and the
screen automatically updates when its state changes.

### Data Layer

`Data.kt` defines the reminder record:

```kotlin
@Entity(tableName = "reminders")
data class Reminder(
    val title: String,
    val audioPath: String,
    val scheduledAt: Long,
    val durationMs: Long
)
```

- `Reminder` is a Room database table row.
- `ReminderDao` runs database queries.
- `SayItLaterDatabase` creates the Room database.
- `ReminderRepository` provides a simpler interface for the rest of the app.

### Audio Layer

`AudioManager.kt` uses Android's media APIs:

1. `MediaRecorder` records microphone input.
2. The recording is initially stored in the app's private files directory.
3. `MediaPlayer` previews and plays the recording.
4. Android 10+ uses `MediaStore` to publish it to `Music/Say It Later`.

### Scheduling Layer

`ReminderScheduler` uses `AlarmManager` to trigger an alarm at the chosen time.
If exact alarms are unavailable, the app uses an idle-tolerant fallback alarm.

`ReminderReceiver` then:

1. Loads the reminder from Room.
2. Checks that the audio still exists.
3. Creates the notification.
4. Plays the recording.
5. Marks the reminder as `PAST`.

`BootReceiver` schedules future reminders again after a device reboot or app
replacement.

---

## Main User Flow

### Recording

1. The user taps the microphone button.
2. The app requests microphone permission if necessary.
3. `AudioManager` starts `MediaRecorder`.
4. The user can pause, resume, or stop.
5. The app opens a preview screen with playback controls.

### Saving

1. The user enters a title.
2. The user selects a date and time.
3. The audio is published to device storage.
4. Room stores the reminder metadata.
5. AlarmManager schedules the reminder.
6. Android 13+ notification permission is requested.

### Notification

Each reminder gets its own Android notification channel because Android keeps a
channel's sound settings after the channel is created. The channel is created
with the user's recording as its sound.

When the alarm fires, the notification includes a **Play** action that plays the
recording again.

### Deleting

Deleting a reminder:

- Cancels its alarm.
- Deletes its audio file or content URI.
- Deletes its notification channel.
- Deletes its Room database row.

---

## Permissions

| Permission | Why it is needed |
| --- | --- |
| `RECORD_AUDIO` | Records the user's voice |
| `POST_NOTIFICATIONS` | Shows notifications on Android 13+ |
| `SCHEDULE_EXACT_ALARM` | Allows precise reminder timing |
| `RECEIVE_BOOT_COMPLETED` | Restores reminders after reboot |

The app should not crash if the user denies a permission. Recording requires
microphone permission, and visible notification delivery requires notification
permission.

---

## Project Settings

```text
Application ID: com.sayitlater
Compile SDK: Android API 36
Target SDK: Android API 36
Minimum SDK: Android API 26
Java/Kotlin target: 17
App version: 1.0
Room database version: 1
```

The visual style uses warm paper colors, coral accents, handwritten Kalam fonts,
doodles, thin borders, and Material 3 components.

> **Implementation note:** The Settings screen currently labels the recording
> option as `AAC`, but `AudioManager` actually records a 3GP file using AMR-NB
> for Standard quality or AMR-WB for High quality.

---

## How to See the Colors in VS Code

Open `explain.md` in VS Code and use **Markdown: Open Preview** from the Command
Palette, or press:

```text
Ctrl+Shift+V
```

The fenced blocks are language-labeled, so VS Code can highlight them as Kotlin,
XML, or Bash:

````markdown
```kotlin
val message = "Hello"
```
````

The Markdown headings and tables are rendered in the preview, while the code
blocks receive syntax colors from VS Code's language grammars.
