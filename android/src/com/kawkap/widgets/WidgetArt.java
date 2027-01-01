package com.kawkap.widgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.TypedValue;

import java.util.Calendar;

/**
 * محرك رسومات الأشكال المتقدمة للودجت: أشكال الساعة الخرافية، أشكال البطارية
 * الاحترافية، ولوحة الكومكس. يرسم كل شيء على Bitmap ليُعرض عبر RemoteViews
 * على أندرويد ٦ فأحدث دون مكتبات أو صلاحيات.
 */
public final class WidgetArt {

    private WidgetArt() {
    }

    /** كثافة الشاشة الحالية — تُضبط في بداية كل رسم. */
    private static float DENSITY = 1f;

    private static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                ctx.getResources().getDisplayMetrics());
    }

    private static float dp(float dp) {
        return dp * DENSITY;
    }

    static int[] canvasSize(Context ctx, int wDp, int hDp) {
        int density = (int) ctx.getResources().getDisplayMetrics().density;
        int w = Math.max(Math.round(dpf(ctx, 40)), Math.min(Math.round(dpf(ctx, 320)), Math.max(2, wDp) * density));
        int h = Math.max(Math.round(dpf(ctx, 30)), Math.min(Math.round(dpf(ctx, 320)), Math.max(2, hDp) * density));
        return new int[]{w, h};
    }

    private static Path round(float l, float t, float r, float b, float rad) {
        Path p = new Path();
        p.addRoundRect(new RectF(l, t, r, b), rad, rad, Path.Direction.CW);
        return p;
    }

    private static Paint paint(int color, float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        if (width > 0) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        return p;
    }

    private static int accent(WidgetConfig c) {
        return WidgetRenderer.parseColor(c.bgGradB, 0xFF12B886);
    }

    private static int baseColor(WidgetConfig c) {
        return c.bgMode == 1
                ? WidgetRenderer.parseColor(c.bgGradA, 0xFF087F5B)
                : WidgetRenderer.parseColor(c.bgColor, 0xFF087F5B);
    }

    // ================== أشكال الساعة ==================

    public static Bitmap clock(Context ctx, int wDp, int hDp, WidgetConfig c) {
        int style = Math.max(0, Math.min(5, c.clockStyle));
        if (style == 0) return null;
        DENSITY = ctx.getResources().getDisplayMetrics().density;
        int[] sz = canvasSize(ctx, wDp, hDp);
        int w = sz[0], h = sz[1];
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        float pad = c.glass ? dpf(ctx, 7) : dpf(ctx, 4);
        int accent = accent(c);
        int bright = Color.argb(255,
                Math.min(255, Color.red(accent) + 60),
                Math.min(255, Color.green(accent) + 60),
                Math.min(255, Color.blue(accent) + 60));

        switch (style) {
            case 1: // نيون متوهّج
                neonClock(cv, w, h, pad, accent, bright, c.textColor);
                break;
            case 2: // حلقة دائرية مضيئة
                ringClock(cv, w, h, pad, accent, bright);
                break;
            case 3: // ساعتان منفصلتان
                splitClock(cv, w, h, pad, accent, bright);
                break;
            case 4: // ساعة تناظرية متكاملة
                analogClock(cv, w, h, pad, accent, bright, c.textColor);
                break;
            case 5: // ساعة بوب آرت / كومكس
                comicClock(cv, w, h, pad);
                break;
        }
        return bm;
    }

    private static void neonClock(Canvas cv, int w, int h, float pad, int accent, int bright, String textColor) {
        float cx = w / 2f, cy = h / 2f;
        float r = Math.max(w, h) * 0.62f;
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setShader(new RadialGradient(cx, cy - h * 0.06f, r,
                Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.argb(0, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Shader.TileMode.CLAMP));
        cv.drawRect(pad, pad, w - pad, h - pad, glow);

        float lineY = h * 0.76f;
        float l = w * 0.24f, rr = w * 0.76f;
        Paint soft = paint(Color.argb(90, Color.red(bright), Color.green(bright), Color.blue(bright)), dp(6));
        cv.drawLine(l, lineY, rr, lineY, soft);
        Paint core = paint(Color.argb(235, 255, 255, 255), dp(2));
        cv.drawLine(l + dp(6), lineY, rr - dp(6), lineY, core);
        float dotR = dp(2.6f);
        cv.drawCircle(l, lineY, dotR, core);
        cv.drawCircle(rr, lineY, dotR, core);
    }

    private static void ringClock(Canvas cv, int w, int h, float pad, int accent, int bright) {
        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) / 2f - pad - dp(4);
        if (R < dp(16)) return;
        Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        disc.setShader(new RadialGradient(cx, cy, R,
                Color.argb(45, 255, 255, 255), Color.argb(0, 0, 0, 0), Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy, R * 0.88f, disc);

        Paint track = paint(Color.argb(55, 255, 255, 255), dp(5));
        cv.drawCircle(cx, cy, R, track);
        Paint inner = paint(Color.argb(40, 255, 255, 255), dp(1));
        cv.drawCircle(cx, cy, R * 0.82f, inner);

        // علامات الدقائق حول الحلقة
        for (int i = 0; i < 60; i++) {
            double a = Math.toRadians(i * 6 - 90);
            boolean major = (i % 5 == 0);
            float r0 = R - dp(major ? 10 : 6);
            float r1 = R - dp(2);
            cv.drawLine((float) (cx + Math.cos(a) * r0), (float) (cy + Math.sin(a) * r0),
                    (float) (cx + Math.cos(a) * r1), (float) (cy + Math.sin(a) * r1),
                    paint(major ? Color.argb(210, 255, 255, 255) : Color.argb(90, 255, 255, 255),
                            dp(major ? 1.8f : 1f)));
        }

        Calendar now = Calendar.getInstance();
        float sec = now.get(Calendar.SECOND) + now.get(Calendar.MILLISECOND) / 1000f;
        RectF arc = new RectF(cx - R, cy - R, cx + R, cy + R);
        Paint progress = paint(Color.argb(235, Color.red(bright), Color.green(bright), Color.blue(bright)), dp(5));
        cv.drawArc(arc, -90, sec * 6f, false, progress);
        cv.drawCircle((float) (cx + Math.cos(Math.toRadians(sec * 6 - 90)) * R),
                (float) (cy + Math.sin(Math.toRadians(sec * 6 - 90)) * R),
                dp(3.6f), paint(0xFFFFFFFF, 0));
    }

    private static void splitClock(Canvas cv, int w, int h, float pad, int accent, int bright) {
        float gap = dp(14);
        float panelW = (w - pad * 2 - gap) / 2f;
        float panelH = h - pad * 2;
        float rad = Math.min(dp(18), Math.min(panelW, panelH) / 3f);
        for (int i = 0; i < 2; i++) {
            float l = pad + i * (panelW + gap);
            float r = l + panelW;
            Path path = round(l, pad, r, h - pad, rad);
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(Color.argb(38, 255, 255, 255));
            cv.drawPath(path, fill);
            Paint rim = paint(Color.argb(140, 255, 255, 255), dp(1.2f));
            cv.drawPath(path, rim);
            cv.drawLine(l + rad, pad + dp(1), r - rad, pad + dp(1),
                    paint(Color.argb(170, 255, 255, 255), dp(1)));
        }
        float cx = w / 2f, cy = h / 2f;
        float dot = dp(3.5f);
        Paint p = paint(Color.argb(240, Color.red(bright), Color.green(bright), Color.blue(bright)), 0);
        cv.drawCircle(cx, cy - dp(11), dot, p);
        cv.drawCircle(cx, cy + dp(11), dot, p);
    }

    private static void analogClock(Canvas cv, int w, int h, float pad, int accent, int bright, String textColor) {
        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) / 2f - pad - dp(2);
        if (R < dp(20)) return;

        // قرص داخلي داكن شبه شفاف + إطار معدني مضيء
        Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
        face.setShader(new RadialGradient(cx, cy - R * 0.2f, R,
                Color.argb(90, 20, 24, 34), Color.argb(155, 8, 12, 20), Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy, R, face);
        cv.drawCircle(cx, cy, R, paint(Color.argb(190, 255, 255, 255), dp(1.6f)));
        cv.drawCircle(cx, cy, R - dp(4), paint(Color.argb(60, 255, 255, 255), dp(1)));

        // ٦٠ علامة دقيقة + ١٢ علامة ساعة
        for (int i = 0; i < 60; i++) {
            double a = Math.toRadians(i * 6 - 90);
            boolean major = (i % 5 == 0);
            float r0 = R - dp(major ? 13 : 7);
            float r1 = R - dp(5);
            cv.drawLine((float) (cx + Math.cos(a) * r0), (float) (cy + Math.sin(a) * r0),
                    (float) (cx + Math.cos(a) * r1), (float) (cy + Math.sin(a) * r1),
                    paint(major ? 0xEEFFFFFF : 0x70FFFFFF, dp(major ? 2.2f : 1f)));
        }

        // أرقام الساعات ١٢ / ٣ / ٦ / ٩
        Paint num = new Paint(Paint.ANTI_ALIAS_FLAG);
        num.setColor(0xDDFFFFFF);
        num.setTextAlign(Paint.Align.CENTER);
        num.setTextSize(dp(11));
        num.setTypeface(Typeface.DEFAULT_BOLD);
        String[] labels = {"١٢", "٣", "٦", "٩"};
        double[] ang = {Math.toRadians(-90), 0, Math.toRadians(90), Math.toRadians(180)};
        float nr = R - dp(23);
        for (int i = 0; i < 4; i++) {
            cv.drawText(labels[i], (float) (cx + Math.cos(ang[i]) * nr),
                    (float) (cy + Math.sin(ang[i]) * nr + dp(4)), num);
        }

        Calendar now = Calendar.getInstance();
        float sec = now.get(Calendar.SECOND) + now.get(Calendar.MILLISECOND) / 1000f;
        float min = now.get(Calendar.MINUTE) + sec / 60f;
        float hour = (now.get(Calendar.HOUR) + min / 60f) * 30f - 90f;

        drawHand(cv, cx, cy, R * 0.52f, hour, dp(5), 0xFFFFFFFF);
        drawHand(cv, cx, cy, R * 0.74f, (float) Math.toRadians(min * 6 - 90), dp(3.5f), 0xFFE8F5F1);
        drawHand(cv, cx, cy, R * 0.82f, (float) Math.toRadians(sec * 6 - 90), dp(1.6f),
                Color.argb(255, Color.red(bright), Color.green(bright), Color.blue(bright)));

        cv.drawCircle(cx, cy, dp(4.5f), paint(0xFFFFFFFF, 0));
        cv.drawCircle(cx, cy, dp(2f), paint(accent, 0));
    }

    private static void drawHand(Canvas cv, float cx, float cy, float len, double angleRad,
                                 float width, int color) {
        float x1 = (float) (cx - Math.cos(angleRad) * dp(6));
        float y1 = (float) (cy - Math.sin(angleRad) * dp(6));
        float x2 = (float) (cx + Math.cos(angleRad) * len);
        float y2 = (float) (cy + Math.sin(angleRad) * len);
        cv.drawLine(x1, y1, x2, y2, paint(color, width));
    }

    private static void comicClock(Canvas cv, int w, int h, float pad) {
        float cx = w / 2f, cy = h / 2f;
        float outer = Math.min(w, h) * 0.46f;
        float inner = outer * 0.78f;
        Path star = starPath(cx, cy, outer, inner, 14, -Math.PI / 2);
        cv.drawPath(star, paint(0xFF1B1200, dp(5)));
        cv.drawPath(star, paint(0xFFFFD83D, 0));
        halftone(cv, pad, pad, w - pad, h - pad, dp(10), 0x22000000);
    }

    // ================== أشكال البطارية ==================

    public static Bitmap battery(Context ctx, int wDp, int hDp, WidgetConfig c, int pct) {
        int style = Math.max(0, Math.min(4, c.batteryStyle));
        if (style == 0) return null;
        DENSITY = ctx.getResources().getDisplayMetrics().density;
        int[] sz = canvasSize(ctx, wDp, hDp);
        int w = sz[0], h = sz[1];
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        float pad = c.glass ? dpf(ctx, 7) : dpf(ctx, 4);
        int accent = accent(c);
        int levelColor = pct > 60 ? 0xFF34D399 : (pct > 25 ? 0xFFFBBF24 : 0xFFF87171);
        int bright = Color.argb(255,
                Math.min(255, Color.red(accent) + 60),
                Math.min(255, Color.green(accent) + 60),
                Math.min(255, Color.blue(accent) + 60));

        switch (style) {
            case 1: // بطارية واقعية مقسّمة
                realisticBattery(cv, w, h, pad, pct, levelColor, c.textColor);
                break;
            case 2: // حلقة دائرية
                ringBattery(cv, w, h, pad, pct, bright);
                break;
            case 3: // شرائح مقسّمة
                segmentsBattery(cv, w, h, pad, pct, bright);
                break;
            case 4: // نصف دائرة / عدّاد سرعة
                gaugeBattery(cv, w, h, pad, pct, bright);
                break;
        }
        return bm;
    }

    private static void realisticBattery(Canvas cv, int w, int h, float pad, int pct,
                                         int levelColor, String textColor) {
        float bw = Math.min(w - pad * 2 - dp(12), dp(150));
        float bh = Math.min(h * 0.44f, dp(46));
        float l = (w - bw) / 2f - dp(5);
        float t = h * 0.22f;
        float r = l + bw, b = t + bh;
        float rad = dp(9);
        float capW = dp(6);

        // غطاء البطارية
        Path cap = round(r + dp(1), t + bh * 0.30f, r + capW + dp(2), t + bh * 0.70f, dp(2));
        Paint outline = paint(Color.argb(215, 255, 255, 255), dp(2.2f));
        cv.drawPath(cap, outline);

        Path body = round(l, t, r, b, rad);
        cv.drawPath(body, paint(Color.argb(40, 255, 255, 255), 0));
        cv.drawPath(body, outline);
        cv.drawLine(l + rad, t + dp(1), r - rad, t + dp(1),
                paint(Color.argb(150, 255, 255, 255), dp(1)));

        // ١٠ خلايا داخلية
        float inL = l + dp(6), inR = r - dp(6);
        float inT = t + dp(6), inB = b - dp(6);
        int cells = 10;
        float gap = dp(2.5f);
        float cw = (inR - inL - gap * (cells - 1)) / cells;
        int filled = (int) Math.round(pct / 100f * cells);
        for (int i = 0; i < cells; i++) {
            float cl = inL + i * (cw + gap);
            Path cell = round(cl, inT, cl + cw, inB, dp(2.5f));
            if (i < filled) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setShader(new LinearGradient(cl, inT, cl, inB,
                        Color.argb(230, Color.red(levelColor), Color.green(levelColor), Color.blue(levelColor)),
                        levelColor, Shader.TileMode.CLAMP));
                cv.drawPath(cell, p);
            } else {
                cv.drawPath(cell, paint(Color.argb(50, 255, 255, 255), 0));
            }
        }
        // النسبة داخل جسم البطارية + مؤشر اللون أسفلها
        drawCenteredText(cv, pct + "٪", (l + r) / 2f, (t + b) / 2f + dp(5),
                dp(19), 0xFFFFFFFF, Typeface.DEFAULT_BOLD);
        cv.drawCircle(w / 2f, b + dp(6), dp(2.4f), paint(levelColor, 0));
    }

    private static void ringBattery(Canvas cv, int w, int h, float pad, int pct, int bright) {
        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) / 2f - pad - dp(3);
        if (R < dp(16)) return;
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setShader(new RadialGradient(cx, cy, R,
                Color.argb(50, Color.red(bright), Color.green(bright), Color.blue(bright)),
                Color.argb(0, 0, 0, 0), Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy, R, glow);
        RectF arc = new RectF(cx - R, cy - R, cx + R, cy + R);
        cv.drawArc(arc, 0, 360, false, paint(Color.argb(55, 255, 255, 255), dp(7)));
        cv.drawArc(arc, -90, Math.max(2, pct * 3.6f), false,
                paint(Color.argb(240, Color.red(bright), Color.green(bright), Color.blue(bright)), dp(7)));
        cv.drawCircle(cx, cy, R - dp(8), paint(Color.argb(45, 255, 255, 255), dp(1)));
        drawCenteredText(cv, pct + "٪", cx, cy + dp(7), dp(22), 0xFFFFFFFF, Typeface.DEFAULT_BOLD);
    }

    private static void segmentsBattery(Canvas cv, int w, int h, float pad, int pct, int bright) {
        int n = 10;
        float gap = dp(4);
        float totalW = w - pad * 2;
        float segW = (totalW - gap * (n - 1)) / n;
        float segH = Math.min(dp(12), h * 0.16f);
        float top = h - pad - segH - dp(2);
        int filled = (int) Math.round(pct / 100f * n);
        for (int i = 0; i < n; i++) {
            float l = pad + i * (segW + gap);
            Path seg = round(l, top, l + segW, top + segH, dp(3));
            if (i < filled) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setShader(new LinearGradient(l, top, l + segW, top + segH,
                        0xE6FFFFFF, Color.argb(230, Color.red(bright), Color.green(bright), Color.blue(bright)),
                        Shader.TileMode.CLAMP));
                cv.drawPath(seg, p);
            } else {
                cv.drawPath(seg, paint(Color.argb(60, 255, 255, 255), 0));
                cv.drawPath(seg, paint(Color.argb(90, 255, 255, 255), dp(0.7f)));
            }
        }
    }

    private static void gaugeBattery(Canvas cv, int w, int h, float pad, int pct, int bright) {
        float cx = w / 2f;
        float cy = h * 0.78f;
        float R = Math.min(w * 0.42f, h * 0.68f) - pad * 0.5f;
        if (R < dp(16)) return;
        RectF arc = new RectF(cx - R, cy - R, cx + R, cy + R);
        cv.drawArc(arc, 180, 180, false, paint(Color.argb(55, 255, 255, 255), dp(8)));
        cv.drawArc(arc, 180, Math.max(2, pct * 1.8f), false,
                paint(Color.argb(235, Color.red(bright), Color.green(bright), Color.blue(bright)), dp(8)));
        // إبرة المؤشر
        double a = Math.toRadians(180 + pct * 1.8f);
        cv.drawLine(cx, cy, (float) (cx + Math.cos(a) * (R - dp(6))),
                (float) (cy + Math.sin(a) * (R - dp(6))), paint(0xFFFFFFFF, dp(2.2f)));
        cv.drawCircle(cx, cy, dp(4), paint(0xFFFFFFFF, 0));
        drawCenteredText(cv, pct + "٪", cx, cy - dp(10), dp(20), 0xFFFFFFFF, Typeface.DEFAULT_BOLD);
    }

    private static void drawCenteredText(Canvas cv, String text, float cx, float cy,
                                         float size, int color, Typeface tf) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(tf);
        cv.drawText(text, cx, cy, p);
    }

    // ================== لوحة الكومكس ==================

    public static Bitmap comic(Context ctx, int wDp, int hDp, WidgetConfig c) {
        DENSITY = ctx.getResources().getDisplayMetrics().density;
        int[] sz = canvasSize(ctx, wDp, hDp);
        int w = sz[0], h = sz[1];
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        float pad = dpf(ctx, 5);

        // إطار حبر أسود سميك + نقاط هالفتون
        Path frame = round(pad, pad, w - pad, h - pad, dpf(ctx, 18));
        cv.drawPath(frame, paint(0xFF16100A, dpf(ctx, 3.5f)));
        halftone(cv, pad + dpf(ctx, 4), pad + dpf(ctx, 4), w - pad - dpf(ctx, 4), h - pad - dpf(ctx, 4),
                dpf(ctx, 11), 0x26000000);

        // انفجار نجمة خلف الشارة في الأعلى
        float badgeY = h * 0.22f;
        float outer = Math.min(w * 0.20f, dpf(ctx, 40));
        Path burst = starPath(w / 2f, badgeY, outer, outer * 0.74f, 10, -Math.PI / 2);
        cv.drawPath(burst, paint(0xFF16100A, dpf(ctx, 2.5f)));
        cv.drawPath(burst, paint(0xFFFFD83D, 0));

        // فقاعة حوار خلف النص + ذيل
        float bTop = h * 0.36f, bBot = h * 0.80f;
        float bL = w * 0.09f, bR = w * 0.91f;
        Path bubble = round(bL, bTop, bR, bBot, dpf(ctx, 14));
        cv.drawPath(bubble, paint(0x9916100A, 0));
        cv.drawPath(bubble, paint(0xFF16100A, dpf(ctx, 2.5f)));
        cv.drawLine(bL + dpf(ctx, 10), bTop + dpf(ctx, 2), bR - dpf(ctx, 10), bTop + dpf(ctx, 2),
                paint(0x88FFFFFF, dpf(ctx, 1.2f)));
        // ذيل الفقاعة
        Path tail = new Path();
        tail.moveTo(bL + dpf(ctx, 26), bBot - dpf(ctx, 2));
        tail.lineTo(bL + dpf(ctx, 12), bBot + dpf(ctx, 13));
        tail.lineTo(bL + dpf(ctx, 44), bBot - dpf(ctx, 2));
        tail.close();
        cv.drawPath(tail, paint(0x9916100A, 0));
        cv.drawPath(tail, paint(0xFF16100A, dpf(ctx, 2.5f)));

        // ومضات برق على الجانبين
        bolt(cv, bL + dpf(ctx, 10), bTop + dpf(ctx, 12), 0.7f);
        bolt(cv, bR - dpf(ctx, 10), bTop + dpf(ctx, 12), -0.7f);
        return bm;
    }

    private static void halftone(Canvas cv, float l, float t, float r, float b, float step, int color) {
        Paint p = paint(color, 0);
        float rad = Math.max(1f, step * 0.13f);
        int row = 0;
        for (float y = t + step / 2; y < b; y += step) {
            float offset = (row % 2 == 0) ? 0 : step / 2;
            for (float x = l + step / 2 + offset; x < r; x += step) {
                cv.drawCircle(x, y, rad, p);
            }
            row++;
        }
    }

    private static Path starPath(float cx, float cy, float outer, float inner, int points, double start) {
        Path p = new Path();
        for (int i = 0; i < points * 2; i++) {
            double a = start + i * Math.PI / points;
            float rad = (i % 2 == 0) ? outer : inner;
            float x = (float) (cx + Math.cos(a) * rad);
            float y = (float) (cy + Math.sin(a) * rad);
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
        return p;
    }

    private static void bolt(Canvas cv, float x, float y, float dir) {
        Path p = new Path();
        p.moveTo(x, y);
        p.lineTo(x + dir * dp(12), y + dp(9));
        p.lineTo(x + dir * dp(4), y + dp(9));
        p.lineTo(x + dir * dp(14), y + dp(22));
        p.lineTo(x - dir * dp(2), y + dp(12));
        p.lineTo(x + dir * dp(5), y + dp(12));
        p.close();
        cv.drawPath(p, paint(0xFF16100A, dp(1.5f)));
        cv.drawPath(p, paint(0xFFFFE066, 0));
    }
}
