package net.ayatpage.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

/** Receives the widget buttons' PendingIntent broadcasts (goPage / tickPage / rep). */
public class WidgetActionReceiver extends BroadcastReceiver {
    static final String ACTION = "net.ayatpage.app.WIDGET_ACTION";

    @Override
    public void onReceive(Context c, Intent it) {
        String cmd = it.getStringExtra("cmd");
        if (cmd == null) return;
        try {
            JSONObject snap = WidgetData.snap(c);
            JSONObject q = new JSONObject();
            if ("goPage".equals(cmd)) {
                int p = it.getIntExtra("p", 0);
                if (p < 1 || p > 604) return;
                snap.put("memPage", p);
                snap.put("memLine1", snap.optString("pagePre", "Page ") + p + snap.optString("pageSuf", ""));
                snap.put("memLine2", pageLabel(snap, p));
                q.put("cmd", "goPage").put("p", p);
            } else if ("tickPage".equals(cmd)) {
                int p = it.getIntExtra("p", 0);
                JSONArray pages = snap.optJSONArray("revPages");
                if (pages == null || !contains(pages, p)) return;
                if (snap.optBoolean("doneToday", false)) return;
                JSONArray ticked = snap.optJSONArray("revTicked");
                if (ticked == null) ticked = new JSONArray();
                if (contains(ticked, p)) return;
                ticked.put(p);
                snap.put("revTicked", ticked);
                int n = ticked.length(), total = pages.length();
                if (n >= total) {
                    JSONObject nx = snap.optJSONObject("revNext");
                    if (nx != null) {
                        snap.put("revLine1", nx.optString("line1", snap.optString("revLine1")));
                        snap.put("revLine2", nx.optString("line2", snap.optString("revLine2")));
                    }
                    snap.put("doneToday", true);
                    snap.put("revNext", JSONObject.NULL);
                } else {
                    snap.put("revLine2", snap.optString("revSub", "") + " · " + n + "/" + total);
                }
                q.put("cmd", "tickPage").put("p", p);
            } else if ("rep".equals(cmd)) {
                int delta = it.getIntExtra("delta", 0);
                int page = snap.optInt("repPage", 0);
                if (page < 1 || delta == 0) return;
                int n = snap.optInt("repN", 0), total = snap.optInt("repTotal", 30);
                int n2 = Math.max(0, Math.min(total, n + delta));
                if (n2 == n) return;
                snap.put("repN", n2);
                q.put("cmd", "rep").put("delta", delta).put("page", page);
            } else {
                return;
            }
            WidgetData.save(c, snap.toString());
            WidgetData.addCommand(c, q.toString());
            Widgets.refreshAll(c);
        } catch (Exception ignored) { }
    }

    static boolean contains(JSONArray a, int v) {
        for (int i = 0; i < a.length(); i++) if (a.optInt(i, -1) == v) return true;
        return false;
    }

    /** "<surah name> · Juz <n>" for any page, from the arrays the page sends in the snapshot. */
    static String pageLabel(JSONObject s, int p) {
        try {
            JSONArray names = s.optJSONArray("surahNames"), first = s.optJSONArray("surahFirst"), juz = s.optJSONArray("juzStarts");
            String nm = "";
            if (names != null && first != null) {
                int si = 0;
                for (int i = 0; i < first.length(); i++) { if (first.optInt(i, 1) <= p) si = i; else break; }
                nm = names.optString(si, "");
            }
            int j = 1;
            if (juz != null) { for (int i = 0; i < juz.length(); i++) if (p >= juz.optInt(i, 0)) j = i + 1; }
            return nm + " · " + s.optString("juzPre", "Juz ") + j + s.optString("juzSuf", "");
        } catch (Exception e) { return ""; }
    }
}
