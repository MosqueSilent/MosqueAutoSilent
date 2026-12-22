package org.mosqueautosilent.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Re-evaluates the selected SSID when Android reports a Wi-Fi association change. */
public final class WifiStateReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!"android.net.wifi.STATE_CHANGE".equals(action) &&
                !android.net.wifi.WifiManager.SCAN_RESULTS_AVAILABLE_ACTION.equals(action)) return;
        PrayerAlarmReceiver.evaluate(context, BackgroundPrayerScheduler.prefs(context), System.currentTimeMillis());
    }
}
