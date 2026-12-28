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
                snap.put("memAyah", "");
                q.put("cmd", "goPage").put("p", p);
                WidgetData.save(c, snap.toString());
                WidgetData.addCommand(c, q.toString());
                Widgets.refreshAll(c);
                // fetch the new page's first ayah in the background (goAsync), then refresh the widget
                final String fkey = firstAyahKey(snap, p);
                if (!fkey.isEmpty()) {
                    final PendingResult pr = goAsync();
                    final Context ctx = c.getApplicationContext();
                    final int page = p;
                    new Thread(new Runnable() { public void run() {
                        try {
                            String txt = "";
                            try { txt = fetchAyah(fkey); } catch (Exception e) { }
                            JSONObject s2 = WidgetData.snap(ctx);
                            if (s2.optInt("memPage", 0) == page) {
                                s2.put("memAyah", txt);
                                WidgetData.save(ctx, s2.toString());
                                Widgets.refreshAll(ctx);
                            }
                        } catch (Exception ignored) { } finally { try { pr.finish(); } catch (Exception e) { } }
                    }}).start();
                }
                return;
            } else if ("tickPage".equals(cmd)) {
                int p = it.getIntExtra("p", 0);
                JSONArray pages = snap.optJSONArray("revPages");
                if (pages == null || !contains(pages, p)) return;
                if (snap.optBoolean("doneToday", false)) return;
                JSONArray ticked = snap.optJSONArray("revTicked");
                if (ticked == null) ticked = new JSONArray();
                JSONArray nt = new JSONArray();
                boolean had = contains(ticked, p);
                for (int i = 0; i < ticked.length(); i++) {
                    int v = ticked.optInt(i, -1);
                    if (v != p) nt.put(v);
                }
                if (!had) nt.put(p);
                snap.put("revTicked", nt);
                int n = nt.length(), total = pages.length();
                if (n >= total) {
                    snap.put("revLine2", snap.optString("revSub", "") + " ✓");
                    snap.put("doneToday", true);
                } else {
                    snap.put("revLine2", snap.optString("revSub", "") + " · " + n + "/" + total);
                    snap.put("doneToday", false);
                }
                q.put("cmd", "tickPage").put("p", p);
            } else if ("rep".equals(cmd)) {
                int delta = it.getIntExtra("delta", 0);
                if (delta == 0) return;
                int rp = snap.optInt("repPage", 0);
                if (rp < 1) {
                    if (delta < 0) return;
                    rp = snap.optInt("memPage", 0);
                    if (rp < 1) return;
                    snap.put("repPage", rp);
                    snap.put("repN", 0);
                }
                int n = snap.optInt("repN", 0), total = snap.optInt("repTotal", 30);
                int n2 = Math.max(0, Math.min(total, n + delta));
                if (n2 == n) return;
                snap.put("repN", n2);
                q.put("cmd", "rep").put("delta", delta).put("page", rp);
            } else {
                return;
            }
            WidgetData.save(c, snap.toString());
            WidgetData.addCommand(c, q.toString());
            Widgets.refreshAll(c);
        } catch (Exception ignored) { }
    }

    static final String BASMALA = "\u0628\u0650\u0633\u0652\u0645\u0650\u0020\u0671\u0644\u0644\u0651\u064e\u0647\u0650\u0020\u0671\u0644\u0631\u0651\u064e\u062d\u0652\u0645\u064e\u0670\u0646\u0650\u0020\u0671\u0644\u0631\u0651\u064e\u062d\u0650\u064a\u0645\u0650";

    /** first ayah key ("s:a") of page p, from the firstAyah array the page sends in the snapshot */
    static String firstAyahKey(JSONObject s, int p) {
        try {
            JSONArray a = s.optJSONArray("firstAyah");
            if (a != null && a.length() >= p) {
                String k = a.optString(p - 1, "");
                if (k.contains(":") && !k.equals("ERR")) return k;
            }
        } catch (Exception ignored) { }
        return "";
    }

    /** Uthmani text of the first ayah of a page from api.alquran.cloud (basmala stripped for :1) */
    static String fetchAyah(String key) throws Exception {
        java.net.HttpURLConnection hc = (java.net.HttpURLConnection) new java.net.URL(
                "https://api.alquran.cloud/v1/ayah/" + key + "/quran-uthmani").openConnection();
        hc.setConnectTimeout(8000);
        hc.setReadTimeout(8000);
        try {
            if (hc.getResponseCode() != 200) return "";
            java.io.InputStream is = hc.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            is.close();
            JSONObject j = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
            JSONObject d = j.optJSONObject("data");
            String txt = d == null ? "" : d.optString("text", "");
            int surah = Integer.parseInt(key.split(":")[0]);
            if (key.endsWith(":1") && surah != 1 && surah != 9 && txt.startsWith(BASMALA))
                txt = txt.substring(BASMALA.length()).trim();
            return txt;
        } finally { hc.disconnect(); }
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
