# MedTrack

A local-first Android medication reminder and dose tracker built with Kotlin and Jetpack Compose.

## Current features
- Add medicines with dosage notes, multiple daily reminder times, and optional instructions.
- Daily reminder notifications using Android alarms.
- Restore reminders after device restart, time changes, and timezone changes.
- Mark doses as taken or skipped and review dose history.
- Local JSON storage in the app's private storage; no account or cloud service.
- Android launcher icon and notification icon.
- Settings screen for exact-alarm and notification permissions.

## Build
Open the project in Android Studio and run the `app` configuration, or use:

```bash
gradle :app:assembleDebug
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions uploads it as the `medtrack-debug-apk` artifact.

## First-run setup
1. Install and open MedTrack.
2. Allow notifications when Android asks.
3. Open **Settings** and allow exact alarms if Android offers that option.
4. Add medicines and enter only the schedule and dosage instructions from your prescription.
5. Confirm notifications are enabled for MedTrack in Android system settings.

## Reliability notes
Android may delay notifications when battery restrictions are aggressive or notifications are disabled. On Samsung devices, check Settings → Apps → MedTrack → Notifications and Battery, and allow background activity if needed. Exact alarms may require a separate Android permission. When exact-alarm access is unavailable, the app uses an inexact fallback, which can be delayed.

MedTrack is a reminder and record-keeping aid. It does not prescribe medicines, calculate doses, or recommend changing a prescribed schedule. Always follow the instructions from your treating clinician.

## Data
Medication and dose-history JSON files are stored in the app's private files directory. Clearing app data or uninstalling the app removes this local data. Export/import backup is not implemented yet; keep your own prescription and treatment records separately.
