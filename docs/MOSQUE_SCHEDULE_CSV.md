# Mosque prayer schedule CSV

Use Setup → Mosque prayer calendar → Choose mosque schedule CSV to import a calendar for the currently selected mosque. CSV files must be UTF-8 and use 24-hour local mosque time.

Required header:

```csv
date,fajr,dhuhr,asr,maghrib,isha
```

Add one row per date in `YYYY-MM-DD` format. Prayer times use `HH:mm`; the app interprets them in the `Africa/Casablanca` time zone and applies the locked Iqama offsets (Fajer +23, Doher +15, Aser +15, Maghrib +10, Isha +15 minutes). Silence begins 30 seconds before Iqama. Restore duration follows the Setup value.

Example row below is illustrative only. Replace it with the mosque's confirmed Adhan schedule before enabling prayer-time automation:

```csv
2026-01-01,06:30,13:30,16:15,18:10,19:30
```

The file is stored locally for that mosque profile. A mosque without a valid calendar cannot use the prayer-time rule. Wi-Fi and geofence presence modes continue to work independently of an imported calendar.
