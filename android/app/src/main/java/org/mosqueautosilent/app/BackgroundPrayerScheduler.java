package org.mosqueautosilent.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;

import java.time.LocalDate;
import java.time.ZoneId;

/** Schedules only prayer boundaries; it does not poll or run a permanent service. */
public final class BackgroundPrayerScheduler {
    public static final String ACTION_START = "org.mosqueautosilent.app.PRAYER_START";
    public static final String ACTION_RESTORE = "org.mosqueautosilent.app.PRAYER_RESTORE";
    private static final int REQUEST_START = 4701;
    private static final int REQUEST_RESTORE = 4702;

    private BackgroundPrayerScheduler() {}

    public static void scheduleNext(Context context) {
        SharedPreferences prefs = prefs(context);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent start = pending(context, ACTION_START, REQUEST_START);
        String mosqueId = prefs.getString("selected_mosque_id", "tarfaya");
        boolean hasCustomSchedule = prefs.contains("schedule_csv_" + mosqueId);
        if (!prefs.getBoolean("rule_prayer_time_enabled", true) ||
                (!"tarfaya".equals(mosqueId) && !hasCustomSchedule)) {
            alarms.cancel(start);
            return;
        }
        long now = System.currentTimeMillis();
        long iqama = prefs.getLong("test_iqama_at", 0L);
        long startAt = 0L;
        if (iqama > now) {
            long testStart = PrayerWindow.silenceStartsAt(iqama);
            if (testStart > now) startAt = testStart;
        }
        if (startAt == 0L) {
            for (PrayerSchedule.Event event : PrayerSchedule.nextTwoDays(context,
                    LocalDate.now(ZoneId.of("Africa/Casablanca")), mosqueId)) {
                if (event.silenceStartsAt() > now) {
                    startAt = event.silenceStartsAt();
                    break;
                }
            }
        }
        if (startAt <= 0L) {
            alarms.cancel(start);
            return;
        }
        setAlarm(alarms, start, startAt);
    }

    public static void scheduleRestore(Context context, long restoreAt) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent restore = pending(context, ACTION_RESTORE, REQUEST_RESTORE);
        if (restoreAt <= 0L) alarms.cancel(restore);
        else setAlarm(alarms, restore, restoreAt);
    }

    public static void cancelRestore(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.cancel(pending(context, ACTION_RESTORE, REQUEST_RESTORE));
    }

    private static void setAlarm(AlarmManager alarms, PendingIntent operation, long at) {
        try {
            if (Build.VERSION.SDK_INT < 23) alarms.setExact(AlarmManager.RTC_WAKEUP, at, operation);
            else if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms())
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
            else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
        } catch (SecurityException ignored) {
            // Inexact fallback preserves useful behavior if special access was revoked.
            try { alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation); }
            catch (RuntimeException ignoredAgain) { }
        }
    }

    private static PendingIntent pending(Context context, String action, int requestCode) {
        Intent intent = new Intent(context, PrayerAlarmReceiver.class).setAction(action)
                .setData(Uri.parse("mosque-auto-silent://alarm/" + requestCode));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, requestCode, intent, flags);
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(GeofenceReceiver.PREFS, Context.MODE_PRIVATE);
    }
}
