package com.hisab.personal;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class AlarmStore {
    static final String PREF = "hisab_alarms";

    static PendingIntent firePi(Context c, int id, String title, String body, int flags) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra("id", id);
        i.putExtra("title", title);
        i.putExtra("body", body);
        return PendingIntent.getBroadcast(c, id, i, flags | PendingIntent.FLAG_IMMUTABLE);
    }

    static void cancelAll(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        try {
            JSONArray ids = new JSONArray(sp.getString("ids", "[]"));
            for (int k = 0; k < ids.length(); k++) {
                int id = ids.getInt(k);
                PendingIntent pi = PendingIntent.getBroadcast(c, id, new Intent(c, AlarmReceiver.class),
                        PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
                if (pi != null) {
                    am.cancel(pi);
                    pi.cancel();
                }
            }
        } catch (Exception e) {
        }
        sp.edit().putString("ids", "[]").apply();
    }

    static void setOne(Context c, AlarmManager am, int id, long at, String title, String body) {
        Intent show = new Intent(c, MainActivity.class);
        PendingIntent showPi = PendingIntent.getActivity(c, 0, show,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, showPi),
                firePi(c, id, title, body, PendingIntent.FLAG_UPDATE_CURRENT));
    }

    static void schedule(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        cancelAll(c);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        JSONArray ids = new JSONArray();
        long now = System.currentTimeMillis();
        try {
            JSONArray items = new JSONArray(sp.getString("items", "[]"));
            for (int k = 0; k < items.length(); k++) {
                JSONObject o = items.getJSONObject(k);
                long at = o.optLong("at");
                if (at <= now) continue;
                int id = o.optInt("id");
                setOne(c, am, id, at, o.optString("title"), o.optString("body"));
                ids.put(id);
            }
        } catch (Exception e) {
        }
        sp.edit().putString("ids", ids.toString()).apply();
    }

    static void snooze(Context c, String title, String body) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        setOne(c, am, 7777, System.currentTimeMillis() + 10 * 60 * 1000, title, body);
    }

    static void testIn(Context c, long ms) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        setOne(c, am, 8888, System.currentTimeMillis() + ms, "টেস্ট অ্যালার্ম", "অ্যালার্ম ঠিকমতো বাজছে");
    }
}
