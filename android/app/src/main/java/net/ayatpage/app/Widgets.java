package net.ayatpage.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

final class Widgets {
    static void refreshAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        update(c, mgr, mgr.getAppWidgetIds(new ComponentName(c, MemorizeWidget.class)), true);
        update(c, mgr, mgr.getAppWidgetIds(new ComponentName(c, RevisionWidget.class)), false);
    }

    static void update(Context c, AppWidgetManager mgr, int[] ids, boolean memorize) {
        if (ids == null || ids.length == 0) return;
        JSONObject o = WidgetData.snap(c);
        String title = o.optString(memorize ? "memTitle" : "revTitle", memorize ? "Memorize" : "Revision");
        String l1 = o.optString(memorize ? "memLine1" : "revLine1", "AyatPage");
        String l2 = o.optString(memorize ? "memLine2" : "revLine2", "Tap to open");

        PendingIntent open = openApp(c, memorize);

        for (int id : ids) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), memorize ? R.layout.widget_card : R.layout.widget_card_revision);
            rv.setTextViewText(R.id.w_title, title.toUpperCase());
            rv.setTextViewText(R.id.w_line1, l1);
            rv.setTextViewText(R.id.w_line2, l2);
            rv.setTextColor(R.id.w_title, memorize ? 0xFF2F6B57 : 0xFFB8892B);
            rv.setOnClickPendingIntent(R.id.w_root, open);

            if (memorize) {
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
            } else {
                JSONArray pages = o.optJSONArray("revPages");
                JSONArray ticked = o.optJSONArray("revTicked");
                int n = pages == null ? 0 : pages.length();
                boolean done = o.optBoolean("doneToday", false);
                int[] slots = {R.id.w_t1, R.id.w_t2, R.id.w_t3, R.id.w_t4, R.id.w_t5,
                        R.id.w_t6, R.id.w_t7, R.id.w_t8, R.id.w_t9, R.id.w_t10};
                int normal = n <= 10 ? n : 9;
                for (int i = 0; i < slots.length; i++) {
                    if (i < normal) {
                        int p = pages.optInt(i, 0);
                        boolean tk = ticked != null && WidgetActionReceiver.contains(ticked, p);
                        rv.setViewVisibility(slots[i], View.VISIBLE);
                        rv.setTextViewText(slots[i], (tk ? "✓ " : "") + p);
                        rv.setInt(slots[i], "setBackgroundResource", tk ? R.drawable.chip_on : R.drawable.chip);
                        rv.setTextColor(slots[i], tk ? 0xFFFFFFFF : 0xFF1F2E27);
                        rv.setOnClickPendingIntent(slots[i], (done || p < 1) ? open : broadcast(c, "tickPage", "p", p, 1000 + p));
                    } else if (i == 9 && n > 10) {
                        rv.setViewVisibility(slots[i], View.VISIBLE);
                        rv.setTextViewText(slots[i], "+" + (n - 9));
                        rv.setInt(slots[i], "setBackgroundResource", R.drawable.chip);
                        rv.setTextColor(slots[i], 0xFF6B7A72);
                        rv.setOnClickPendingIntent(slots[i], open);
                    } else {
                        rv.setViewVisibility(slots[i], View.GONE);
                    }
                }
            }
            mgr.updateAppWidget(id, rv);
        }
    }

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
