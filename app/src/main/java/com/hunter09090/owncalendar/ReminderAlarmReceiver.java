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
    private static final String CHANNEL = "own_calendar_silent_reminders_v2";
    @Override public void onReceive(Context context, Intent intent) {
        String id = intent.getStringExtra("reminder_id");
        if (id == null) return;
        JSONArray items = MainActivity.readItems(context);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null || !id.equals(item.optString("id")) || item.optBoolean("completed", false)) continue;
            long scheduled = item.optLong("when", 0L);
            if (scheduled > System.currentTimeMillis() + 1000L) { ReminderScheduler.schedule(context, item); return; }
            if (!showNotification(context, item)) {
                try { item.put("deliveryPending", true); MainActivity.saveItems(context, items); } catch (Exception ignored) { }
                return;
            }
            String repeat = item.optString("repeat", "none");
            try {
                if ("own-calendar-test-alarm".equals(id) || "none".equals(repeat)) {
                    JSONArray kept = new JSONArray();
                    for (int j = 0; j < items.length(); j++) {
                        JSONObject candidate = items.optJSONObject(j);
                        if (candidate != null && !id.equals(candidate.optString("id"))) kept.put(candidate);
                    }
                    MainActivity.saveItems(context, kept);
                } else {
                    Calendar next = Calendar.getInstance();
                    next.setTimeInMillis(scheduled);
                    int originalDay = next.get(Calendar.DAY_OF_MONTH);
                    if ("daily".equals(repeat)) next.add(Calendar.DAY_OF_YEAR, 1);
                    else if ("weekly".equals(repeat)) next.add(Calendar.DAY_OF_MONTH, 7);
                    else if ("monthly".equals(repeat)) {
                        next.set(Calendar.DAY_OF_MONTH, 1);
                        next.add(Calendar.MONTH, 1);
                        next.set(Calendar.DAY_OF_MONTH, Math.min(originalDay, next.getActualMaximum(Calendar.DAY_OF_MONTH)));
                    } else {
                        int month = next.get(Calendar.MONTH);
                        next.add(Calendar.YEAR, 1);
                        if (month == Calendar.FEBRUARY && originalDay == 29)
                            next.set(Calendar.DAY_OF_MONTH, Math.min(29, next.getActualMaximum(Calendar.DAY_OF_MONTH)));
                    }
                    while (next.getTimeInMillis() <= System.currentTimeMillis()) {
                        if ("daily".equals(repeat)) next.add(Calendar.DAY_OF_YEAR, 1);
                        else if ("weekly".equals(repeat)) next.add(Calendar.DAY_OF_MONTH, 7);
                        else if ("monthly".equals(repeat)) {
                            int day = next.get(Calendar.DAY_OF_MONTH);
                            next.set(Calendar.DAY_OF_MONTH, 1);
                            next.add(Calendar.MONTH, 1);
                            next.set(Calendar.DAY_OF_MONTH, Math.min(day, next.getActualMaximum(Calendar.DAY_OF_MONTH)));
                        } else next.add(Calendar.YEAR, 1);
                    }
                    item.put("when", next.getTimeInMillis());
                    ReminderScheduler.schedule(context, item);
                    MainActivity.saveItems(context, items);
                }
            } catch (Exception ignored) { }
            return;
        }
    }
    private boolean showNotification(Context context, JSONObject item) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null || (Build.VERSION.SDK_INT >= 24 && !manager.areNotificationsEnabled())) return false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Calendar reminders (silent)", NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null);
            channel.enableVibration(false);
            channel.setVibrationPattern(new long[]{0});
            manager.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        android.app.PendingIntent contentIntent = android.app.PendingIntent.getActivity(context, 0, openApp,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? android.app.PendingIntent.FLAG_IMMUTABLE : 0));
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(item.optString("title", "Own Calendar"))
                .setContentText(item.optString("note", "আপনার রিমাইন্ডারের সময় হয়েছে"))
                .setContentIntent(contentIntent)
                .setCategory(Notification.CATEGORY_EVENT)
                .setPriority(Notification.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setSound(null)
                .setVibrate(new long[]{0})
                .setDefaults(0);
        manager.notify(item.optString("id").hashCode(), builder.build());
        return true;
    }
}