package net.ayatpage.app;

import android.content.Context;
import android.webkit.JavascriptInterface;

/** Bridge exposed to the page as window.AyatNative. The page calls update(json) on every render. */
public class WidgetBridge {
    private final Context ctx;

    WidgetBridge(Context c) {
        this.ctx = c.getApplicationContext();
    }

    @JavascriptInterface
    public void update(String json) {
        if (json == null || !json.startsWith("{")) return;
        try {
            WidgetData.save(ctx, json);
            Widgets.refreshAll(ctx);
        } catch (Exception ignored) { }
    }

    /** Widget buttons queue commands here; the page applies them (widgetApplyPending) and we clear them. */
    @JavascriptInterface
    public String takeCommands() {
        return WidgetData.takeQueue(ctx);
    }
}
