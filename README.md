# Mosque Auto-Silent

## Android field-test release v1.5

Mosque Auto-Silent helps an attendee's Android phone silence its ringer during prayer. The Home screen lets the user independently enable selected mosque Wi-Fi, geofence presence and the prayer-time window; every enabled rule must match. The app saves and restores the phone's previous ringer profile. One or more Wi-Fi SSIDs are saved per mosque and remain selected when the phone is outside those networks' range.

### Prayer timing

The currently supported Tarfaya calendar is bundled for 2026. Iqama is calculated from Adhan using the supplied offsets:

| Prayer | Iqama offset after Adhan |
| --- | ---: |
| Fajer | 23 minutes |
| Doher | 15 minutes |
| Aser | 15 minutes |
| Maghrib | 10 minutes |
| Isha | 15 minutes |

Silence starts 30 seconds before Iqama. Restore defaults to 10 minutes after Iqama and is configurable from 1 to 30 minutes in Setup. When the prayer-time rule is off, enabled presence rules silence the phone until a required presence condition ends or the local Imam ends Salat. The app does not use Tarfaya's calendar for another selected mosque.

### Mosque, language and appearance

Setup holds the automation rules, mosque profiles, Wi-Fi and location settings, and prayer calendar controls. Add Mosque searches by mosque name and city, with an optional nearby search biased by the phone's last known location. The mosque's display name is editable separately from the geocoder result. Setup shows an OpenStreetMap view with an adjustable center and a 20–400 m radius; the map opens at a closer zoom. Tarfaya has its 2026 calendar bundled. Other mosques can import a CSV calendar in Setup; see [the CSV guide](docs/MOSQUE_SCHEDULE_CSV.md). No MAWAQIT API is connected.

Setup contains the native-name language dropdown with flag markers, appearance, permissions and test controls. English, Arabic and French are built into the app and work without a translation download. Other supported languages use Google ML Kit on-device translation; the selected language model downloads over Wi-Fi. These additional translations are machine generated and have not been reviewed for prayer or safety-critical wording. The app does not call Google Cloud Translation or require a Cloud API key. Switching languages keeps the current section selected. The final tab is Adhkar: swipe between two daily supplications, a five-image light supplication carousel and after-prayer remembrance. Tap counts advance the first three pages at their target; all Adhkar counters reset after each salat and the daily supplications can be shared.

### Home signals and refresh

Home has separate, high-contrast refresh icons for Wi-Fi scanning and the configured geofence. Wi-Fi strength uses a color-coded signal bars icon; the selected network still shows RSSI in dBm. The Wi-Fi picker shows the estimated signal percentage and RSSI together at the right of each SSID. The Home status chip shows the phone's current ringer profile. The schedule uses fixed left/right columns in every app direction: Adhan on the left and Iqama on the right, with Iqama's Adhan + N minute offset beneath it. The app applies system-bar insets and scroll padding so content clears the status/navigation bars and the last rows remain reachable.

Swipe down on a page refreshes its visible data; Home and Setup refresh Wi-Fi and location presence. Swipe right advances to the next tab. The Home refresh checks location against the saved geofence radius and updates its presence state immediately. The circular Home counter counts down to Iqama, then counts the configured Salat duration down to zero before switching to the next Iqama. The ring drains during both countdowns, with green for the regular Iqama countdown, orange in the final 30 seconds, and red during Salat. A native home-screen widget shows the same countdown and circular progress, refreshed at minute intervals. The supplied logo image is used in the header and launcher icon. Geofence test overrides are ephemeral and reset when the app leaves the foreground; they never write to the actual saved geofence presence.

### Background behavior

The Setup geofence map is created only when Setup is opened; the Home screen no longer initializes the map WebView during launch. A confirmed startup null-pointer issue was fixed by removing an obsolete profile view reference.

The launcher icon uses density-sized adaptive foreground artwork with a smaller mark and safe padding. If startup encounters a Java runtime exception, the app now keeps a diagnostic screen open so the error can be shared instead of immediately closing.

The app does not run a permanent foreground service or poll Wi-Fi in a loop. It schedules prayer-boundary and restore alarms, plus a separate alarm to reset Adhkar after each salat, reacts to Android Wi-Fi association and geofence transition events, and restores the saved geofence after reboot or app update. Setup explains and links to Android's optional “Alarms & reminders” special access: exact alarm access improves prayer-time accuracy; without it Android receives an inexact idle-compatible alarm that it may delay. Wi-Fi matching in the background uses the currently connected SSID (and not a recurring scan); Android throttles background Wi-Fi scans, so keep the phone configured to auto-join the mosque network. Samsung battery controls and force-stop can still delay or block events.

### Imam controls and boundaries

The Imam tab has a local End Salat action and on-device counters. Connected attendees and mosque-wide release are unavailable because the backend is not deployed or connected. The original mosque mark and teal/green palette are inspired by MAWAQIT's visual direction; this project is not affiliated with MAWAQIT and does not use its logo.

## Components

- `android/` is the native Android app.
- `demo/` is a browser simulator; it cannot scan Wi-Fi radios or change Android sound settings.
- `backend/worker/` is an undeployed scaffold for future remote commands.

## Build the Android APKs

Requirements: JDK 17 and Android SDK Platform 36. Gradle 8.11.1 is pinned by the wrapper; Android Gradle Plugin is 8.10.1.

Windows PowerShell:

```powershell
cd android
.\gradlew.bat assembleDebug
```

macOS/Linux:

```bash
cd android
./gradlew assembleDebug
```

Expected outputs: `android/app/build/outputs/apk/debug/app-debug.apk` and `android/app/build/outputs/apk/release/app-release-unsigned.apk`. The release variant is unsigned and is for build review; installable field testing should use the debug APK until a production signing key is configured. GitHub Actions runs the browser smoke test and Android unit tests, builds both APK variants, and uploads them. See [docs/BUILD_STATUS.md](docs/BUILD_STATUS.md) for the latest verified version and artifact.

## Prototype limits

- Wi-Fi scans can be throttled or cached by Android. Cached results do not establish that a selected network disappeared; the displayed percentage and dBm are estimates from the scan result.
- Background geofencing requires precise location and, on Android 10+, background location permission. Confirm the mosque geofence center/radius on site.
- Notification Policy Access is required for ringer changes. If access is revoked during restoration, the app leaves the saved restore pending.
- The only prayer calendar is Tarfaya's 2026 Adhan calendar. Other local mosque profiles need their own schedule data before automatic timing is available. This is not a live feed.
- A one-off wake-up alarm requests a Wi-Fi scan 60 seconds before Iqama and checks again at the 30-second silence boundary. Android may throttle that scan or delay the alarm. Exact timing without special alarm access is not guaranteed; Doze, Samsung battery management, force-stop, background location, Wi-Fi scan results and geofence delivery need physical-device testing. The app does not continuously scan nearby access points.
- The Imam action changes sound on this phone only. The attendee roster and mosque-wide control require an approved, deployed backend and authenticated clients; none is connected.
