package com.hunter09090.owncalendar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONObject;

public final class ReminderScheduler {
    private ReminderScheduler() {}
    static String schedule(Context context, JSONObject item) {
        long when = item.optLong("when", 0L);
        if (when <= System.currentTimeMillis() || item.optBoolean("completed", false)) return "expired_or_completed";
        String id = item.optString("id");
        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.putExtra("reminder_id", id);
        PendingIntent pending = PendingIntent.getBroadcast(context, id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return "alarm_manager_unavailable";
        if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pending);
                return "exact";
            } catch (SecurityException ignored) { }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pending);
        return "inexact";
    }
    static void cancel(Context context, String id) {
        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, id.hashCode(), intent,
                PendingIntent.FLAG_NO_CREATE | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        if (pending != null) {
            AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (manager != null) manager.cancel(pending);
            pending.cancel();
        }
    }
}