# MedTrack

A local-first Android medication companion focused on dependable reminders and clear dose history.

## Initial architecture

- **Platform:** Native Android
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** UI / ViewModel / Repository layers (MVVM + unidirectional state flow)
- **Persistence:** Room (planned as the first data-layer milestone)
- **Reminders:** Android AlarmManager + Notification APIs
- **Background maintenance:** WorkManager
- **Cloud:** Optional backup only; never required for reminders

## Project status

This repository currently contains the initial Android application shell. Medication persistence, schedule calculation, alarm scheduling, reboot recovery, inventory, and reporting are not implemented yet.

## Development

Open the project in the latest stable Android Studio with Android SDK 36 and JDK 17 installed. Sync the Gradle project and run the `app` configuration on an Android device or emulator.

## Safety principles

- The app records the user's prescribed instructions; it does not prescribe or adjust doses.
- Dose actions must be explicit and auditable.
- Local reminders must not depend on network connectivity.
- If Android permissions or device restrictions prevent reliable alerts, the app must disclose that state.
