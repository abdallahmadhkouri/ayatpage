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

        Intent it = new Intent(c, MainActivity.class);
        it.putExtra("tab", memorize ? "memorize" : "revision");
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, memorize ? 101 : 102, it,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int id : ids) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), memorize ? R.layout.widget_card : R.layout.widget_card_revision);
            rv.setTextViewText(R.id.w_title, title.toUpperCase());
            rv.setTextViewText(R.id.w_line1, l1);
            rv.setTextViewText(R.id.w_line2, l2);
            rv.setTextColor(R.id.w_title, memorize ? 0xFF2F6B57 : 0xFFB8892B);
            rv.setOnClickPendingIntent(R.id.w_root, pi);
            mgr.updateAppWidget(id, rv);
        }
    }
}
