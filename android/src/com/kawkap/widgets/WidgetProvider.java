package com.kawkap.widgets;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/**
 * مزوّد الودجت الأساسي. كل نوع له فئة صغيرة ترث هذه في حزمة providers.
 * يتولى: الرسم، اللمس، عدّاد اللمسات، والتحديث عند تغيّر الوقت والبطارية.
 */
public class WidgetProvider extends AppWidgetProvider {

    public static final String ACTION_COUNTER = "com.kawkap.widgets.COUNTER";
    public static final String ACTION_DAILY_TICK = "com.kawkap.widgets.DAILY_TICK";
    public static final String ACTION_COUNTDOWN_TICK = "com.kawkap.widgets.COUNTDOWN_TICK";

    public WidgetTypes type() {
        return WidgetTypes.fromKey(classNameToType(getClass()));
    }

    /** ClockWidget → clock */
    public static String classNameToType(Class<?> cls) {
        String n = cls.getSimpleName();
        if (n.endsWith("Widget")) n = n.substring(0, n.length() - "Widget".length());
        return n.toLowerCase(java.util.Locale.US);
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        WidgetTypes t = type();
        for (int id : ids) {
            WidgetConfig c = WidgetStore.loadForWidget(ctx, t.key, id);
            pushOne(ctx, mgr, id, c);
        }
        WidgetAlarms.ensure(ctx, t, WidgetStore.hasAnyWidgetOf(ctx, t.key));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr, int id, Bundle newOptions) {
        WidgetConfig c = WidgetStore.loadForWidget(ctx, type().key, id);
        pushOne(ctx, mgr, id, c);
    }

    @Override
    public void onDeleted(Context ctx, int[] ids) {
        for (int id : ids) {
            WidgetStore.deleteForWidget(ctx, id);
        }
        WidgetAlarms.ensure(ctx, type(), WidgetStore.hasAnyWidgetOf(ctx, type().key));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String action = intent.getAction();
        if (action == null) return;

        if (ACTION_COUNTER.equals(action)) {
            int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            int op = intent.getIntExtra("op", 1);
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                WidgetConfig c = WidgetStore.loadForWidget(ctx, WidgetTypes.COUNTER.key, id);
                if (op == 0) {
                    c.counterValue = 0;
                } else {
                    c.counterValue += op * Math.max(1, c.counterStep);
                }
                if (c.counterValue < 0) c.counterValue = 0;
                WidgetStore.saveForWidget(ctx, c);
                refreshAll(ctx, WidgetTypes.COUNTER);
            }
        } else if (ACTION_COUNTDOWN_TICK.equals(action)) {
            refreshAll(ctx, WidgetTypes.COUNTDOWN);
        } else if (ACTION_DAILY_TICK.equals(action)) {
            refreshAll(ctx, WidgetTypes.QUOTE);
        } else if (Intent.ACTION_BATTERY_CHANGED.equals(action)) {
            refreshAll(ctx, WidgetTypes.BATTERY);
        } else if (Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            refreshAll(ctx, WidgetTypes.CLOCK);
            refreshAll(ctx, WidgetTypes.DATE);
            refreshAll(ctx, WidgetTypes.COUNTDOWN);
        }
    }

    // ---------- أدوات ساكنة مشتركة ----------

    static void pushOne(Context ctx, AppWidgetManager mgr, int id, WidgetConfig c) {
        int wDp = 180, hDp = 72;
        try {
            Bundle o = mgr.getAppWidgetOptions(id);
            if (o != null) {
                wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, wDp);
                hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, hDp);
            }
        } catch (Exception ignored) {
        }
        try {
            mgr.updateAppWidget(id, WidgetRenderer.build(ctx, c, wDp, hDp, false));
        } catch (Exception ignored) {
        }
    }

    /** إعادة رسم كل ودجات نوع معين فورًا. */
    public static void refreshAll(Context ctx, WidgetTypes type) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        ComponentName cn = WidgetRenderer.providerFor(type, ctx.getPackageName());
        int[] ids = mgr.getAppWidgetIds(cn);
        if (ids == null || ids.length == 0) return;
        for (int id : ids) {
            WidgetConfig c = WidgetStore.loadForWidget(ctx, type.key, id);
            pushOne(ctx, mgr, id, c);
        }
        WidgetAlarms.ensure(ctx, type, ids.length > 0);
    }
}
