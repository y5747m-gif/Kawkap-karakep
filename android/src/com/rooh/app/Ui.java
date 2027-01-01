package com.rooh.app;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** أدوات الواجهة المشتركة: الألوان والخط والعناصر الجاهزة. */
final class Ui {
    static final int BURGUNDY = 0xFF5B142C;
    static final int DEEP = 0xFF3A0B1C;
    static final int BLUSH = 0xFFF8EDEE;
    static final int WHITE = 0xFFFFFFFF;
    static final int INK = 0xFF2B1A20;
    static final int MUTED = 0xFF8A6A72;
    static final int LINE = 0xFFE9D7DB;
    static final int DANGER = 0xFFA3253A;
    static final int SOFT_PILL = 0xFFF3E3E7;

    private static Typeface font;

    private Ui() {}

    static Typeface font(Context c) {
        if (font == null) {
            try {
                font = Typeface.createFromAsset(c.getAssets(), "fonts/cairo.ttf");
            } catch (RuntimeException e) {
                font = Typeface.DEFAULT;
            }
        }
        return font;
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable shape(int color, int radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    static GradientDrawable outlined(int color, int radiusPx, int stroke, int strokeColor) {
        GradientDrawable g = shape(color, radiusPx);
        g.setStroke(stroke, strokeColor);
        return g;
    }

    static Drawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, null);
    }

    static TextView text(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(font(c), bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    /** زر ممتلئ بلون البراند. */
    static TextView button(Context c, String label, int bg, int fg) {
        TextView b = text(c, label, 16, fg, true);
        b.setGravity(Gravity.CENTER);
        int p = dp(c, 14);
        b.setPadding(dp(c, 22), p, dp(c, 22), p);
        b.setBackground(ripple(shape(bg, dp(c, 28))));
        b.setClickable(true);
        return b;
    }

    /** زر نصي خفيف (للتنقل والإجراءات الثانوية). */
    static TextView linkButton(Context c, String label, int color) {
        TextView b = text(c, label, 15, color, true);
        b.setGravity(Gravity.CENTER);
        int p = dp(c, 10);
        b.setPadding(p, p, p, p);
        b.setClickable(true);
        b.setBackground(ripple(shape(0x00000000, dp(c, 12))));
        return b;
    }

    /** الشريط العلوي البرجندي: رجوع (يمين) — عنوان — إجراء (يسار). */
    static LinearLayout header(Context c, String title, String actionLabel, Runnable back, Runnable action) {
        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BURGUNDY);
        int p = dp(c, 12);
        bar.setPadding(p, dp(c, 34), p, p);

        TextView backBtn = linkButton(c, "رجوع", WHITE);
        backBtn.setOnClickListener(v -> back.run());
        bar.addView(backBtn);

        TextView t = text(c, title, 19, WHITE, true);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(t, lp);

        if (actionLabel != null && action != null) {
            TextView act = linkButton(c, actionLabel, WHITE);
            act.setOnClickListener(v -> action.run());
            bar.addView(act);
        } else {
            View spacer = new View(c);
            bar.addView(spacer, new LinearLayout.LayoutParams(dp(c, 62), 1));
        }
        return bar;
    }

    /** عمود رأسي بهوامش. */
    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 18);
        l.setPadding(p, p, p, p);
        return l;
    }

    static LinearLayout.LayoutParams matchWrap(Context c, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, topDp);
        return lp;
    }

    static EditText input(Context c, String hint, float sp, boolean multiline) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setTextSize(sp);
        e.setTextColor(INK);
        e.setHintTextColor(0xFFA8909A);
        e.setTypeface(font(c));
        e.setBackground(outlined(WHITE, dp(c, 16), dp(c, 1), LINE));
        int p = dp(c, 14);
        e.setPadding(p, p, p, p);
        if (multiline) {
            e.setGravity(Gravity.TOP | Gravity.START);
            e.setMinLines(10);
        } else {
            e.setSingleLine(true);
        }
        return e;
    }

    /** بطاقة بيضاء بظل خفيف ومحتوى قابل للنقر. */
    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        l.setBackground(outlined(WHITE, dp(c, 20), dp(c, 1), LINE));
        l.setElevation(dp(c, 2));
        return l;
    }

    static String fmtDateTime(long ms) {
        return new java.text.SimpleDateFormat("d MMMM yyyy · h:mm a", new java.util.Locale("ar")).format(new java.util.Date(ms));
    }

    static String fmtDay(long ms) {
        return new java.text.SimpleDateFormat("EEEE d MMMM yyyy", new java.util.Locale("ar")).format(new java.util.Date(ms));
    }

    static String fmtDuration(long ms) {
        long s = ms / 1000;
        return String.format(java.util.Locale.ENGLISH, "%02d:%02d", s / 60, s % 60);
    }

    static void toast(Context c, String msg) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }
}
