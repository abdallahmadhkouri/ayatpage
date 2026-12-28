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
        else rv = compact ? revCompact(c, o) : revFull(c, o);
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
        rv.setTextViewText(R.id.w_ayah, ayah);
        int mp = o.optInt("memPage", 1);
        if (mp > 1) rv.setOnClickPendingIntent(R.id.w_btn1, broadcast(c, "goPage", "p", mp - 1, 301));
        else rv.setOnClickPendingIntent(R.id.w_btn1, open);
        rv.setFloat(R.id.w_btn1, "setAlpha", mp > 1 ? 1f : 0.3f);
        if (mp < 604) rv.setOnClickPendingIntent(R.id.w_btn2, broadcast(c, "goPage", "p", mp + 1, 302));
        else rv.setOnClickPendingIntent(R.id.w_btn2, open);
        rv.setFloat(R.id.w_btn2, "setAlpha", mp < 604 ? 1f : 0.3f);
        return rv;
    }

    static RemoteViews memCompact(Context c, JSONObject o) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card_compact);
        PendingIntent open = openApp(c, true);
        String title = o.optString("memTitle", "Memorize").toUpperCase();
        String line1 = o.optString("memLine1", "");
        rv.setTextViewText(R.id.w_title, line1.isEmpty() ? title : title + " · " + line1);
        rv.setTextColor(R.id.w_title, 0xFF2F6B57);
        rv.setTextViewText(R.id.w_ayah, o.optString("memAyah", o.optString("memLine2", "")));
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
        PendingIntent open = openApp(c, false);
        rv.setTextViewText(R.id.w_title, o.optString("revTitle", "Revision").toUpperCase());
        rv.setTextColor(R.id.w_title, 0xFFB8892B);
        rv.setOnClickPendingIntent(R.id.w_root, open);
        int[] slots = {R.id.w_t1, R.id.w_t2, R.id.w_t3, R.id.w_t4, R.id.w_t5};
        fillChips(rv, c, o, false, slots, open);
        return rv;
    }

    static RemoteViews revFull(Context c, JSONObject o) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_card_revision);
        PendingIntent open = openApp(c, false);
        rv.setTextViewText(R.id.w_title, o.optString("revTitle", "Revision").toUpperCase());
        rv.setTextViewText(R.id.w_line1, o.optString("revLine1", "AyatPage"));
        rv.setTextViewText(R.id.w_line2, o.optString("revLine2", ""));
        rv.setTextColor(R.id.w_title, 0xFFB8892B);
        rv.setOnClickPendingIntent(R.id.w_root, open);
        int[] slots = {R.id.w_t1, R.id.w_t2, R.id.w_t3, R.id.w_t4, R.id.w_t5,
                R.id.w_t6, R.id.w_t7, R.id.w_t8, R.id.w_t9, R.id.w_t10};
        fillChips(rv, c, o, true, slots, open);
        return rv;
    }

    /**
     * Chips are weighted (width 0dp, weight 1) so the visible ones share the full row width — no
     * empty space on the right at any widget width. Rows are balanced: ≤5 → one row, 6-10 → two
     * rows of ceil(n/2), more → 9 chips + "+N" opening the app.
     */
    static void fillChips(RemoteViews rv, Context c, JSONObject o, boolean twoRows, int[] slots, PendingIntent open) {
        JSONArray pages = o.optJSONArray("revPages");
        JSONArray ticked = o.optJSONArray("revTicked");
        boolean done = o.optBoolean("doneToday", false);
        int n = pages == null ? 0 : pages.length();
        int perRow, rows;
        if (twoRows) {
            if (n <= 5) { perRow = Math.max(1, n); rows = 1; }
            else if (n <= 10) { perRow = (n + 1) / 2; rows = 2; }
            else { perRow = 5; rows = 2; }
        } else { perRow = Math.min(5, Math.max(1, n)); rows = 1; }
        int capacity = perRow * rows;
        int showPages = n <= capacity ? n : capacity - 1;
        if (twoRows) rv.setViewVisibility(R.id.w_row2, rows == 2 ? View.VISIBLE : View.GONE);
        for (int r = 0; r < rows; r++) {
            for (int col = 0; col < 5; col++) {
                int slot = slots[r * 5 + col];
                int idx = r * perRow + col;
                boolean wantChip = col < perRow && idx < showPages;
                boolean wantPlus = col < perRow && n > capacity && idx == showPages;
                if (!wantChip && !wantPlus) { rv.setViewVisibility(slot, View.GONE); continue; }
                rv.setViewVisibility(slot, View.VISIBLE);
                if (wantChip) {
                    int p = pages.optInt(idx, 0);
                    boolean tk = ticked != null && WidgetActionReceiver.contains(ticked, p);
                    rv.setTextViewText(slot, (tk ? "✓ " : "") + p);
                    rv.setInt(slot, "setBackgroundResource", tk ? R.drawable.chip_on : R.drawable.chip);
                    rv.setTextColor(slot, tk ? 0xFFFFFFFF : 0xFF1F2E27);
                    rv.setOnClickPendingIntent(slot, (done || p < 1) ? open : broadcast(c, "tickPage", "p", p, 1000 + p));
                } else {
                    rv.setTextViewText(slot, "+" + (n - showPages));
                    rv.setInt(slot, "setBackgroundResource", R.drawable.chip);
                    rv.setTextColor(slot, 0xFF6B7A72);
                    rv.setOnClickPendingIntent(slot, open);
                }
            }
        }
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
