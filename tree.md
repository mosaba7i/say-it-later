# Say It Later Project Tree

This diagram shows how the main files, languages, tools, and Android services
relate to each other.

```text
SayItLater/
|
+-- Build System
|   +-- settings.gradle.kts
|   |   +-- Names the project
|   |   +-- Includes the :app module
|   |
|   +-- build.gradle.kts
|   |   +-- Android Gradle Plugin
|   |   +-- Kotlin plugin
|   |   +-- Compose plugin
|   |   +-- KSP plugin
|   |
|   +-- app/build.gradle.kts
|       +-- Android SDK 36
|       +-- Minimum SDK 26
|       +-- Java/Kotlin target 17
|       +-- Compose and Material 3 dependencies
|       +-- Room and Coroutines dependencies
|
+-- App Source: Kotlin (.kt)
|   |
|   +-- SayItLaterApplication.kt
|   |   +-- Runs when the app starts
|   |   +-- Creates ReminderRepository
|   |   +-- Creates ReminderScheduler
|   |
|   +-- MainActivity.kt
|   |   +-- Android entry point
|   |   +-- Loads SayItLaterApp()
|   |
|   +-- App.kt
|   |   +-- Compose UI
|   |       +-- Home screen
|   |       +-- Recording screen
|   |       +-- New Message screen
|   |       +-- All Messages screen
|   |       +-- Message Details screen
|   |       +-- Settings screen
|   |       +-- Requests microphone/notification permissions
|   |       +-- Reads reminders from Flow
|   |
|   +-- AudioManager.kt
|   |   +-- MediaRecorder
|   |   |   +-- Records microphone audio
|   |   |   +-- Saves temporary 3GP file
|   |   |
|   |   +-- MediaPlayer
|   |       +-- Previews recordings
|   |       +-- Plays recordings in the app
|   |       +-- Supports pause, resume, and seeking
|   |
|   +-- Data.kt
|   |   +-- Reminder
|   |   |   +-- Title
|   |   |   +-- Audio path or content URI
|   |   |   +-- Scheduled time
|   |   |   +-- Duration
|   |   |   +-- Status
|   |   |
|   |   +-- ReminderDao
|   |   |   +-- Reads, saves, updates, and deletes reminders
|   |   |
|   |   +-- SayItLaterDatabase
|   |   |   +-- Room database
|   |   |   +-- SQLite storage
|   |   |
|   |   +-- ReminderRepository
|   |       +-- Connects the UI to Room
|   |       +-- Exposes reminder Flow
|   |       +-- Cleans up deleted audio and channels
|   |
|   +-- Scheduling.kt
|       +-- ReminderScheduler
|       |   +-- Uses AlarmManager
|       |   +-- Schedules future reminders
|       |   +-- Cancels reminders
|       |
|       +-- NotificationManagerHelper
|       |   +-- Uses NotificationManager
|       |   +-- Creates notification channels
|       |   +-- Uses the recording as notification sound
|       |   +-- Creates the Play action
|       |
|       +-- ReminderReceiver
|       |   +-- Receives the scheduled alarm
|       |   +-- Loads reminder from Room
|       |   +-- Shows notification
|       |   +-- Starts MediaPlayer
|       |   +-- Marks reminder as PAST
|       |
|       +-- ReplayReceiver
|       |   +-- Plays the recording from notification's Play action
|       |
|       +-- BootReceiver
|           +-- Runs after device reboot or app replacement
|           +-- Restores future AlarmManager alarms
|
+-- Android Configuration: XML (.xml)
|   |
|   +-- AndroidManifest.xml
|   |   +-- Registers MainActivity
|   |   +-- Registers ReminderReceiver
|   |   +-- Registers ReplayReceiver
|   |   +-- Registers BootReceiver
|   |   +-- Declares app permissions
|   |
|   +-- res/values/strings.xml
|   |   +-- App name
|   |
|   +-- res/values/styles.xml
|       +-- Android theme
|
+-- Android Resources
|   +-- PNG doodles and background artwork
|   +-- TTF Kalam handwritten fonts
|   +-- Drawable XML icons
|
+-- Android Permissions
|   +-- RECORD_AUDIO
|   |   +-- Allows MediaRecorder to use the microphone
|   |
|   +-- POST_NOTIFICATIONS
|   |   +-- Allows notifications on Android 13+
|   |
|   +-- SCHEDULE_EXACT_ALARM
|   |   +-- Allows precise AlarmManager scheduling
|   |
|   +-- RECEIVE_BOOT_COMPLETED
|       +-- Allows alarms to be restored after reboot
|
+-- Documentation
    +-- README.md
    |   +-- Project overview and manual verification
    |
    +-- explain.txt
    |   +-- Plain-text project explanation
    |
    +-- explain.md
    |   +-- Formatted project explanation
    |
    +-- tree.md
        +-- This relationship diagram
```

## Main Reminder Flow

```text
User
 |
 v
App.kt: Compose UI
 |
 +--> AudioManager.kt
 |       |
 |       +--> MediaRecorder --> Local audio file
 |       |
 |       +--> MediaPlayer   --> Playback preview
 |
 +--> AudioManager.publish()
 |       |
 |       +--> MediaStore --> Music/Say It Later
 |
 +--> ReminderRepository
 |       |
 |       +--> ReminderDao --> Room --> SQLite database
 |
 +--> ReminderScheduler
         |
         +--> AlarmManager
                 |
                 v
         ReminderReceiver
                 |
                 +--> NotificationManager --> Android notification
                 |
                 +--> MediaPlayer --> User's recording plays
                 |
                 +--> ReminderRepository --> Status becomes PAST
```

## Simple Responsibility Tree

```text
Say It Later
|
+-- Show screens       = Jetpack Compose in App.kt
+-- Store reminders    = Room in Data.kt
+-- Record audio       = MediaRecorder in AudioManager.kt
+-- Play audio         = MediaPlayer in AudioManager.kt
+-- Save public audio  = MediaStore in AudioManager.kt
+-- Schedule alarms    = AlarmManager in Scheduling.kt
+-- Show notifications = NotificationManager in Scheduling.kt
+-- Restore alarms     = BootReceiver in Scheduling.kt
+-- Build the app      = Gradle + Kotlin DSL + Android SDK
+-- Style the app      = Material 3 + XML + PNG + TTF resources
```

## Build Relationship

```text
Kotlin source (.kt)
        +
Kotlin DSL build files (.gradle.kts)
        +
XML manifest and resources
        +
PNG images and TTF fonts
        |
        v
Gradle + Android Gradle Plugin + Kotlin compiler + KSP
        |
        v
Android APK
        |
        v
Installed Say It Later app
```
