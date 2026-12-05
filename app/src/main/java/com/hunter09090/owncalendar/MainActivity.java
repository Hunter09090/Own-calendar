package com.hunter09090.owncalendar;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.core.app.ActivityCompat;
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

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 410);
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
        ReminderBridge(Context context) { this.context = context.getApplicationContext(); }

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