package net.ayatpage.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

final class Widgets {
    /** below this height (dp) a widget switches to its compact layout */
    static final int COMPACT_BELOW_DP = 95;
    /** rough width (dp) of one tick chip incl. margin — used to fit chips per row */
    static final int CHIP_DP = 70;

    static void refreshAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        update(c, mgr, mgr.getAppWidgetIds(new ComponentName(c, MemorizeWidget.class)), true);
        update(c, mgr, mgr.getAppWidgetIds(new ComponentName(c, RevisionWidget.class)), false);
    }

    static void update(Context c, AppWidgetManager mgr, int[] ids, boolean memorize) {
        if (ids == null || ids.length == 0) return;
        for (int id : ids) updateOne(c, mgr, id, memorize, null);
    }

    /** the options-changed callback carries the NEW size bundle directly; use it when present */
    static void updateWithOptions(Context c, AppWidgetManager mgr, int id, boolean memorize, Bundle opts) {
        updateOne(c, mgr, id, memorize, opts);
    }

    private static void updateOne(Context c, AppWidgetManager mgr, int id, boolean memorize, Bundle opts) {
        JSONObject o = WidgetData.snap(c);
        int w = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) : 0;
        int h = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) : 0;
        if (w == 0 || h == 0) {
            Bundle b = mgr.getAppWidgetOptions(id);
            if (w == 0) w = b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            if (h == 0) h = b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
        }
        boolean compact = h > 0 && h < COMPACT_BELOW_DP;
        android.util.Log.d("AyatPageW", "update id=" + id + " memorize=" + memorize + " w=" + w + " h=" + h + " compact=" + compact);
        RemoteViews rv;
        if (memorize) rv = compact ? memCompact(c, o) : memFull(c, o);
        else rv = compact ? revCompact(c, o) : revFull(c, o, w);
        mgr.updateAppWidget(id, rv);
    }

    /* ---------------- Memorize ---------------- */

    static RemoteViews memFull(Context c, JSONObject o) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card);
        PendingIntent open = openApp(c, true);
        rv.setTextViewText(R.id.w_title, o.optString("memTitle", "Memorize").toUpperCase());
        rv.setTextViewText(R.id.w_line1, o.optString("memLine1", "AyatPage"));
        rv.setTextViewText(R.id.w_line2, o.optString("memLine2", "Tap to open"));
        rv.setTextColor(R.id.w_title, 0xFF2F6B57);
        rv.setOnClickPendingIntent(R.id.w_root, open);

        String ayah = o.optString("memAyah", "");
        if (ayah.isEmpty()) rv.setViewVisibility(R.id.w_ayah, View.GONE);
        else { rv.setViewVisibility(R.id.w_ayah, View.VISIBLE); rv.setTextViewText(R.id.w_ayah, ayah); }

        int mp = o.optInt("memPage", 1);
        if (mp > 1) rv.setOnClickPendingIntent(R.id.w_btn1, broadcast(c, "goPage", "p", mp - 1, 301));
        else rv.setOnClickPendingIntent(R.id.w_btn1, open);
        rv.setFloat(R.id.w_btn1, "setAlpha", mp > 1 ? 1f : 0.3f);
        if (mp < 604) rv.setOnClickPendingIntent(R.id.w_btn2, broadcast(c, "goPage", "p", mp + 1, 302));
        else rv.setOnClickPendingIntent(R.id.w_btn2, open);
        rv.setFloat(R.id.w_btn2, "setAlpha", mp < 604 ? 1f : 0.3f);

        int rp = o.optInt("repPage", 0), rn = o.optInt("repN", 0), rt = o.optInt("repTotal", 30);
        String repTxt;
        if (rp > 0) repTxt = o.optString("repTitle", "Repetition") + " · " + o.optString("pagePre", "Page ")
                + rp + " · " + rn + "/" + rt + (rn >= rt ? " ✓" : "");
        else repTxt = o.optString("repNone", "No repetition — tap +1 to start");
        rv.setTextViewText(R.id.w_rep, repTxt);
        rv.setProgressBar(R.id.w_prog, rt > 0 ? rt : 30, rn, false);

        boolean canDec = rp > 0 && rn > 0;
        if (canDec) rv.setOnClickPendingIntent(R.id.w_btn3, broadcast(c, "rep", "delta", -1, 304));
        else rv.setOnClickPendingIntent(R.id.w_btn3, open);
        rv.setFloat(R.id.w_btn3, "setAlpha", canDec ? 1f : 0.3f);

        boolean canInc = rn < rt;
        if (canInc) rv.setOnClickPendingIntent(R.id.w_btn4, broadcast(c, "rep", "delta", 1, 305));
        else rv.setOnClickPendingIntent(R.id.w_btn4, open);
        rv.setFloat(R.id.w_btn4, "setAlpha", canInc ? 1f : 0.35f);
        return rv;
    }

    static RemoteViews memCompact(Context c, JSONObject o) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card_compact);
        PendingIntent open = openApp(c, true);
        rv.setTextViewText(R.id.w_title, o.optString("memTitle", "Memorize").toUpperCase());
        rv.setTextViewText(R.id.w_line1, o.optString("memLine1", "AyatPage"));
        rv.setTextViewText(R.id.w_line2, o.optString("memLine2", ""));
        rv.setTextColor(R.id.w_title, 0xFF2F6B57);
        rv.setOnClickPendingIntent(R.id.w_root, open);
        int mp = o.optInt("memPage", 1);
        if (mp > 1) rv.setOnClickPendingIntent(R.id.w_btn1, broadcast(c, "goPage", "p", mp - 1, 301));
        else rv.setOnClickPendingIntent(R.id.w_btn1, open);
        if (mp < 604) rv.setOnClickPendingIntent(R.id.w_btn2, broadcast(c, "goPage", "p", mp + 1, 302));
        else rv.setOnClickPendingIntent(R.id.w_btn2, open);
        return rv;
    }

    /* ---------------- Revision ---------------- */

    static RemoteViews revCompact(Context c, JSONObject o) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card_revision_compact);
        rv.setTextViewText(R.id.w_title, o.optString("revTitle", "Revision").toUpperCase());
        rv.setTextViewText(R.id.w_line1, o.optString("revLine1", "AyatPage"));
        rv.setTextViewText(R.id.w_line2, o.optString("revLine2", ""));
        rv.setTextColor(R.id.w_title, 0xFFB8892B);
        rv.setOnClickPendingIntent(R.id.w_root, openApp(c, false));
        return rv;
    }

    static RemoteViews revFull(Context c, JSONObject o, int widthDp) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card_revision);
        PendingIntent open = openApp(c, false);
        rv.setTextViewText(R.id.w_title, o.optString("revTitle", "Revision").toUpperCase());
        rv.setTextViewText(R.id.w_line1, o.optString("revLine1", "AyatPage"));
        rv.setTextViewText(R.id.w_line2, o.optString("revLine2", ""));
        rv.setTextColor(R.id.w_title, 0xFFB8892B);
        rv.setOnClickPendingIntent(R.id.w_root, open);

        JSONArray pages = o.optJSONArray("revPages");
        JSONArray ticked = o.optJSONArray("revTicked");
        int n = pages == null ? 0 : pages.length();
        boolean done = o.optBoolean("doneToday", false);
        int perRow = widthDp > 0 ? Math.max(2, Math.min(5, (widthDp - 24) / CHIP_DP)) : 5;
        int capacity = perRow * 2;
        int showPages = n <= capacity ? n : capacity - 1;
        int[] slots = {R.id.w_t1, R.id.w_t2, R.id.w_t3, R.id.w_t4, R.id.w_t5,
                R.id.w_t6, R.id.w_t7, R.id.w_t8, R.id.w_t9, R.id.w_t10};
        for (int i = 0; i < slots.length; i++) rv.setViewVisibility(slots[i], View.GONE);
        for (int i = 0; i < showPages; i++) {
            int p = pages.optInt(i, 0);
            boolean tk = ticked != null && WidgetActionReceiver.contains(ticked, p);
            int slot = slots[(i / perRow) * 5 + (i % perRow)];
            rv.setViewVisibility(slot, View.VISIBLE);
            rv.setTextViewText(slot, (tk ? "✓ " : "☐ ") + p);
            rv.setInt(slot, "setBackgroundResource", tk ? R.drawable.chip_on : R.drawable.chip);
            rv.setTextColor(slot, tk ? 0xFFFFFFFF : 0xFF1F2E27);
            rv.setOnClickPendingIntent(slot, (done || p < 1) ? open : broadcast(c, "tickPage", "p", p, 1000 + p));
        }
        if (n > capacity) {
            int i = showPages;
            int row = i / perRow, col = i % perRow;
            if (row < 2) {
                int slot = slots[row * 5 + col];
                rv.setViewVisibility(slot, View.VISIBLE);
                rv.setTextViewText(slot, "+" + (n - showPages));
                rv.setInt(slot, "setBackgroundResource", R.drawable.chip);
                rv.setTextColor(slot, 0xFF6B7A72);
                rv.setOnClickPendingIntent(slot, open);
            }
        }
        return rv;
    }

    /* ---------------- helpers ---------------- */

    private static PendingIntent openApp(Context c, boolean memorize) {
        Intent it = new Intent(c, MainActivity.class);
        it.putExtra("tab", memorize ? "memorize" : "revision");
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, memorize ? 101 : 102, it, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent broadcast(Context c, String cmd, String key, int value, int req) {
        Intent it = new Intent(c, WidgetActionReceiver.class);
        it.setAction(WidgetActionReceiver.ACTION);
        it.putExtra("cmd", cmd);
        it.putExtra(key, value);
        return PendingIntent.getBroadcast(c, req, it, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
