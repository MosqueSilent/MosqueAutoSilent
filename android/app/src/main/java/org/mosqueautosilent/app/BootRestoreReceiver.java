package org.mosqueautosilent.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/** Restores an interrupted local session after the phone restarts. */
public final class BootRestoreReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        boolean boot = Intent.ACTION_BOOT_COMPLETED.equals(action);
        if (!boot && !Intent.ACTION_TIME_CHANGED.equals(action) && !Intent.ACTION_TIMEZONE_CHANGED.equals(action) &&
                !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) return;
        SharedPreferences prefs = context.getSharedPreferences(GeofenceReceiver.PREFS, Context.MODE_PRIVATE);
        if (boot) {
            long adhkarResetAt = prefs.getLong("adhkar_reset_at", 0L);
            boolean restored = new AudioProfileController(context).restore();
            if (restored) prefs.edit().putBoolean("mosque_active", false).remove("active_iqama_at").remove("active_restore_at")
                .putBoolean(GeofenceReceiver.KEY_INSIDE, false).commit();
            if (adhkarResetAt > 0L) {
                if (adhkarResetAt <= System.currentTimeMillis()) {
                    PrayerAlarmReceiver.resetAdhkar(prefs);
                    prefs.edit().remove("adhkar_reset_at").apply();
                }
            }
            GeofenceManager.restoreSavedGeofence(context);
        } else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) GeofenceManager.restoreSavedGeofence(context);
        BackgroundPrayerScheduler.scheduleNext(context);
        PrayerCountdownWidgetProvider.scheduleRefresh(context);
        PrayerCountdownWidgetProvider.refresh(context);
    }
}
