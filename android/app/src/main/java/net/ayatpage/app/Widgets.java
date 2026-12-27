package net.ayatpage.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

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
                if (mp > 1) rv.setOnClickPendingIntent(R.id.w_btn1, act(c, "goPage", mp - 1, 301));
                else rv.setOnClickPendingIntent(R.id.w_btn1, open);
                rv.setFloat(R.id.w_btn1, "setAlpha", mp > 1 ? 1f : 0.3f);
                if (mp < 604) rv.setOnClickPendingIntent(R.id.w_btn2, act(c, "goPage", mp + 1, 302));
                else rv.setOnClickPendingIntent(R.id.w_btn2, open);
                rv.setFloat(R.id.w_btn2, "setAlpha", mp < 604 ? 1f : 0.3f);
            } else {
                boolean done = o.optBoolean("doneToday", false);
                int from = o.optInt("revFrom", 0), to = o.optInt("revTo", 0);
                boolean can = !done && from >= 1 && to <= 604 && from <= to;
                if (can) rv.setOnClickPendingIntent(R.id.w_btn1, act(c, "logReview", 0, 303));
                else rv.setOnClickPendingIntent(R.id.w_btn1, open);
                rv.setFloat(R.id.w_btn1, "setAlpha", can ? 1f : 0.45f);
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

    private static PendingIntent act(Context c, String cmd, int p, int req) {
        Intent it = new Intent(c, WidgetActionReceiver.class);
        it.setAction(WidgetActionReceiver.ACTION);
        it.putExtra("cmd", cmd);
        if (p != 0) it.putExtra("p", p);
        return PendingIntent.getBroadcast(c, req, it, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
