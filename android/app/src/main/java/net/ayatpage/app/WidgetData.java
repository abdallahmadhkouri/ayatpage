package net.ayatpage.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

final class WidgetData {
    static final String PREFS = "widget_data";
    static final String KEY = "snap";
    static final String DEFAULT = "{\"lang\":\"en\",\"memTitle\":\"Memorize\",\"memLine1\":\"AyatPage\",\"memLine2\":\"Tap to open\",\"revTitle\":\"Today's revision\",\"revLine1\":\"AyatPage\",\"revLine2\":\"Tap to open\"}";

    static String raw(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY, DEFAULT);
    }

    static JSONObject snap(Context c) {
        try { return new JSONObject(raw(c)); } catch (Exception e) { return new JSONObject(); }
    }

    static void save(Context c, String json) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json).apply();
    }

    /* ---- command queue: widget buttons -> page (window.AyatNative.takeCommands) ---- */
    static final String QKEY = "queue";

    static synchronized String takeQueue(Context c) {
        android.content.SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String q = sp.getString(QKEY, "[]");
        sp.edit().putString(QKEY, "[]").apply();
        return q;
    }

    static synchronized void addCommand(Context c, String cmdJson) {
        android.content.SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String q = sp.getString(QKEY, "[]");
        try {
            JSONArray a = new JSONArray(q);
            a.put(new JSONObject(cmdJson));
            sp.edit().putString(QKEY, a.toString()).apply();
        } catch (Exception ignored) { }
    }
}
