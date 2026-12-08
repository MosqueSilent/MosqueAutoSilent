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
            boolean restored = new AudioProfileController(context).restore();
            if (restored) prefs.edit().putBoolean("mosque_active", false).remove("active_iqama_at").remove("active_restore_at")
                .putBoolean(GeofenceReceiver.KEY_INSIDE, false).commit();
            GeofenceManager.restoreSavedGeofence(context);
        } else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) GeofenceManager.restoreSavedGeofence(context);
        BackgroundPrayerScheduler.scheduleNext(context);
    }
}
