package com.kawkap.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/** منبّهات الخلفية: نبضة العد التنازلي لكل دقيقة، ونبضة تحديث الاقتباس كل ٣ ساعات. */
public final class WidgetAlarms {

    private WidgetAlarms() {
    }

    public static void ensure(Context ctx, WidgetTypes type, boolean needed) {
        if (type == WidgetTypes.COUNTDOWN) ensureCountdown(ctx, needed);
        if (type == WidgetTypes.QUOTE) ensureDailyQuote(ctx, needed);
    }

    static void ensureCountdown(Context ctx, boolean needed) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, com.kawkap.widgets.providers.CountdownWidget.class);
        i.setAction(WidgetProvider.ACTION_COUNTDOWN_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 71, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (needed) {
            long next = SystemClock.elapsedRealtime() + 60_000L;
            am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, next, 60_000L, pi);
        } else {
            am.cancel(pi);
        }
    }

    static void ensureDailyQuote(Context ctx, boolean needed) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, com.kawkap.widgets.providers.QuoteWidget.class);
        i.setAction(WidgetProvider.ACTION_DAILY_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 72, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (needed) {
            long next = SystemClock.elapsedRealtime() + 3 * 3600_000L;
            am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, next, 3 * 3600_000L, pi);
        } else {
            am.cancel(pi);
        }
    }
}
