# 029: Crash reports

- **Status:** Implemented
- **Created:** 2026-11-24

## Problem

When the app crashes or freezes on a rider's phone, nobody learns about it unless the rider writes in. The stack
trace, the device and the app version are gone, so the bug cannot be found. Firebase is already in the app (push,
spec 020); Firebase Crashlytics sends a report of each crash and ANR to the Firebase console.

## Scope

- Firebase Crashlytics in release builds that have the Firebase settings (`climbra.firebase.*`): crashes and ANRs.
- R8 mapping files uploaded by the release build, so the reports are readable.
- Profile → "Send crash reports" switch, on by default (the rider's objection, legitimate interest).
- The privacy policy names the crash reports (cyclingapp spec 063).

### Out of scope

- Non-fatal errors, custom logs, custom keys, breadcrumbs (decided 2026-11-24: crashes and ANRs only).
- The account's id or email in the reports (`setUserId` is never called).
- Crashlytics NDK (the app has no native code of its own).
- Firebase Analytics (Crashlytics' breadcrumbs need it; not added).

## Behaviour

- Collection is off in the manifest (`firebase_crashlytics_collection_enabled` = `false`), so nothing is sent before
  the app decided. `ClimbraApplication.onCreate`, after setting up Firebase, turns it on with
  `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(true)` when all of these hold:
  - the build allows it: `BuildConfig.CRASH_REPORTS_ENABLED` = release build and the Firebase settings are set
    (`AppConfig.crashReportsEnabled`);
  - the rider has not turned the switch off (local setting, `DataStore` `crash_reports`, default on).

  Otherwise it calls `setCrashlyticsCollectionEnabled(false)`. Debug builds and builds without Firebase never send
  (no Firebase there: Crashlytics is not touched at all).
- Reports that were not sent while collection was off are deleted (`deleteUnsentReports`) when the switch goes off,
  so turning it off also drops what is waiting.
- The switch is not tied to an account: it is a setting of the device and stays after a logout (like the theme).
  The reports carry no account data, only what Crashlytics collects itself (stack trace, device model, Android and
  app version, memory, orientation, time, Crashlytics / Firebase installation ids).
- Turning the switch on or off takes effect at once for the next crash (`setCrashlyticsCollectionEnabled` persists
  it); no restart.

## Backend dependencies

- cyclingapp spec 063 (new): the privacy policy names Firebase Crashlytics (data, purpose and legal basis, recipient,
  retention 90 days, objection through the switch). Texts only; `LegalDocuments.VERSION` stays 2026-11-24 (spec 062's
  version is not deployed yet, decided 2026-11-24).

## Screens

- Profile, the section with "Notifications" (spec 020): a row "Send crash reports" with a `Switch` and a supporting
  text "Reports of app crashes, without your account or training data, help fix them." Hidden when
  `AppConfig.crashReportsEnabled` is false (debug, no Firebase), like the notifications row. Same in Polish
  ("Wysyłaj raporty awarii").

## Data and storage

- `crash.CrashReportSettings` (interface, `DataStoreCrashReportSettings`): `enabled: Flow<Boolean>` (default `true`),
  `setEnabled(Boolean)`.
- `crash.CrashReports` (app-scoped): applies the setting to Crashlytics at start and on every change, through a
  `CrashReporter` interface (`FirebaseCrashReporter` in the app, a fake in tests).
- Build: the Crashlytics Gradle plugin 3.0.8 (works with AGP 9.5) injects the build and mapping file ids;
  `firebase-crashlytics` from the Firebase BoM. The plugin's own mapping upload needs the google-services plugin
  (it reads the app id from that plugin's task), which the app does not use (spec 020), so it is off
  (`mappingFileUploadEnabled = false`). With the Firebase settings the release build gets a real mapping file id
  (`useBlankMappingFileId = false`) and `uploadCrashlyticsMappingRelease` sends R8's mapping through the Crashlytics
  buildtools' command line (`-uploadMappingFile`, `-mappingFileId`, `-googleAppId` from `climbra.firebase.appId`),
  after `assembleRelease` / `bundleRelease`. Without them the id stays blank and nothing is uploaded (CI on a pull
  request, a fresh clone).

## Acceptance criteria

- [x] AC1: With crash reports allowed by the build and the setting on (default), `CrashReports` turns collection on
  at start.
- [x] AC2: With the setting off, collection is turned off at start and unsent reports are deleted when it is turned
  off.
- [x] AC3: Changing the setting while the app runs turns collection on / off at once.
- [x] AC4: A build without crash reports (debug, no Firebase) never touches the reporter.
- [x] AC5: The profile shows the switch with the setting's value and changes it on tap; it is hidden when the build
  has no crash reports.
- [x] AC6: The manifest keeps collection off by default, and a debug build has no crash reports (`BuildConfig`,
  `AppConfig.fromBuildConfig`).
- [x] AC7: New strings exist in English and Polish (the existing key test).

## Open questions

- None. The plugin works with AGP 9.5; without google-services only its upload needed a replacement (above,
  2026-11-24).
