package com.hunter09090.owncalendar;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;
import org.json.JSONArray;
import org.json.JSONObject;

public class ReminderAlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "own_calendar_silent_reminders";
    @Override public void onReceive(Context context, Intent intent) {
        String id = intent.getStringExtra("reminder_id");
        if (id == null) return;
        JSONArray items = MainActivity.readItems(context);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null || !id.equals(item.optString("id")) || item.optBoolean("completed", false)) continue;
            long scheduled = item.optLong("when", 0L);
            if (scheduled > System.currentTimeMillis() + 1000L) { ReminderScheduler.schedule(context, item); return; }
            showNotification(context, item);
            String repeat = item.optString("repeat", "none");
            try {
                if ("none".equals(repeat)) {
                    item.put("completed", true);
                } else {
                    Calendar next = Calendar.getInstance();
                    next.setTimeInMillis(scheduled);
                    int field = "daily".equals(repeat) ? Calendar.DAY_OF_YEAR :
                            "weekly".equals(repeat) ? Calendar.WEEK_OF_YEAR :
                            "monthly".equals(repeat) ? Calendar.MONTH : Calendar.YEAR;
                    do { next.add(field, 1); } while (next.getTimeInMillis() <= System.currentTimeMillis());
                    item.put("when", next.getTimeInMillis());
                    ReminderScheduler.schedule(context, item);
                }
                MainActivity.saveItems(context, items);
            } catch (Exception ignored) { }
            return;
        }
    }
    private void showNotification(Context context, JSONObject item) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Calendar reminders", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setSound(null, null);
            channel.enableVibration(false);
            channel.setVibrationPattern(new long[]{0});
            manager.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(item.optString("title", "Own Calendar"))
                .setContentText(item.optString("note", "আপনার রিমাইন্ডার"))
                .setAutoCancel(true)
                .setSound(null)
                .setVibrate(new long[]{0})
                .setDefaults(0);
        manager.notify(item.optString("id").hashCode(), builder.build());
    }
}