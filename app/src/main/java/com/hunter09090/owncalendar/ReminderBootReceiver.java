package com.hunter09090.owncalendar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

public class ReminderBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                && !"android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction())
                && !Intent.ACTION_TIME_CHANGED.equals(intent.getAction())
                && !Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())
                && !"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(intent.getAction()))) return;
        JSONArray items = MainActivity.readItems(context);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && !item.optBoolean("completed", false)) ReminderScheduler.schedule(context, item);
        }
    }
}