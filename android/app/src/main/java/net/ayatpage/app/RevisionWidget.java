package net.ayatpage.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class RevisionWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        Widgets.update(c, mgr, ids, false);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager mgr, int id, Bundle newOptions) {
        Widgets.updateWithOptions(c, mgr, id, false, newOptions);
    }

    @Override
    public void onReceive(Context c, Intent it) {
        if (AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED.equals(it.getAction())) {
            int id = it.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                Widgets.updateWithOptions(c, AppWidgetManager.getInstance(c), id, false, it.getExtras());
                return;
            }
        }
        super.onReceive(c, it);
    }
}
