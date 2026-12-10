# Mosque Auto-Silent

## Android prototype v0.9.2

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

Setup lets the operator select Tarfaya or add local mosque profiles. Add Mosque searches by mosque name and city, with an optional nearby search biased by the phone's last known location. The mosque's display name is editable separately from the geocoder result. Setup shows an OpenStreetMap view with an adjustable center and radius; verify the chosen pin on site. Tarfaya has its 2026 calendar bundled. Other mosques can import a CSV calendar in Setup; see [the CSV guide](docs/MOSQUE_SCHEDULE_CSV.md). No MAWAQIT API is connected.

Setup contains the native-name language dropdown with flag markers, appearance, permissions and test controls. English, Arabic and French are built into the app and work without a translation download. Other supported languages use Google ML Kit on-device translation; the selected language model downloads over Wi-Fi. These additional translations are machine generated and have not been reviewed for prayer or safety-critical wording. The app does not call Google Cloud Translation or require a Cloud API key. Switching languages keeps the current section selected. The final tab is Adhkar: it contains the three supplied supplications, saved read counters, next/previous navigation and Android sharing.

### Home signals and refresh

Home has separate, high-contrast refresh icons for Wi-Fi scanning and the configured geofence. Wi-Fi strength uses a color-coded signal bars icon; the selected network still shows RSSI in dBm. The Wi-Fi picker shows the estimated signal percentage and RSSI together at the right of each SSID. The Home status chip shows the phone's current ringer profile. The schedule uses fixed left/right columns in every app direction: Adhan on the left and Iqama on the right, with Iqama's Adhan + N minute offset beneath it. The app applies system-bar insets and scroll padding so content clears the status/navigation bars and the last rows remain reachable.

Swipe down on a page refreshes its visible data; Home and Setup refresh Wi-Fi and location presence. Swipe right advances to the next tab. The Home refresh checks location against the saved geofence radius and updates its presence state immediately. The Home screen presents the Iqama countdown inside a circular remaining-time gauge with a deep emerald, mint and gold palette, a subtle drawn zellij/constellation background, and higher contrast status cards. The gauge shrinks toward Iqama using the current interval between scheduled prayer Iqamas. The supplied logo image is used in the header and launcher icon. Geofence test overrides are ephemeral and reset when the app leaves the foreground; they never write to the actual saved geofence presence.

### Background behavior

The Setup geofence map is created only when Setup is opened; the Home screen no longer initializes the map WebView during launch. This is a startup hardening change because the reported crash did not include a crash trace, so the exact cause still needs confirmation on the affected phone.

The launcher icon uses density-sized adaptive foreground artwork with a smaller mark and safe padding. If startup encounters a Java runtime exception, the app now keeps a diagnostic screen open so the error can be shared instead of immediately closing.

The app does not run a permanent foreground service or poll Wi-Fi in a loop. It schedules prayer-boundary and restore alarms, reacts to Android Wi-Fi association and geofence transition events, and restores the saved geofence after reboot or app update. Setup explains and links to Android's optional “Alarms & reminders” special access: exact alarm access improves prayer-time accuracy; without it Android receives an inexact idle-compatible alarm that it may delay. Wi-Fi matching in the background uses the currently connected SSID (and not a recurring scan); Android throttles background Wi-Fi scans, so keep the phone configured to auto-join the mosque network. Samsung battery controls and force-stop can still delay or block events.

### Imam controls and boundaries

The Imam tab has a local End Salat action and on-device counters. Connected attendees and mosque-wide release are unavailable because the backend is not deployed or connected. The original mosque mark and teal/green palette are inspired by MAWAQIT's visual direction; this project is not affiliated with MAWAQIT and does not use its logo.

## Components

- `android/` is the native Android app.
- `demo/` is a browser simulator; it cannot scan Wi-Fi radios or change Android sound settings.
- `backend/worker/` is an undeployed scaffold for future remote commands.

## Build the Android debug APK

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

Expected build output: `android/app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs the browser smoke test and Android unit tests, builds the APK, and uploads the artifact. See [docs/BUILD_STATUS.md](docs/BUILD_STATUS.md) for the latest verified version and artifact, once CI completes.

## Prototype limits

- Wi-Fi scans can be throttled or cached by Android. Cached results do not establish that a selected network disappeared; the displayed percentage and dBm are estimates from the scan result.
- Background geofencing requires precise location and, on Android 10+, background location permission. Confirm the mosque geofence center/radius on site.
- Notification Policy Access is required for ringer changes. If access is revoked during restoration, the app leaves the saved restore pending.
- The only prayer calendar is Tarfaya's 2026 Adhan calendar. Other local mosque profiles need their own schedule data before automatic timing is available. This is not a live feed.
- Exact timing without special alarm access is not guaranteed. Process death, Doze, Samsung battery management, force-stop, Wi-Fi association broadcasts and geofence behavior need physical-device testing. Background Wi-Fi checks do not continuously scan nearby access points.
- The Imam action changes sound on this phone only. The attendee roster and mosque-wide control require an approved, deployed backend and authenticated clients; none is connected.
