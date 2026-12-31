package com.kawkap.widgets;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetHostView;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * يبني RemoteViews لكل ودجت من الإعدادات: خلفية مرسومة (لون/تدرّج/شفافية/انحناء)،
 * خطوط متعددة، نصوص، أشرطة تقدم، وأزرار عدّاد.
 */
public final class WidgetRenderer {

    public static final int FONT_COUNT = 7;
    public static final String[] FONT_NAMES = {
            "افتراضي", "خفيف", "متوسط", "مُكثّف", "رفيع", "سيريف", "أحادي المسافة"
    };

    private WidgetRenderer() {
    }

    // ---------- ألوان ----------

    public static int parseColor(String hex, int fallback) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    // ---------- الخلفية المرسومة ----------

    public static Bitmap buildBackground(Context ctx, int wDp, int hDp, WidgetConfig c) {
        int density = (int) ctx.getResources().getDisplayMetrics().density;
        int w = Math.max(dp(ctx, 40), Math.min(dp(ctx, 320), Math.max(2, wDp) * density));
        int h = Math.max(dp(ctx, 30), Math.min(dp(ctx, 320), Math.max(2, hDp) * density));
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bm);
        float radius = dp(ctx, Math.max(0, Math.min(40, c.bgRadius)));
        Path path = new Path();
        path.addRoundRect(new RectF(0, 0, w, h), radius, radius, Path.Direction.CW);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setAlpha(Math.max(0, Math.min(255, c.bgOpacity * 255 / 100)));
        if (c.bgMode == 1) {
            int a = parseColor(c.bgGradA, 0xFF087F5B);
            int b = parseColor(c.bgGradB, 0xFF12B886);
            float x0 = 0, y0 = 0, x1 = 0, y1 = h;
            switch (Math.max(0, Math.min(3, c.gradAngle))) {
                case 1:
                    x1 = w;
                    y1 = 0;
                    break;
                case 2:
                    x1 = w;
                    y1 = h;
                    break;
                case 3:
                    x0 = w;
                    y0 = h;
                    x1 = 0;
                    y1 = 0;
                    break;
                default:
                    x1 = 0;
                    y1 = h;
            }
            paint.setShader(new LinearGradient(x0, y0, x1, y1, a, b, Shader.TileMode.CLAMP));
        } else {
            paint.setColor(parseColor(c.bgColor, 0xFF087F5B));
        }
        canvas.drawPath(path, paint);
        return bm;
    }

    // ---------- بناء RemoteViews ----------

    public static RemoteViews build(Context ctx, WidgetConfig c, int wDp, int hDp, boolean forPreview) {
        WidgetTypes type = WidgetTypes.fromKey(c.type);
        String pkg = ctx.getPackageName();
        int layoutId = ctx.getResources().getIdentifier(type.layoutName(), "layout", pkg);
        RemoteViews rv = new RemoteViews(pkg, layoutId);

        // الخلفية
        try {
            rv.setImageViewBitmap(R.id.widget_bg, buildBackground(ctx, wDp, hDp, c));
        } catch (Exception ignored) {
        }

        // الحشوة والمحاذاة
        int pad = dp(ctx, Math.max(4, Math.min(24, c.contentPad)));
        rv.setViewPadding(R.id.widget_content, pad, pad, pad, pad);
        int gravity = (c.align == 1)
                ? (Gravity.START | Gravity.CENTER_VERTICAL)
                : (Gravity.CENTER | Gravity.CENTER_VERTICAL);
        rv.setInt(R.id.widget_content, "setGravity", gravity);

        int textBaseSize = 16;
        String mainText = "";
        boolean isTextClock = false;
        String clockPattern = null;
        String subPattern = null;

        switch (type) {
            case CLOCK: {
                isTextClock = true;
                clockPattern = c.use24h
                        ? (c.showSeconds ? "HH:mm:ss" : "HH:mm")
                        : (c.showSeconds ? "h:mm:ss a" : "h:mm a");
                subPattern = "EEEE, d MMMM";
                textBaseSize = 42;
                rv.setViewVisibility(R.id.clock_sub, c.showDateLine ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.clock_label, c.labelText);
                rv.setViewVisibility(R.id.clock_label,
                        c.labelText == null || c.labelText.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
                break;
            }
            case DATE: {
                isTextClock = true;
                switch (Math.max(0, Math.min(2, c.dateStyle))) {
                    case 1:
                        clockPattern = "d/M/yyyy";
                        break;
                    case 2:
                        clockPattern = "EEEE";
                        break;
                    default:
                        clockPattern = "EEEE, d MMMM yyyy";
                }
                textBaseSize = 30;
                rv.setTextViewText(R.id.date_label, c.labelText);
                rv.setViewVisibility(R.id.date_label,
                        c.labelText == null || c.labelText.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
                break;
            }
            case BATTERY: {
                int pct = BatteryReader.currentLevel(ctx);
                mainText = pct + "٪";
                textBaseSize = 30;
                rv.setViewVisibility(R.id.battery_icon, c.showBatteryIcon ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.battery_status, c.batteryLabel);
                rv.setViewVisibility(R.id.battery_bar, c.showBar ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setProgressBar(R.id.battery_bar, 100, pct, false);
                break;
            }
            case NOTE: {
                mainText = c.noteText == null || c.noteText.isEmpty() ? "…" : c.noteText;
                textBaseSize = 16;
                rv.setTextViewText(R.id.note_title, c.noteTitle);
                rv.setViewVisibility(R.id.note_title,
                        c.noteTitle == null || c.noteTitle.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
                break;
            }
            case COUNTER: {
                mainText = String.valueOf(c.counterValue);
                textBaseSize = 34;
                rv.setTextViewText(R.id.counter_label, c.counterLabel);
                rv.setViewVisibility(R.id.counter_goal, c.showGoal ? android.view.View.VISIBLE : android.view.View.GONE);
                if (c.showGoal && c.counterGoal > 0) {
                    rv.setTextViewText(R.id.counter_goal, "الهدف: " + c.counterGoal);
                    rv.setViewVisibility(R.id.counter_bar, android.view.View.VISIBLE);
                    rv.setProgressBar(R.id.counter_bar, c.counterGoal, Math.max(0, Math.min(c.counterGoal, c.counterValue)), false);
                } else {
                    rv.setViewVisibility(R.id.counter_bar, android.view.View.GONE);
                }
                break;
            }
            case COUNTDOWN: {
                rv.setTextViewText(R.id.countdown_label, c.countdownTitle);
                long diff = c.targetMillis - System.currentTimeMillis();
                if (diff > 0) {
                    long mins = diff / 60000L;
                    long days = mins / 1440L;
                    long hours = (mins % 1440L) / 60L;
                    long m = mins % 60L;
                    mainText = days > 0
                            ? (days + " يوم و" + hours + " س")
                            : (hours > 0 ? (hours + " س " + m + " د") : (m + " دقيقة"));
                    textBaseSize = 30;
                    rv.setViewVisibility(R.id.countdown_end, android.view.View.GONE);
                } else {
                    mainText = "";
                    textBaseSize = 30;
                    rv.setViewVisibility(R.id.countdown_end, android.view.View.VISIBLE);
                    rv.setTextViewText(R.id.countdown_end, c.endText);
                }
                rv.setViewVisibility(R.id.countdown_target, diff > 0 ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.countdown_target, "الهدف: " + formatDate(c.targetMillis));
                break;
            }
            case TASKS: {
                List<WidgetStore.Task> tasks = WidgetStore.tasks(ctx);
                int total = tasks.size();
                int done = 0;
                String firstOpen = null;
                for (WidgetStore.Task t : tasks) {
                    if (t.done) done++;
                    else if (firstOpen == null) firstOpen = t.text;
                }
                String next;
                if (firstOpen != null && c.showNextTask) next = firstOpen;
                else if (firstOpen != null) next = "لديك " + (total - done) + " مهام متبقية";
                else next = "أنجزت كل مهامك! 🎉";
                textBaseSize = 16;
                rv.setTextViewText(R.id.tasks_count, done + " من " + total + " منجزة");
                rv.setProgressBar(R.id.tasks_bar, Math.max(1, total), total == 0 ? 0 : done, false);
                break;
            }
            case QUOTE: {
                mainText = Quotes.dailyQuote(c.quoteSet, System.currentTimeMillis());
                textBaseSize = 15;
                rv.setViewVisibility(R.id.quote_author, c.showQuoteAuthor ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.quote_author, "— " + Quotes.SET_NAMES[Math.max(0, Math.min(2, c.quoteSet))]);
                break;
            }
        }

        applyFontStack(ctx, rv, c, mainText, textBaseSize, isTextClock, clockPattern, subPattern);

        // اللمسات التفاعلية (لا تُفعَّل في المعاينة)
        if (!forPreview) {
            ComponentName cn = providerFor(type, pkg);
            int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE;

            // لمس الودجت → فتح المحرر
            Intent open = new Intent(ctx, MainActivity.class);
            open.setAction("com.kawkap.widgets.EDIT_WIDGET");
            open.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, c.widgetId);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            android.app.PendingIntent pi = android.app.PendingIntent.getActivity(
                    ctx, 1000 + c.widgetId, open, flags);
            rv.setOnClickPendingIntent(R.id.widget_root, pi);

            if (type == WidgetTypes.COUNTER) {
                rv.setOnClickPendingIntent(R.id.counter_inc, counterIntent(ctx, c.widgetId, +1, flags));
                rv.setOnClickPendingIntent(R.id.counter_dec, counterIntent(ctx, c.widgetId, -1, flags));
                rv.setOnClickPendingIntent(R.id.counter_reset, counterIntent(ctx, c.widgetId, 0, flags));
            }
        }

        return rv;
    }

    private static android.app.PendingIntent counterIntent(Context ctx, int widgetId, int op, int flags) {
        // يجب استهداف مستقبِل العدّاد المسجّل فعليًا في الـ Manifest
        Intent i = new Intent(ctx, com.kawkap.widgets.providers.CounterWidget.class);
        i.setAction(WidgetProvider.ACTION_COUNTER);
        i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        i.putExtra("op", op);
        int req = widgetId * 4 + (op > 0 ? 1 : (op < 0 ? 2 : 3));
        return android.app.PendingIntent.getBroadcast(ctx, req, i, flags);
    }

    public static ComponentName providerFor(WidgetTypes type, String pkg) {
        String cls = pkg + ".providers." + type.name().charAt(0)
                + type.name().substring(1).toLowerCase(Locale.US) + "Widget";
        return new ComponentName(pkg, cls);
    }

    private static String formatDate(long millis) {
        if (millis <= 0) return "غير محدد";
        try {
            SimpleDateFormat f = new SimpleDateFormat("d MMMM yyyy", new Locale("ar"));
            return f.format(new Date(millis));
        } catch (Exception e) {
            return String.valueOf(millis);
        }
    }

    /** تطبيق مجموعة الخطوط: يظهر فقط TextView/TextClock رقم fontIndex ويضبط قيمه. */
    private static void applyFontStack(Context ctx, RemoteViews rv, WidgetConfig c,
                                       String text, int baseSize, boolean isTextClock,
                                       String clockPattern, String subPattern) {
        int idx = Math.max(0, Math.min(FONT_COUNT - 1, c.fontIndex));
        float size = Math.max(6, baseSize * Math.max(50, Math.min(200, c.textSizePct)) / 100f);
        int color = parseColor(c.textColor, 0xFFFFFFFF);
        int paintFlags = Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG
                | (c.bold ? Paint.FAKE_BOLD_TEXT_FLAG : 0);

        for (int i = 0; i < FONT_COUNT; i++) {
            int id = ctx.getResources().getIdentifier("font_" + i, "id", ctx.getPackageName());
            if (id == 0) continue;
            rv.setViewVisibility(id, i == idx ? android.view.View.VISIBLE : android.view.View.GONE);
            if (i != idx) continue;
            rv.setTextColor(id, color);
            rv.setInt(id, "setPaintFlags", paintFlags);
            rv.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, size);
            if (isTextClock) {
                if (clockPattern != null) {
                    rv.setCharSequence(id, "setFormat24Hour", clockPattern);
                    rv.setCharSequence(id, "setFormat12Hour", clockPattern);
                }
            } else if (text != null) {
                rv.setTextViewText(id, text);
            }
        }
        if (isTextClock && subPattern != null) {
            int subId = ctx.getResources().getIdentifier("clock_sub", "id", ctx.getPackageName());
            if (subId != 0) {
                rv.setCharSequence(subId, "setFormat24Hour", subPattern);
                rv.setCharSequence(subId, "setFormat12Hour", subPattern);
                rv.setTextColor(subId, applyAlpha(color, 0.82f));
            }
        }
    }

    private static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * factor);
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color));
    }

    // ---------- المعاينة داخل الاستوديو ----------

    public static AppWidgetHostView buildPreview(Context ctx, WidgetConfig c, int wDp, int hDp) {
        AppWidgetHostView host = new AppWidgetHostView(ctx, 0, 0);
        try {
            RemoteViews rv = build(ctx, c, wDp, hDp, true);
            host.updateAppWidget(rv);
        } catch (Exception ignored) {
        }
        return host;
    }
}
