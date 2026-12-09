package org.mosqueautosilent.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.text.TextUtils;
import java.util.List;

import java.time.LocalDate;
import java.time.ZoneId;

/** Handles prayer start/restore boundaries after the UI process has been stopped. */
public final class PrayerAlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = BackgroundPrayerScheduler.prefs(context);
        long now = System.currentTimeMillis();
        if (BackgroundPrayerScheduler.ACTION_RESTORE.equals(intent.getAction())) {
            long restoreAt = prefs.getLong("active_restore_at", 0L);
            if (restoreAt > now) {
                BackgroundPrayerScheduler.scheduleRestore(context, restoreAt);
                return;
            }
            restore(context, prefs);
            BackgroundPrayerScheduler.scheduleNext(context);
            return;
        }

        BackgroundPrayerScheduler.scheduleNext(context);
        evaluate(context, prefs, now);
    }

    static void evaluate(Context context, SharedPreferences prefs, long now) {
        boolean timeRule = prefs.getBoolean("rule_prayer_time_enabled", true);
        boolean wifiRequired = prefs.getBoolean("rule_wifi_enabled", true);
        boolean geoRequired = prefs.getBoolean("rule_geofence_enabled", true);
        boolean active = prefs.getBoolean("mosque_active", false);
        if (!timeRule && !wifiRequired && !geoRequired) {
            if (active) restore(context, prefs);
            return;
        }
        boolean wifiPresent = !wifiRequired || isSelectedWifiConnected(context, prefs);
        boolean inside = !geoRequired || prefs.getBoolean(GeofenceReceiver.KEY_INSIDE, false);
        if (!wifiPresent || !inside) prefs.edit().putBoolean("released_until_presence_exit", false).commit();
        long iqamaAt = prefs.getLong("active_iqama_at", 0L);
        if (!active) {
            if (!wifiPresent || !inside) return;
            if (!timeRule && prefs.getBoolean("released_until_presence_exit", false)) return;
            long candidate = 0L;
            long testAt = prefs.getLong("test_iqama_at", 0L);
            if (timeRule) {
                if (testAt > 0 && now >= PrayerWindow.silenceStartsAt(testAt) && now < PrayerWindow.restoresAt(testAt, prefs.getInt("duration_minutes", 10))) {
                    candidate = testAt;
                } else {
                    String mosqueId = prefs.getString("selected_mosque_id", "tarfaya");
                    for (PrayerSchedule.Event event : PrayerSchedule.nextTwoDays(context,
                            LocalDate.now(ZoneId.of("Africa/Casablanca")), mosqueId)) {
                        if (now >= event.silenceStartsAt() && now < event.restoresAt(prefs.getInt("duration_minutes", 10))) {
                            candidate = event.iqamaAt;
                            break;
                        }
                    }
                }
                if (candidate == 0L || prefs.getLong("released_iqama_at", 0L) == candidate) return;
            }
            AudioProfileController audio = new AudioProfileController(context);
            if (!audio.silenceAndSave()) return;
            long restoreAt = timeRule ? PrayerWindow.restoresAt(candidate, prefs.getInt("duration_minutes", 10)) : 0L;
            prefs.edit().putBoolean("mosque_active", true).putLong("active_iqama_at", timeRule ? candidate : 0L)
                    .putLong("active_restore_at", restoreAt)
                    .putInt("silence_sessions", prefs.getInt("silence_sessions", 0) + 1).commit();
            BackgroundPrayerScheduler.scheduleRestore(context, restoreAt);
        } else {
            long restoreAt = prefs.getLong("active_restore_at", 0L);
            if (!wifiPresent || !inside || (restoreAt > 0L && now >= restoreAt)) restore(context, prefs);
        }
    }

    static boolean isSelectedWifiConnected(Context context, SharedPreferences prefs) {
        List<String> selected = WifiProfileStore.loadAll(prefs, prefs.getString("selected_mosque_id", "tarfaya"));
        if (selected.isEmpty()) return false;
        try {
            WifiManager wifi = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifi == null || !wifi.isWifiEnabled() || wifi.getConnectionInfo() == null) return false;
            String ssid = wifi.getConnectionInfo().getSSID();
            if (ssid == null || "<unknown ssid>".equals(ssid)) return false;
            if (ssid.length() > 1 && ssid.startsWith("\"") && ssid.endsWith("\"")) ssid = ssid.substring(1, ssid.length() - 1);
            return selected.contains(ssid);
        } catch (SecurityException ignored) { return false; }
    }

    static void restore(Context context, SharedPreferences prefs) {
        if (!prefs.getBoolean("mosque_active", false)) {
            BackgroundPrayerScheduler.cancelRestore(context);
            return;
        }
        if (new AudioProfileController(context).restore()) {
            prefs.edit().putBoolean("mosque_active", false).remove("active_iqama_at").remove("active_restore_at").commit();
            BackgroundPrayerScheduler.cancelRestore(context);
        }
    }
}
