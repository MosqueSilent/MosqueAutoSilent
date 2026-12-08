# Build status for v0.7.2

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
