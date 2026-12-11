# Say It Later Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build an offline Android voice-reminder app whose scheduled notification uses each reminder's recording as its channel sound.

**Architecture:** A single Compose activity observes a Room-backed repository through a ViewModel. AudioManager owns MediaRecorder/MediaPlayer files, ReminderScheduler owns exact AlarmManager alarms, and ReminderNotificationReceiver owns notification channels and delivery. A boot receiver restores future alarms.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room, Coroutines, AlarmManager, MediaRecorder, MediaPlayer, Android API 36.

**Spec:** Product request in the conversation; visual authority is the warm paper, coral ink, handwritten-accent direction described below.

## Global Constraints

- Offline only; no account, backend, cloud database, AI API, or required internet.
- Target Android API 36 and use Kotlin DSL.
- Request microphone permission only when recording starts.
- Request Android 13 notification permission before scheduling/delivering notifications.
- Use a distinct notification channel per reminder because channel sounds persist after creation.
- Preserve the paper, ink, tape, doodle, and handwritten visual language from `ref.png`.

### Task 1: Project Foundation

Create the Gradle Android project, manifest permissions, resources, Room model/DAO, repository, and app shell.

### Task 2: Audio And Scheduling

Add actual file recording/playback, exact alarm scheduling, notification channel delivery, delete cleanup, and boot restoration.

### Task 3: Compose Product UI

Implement home, recording, new-message scheduling, message details, all messages, settings, themed stationery components, and permissions.

### Task 4: Verification And Documentation

Add unit tests for scheduling/date formatting, README/manual test checklist, and run available Gradle checks.
