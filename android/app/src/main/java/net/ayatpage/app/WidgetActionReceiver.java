package net.ayatpage.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

/** Receives the widget buttons' PendingIntent broadcasts (goPage / logReview). */
public class WidgetActionReceiver extends BroadcastReceiver {
    static final String ACTION = "net.ayatpage.app.WIDGET_ACTION";

    @Override
    public void onReceive(Context c, Intent it) {
        String cmd = it.getStringExtra("cmd");
        if (cmd == null) return;
        try {
            JSONObject snap = WidgetData.snap(c);
            if ("logReview".equals(cmd)) {
                if (snap.optBoolean("doneToday", false)) return;
                int from = snap.optInt("revFrom", 0), to = snap.optInt("revTo", 0);
                if (from < 1 || to > 604 || from > to) return;
                JSONObject nx = snap.optJSONObject("revNext");
                if (nx != null) {
                    snap.put("revLine1", nx.optString("line1", snap.optString("revLine1")));
                    snap.put("revLine2", nx.optString("line2", snap.optString("revLine2")));
                }
                snap.put("doneToday", true);
                snap.put("revNext", JSONObject.NULL);
                WidgetData.save(c, snap.toString());
                JSONObject q = new JSONObject();
                q.put("cmd", "logReview").put("from", from).put("to", to).put("date", snap.optString("revDate", ""));
                WidgetData.addCommand(c, q.toString());
                Widgets.refreshAll(c);
            } else if ("goPage".equals(cmd)) {
                int p = it.getIntExtra("p", 0);
                if (p < 1 || p > 604) return;
                snap.put("memPage", p);
                snap.put("memLine1", snap.optString("pagePre", "Page ") + p + snap.optString("pageSuf", ""));
                snap.put("memLine2", pageLabel(snap, p));
                WidgetData.save(c, snap.toString());
                JSONObject q = new JSONObject();
                q.put("cmd", "goPage").put("p", p);
                WidgetData.addCommand(c, q.toString());
                Widgets.refreshAll(c);
            }
        } catch (Exception ignored) { }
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
