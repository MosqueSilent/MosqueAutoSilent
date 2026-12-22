package org.mosqueautosilent.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

/** Home-screen countdown widget, refreshed at minute boundaries. */
public final class PrayerCountdownWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_WIDGET_TICK = "org.mosqueautosilent.app.WIDGET_TICK";
    private static final long MINUTE_MS = 60_000L;

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_WIDGET_TICK.equals(intent.getAction())) updateAll(context);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context);
        scheduleRefresh(context);
    }

    @Override public void onEnabled(Context context) { scheduleRefresh(context); }

    @Override public void onDisabled(Context context) { cancelRefresh(context); }

    public static void refresh(Context context) { updateAll(context); }

    public static void scheduleRefresh(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;
        PendingIntent tick = tickIntent(context);
        long nextMinute = (System.currentTimeMillis() / MINUTE_MS + 1L) * MINUTE_MS;
        alarm.setInexactRepeating(AlarmManager.RTC, nextMinute, MINUTE_MS, tick);
    }

    private static void cancelRefresh(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) alarm.cancel(tickIntent(context));
    }

    private static PendingIntent tickIntent(Context context) {
        Intent intent = new Intent(context, PrayerCountdownWidgetProvider.class).setAction(ACTION_WIDGET_TICK);
        return PendingIntent.getBroadcast(context, 5192, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, PrayerCountdownWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        long now = System.currentTimeMillis();
        SharedPreferences prefs = context.getSharedPreferences(GeofenceReceiver.PREFS, Context.MODE_PRIVATE);
        int duration = Math.max(1, Math.min(30, prefs.getInt("duration_minutes", PrayerWindow.DEFAULT_DURATION_MINUTES)));
        String mosqueId = prefs.getString("selected_mosque_id", "tarfaya");
        long targetAt = 0L;
        String prayerName = "";
        boolean salatOngoing = false;
        long testAt = prefs.getLong("test_iqama_at", 0L);
        long releasedAt = prefs.getLong("released_iqama_at", 0L);
        if (testAt > 0L && now >= testAt && now < PrayerWindow.restoresAt(testAt, duration) && releasedAt != testAt) {
            targetAt = testAt;
            prayerName = "Test Salat";
            salatOngoing = true;
        } else if (testAt > now) {
            targetAt = testAt;
            prayerName = "Test Iqama";
        } else {
            PrayerSchedule.Event event = PrayerSchedule.currentOrNext(context, now, duration, mosqueId);
            if (event != null) {
                targetAt = event.iqamaAt;
                prayerName = event.prayer;
                salatOngoing = now >= targetAt && now < event.restoresAt(duration) && releasedAt != targetAt;
            }
        }

        long countdownTo = targetAt;
        String title = "NEXT IQAMA IN";
        float progress = progressToIqama(context, now, targetAt, mosqueId);
        int accent = Color.rgb(91, 196, 146);
        if (salatOngoing) {
            countdownTo = PrayerWindow.restoresAt(targetAt, duration);
            title = "SALAT ENDS IN";
            progress = Math.max(0f, Math.min(1f, (float) (countdownTo - now) / (duration * 60_000f)));
            accent = Color.rgb(232, 79, 72);
        } else if (targetAt > 0L && targetAt - now <= PrayerWindow.LEAD_TIME_MS) {
            accent = Color.rgb(241, 151, 60);
        }

        String timer = targetAt <= 0L ? "--:--" : formatDuration(countdownTo - now);
        String detail = targetAt <= 0L ? "Set a prayer schedule in the app" :
            salatOngoing ? prayerName + " · prayer in progress" : prayerName + " · " + timeOf(targetAt);
        Intent openApp = new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent open = PendingIntent.getActivity(context, 5193, openApp,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_prayer_countdown);
            views.setTextViewText(R.id.widget_countdown_label, title);
            views.setTextViewText(R.id.widget_countdown, timer);
            views.setTextViewText(R.id.widget_detail, detail);
            views.setImageViewBitmap(R.id.widget_ring, ringBitmap(progress, accent));
            views.setOnClickPendingIntent(R.id.widget_root, open);
            manager.updateAppWidget(id, views);
        }
    }

    private static float progressToIqama(Context context, long now, long targetAt, String mosqueId) {
        if (targetAt <= now) return 0f;
        long previous = 0L;
        List<PrayerSchedule.Event> events = PrayerSchedule.nextTwoDays(context,
            LocalDate.now(ZoneId.of("Africa/Casablanca")), mosqueId);
        for (PrayerSchedule.Event event : events) if (event.iqamaAt < targetAt && event.iqamaAt > previous) previous = event.iqamaAt;
        long interval = previous > 0L ? targetAt - previous : 12L * 60L * 60L * 1000L;
        return Math.max(0f, Math.min(1f, (float) (targetAt - now) / Math.max(1L, interval)));
    }

    private static Bitmap ringBitmap(float progress, int accent) {
        int size = 192;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(13f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        RectF circle = new RectF(17f, 17f, size - 17f, size - 17f);
        paint.setColor(Color.argb(90, 205, 225, 215));
        canvas.drawArc(circle, -90f, 360f, false, paint);
        paint.setColor(accent);
        canvas.drawArc(circle, -90f, Math.max(0f, Math.min(1f, progress)) * 360f, false, paint);
        return bitmap;
    }

    private static String formatDuration(long millis) {
        long minutesTotal = Math.max(0L, (millis + MINUTE_MS - 1L) / MINUTE_MS);
        long hours = minutesTotal / 60L;
        long minutes = minutesTotal % 60L;
        return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes);
    }

    private static String timeOf(long timestamp) {
        return new java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(new java.util.Date(timestamp));
    }
}
