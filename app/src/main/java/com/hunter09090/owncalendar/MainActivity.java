package com.hunter09090.owncalendar;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.provider.Settings;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;
    private static final String PREFS = "own_calendar_reminders";
    private static final String KEY = "items";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestNotificationPermission();
        webView = new WebView(this);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setAllowFileAccess(false);
        webView.addJavascriptInterface(new ReminderBridge(this), "OwnCalendarNative");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        if (savedInstanceState == null) webView.loadUrl("https://hunter09090.github.io/Own-calendar/");
        else webView.restoreState(savedInstanceState);
    }

    @Override protected void onResume() {
        super.onResume();
        if (webView != null) rescheduleAllReminders();
    }

    private void rescheduleAllReminders() {
        JSONArray items = readItems(this);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && !item.optBoolean("completed", false)) ReminderScheduler.schedule(this, item);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 410);
        }
    }

    static JSONArray readItems(Context c) {
        try { return new JSONArray(c.getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY, "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }
    static void saveItems(Context c, JSONArray items) {
        String json = items.toString();
        c.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY, json).apply();
        try (FileOutputStream out = c.openFileOutput("own-calendar-reminders-backup.json", Context.MODE_PRIVATE)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { }
    }

    public static class ReminderBridge {
        private final Context context;
        private final MainActivity activity;
        ReminderBridge(MainActivity activity) { this.activity = activity; this.context = activity.getApplicationContext(); }

        @JavascriptInterface public String getStatus() {
            JSONObject status = new JSONObject();
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                status.put("notificationsEnabled", nm != null && (Build.VERSION.SDK_INT < 24 || nm.areNotificationsEnabled()));
                AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                status.put("exactAlarmAllowed", Build.VERSION.SDK_INT < 31 || (am != null && am.canScheduleExactAlarms()));
                status.put("sdk", Build.VERSION.SDK_INT);
            } catch (Exception ignored) { }
            return status.toString();
        }
        @JavascriptInterface public void requestNotificationPermission() {
            activity.runOnUiThread(() -> activity.requestNotificationPermission());
        }
        @JavascriptInterface public void openNotificationSettings() {
            try {
                Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.getPackageName());
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Exception ignored) { }
        }
        @JavascriptInterface public void openExactAlarmSettings() {
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    intent.setData(Uri.parse("package:" + context.getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                } catch (Exception ignored) { }
            }
        }

        @JavascriptInterface public String testNotification() {
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm == null || (Build.VERSION.SDK_INT >= 24 && !nm.areNotificationsEnabled())) return "permission_denied";
                String channel = "own_calendar_test_silent_v1";
                if (Build.VERSION.SDK_INT >= 26) {
                    NotificationChannel ch = new NotificationChannel(channel, "Own Calendar test (silent)", NotificationManager.IMPORTANCE_HIGH);
                    ch.setSound(null, null);
                    ch.enableVibration(false);
                    nm.createNotificationChannel(ch);
                }
                Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, channel) : new Notification.Builder(context);
                b.setSmallIcon(android.R.drawable.ic_dialog_info)
                 .setContentTitle("Own Calendar")
                 .setContentText("টেস্ট নোটিফিকেশন সফলভাবে এসেছে।")
                 .setAutoCancel(true).setSound(null).setVibrate(new long[]{0}).setDefaults(0);
                nm.notify(987654, b.build());
                return "posted";
            } catch (Exception e) { return "error:" + e.getClass().getSimpleName(); }
        }

        @JavascriptInterface public String scheduleTestAlarm() {
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm == null || (Build.VERSION.SDK_INT >= 24 && !nm.areNotificationsEnabled())) return "notification_permission_denied";
                JSONObject test = new JSONObject();
                test.put("id", "own-calendar-test-alarm");
                test.put("title", "Own Calendar · অ্যালার্ম পরীক্ষা");
                test.put("note", "১ মিনিটের পরীক্ষামূলক রিমাইন্ডার সফল হয়েছে।");
                test.put("when", System.currentTimeMillis() + 60000L);
                test.put("repeat", "none");
                JSONArray items = readItems(context), next = new JSONArray();
                for (int i = 0; i < items.length(); i++) {
                    JSONObject old = items.optJSONObject(i);
                    if (old != null && !"own-calendar-test-alarm".equals(old.optString("id"))) next.put(old);
                }
                next.put(test);
                saveItems(context, next);
                String result = ReminderScheduler.schedule(context, test);
                return "exact".equals(result) || "inexact".equals(result) ? "scheduled" : result;
            } catch (Exception e) { return "error:" + e.getClass().getSimpleName(); }
        }

        @JavascriptInterface public String getReminders() { return readItems(context).toString(); }

        @JavascriptInterface public void saveAllReminders(String json) {
            try {
                JSONArray old = readItems(context);
                for (int i = 0; i < old.length(); i++) {
                    JSONObject item = old.optJSONObject(i);
                    if (item != null) ReminderScheduler.cancel(context, item.optString("id"));
                }
                JSONArray items = new JSONArray(json);
                saveItems(context, items);
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.optJSONObject(i);
                    if (item != null && !item.optBoolean("completed", false)) ReminderScheduler.schedule(context, item);
                }
            } catch (Exception ignored) { }
        }

        @JavascriptInterface public void scheduleReminder(String id, String title, String note, String when, String repeat) {
            try {
                JSONObject item = null;
                JSONArray items = readItems(context);
                for (int i = 0; i < items.length(); i++) {
                    JSONObject candidate = items.optJSONObject(i);
                    if (candidate != null && id.equals(candidate.optString("id"))) { item = candidate; break; }
                }
                if (item != null) ReminderScheduler.schedule(context, item);
            } catch (Exception ignored) { }
        }

        @JavascriptInterface public void cancelReminder(String id) {
            ReminderScheduler.cancel(context, id);
            JSONArray old = readItems(context), next = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item != null && !id.equals(item.optString("id"))) next.put(item);
            }
            saveItems(context, next);
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}