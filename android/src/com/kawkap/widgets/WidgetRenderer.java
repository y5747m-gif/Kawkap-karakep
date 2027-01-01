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
import android.graphics.RadialGradient;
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

    public static final int FONT_COUNT = 21;
    /** ٠ = خط النظام، ١–١١ عربية، ١٢–٢٠ إنجليزية (كلها مضمّنة داخل APK). */
    public static final String[] FONT_NAMES = {
            "النظام",
            "تجوال (عربي)", "القاهرة (عربي)", "المراعي (عربي)", "أميري (عربي)",
            "شانغا (عربي)", "المسيري (عربي)", "ريم كوفي (عربي)", "نوتو كوفي (عربي)",
            "آي بي إم (عربي)", "لاله زار (عربي)", "بلو (عربي)",
            "Poppins (EN)", "Montserrat (EN)", "Inter (EN)", "Orbitron (EN)",
            "Space Grotesk (EN)", "Bebas Neue (EN)", "Russo One (EN)",
            "Pacifico (EN)", "JetBrains Mono (EN)"
    };
    /** مفاتيح خطوط res/font — "" يعني خط النظام. */
    public static final String[] FONT_KEYS = {
            "",
            "tajawal", "cairo", "almarai", "amiri", "changa", "elmessiri",
            "reemkufi", "notokufi", "ibmplex", "lalezar", "baloo",
            "poppins", "montserrat", "inter", "orbitron", "spacegrotesk",
            "bebas", "russo", "pacifico", "jetbrains"
    };
    public static final int FONT_AR_FROM = 1, FONT_AR_TO = 11;
    public static final int FONT_EN_FROM = 12, FONT_EN_TO = 20;
    public static final String[] CLOCK_STYLES = {
            "زجاجي رقمي", "نيون متوهّج", "حلقة دائرية", "ساعتان منفصلتان", "تناظرية", "بوب آرت"
    };
    public static final String[] BATTERY_STYLES = {
            "شريط أنيق", "بطارية واقعية", "حلقة دائرية", "شرائح مقسّمة", "نصف دائرة"
    };
    public static final String[] COMIC_BADGES = {
            "BOOM!", "POW!", "WOW!", "أحسنت!", "انطلق!", "خارق!"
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

    private static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    // ---------- الخلفية الزجاجية المرسومة ----------

    /** يمزج لونًا مع الأبيض لمنح الزجاج المصنّفر ملمسًا ناعمًا غير حاد. */
    private static int soften(int color, float amount) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return Color.rgb(
                Math.round(r + (255 - r) * amount),
                Math.round(g + (255 - g) * amount),
                Math.round(b + (255 - b) * amount));
    }

    private static Path rounded(float l, float t, float r, float b, float radius) {
        Path p = new Path();
        p.addRoundRect(new RectF(l, t, r, b), radius, radius, Path.Direction.CW);
        return p;
    }

    /** يضبط شفافية لون الإضاءة بنسبة شفافية اللوح حتى لا يطغى اللمعان عند الشفافية المنخفضة. */
    private static int scaledAlpha(int argb, float factor) {
        int a = Math.max(0, Math.min(255, Math.round(Color.alpha(argb) * factor)));
        return Color.argb(a, Color.red(argb), Color.green(argb), Color.blue(argb));
    }

    /**
     * يرسم لوح زجاجيًا احترافيًا: ظل ناعم عائم، تدرّج شفاف، طبقة صنفرة،
     * لمعة ضوئية قطريّة، حافة مضيئة (Specular Rim) وخط ضوء علوي رفيع.
     * يعمل على أندرويد ٦ فأحدث دون أي مكتبات أو صلاحيات.
     */
    public static Bitmap buildBackground(Context ctx, int wDp, int hDp, WidgetConfig c) {
        int density = (int) ctx.getResources().getDisplayMetrics().density;
        int w = Math.max(dp(ctx, 40), Math.min(dp(ctx, 320), Math.max(2, wDp) * density));
        int h = Math.max(dp(ctx, 30), Math.min(dp(ctx, 320), Math.max(2, hDp) * density));
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bm);

        boolean glass = c.glass;
        // هامش شفاف صغير حول اللوح الزجاجي ليظهر الظل الناعم وكأن الودجت تطفو فوق الخلفية
        float inset = glass ? dp(ctx, 3) : 0f;
        float radius = dp(ctx, Math.max(0, Math.min(40, c.bgRadius)));
        float l = inset, t = inset, r = w - inset, b = h - inset;
        if (r <= l + 2 || b <= t + 2) {
            l = 0; t = 0; r = w; b = h;
        }
        radius = Math.min(radius, Math.min(r - l, b - t) / 2f);
        Path path = rounded(l, t, r, b, radius);
        int baseAlpha = Math.max(0, Math.min(255, c.bgOpacity * 255 / 100));

        if (glass) {
            // ١) ظل ناعم متدرّج أسفل اللوح (طبقات خفيفة بدل setShadowLayer لضمان التوافق)
            float step = dpf(ctx, 1.3f);
            float drop = dpf(ctx, 2.2f);
            for (int i = 4; i >= 1; i--) {
                float spread = step * i;
                Path sp = rounded(l - spread, t - spread + drop, r + spread, b + spread + drop,
                        radius + spread);
                Paint sh = new Paint(Paint.ANTI_ALIAS_FLAG);
                sh.setColor(Color.argb(9 * (5 - i), 0, 0, 0));
                canvas.drawPath(sp, sh);
            }
        }

        // ٢) التعبئة الأساسية: لون واحد أو تدرّج بزاوية مختارة
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setAlpha(baseAlpha);
        if (c.bgMode == 1) {
            int a = parseColor(c.bgGradA, 0xFF087F5B);
            int b2 = parseColor(c.bgGradB, 0xFF12B886);
            if (glass) {
                a = soften(a, 0.12f);
                b2 = soften(b2, 0.12f);
            }
            float x0 = l, y0 = t, x1 = l, y1 = b;
            switch (Math.max(0, Math.min(3, c.gradAngle))) {
                case 1:
                    x1 = r;
                    y1 = t;
                    break;
                case 2:
                    x1 = r;
                    y1 = b;
                    break;
                case 3:
                    x0 = r;
                    y0 = b;
                    x1 = l;
                    y1 = t;
                    break;
                default:
                    x1 = l;
                    y1 = b;
            }
            fill.setShader(new LinearGradient(x0, y0, x1, y1, a, b2, Shader.TileMode.CLAMP));
        } else {
            int solid = parseColor(c.bgColor, 0xFF087F5B);
            fill.setColor(glass ? soften(solid, 0.10f) : solid);
        }
        canvas.drawPath(path, fill);

        if (glass) {
            float strength = baseAlpha / 255f;
            float glowStrength = 0.35f + 0.65f * strength;

            // ٣) طبقة الصنفرة (Frost Veil) تخفّف التشبّع وتمنح ملمس الزجاج المبلّل
            Paint frost = new Paint(Paint.ANTI_ALIAS_FLAG);
            frost.setColor(Color.argb(Math.round(15 * strength), 255, 255, 255));
            canvas.drawPath(path, frost);

            // ٤) لمعة ضوئية قطريّة من أعلى اليسار إلى أسفل اليمين
            Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
            sheen.setShader(new LinearGradient(l, t, r, b,
                    new int[]{scaledAlpha(0x38FFFFFF, strength), scaledAlpha(0x0CFFFFFF, strength),
                            0x00000000, scaledAlpha(0x10000000, strength)},
                    new float[]{0f, 0.30f, 0.58f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(path, sheen);

            // ٥) توهّج ناعم عند الحافة العلوية يوحي بانعكاس الضوء
            float glowRadius = Math.max(r - l, b - t) * 0.85f;
            Paint bloom = new Paint(Paint.ANTI_ALIAS_FLAG);
            bloom.setShader(new RadialGradient(l + (r - l) * 0.22f, t, glowRadius,
                    scaledAlpha(0x26FFFFFF, strength), 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawPath(path, bloom);

            // ٦) الإطار المضيء (Specular Rim) بسمك ١.٢dp يتلاشى تدريجيًا
            float rim = dpf(ctx, 1.3f);
            Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(rim);
            rimPaint.setShader(new LinearGradient(l, t, r, b,
                    new int[]{scaledAlpha(0xB0FFFFFF, glowStrength),
                            scaledAlpha(0x40FFFFFF, glowStrength),
                            scaledAlpha(0x18FFFFFF, glowStrength)},
                    new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(path, rimPaint);

            // ٧) خط ضوء رفيع جدًا على الحافة العلوية لعمق إضافي
            Paint topGlint = new Paint(Paint.ANTI_ALIAS_FLAG);
            topGlint.setStrokeCap(Paint.Cap.ROUND);
            topGlint.setStrokeWidth(dpf(ctx, 1f));
            topGlint.setColor(scaledAlpha(0x66FFFFFF, glowStrength));
            float glintL = l + radius * 0.75f;
            float glintR = r - radius * 0.75f;
            if (glintR > glintL) {
                canvas.drawLine(glintL, t + rim * 0.5f, glintR, t + rim * 0.5f, topGlint);
            }
        }
        return bm;
    }

    // ---------- بناء RemoteViews ----------

    public static RemoteViews build(Context ctx, WidgetConfig c, int wDp, int hDp, boolean forPreview) {
        WidgetTypes type = WidgetTypes.fromKey(c.type);
        String pkg = ctx.getPackageName();
        int layoutId = ctx.getResources().getIdentifier(type.layoutName(), "layout", pkg);
        RemoteViews rv = new RemoteViews(pkg, layoutId);

        // الخلفية + رسومات الأشكال المتقدمة
        try {
            rv.setImageViewBitmap(R.id.widget_bg, buildBackground(ctx, wDp, hDp, c));
            Bitmap art = null;
            if (type == WidgetTypes.CLOCK) art = WidgetArt.clock(ctx, wDp, hDp, c);
            else if (type == WidgetTypes.BATTERY) art = WidgetArt.battery(ctx, wDp, hDp, c,
                    BatteryReader.currentLevel(ctx));
            else if (type == WidgetTypes.COMIC) art = WidgetArt.comic(ctx, wDp, hDp, c);
            int artId = ctx.getResources().getIdentifier("widget_art", "id", pkg);
            if (artId != 0) {
                if (art != null) {
                    rv.setViewVisibility(artId, android.view.View.VISIBLE);
                    rv.setImageViewBitmap(artId, art);
                } else {
                    rv.setViewVisibility(artId, android.view.View.GONE);
                }
            }
        } catch (Exception ignored) {
        }

        // الحشوة والمحاذاة (مع مراعاة هامش اللوح الزجاجي وإطاره المضيء)
        int pad = dp(ctx, Math.max(4, Math.min(24, c.contentPad)))
                + (c.glass ? dp(ctx, 5) : 0);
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
        int fontOverride = -1; // -1 = استخدام fontIndex، قيمة أخرى = إخفاء كومة النص الرئيسية

        switch (type) {
            case CLOCK: {
                int style = Math.max(0, Math.min(5, c.clockStyle));
                isTextClock = true;
                clockPattern = c.use24h
                        ? (c.showSeconds ? "HH:mm:ss" : "HH:mm")
                        : (c.showSeconds ? "h:mm:ss a" : "h:mm a");
                subPattern = "EEEE, d MMMM";
                textBaseSize = 42;
                if (style == 1) textBaseSize = 44;      // نيون
                if (style == 2) textBaseSize = 28;      // حلقة دائرية
                if (style == 5) textBaseSize = 38;      // بوب آرت
                rv.setViewVisibility(R.id.clock_split,
                        style == 3 ? android.view.View.VISIBLE : android.view.View.GONE);
                boolean showSub = c.showDateLine && style != 4;
                rv.setViewVisibility(R.id.clock_sub,
                        showSub ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.clock_label, style == 4 ? "" : c.labelText);
                rv.setViewVisibility(R.id.clock_label,
                        (style == 4 || c.labelText == null || c.labelText.isEmpty())
                                ? android.view.View.GONE : android.view.View.VISIBLE);
                if (style == 3 || style == 4) fontOverride = -2; // إخفاء الكومة الرئيسية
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
                int style = Math.max(0, Math.min(4, c.batteryStyle));
                mainText = pct + "٪";
                textBaseSize = style == 3 ? 26 : 30;
                boolean artDrawsNumber = (style == 1 || style == 2 || style == 4);
                if (artDrawsNumber) fontOverride = -2;
                rv.setViewVisibility(R.id.battery_icon,
                        (style == 0 && c.showBatteryIcon) ? android.view.View.VISIBLE : android.view.View.GONE);
                rv.setTextViewText(R.id.battery_status, c.batteryLabel);
                rv.setViewVisibility(R.id.battery_bar,
                        (style == 0 && c.showBar) ? android.view.View.VISIBLE : android.view.View.GONE);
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
                mainText = next;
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
            case COMIC: {
                mainText = c.comicText == null || c.comicText.isEmpty()
                        ? "أنت البطل اليوم! 🦸" : c.comicText;
                textBaseSize = 20;
                int badgeIdx = Math.max(0, Math.min(COMIC_BADGES.length - 1, c.comicBadge));
                rv.setTextViewText(R.id.comic_badge, COMIC_BADGES[badgeIdx]);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    rv.setString(R.id.comic_badge, "setFontKey", "russo");
                }
                rv.setTextColor(R.id.comic_badge, 0xFF1B1200);
                rv.setTextViewText(R.id.comic_caption, "كومكس كوكب");
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    rv.setString(R.id.comic_caption, "setFontKey",
                            c.fontIndex > 0 ? FONT_KEYS[Math.min(FONT_COUNT - 1, c.fontIndex)] : "tajawal");
                }
                rv.setTextColor(R.id.comic_caption, 0xCCFFFFFF);
                break;
            }
        }

        applyFontStack(ctx, rv, c, mainText, textBaseSize, isTextClock, clockPattern, subPattern, fontOverride, "font");
        if (type == WidgetTypes.CLOCK && c.clockStyle == 3) {
            // الساعتان المنفصلتان: تطبيق الخط المختار على HH و mm
            applyFontStack(ctx, rv, c, "", 46, true, c.use24h ? "HH" : "hh", null, -1, "hh");
            applyFontStack(ctx, rv, c, "", 46, true, "mm", null, -1, "mm");
        }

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
        applyFontStack(ctx, rv, c, text, baseSize, isTextClock, clockPattern, subPattern, -1, "font");
    }

    /**
     * idxOverride: -1 يستخدم fontIndex، -2 يخفي كل عناصر الكومة (تغير الرسم بالكانفاس)،
     * وأي قيمة >= 0 تفرض خطًا محددًا.
     */
    private static void applyFontStack(Context ctx, RemoteViews rv, WidgetConfig c,
                                       String text, int baseSize, boolean isTextClock,
                                       String clockPattern, String subPattern,
                                       int idxOverride, String prefix) {
        int idx = idxOverride == -2 ? -1
                : (idxOverride >= 0 ? Math.min(FONT_COUNT - 1, idxOverride)
                : Math.max(0, Math.min(FONT_COUNT - 1, c.fontIndex)));
        float size = Math.max(6, baseSize * Math.max(50, Math.min(200, c.textSizePct)) / 100f);
        int color = parseColor(c.textColor, 0xFFFFFFFF);
        int paintFlags = Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG
                | (c.bold ? Paint.FAKE_BOLD_TEXT_FLAG : 0);

        for (int i = 0; i < FONT_COUNT; i++) {
            int id = ctx.getResources().getIdentifier(prefix + "_" + i, "id", ctx.getPackageName());
            if (id == 0) continue;
            rv.setViewVisibility(id, i == idx ? android.view.View.VISIBLE : android.view.View.GONE);
            if (i != idx) continue;
            rv.setTextColor(id, color);
            // الخط المضمّن يُضبط وقت التشغيل عبر FontTextView/FontTextClock (أندرويد ٨+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                rv.setString(id, "setFontKey", FONT_KEYS[Math.max(0, Math.min(FONT_COUNT - 1, i))]);
            }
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
        if ("font".equals(prefix) && isTextClock && subPattern != null) {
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
