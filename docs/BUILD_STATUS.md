# Build status for v0.9.3

## Current implementation update

- Each mosque stores its own selected SSID. Switching mosque profiles restores the matching saved network choice instead of losing the selection when out of range.
- Home exposes independent Wi-Fi, geofence and prayer-time switches. All enabled rules must match. Presence-only mode silences until an enabled presence condition ends or the local Imam ends Salat; disabling every rule leaves automation inactive.
- Restore duration remains 1–30 minutes (10-minute default) and is now configured in Setup.
- Swipe down refreshes the current page; Home and Setup refresh Wi-Fi and compare the current location with the saved geofence. Swipe right advances tabs.
- Scheduled silence/restore now uses prayer-boundary `AlarmManager` broadcasts instead of an Activity `Handler`. Wi-Fi association and geofence transition broadcasts re-evaluate presence. The saved geofence is re-registered after reboot and app replacement.
- The scheduler uses exact idle alarms when Android grants “Alarms & reminders” access, otherwise it falls back to an inexact idle-compatible alarm. No permanent service or recurring Wi-Fi scan loop is used. Background matching checks the currently associated SSID; nearby-network scans remain user initiated because Android throttles background scans.
- Home now centers the Iqama countdown in a circular progress gauge, with a deep emerald surface, mint progress and gold accents. A lightweight drawn constellation/zellij pattern sits behind the existing functional pages. Light/dark palette support and all settings, status cards, and actions remain available.
- Setup now supports multiple selected SSIDs per mosque, a moveable OpenStreetMap geofence center with a live radius circle, per-mosque radii, independently editable mosque display names and import of local prayer calendars from CSV.
- Home's top status chip displays the current phone profile. Language, theme, test overrides and device access controls now sit in Setup; the last tab is Adhkar with the three supplied texts, saved one-read counters and Android sharing.
- The supplied logo is used by the app header and adaptive launcher icon.
- Launcher artwork uses density-sized adaptive icon foreground assets with safe padding, avoiding an oversized `drawable-nodpi` bitmap being cropped/zoomed by the launcher.
- Startup and resume now catch Java runtime exceptions and show a selectable diagnostic with the exception and top stack frames.
- Fixed the confirmed startup `NullPointerException`: `updateHome()` attempted to update the obsolete `homeProfile` view after the profile chip had been replaced by `homeTopProfile`.
- The Setup geofence map WebView is initialized only when Setup is opened.
- Geofence test overrides no longer persist into real geofence state. Both test overrides clear when the Activity leaves the foreground. Existing installs reconcile the saved geofence against current location once after updating.
- Version: `0.9.3` (version code `15`).

## Verification status for v0.9.3

- Local Android build could not run: the wrapper could not download Gradle 8.11.1 because network access to services.gradle.org was unavailable, and no local Java/JDK compiler is installed.
- Browser demo smoke test passed (6 scenarios); Android manifest/launcher XML parsing and `git diff --check` passed.
- The user's screenshot confirms a `NullPointerException` in `updateHome()` at the stale `homeProfile.setText()` call. This was removed; the existing `homeTopProfile` chip is the current phone-profile view.
- Browser demo smoke test passed (6 scenarios); Android manifest/launcher XML parsing and `git diff --check` passed.
- GitHub Actions run [#20](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48453719750) for source commit `b3d21512b8b2408464ccd9f8a11a1e735a0dd39b` completed successfully. It ran the browser smoke test, Android unit tests and `assembleDebug`, then uploaded `app-debug.apk` as `mosque-auto-silent-debug-apk` (artifact ID `16358447238`, 31 MB; archive SHA-256 `0bf0a7bf7d33271cb5f615732029ffad0b021c082692cd1267a45e2280b6e906`). Download it from the [run's artifact section](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48453719750#artifacts); the ZIP contains `app-debug.apk`.
- Physical Samsung Galaxy S23 Ultra validation remains required for UI layout and RTL, map loading and pin/radius accuracy, multi-SSID matching, schedule CSV import, exact/inexact alarm timing, Samsung battery controls and force-stop behavior, background Wi-Fi association callbacks, geofence transitions and reboot restoration. Confirm background location and Notification Policy Access are granted.

## Previous verified GitHub Actions build (v0.9.2)

- Source commit: `0b61ad0f43b6fef85296b0c67ee0231dca8bd78a`.
- Workflow: [Android debug build #19](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48448523264) — **success**.
- Artifact: `mosque-auto-silent-debug-apk`, ID `16354244563`, 31 MB.

## Previous verified GitHub Actions build (v0.9.1)

- Source commit: `1f7f6d0266061cd4e15dcd024d4583d7579c88c9`.
- Workflow: [Android debug build #18](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48422022448) — **success**.
- Artifact: `mosque-auto-silent-debug-apk`, ID `16344040350`, 31.4 MB.

## Previous verified GitHub Actions build (v0.9.0)

- Source commit: `9e7157306de98e73ab7ab0b8daa585a5b5f8ec27`.
- Workflow: [Android debug build #17](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48403545451) — **success**.
- Artifact: `mosque-auto-silent-debug-apk`, ID `16333704291`. This artifact predates the v0.9.1 startup and icon changes.

## Previous verified GitHub Actions build (v0.8.1)

- Source commit: `cb76bb84fe46f5596cb575f9a1dd1d82a77c48d7`.
- Workflow: [Android debug build #15](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48178959349) — **success**.
- Artifact: `mosque-auto-silent-debug-apk`, ID `16226208782`, 30.7 MB. Its archive SHA-256 is `09d210a7f20d7c90a329a35664495cc0b894508da9238043542cce26d7c4c4ad`.

## Previous verified GitHub Actions build (v0.7.2)

## Changes in this update

- Removed Hebrew from the language picker.
- Optional ML Kit languages refresh the screen only once after one or more new translations finish; failed translations do not trigger recurring refreshes.
- The current-location geofence action reports progress and marks the newly centered zone present immediately after successful registration.
- Schedule rows keep Adhan on the left and Iqama on the right, including when the rest of the screen is RTL. Prayer names follow the selected app direction.
- Wi-Fi choices show the signal percentage and RSSI dBm in a reserved right-side column.

## Verified GitHub Actions build

- Version: `0.7.2` (version code `9`).
- Source commit: `6b73c77535de68d4ebc78eb8fb013703ea2a9fb6`.
- Workflow: [Android debug build #13](https://github.com/MosqueSilent/MosqueAutoSilent/actions/runs/48166500255) — **success**.
- Browser smoke checks, Android unit tests, debug assembly, and artifact upload completed successfully.
- Artifact: `mosque-auto-silent-debug-apk`, ID `16219444784`, expires 2026-12-22. Open the Actions run above and download the artifact ZIP.
- Artifact archive SHA-256: `8472d64d1822f6aed2cd70086a6b73389f5b93c1674ca0bdb5245db5bea08c8a`.

## Still requires Samsung Galaxy S23 Ultra validation

Check clock/status-bar spacing and bottom scroll reachability; Arabic RTL and French UI; light/dark themes; schedule Adhan/Iqama columns and offset labels; tab preservation while selecting optional ML Kit languages; home Wi-Fi/geofence refresh and signal bars against Android Wi-Fi settings; Normal/Vibrate/Silent restore; Notification Policy Access denial/revocation; process death/reboot; geofence transitions; Wi-Fi throttling; Doze and battery restrictions; and local Imam release. Test mosque-name search, nearby suggestions with and without location permission, and verify each selected mosque's geofence pin on site because geocoder results are not guaranteed exact. Verify the 2026 Tarfaya calendar and offsets; add each other mosque's own calendar before enabling its scheduled timing.
