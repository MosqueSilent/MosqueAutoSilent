package org.mosqueautosilent.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Re-evaluates the selected SSID when Android reports a Wi-Fi association change. */
public final class WifiStateReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !"android.net.wifi.STATE_CHANGE".equals(intent.getAction())) return;
        PrayerAlarmReceiver.evaluate(context, BackgroundPrayerScheduler.prefs(context), System.currentTimeMillis());
    }
}
