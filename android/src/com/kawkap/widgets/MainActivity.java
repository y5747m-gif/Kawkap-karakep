package com.kawkap.widgets;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;

/**
 * استوديو الودجت: اختيار النوع، التخصيص الكامل، المعاينة الحية،
 * إضافة الودجت للشاشة الرئيسية، إدارة الودجت المثبتة، والمهام والنسخ الاحتياطي.
 */
public class MainActivity extends Activity {

    /** واجهات استرجاعية بسيطة (بديل java.util.function المتاح من API 24 فقط). */
    private interface CbInt {
        void accept(int v);
    }

    private interface CbBool {
        void accept(boolean v);
    }

    private interface CbStr {
        void accept(String v);
    }

    private static final String ACTION_EDIT_WIDGET = "com.kawkap.widgets.EDIT_WIDGET";
    private static final int REQ_EXPORT = 11;
    private static final int REQ_IMPORT = 12;

    private static final String[] PALETTE = {
            "#FFFFFF", "#E6F4EF", "#FFD166", "#FF8787", "#F7B267", "#F4845F", "#E4572E",
            "#B843D6", "#7A1FA2", "#4267B2", "#1B74C4", "#19A7CE", "#12B886", "#087F5B",
            "#0A6E5C", "#3F2E3E", "#6B4F6B", "#8E2D2D", "#D64B3F", "#1F2937", "#0B2447", "#000000"
    };

    private WidgetTypes currentType = WidgetTypes.CLOCK;
    private WidgetConfig cfg;
    private boolean widgetMode = false;
    private int editWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private FrameLayout previewWrap;
    private LinearLayout editorSections;
    private boolean dark = false;

    // ألوان الواجهة الحالية
    private int cBg, cCard, cText, cSub, cOutline, cBrand;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyTheme();
        super.onCreate(savedInstanceState);

        resolveIntentMode();
        if (widgetMode && editWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            openEditor(currentType, editWidgetId);
        } else {
            showHome();
        }
    }

    private void applyTheme() {
        int mode = WidgetStore.themeMode(this);
        dark = (mode == 2)
                || (mode == 0 && (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES);
        setTheme(dark ? R.style.KawkapThemeDark : R.style.KawkapThemeLight);
        cBg = dark ? Color.parseColor("#0B1512") : Color.parseColor("#F7FAF9");
        cCard = dark ? Color.parseColor("#12241E") : Color.WHITE;
        cText = dark ? Color.parseColor("#E6F4EF") : Color.parseColor("#12211C");
        cSub = dark ? Color.parseColor("#9FBAB1") : Color.parseColor("#5A6B65");
        cOutline = dark ? Color.parseColor("#1E3A31") : Color.parseColor("#E2ECE8");
        cBrand = Color.parseColor("#087F5B");
    }

    private void resolveIntentMode() {
        Intent i = getIntent();
        if (i == null) return;
        int id = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID
                && ACTION_EDIT_WIDGET.equals(i.getAction())) {
            id = i.getIntExtra("widgetId", AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        if (id != AppWidgetManager.INVALID_APPWIDGET_ID && id > 0) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(this);
            android.appwidget.AppWidgetProviderInfo info = mgr.getAppWidgetInfo(id);
            if (info != null && info.provider != null) {
                currentType = WidgetTypes.fromKey(WidgetProvider.classNameToType(info.provider.getClass()));
                editWidgetId = id;
                widgetMode = true;
            }
        }
    }

    // ================= واجهة المكوّنات المساعدة =================

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int fill, int radiusDp, int stroke, int strokeW) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) {
            g.setStroke(dp(strokeW), stroke);
        }
        return g;
    }

    private LinearLayout toolbar(String title, boolean withBack) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.parseColor("#05603F"));
        bar.setPadding(dp(16), dp(14), dp(16), dp(14));
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText(withBack ? "→" : "◈");
        back.setTextSize(withBack ? 22 : 18);
        back.setTextColor(Color.WHITE);
        back.setTypeface(null, Typeface.BOLD);
        back.setPadding(dp(4), 0, dp(14), 0);
        if (withBack) back.setOnClickListener(v -> showHome());
        bar.addView(back);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(18);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(t, p);

        TextView theme = new TextView(this);
        theme.setText(dark ? "☀" : "☾");
        theme.setTextSize(20);
        theme.setTextColor(Color.WHITE);
        theme.setPadding(dp(12), 0, dp(4), 0);
        theme.setOnClickListener(v -> {
            int m = WidgetStore.themeMode(this);
            int next = (m + 1) % 3;
            WidgetStore.setThemeMode(this, next);
            Toast.makeText(this, next == 0 ? "تلقائي" : next == 1 ? "فاتح" : "داكن", Toast.LENGTH_SHORT).show();
            recreate();
        });
        bar.addView(theme);
        return bar;
    }

    private TextView sectionTitle(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(cBrand);
        t.setPadding(dp(4), dp(18), dp(4), dp(8));
        return t;
    }

    private LinearLayout row(String label, String value) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(14);
        l.setTextColor(cText);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        r.addView(l, p);
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(13);
        v.setTextColor(cSub);
        r.addView(v);
        return r;
    }

    private LinearLayout seekRow(String label, int min, int max, int init, CbInt cb) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setTextSize(14);
        l.setTextColor(cText);
        r.addView(l);
        SeekBar s = new SeekBar(this);
        s.setMax(max - min);
        s.setProgress(init - min);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                int v = value + min;
                l.setText(label + ": " + v);
                if (fromUser) cb.accept(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        l.setText(label + ": " + init);
        r.addView(s);
        return r;
    }

    private LinearLayout switchRow(String label, boolean init, CbBool cb) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(14);
        l.setTextColor(cText);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        r.addView(l, p);
        Switch s = new Switch(this);
        s.setChecked(init);
        s.setOnCheckedChangeListener((b, v) -> cb.accept(v));
        r.addView(s);
        return r;
    }

    /** مُنتقي الخطوط: خط النظام + ١١ خطًا عربيًا + ٩ خطوط إنجليزية، كل زر يُعرض بخطه. */
    private LinearLayout fontGroups(WidgetConfig cfg) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(fontGroup("خط النظام الافتراضي", 0, 0, cfg));
        box.addView(fontGroup("خطوط عربية ✦ اختر خط النص العربي", WidgetRenderer.FONT_AR_FROM,
                WidgetRenderer.FONT_AR_TO, cfg));
        box.addView(fontGroup("English fonts ✦ اختر خط النص الإنجليزي", WidgetRenderer.FONT_EN_FROM,
                WidgetRenderer.FONT_EN_TO, cfg));
        return box;
    }

    private LinearLayout fontGroup(String title, int from, int to, WidgetConfig cfg) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setText(title);
        l.setTextSize(14);
        l.setTextColor(cText);
        r.addView(l);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(6), 0, 0);
        for (int i = from; i <= to; i++) {
            final int idx = i;
            boolean on = cfg.fontIndex == idx;
            TextView chip = new TextView(this);
            chip.setText(WidgetRenderer.FONT_NAMES[idx]);
            chip.setTextSize(idx == 0 ? 13 : 18);
            android.graphics.Typeface tf = Fonts.typeface(this, WidgetRenderer.FONT_KEYS[idx]);
            if (tf != null) chip.setTypeface(tf);
            chip.setTextColor(on ? Color.WHITE : cText);
            chip.setBackground(rounded(on ? cBrand : cCard, 18, cOutline, 1));
            chip.setPadding(dp(16), dp(10), dp(16), dp(10));
            chip.setOnClickListener(v -> {
                cfg.fontIndex = idx;
                changed();
                buildEditorControls();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.rightMargin = dp(8);
            chips.addView(chip, p);
        }
        hs.addView(chips);
        r.addView(hs);
        return r;
    }

    private LinearLayout chipRow(String title, String[] labels, int selected, CbInt cb) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        if (title != null && !title.isEmpty()) {
            TextView l = new TextView(this);
            l.setText(title);
            l.setTextSize(14);
            l.setTextColor(cText);
            r.addView(l);
        }
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(6), 0, 0);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView chip = new TextView(this);
            chip.setText(labels[i]);
            chip.setTextSize(13);
            chip.setTextColor(i == selected ? Color.WHITE : cText);
            chip.setBackground(rounded(i == selected ? cBrand : cCard, 18, cOutline, 1));
            chip.setPadding(dp(14), dp(8), dp(14), dp(8));
            chip.setOnClickListener(v -> cb.accept(idx));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.rightMargin = dp(8); // RTL
            chips.addView(chip, p);
        }
        hs.addView(chips);
        r.addView(hs);
        return r;
    }

    private LinearLayout swatchRow(String title, String selectedHex, CbStr cb) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setText(title);
        l.setTextSize(14);
        l.setTextColor(cText);
        r.addView(l);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout swatches = new LinearLayout(this);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        swatches.setPadding(0, dp(6), 0, 0);
        for (String hex : PALETTE) {
            View sw = new View(this);
            GradientDrawable g = new GradientDrawable();
            try {
                g.setColor(Color.parseColor(hex));
            } catch (Exception e) {
                g.setColor(Color.GRAY);
            }
            g.setShape(GradientDrawable.OVAL);
            boolean selected = hex.equalsIgnoreCase(selectedHex);
            g.setStroke(dp(2), selected ? cBrand : 0x33000000);
            sw.setBackground(g);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(34), dp(34));
            p.rightMargin = dp(8);
            sw.setLayoutParams(p);
            sw.setOnClickListener(v -> cb.accept(hex));
            swatches.addView(sw);
        }
        FrameLayout f = new FrameLayout(this);
        View circle = new View(this);
        GradientDrawable hg = new GradientDrawable();
        hg.setColor(cCard);
        hg.setShape(GradientDrawable.OVAL);
        hg.setStroke(dp(2), cBrand);
        circle.setBackground(hg);
        f.addView(circle, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER));
        TextView plus = new TextView(this);
        plus.setText("#");
        plus.setTextSize(15);
        plus.setTextColor(cBrand);
        plus.setGravity(Gravity.CENTER);
        plus.setOnClickListener(v -> hexPrompt(title, selectedHex, cb));
        f.addView(plus, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(34), dp(34));
        hp.rightMargin = dp(8);
        f.setLayoutParams(hp);
        swatches.addView(f);
        hs.addView(swatches);
        r.addView(hs);
        return r;
    }

    private void hexPrompt(String title, String current, CbStr cb) {
        final EditText input = new EditText(this);
        input.setHint("#RRGGBB");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(current);
        input.setSelection(input.getText().length());
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(20), dp(10), dp(20), 0);
        wrap.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(title + " — كود لوني")
                .setView(wrap)
                .setPositiveButton("تم", (d, w) -> {
                    String v = input.getText().toString().trim();
                    if (!v.isEmpty()) {
                        if (!v.startsWith("#")) v = "#" + v;
                        cb.accept(v);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void textPrompt(String title, String current, boolean multiline, CbStr cb) {
        final EditText input = new EditText(this);
        input.setText(current);
        input.setSelection(input.getText().length());
        if (multiline) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setMinLines(3);
        }
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(20), dp(10), dp(20), 0);
        wrap.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(wrap)
                .setPositiveButton("تم", (d, w) -> cb.accept(input.getText().toString()))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private TextView actionButton(String label, View.OnClickListener listener) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(cBrand, 14, 0, 0));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        b.setOnClickListener(listener);
        return b;
    }

    private TextView outlineButton(String label, View.OnClickListener listener) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextSize(14);
        b.setTextColor(cBrand);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(cCard, 14, cBrand, 1));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setOnClickListener(listener);
        return b;
    }

    private void changed() {
        if (widgetMode) {
            WidgetStore.saveForWidget(this, cfg);
        } else {
            WidgetStore.saveDraft(this, cfg);
        }
        refreshPreview();
    }

    private void refreshPreview() {
        if (previewWrap == null) return;
        previewWrap.removeAllViews();
        int wDp = (int) (getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density) - dp(24);
        int hDp = 150;
        previewWrap.addView(WidgetRenderer.buildPreview(this, cfg, wDp, hDp),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(hDp), Gravity.CENTER));
    }

    // ================= الشاشة الرئيسية =================

    private void showHome() {
        widgetMode = false;
        editWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(cBg);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(toolbar("ودجتس كوكب", false));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        body.setPadding(pad, pad, pad, dp(24));
        scroll.addView(body, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView hero = new TextView(this);
        hero.setText("اصنع ودجت على ذوقك — مجانًا وبلا إعلانات");
        hero.setTextSize(20);
        hero.setTypeface(null, Typeface.BOLD);
        hero.setTextColor(cText);
        body.addView(hero);

        TextView heroSub = new TextView(this);
        heroSub.setText("اختر نوع الودجت وابدأ التخصيص: الألوان، التدرّجات، الخطوط، الشفافية… ثم ثبّته على شاشتك بضغطة.");
        heroSub.setTextSize(14);
        heroSub.setTextColor(cSub);
        heroSub.setPadding(0, dp(6), 0, dp(10));
        body.addView(heroSub);

        // شبكة الأنواع
        for (int rIdx = 0; rIdx < (WidgetTypes.values().length + 1) / 2; rIdx++) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                int i = rIdx * 2 + cIdx;
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(12), dp(14), dp(12), dp(14));
                GradientDrawable g = new GradientDrawable();
                g.setOrientation(GradientDrawable.Orientation.TL_BR);
                g.setColors(new int[]{Color.parseColor("#087F5B"), Color.parseColor("#12B886")});
                g.setCornerRadius(dp(16));
                cell.setBackground(g);
                if (i < WidgetTypes.values().length) {
                    WidgetTypes t = WidgetTypes.values()[i];
                    TextView emoji = new TextView(this);
                    emoji.setText(t.emoji);
                    emoji.setTextSize(26);
                    emoji.setGravity(Gravity.CENTER);
                    cell.addView(emoji);
                    TextView name = new TextView(this);
                    name.setText(t.title);
                    name.setTextSize(14);
                    name.setTypeface(null, Typeface.BOLD);
                    name.setTextColor(Color.WHITE);
                    name.setGravity(Gravity.CENTER);
                    name.setPadding(0, dp(6), 0, 0);
                    cell.addView(name);
                    final WidgetTypes chosen = t;
                    cell.setOnClickListener(v -> openEditor(chosen, AppWidgetManager.INVALID_APPWIDGET_ID));
                } else {
                    TextView spacer = new TextView(this);
                    cell.addView(spacer);
                }
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(104), 1f);
                p.rightMargin = dp(10);
                p.topMargin = dp(10);
                r.addView(cell, p);
            }
            body.addView(r, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // روابط سريعة
        LinearLayout links = new LinearLayout(this);
        links.setOrientation(LinearLayout.HORIZONTAL);
        links.setPadding(0, dp(16), 0, 0);
        TextView manage = outlineButton("الودجت المثبتة (" + WidgetStore.allWidgets(this).size() + ")", v -> showManage());
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mp.rightMargin = dp(8);
        links.addView(manage, mp);
        TextView tasks = outlineButton("مهامي", v -> startActivity(new Intent(this, TasksActivity.class)));
        links.addView(tasks, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(links);

        LinearLayout links2 = new LinearLayout(this);
        links2.setOrientation(LinearLayout.HORIZONTAL);
        links2.setPadding(0, dp(10), 0, 0);
        TextView backup = outlineButton("نسخ احتياطي", v -> showBackupMenu());
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.rightMargin = dp(8);
        links2.addView(backup, bp);
        TextView about = outlineButton("عن التطبيق", v -> showAbout());
        links2.addView(about, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(links2);

        TextView foot = new TextView(this);
        foot.setText("مجاني بالكامل • بلا إعلانات • بلا صلاحيات • يعمل دون إنترنت");
        foot.setTextSize(12);
        foot.setTextColor(cSub);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(20), 0, 0);
        body.addView(foot);

        setContentView(scroll);
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle("ودجتس كوكب v1.0.0")
                .setMessage("صانع ودجت عربي مجاني بالكامل.\n\n• ٨ أنواع ودجت قابلة للتخصيص الكامل\n• ألوان وتدرّجات وخطوط وشفافية\n• بلا إعلانات أو تراخيص مدفوعة\n• لا يطلب أي صلاحيات\n• نسخ احتياطي وتصدير بضغطة\n\nصُنع بحب للمجتمع العربي.")
                .setPositiveButton("رائع", null)
                .show();
    }

    private void showBackupMenu() {
        new AlertDialog.Builder(this)
                .setTitle("نسخ احتياطي")
                .setItems(new String[]{"تصدير كل التصميمات والمهام", "استيراد من ملف"}, (d, w) -> {
                    if (w == 0) {
                        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("application/json");
                        i.putExtra(Intent.EXTRA_TITLE, "kawkap-widgets-backup.json");
                        startActivityForResult(i, REQ_EXPORT);
                    } else {
                        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("*/*");
                        startActivityForResult(i, REQ_IMPORT);
                    }
                })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == REQ_EXPORT) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(WidgetStore.exportAll(this).getBytes(StandardCharsets.UTF_8));
                os.close();
                Toast.makeText(this, "تم التصدير", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQ_IMPORT) {
                InputStream is = getContentResolver().openInputStream(uri);
                BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                is.close();
                if (WidgetStore.importAll(this, sb.toString())) {
                    WidgetProvider.refreshAll(this, WidgetTypes.COUNTER);
                    WidgetProvider.refreshAll(this, WidgetTypes.QUOTE);
                    WidgetProvider.refreshAll(this, WidgetTypes.COUNTDOWN);
                    WidgetProvider.refreshAll(this, WidgetTypes.TASKS);
                    Toast.makeText(this, "تم الاستيراد بنجاح", Toast.LENGTH_SHORT).show();
                    showHome();
                } else {
                    Toast.makeText(this, "ملف غير صالح", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "تعذّر إكمال العملية", Toast.LENGTH_SHORT).show();
        }
    }

    // ================= إدارة الودجت المثبتة =================

    private void showManage() {
        java.util.List<WidgetConfig> all = WidgetStore.allWidgets(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(cBg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(toolbar("الودجت المثبتة", true));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(24));
        scroll.addView(body);

        if (all.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("لا توجد ودجت مثبتة بعد.\n\nاختر نوعًا من الاستوديو ثم اضغط «إضافة إلى الشاشة الرئيسية».");
            empty.setTextSize(14);
            empty.setTextColor(cSub);
            empty.setPadding(0, dp(12), 0, 0);
            body.addView(empty);
        }
        for (WidgetConfig wc : all) {
            WidgetTypes t = WidgetTypes.fromKey(wc.type);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setBackground(rounded(cCard, 14, cOutline, 1));
            item.setPadding(dp(14), dp(12), dp(14), dp(12));

            TextView emoji = new TextView(this);
            emoji.setText(t.emoji);
            emoji.setTextSize(22);
            item.addView(emoji);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(dp(12), 0, 0, 0);
            TextView name = new TextView(this);
            name.setText(wc.name == null || wc.name.isEmpty() ? t.title : wc.name);
            name.setTextSize(15);
            name.setTypeface(null, Typeface.BOLD);
            name.setTextColor(cText);
            info.addView(name);
            TextView sub = new TextView(this);
            sub.setText(t.title + " • رقم " + wc.widgetId);
            sub.setTextSize(12);
            sub.setTextColor(cSub);
            info.addView(sub);
            item.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView edit = new TextView(this);
            edit.setText("تعديل");
            edit.setTextSize(13);
            edit.setTextColor(cBrand);
            edit.setPadding(dp(10), dp(6), 0, dp(6));
            edit.setOnClickListener(v -> openEditor(t, wc.widgetId));
            item.addView(edit);
            body.addView(item);
            ((LinearLayout.LayoutParams) item.getLayoutParams()).topMargin = dp(10);
        }
        setContentView(scroll);
    }

    // ================= شاشة المحرر =================

    private void openEditor(WidgetTypes type, int widgetId) {
        currentType = type;
        widgetMode = widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && widgetId > 0;
        editWidgetId = widgetId;
        if (widgetMode) {
            cfg = WidgetStore.loadForWidget(this, type.key, widgetId);
        } else {
            cfg = WidgetStore.loadDraft(this, type.key).copy();
            WidgetStore.saveDraft(this, cfg);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(cBg);
        root.addView(toolbar(widgetMode ? "تعديل الودجت" : "استوديو: " + type.title, true));

        // المعاينة
        previewWrap = new FrameLayout(this);
        GradientDrawable pv = new GradientDrawable();
        pv.setColor(dark ? Color.parseColor("#0E1F1A") : Color.parseColor("#EAF2EF"));
        pv.setCornerRadius(dp(18));
        previewWrap.setBackground(pv);
        LinearLayout.LayoutParams pw = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(178));
        pw.setMargins(dp(16), dp(16), dp(16), 0);
        root.addView(previewWrap, pw);

        ScrollView scroll = new ScrollView(this);
        editorSections = new LinearLayout(this);
        editorSections.setOrientation(LinearLayout.VERTICAL);
        editorSections.setPadding(dp(16), dp(8), dp(16), dp(24));
        scroll.addView(editorSections, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        buildEditorControls();
        setContentView(root);

        refreshPreview();
    }

    private void buildEditorControls() {
        if (editorSections == null) return;
        editorSections.removeAllViews();

        // الاسم
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView nameL = new TextView(this);
        nameL.setText("اسم التصميم: " + (cfg.name == null || cfg.name.isEmpty() ? currentType.title : cfg.name));
        nameL.setTextSize(14);
        nameL.setTextColor(cText);
        nameRow.addView(nameL, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView rename = new TextView(this);
        rename.setText("تغيير");
        rename.setTextColor(cBrand);
        rename.setTextSize(13);
        rename.setOnClickListener(v -> textPrompt("اسم التصميم", cfg.name, false, s -> {
            cfg.name = s;
            changed();
            buildEditorControls();
        }));
        nameRow.addView(rename);
        editorSections.addView(nameRow);

        // أنماط جاهزة
        editorSections.addView(sectionTitle("أنماط جاهزة — بلمسة واحدة"));
        String[] presetNames = {"كريستال", "زمردي", "ليلي", "ورقي", "غروب", "بنفسجي",
                "بحري", "ذهبي", "فحمي", "نيون", "كومكس", "ملكي", "سايبر"};
        editorSections.addView(chipRow(null, presetNames, -1, idx -> {
            applyPreset(idx);
        }));

        // الخلفية
        editorSections.addView(sectionTitle("الخلفية"));
        editorSections.addView(chipRow("النمط", new String[]{"لون واحد", "تدرّج لوني"}, cfg.bgMode, idx -> {
            cfg.bgMode = idx;
            changed();
            buildEditorControls();
        }));
        if (cfg.bgMode == 0) {
            editorSections.addView(swatchRow("لون الخلفية", cfg.bgColor, hex -> {
                cfg.bgColor = hex;
                changed();
                buildEditorControls();
            }));
        } else {
            editorSections.addView(swatchRow("لون البداية", cfg.bgGradA, hex -> {
                cfg.bgGradA = hex;
                changed();
                buildEditorControls();
            }));
            editorSections.addView(swatchRow("لون النهاية", cfg.bgGradB, hex -> {
                cfg.bgGradB = hex;
                changed();
                buildEditorControls();
            }));
            editorSections.addView(chipRow("اتجاه التدرّج",
                    new String[]{"عمودي", "أفقي", "قطري", "قطري معكوس"}, cfg.gradAngle, idx -> {
                        cfg.gradAngle = idx;
                        changed();
                    }));
        }
        editorSections.addView(switchRow("تأثير الزجاج (Glass)", cfg.glass, v -> {
            cfg.glass = v;
            changed();
        }));
        editorSections.addView(seekRow("الشفافية ٪", 20, 100, cfg.bgOpacity, v -> {
            cfg.bgOpacity = v;
            changed();
        }));
        editorSections.addView(seekRow("انحناء الزوايا", 0, 40, cfg.bgRadius, v -> {
            cfg.bgRadius = v;
            changed();
        }));

        // النص
        editorSections.addView(sectionTitle("النص"));
        editorSections.addView(swatchRow("لون النص", cfg.textColor, hex -> {
            cfg.textColor = hex;
            changed();
        }));
        editorSections.addView(seekRow("حجم النص ٪", 60, 200, cfg.textSizePct, v -> {
            cfg.textSizePct = v;
            changed();
        }));
        editorSections.addView(fontGroups(cfg));
        editorSections.addView(switchRow("خط عريض", cfg.bold, v -> {
            cfg.bold = v;
            changed();
        }));
        editorSections.addView(chipRow("المحاذاة", new String[]{"مركز", "بداية السطر"}, cfg.align, idx -> {
            cfg.align = idx;
            changed();
        }));

        // خصائص النوع
        editorSections.addView(sectionTitle("محتوى الودجت"));
        switch (currentType) {
            case CLOCK: {
                editorSections.addView(chipRow("شكل الساعة ✦ أشكال خرافية",
                        WidgetRenderer.CLOCK_STYLES, cfg.clockStyle, idx -> {
                            cfg.clockStyle = idx;
                            changed();
                            buildEditorControls();
                        }));
                editorSections.addView(switchRow("إظهار الثواني", cfg.showSeconds, v -> {
                    cfg.showSeconds = v;
                    changed();
                }));
                editorSections.addView(switchRow("نظام ٢٤ ساعة", cfg.use24h, v -> {
                    cfg.use24h = v;
                    changed();
                }));
                editorSections.addView(switchRow("إظهار التاريخ تحت الساعة", cfg.showDateLine, v -> {
                    cfg.showDateLine = v;
                    changed();
                }));
                editorSections.addView(labelEditor("نص اختياري فوق الساعة", cfg.labelText, s -> cfg.labelText = s));
                break;
            }
            case DATE: {
                editorSections.addView(chipRow("صيغة التاريخ",
                        new String[]{"كامل مع اليوم", "مختصر", "اليوم فقط"}, cfg.dateStyle, idx -> {
                            cfg.dateStyle = idx;
                            changed();
                        }));
                editorSections.addView(labelEditor("نص اختياري تحت التاريخ", cfg.labelText, s -> cfg.labelText = s));
                break;
            }
            case BATTERY: {
                editorSections.addView(chipRow("شكل البطارية ✦ أشكال احترافية",
                        WidgetRenderer.BATTERY_STYLES, cfg.batteryStyle, idx -> {
                            cfg.batteryStyle = idx;
                            changed();
                            buildEditorControls();
                        }));
                editorSections.addView(switchRow("إظهار أيقونة البطارية", cfg.showBatteryIcon, v -> {
                    cfg.showBatteryIcon = v;
                    changed();
                }));
                editorSections.addView(switchRow("إظهار شريط النسبة", cfg.showBar, v -> {
                    cfg.showBar = v;
                    changed();
                }));
                editorSections.addView(labelEditor("النص تحت النسبة", cfg.batteryLabel, s -> cfg.batteryLabel = s));
                break;
            }
            case NOTE: {
                editorSections.addView(labelEditor("عنوان الملاحظة", cfg.noteTitle, s -> {
                    cfg.noteTitle = s;
                    changed();
                }));
                TextView editNote = actionButton("تحرير نص الملاحظة", v ->
                        textPrompt("نص الملاحظة", cfg.noteText, true, s -> {
                            cfg.noteText = s;
                            changed();
                        }));
                editorSections.addView(editNote);
                break;
            }
            case COUNTER: {
                editorSections.addView(labelEditor("اسم العدّاد", cfg.counterLabel, s -> {
                    cfg.counterLabel = s;
                    changed();
                }));
                editorSections.addView(seekRow("قيمة البداية", 0, 1000, Math.min(1000, cfg.counterValue), v -> {
                    cfg.counterValue = v;
                    changed();
                }));
                editorSections.addView(seekRow("الهدف", 0, 200, Math.min(200, cfg.counterGoal), v -> {
                    cfg.counterGoal = v;
                    changed();
                }));
                editorSections.addView(seekRow("خطوة اللمسة", 1, 10, cfg.counterStep, v -> {
                    cfg.counterStep = v;
                    changed();
                }));
                editorSections.addView(switchRow("إظهار الهدف وشريط التقدم", cfg.showGoal, v -> {
                    cfg.showGoal = v;
                    changed();
                }));
                break;
            }
            case COUNTDOWN: {
                editorSections.addView(labelEditor("اسم المناسبة", cfg.countdownTitle, s -> {
                    cfg.countdownTitle = s;
                    changed();
                }));
                TextView pick = actionButton("تحديد الموعد المستهدف", v -> pickCountdownTarget());
                editorSections.addView(pick);
                editorSections.addView(labelEditor("نص انتهاء العد", cfg.endText, s -> {
                    cfg.endText = s;
                    changed();
                }));
                break;
            }
            case TASKS: {
                editorSections.addView(switchRow("إظهار المهمة التالية", cfg.showNextTask, v -> {
                    cfg.showNextTask = v;
                    changed();
                }));
                TextView openTasks = actionButton("إدارة قائمة المهام", v ->
                        startActivity(new Intent(this, TasksActivity.class)));
                editorSections.addView(openTasks);
                break;
            }
            case QUOTE: {
                editorSections.addView(chipRow("مجموعة الاقتباسات", Quotes.SET_NAMES, cfg.quoteSet, idx -> {
                    cfg.quoteSet = idx;
                    changed();
                }));
                editorSections.addView(switchRow("إظهار اسم المجموعة", cfg.showQuoteAuthor, v -> {
                    cfg.showQuoteAuthor = v;
                    changed();
                }));
                break;
            }
            case COMIC: {
                editorSections.addView(chipRow("شارة الكومكس", WidgetRenderer.COMIC_BADGES, cfg.comicBadge, idx -> {
                    cfg.comicBadge = idx;
                    changed();
                }));
                editorSections.addView(labelEditor("نص الفقاعة", cfg.comicText, s -> {
                    cfg.comicText = s;
                    changed();
                }));
                break;
            }
        }

        // أزرار الحفظ
        editorSections.addView(sectionTitle("جاهز؟"));
        if (widgetMode) {
            TextView save = actionButton("حفظ وتحديث الودجت", v -> {
                WidgetStore.saveForWidget(this, cfg);
                WidgetProvider.refreshAll(this, currentType);
                setResult(RESULT_OK);
                Toast.makeText(this, "تم تحديث الودجت", Toast.LENGTH_SHORT).show();
                finish();
            });
            editorSections.addView(save);
        } else {
            TextView save = actionButton("حفظ التصميم في الاستوديو", v -> {
                WidgetStore.saveDraft(this, cfg);
                Toast.makeText(this, "تم حفظ التصميم", Toast.LENGTH_SHORT).show();
                showHome();
            });
            editorSections.addView(save);
            editorSections.addView(spacer(10));
            TextView add = actionButton("إضافة إلى الشاشة الرئيسية", v -> pinWidget());
            editorSections.addView(add);
        }
    }

    private LinearLayout labelEditor(String title, String value, CbStr setter) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        TextView l = new TextView(this);
        l.setText(title + ": " + (value == null || value.isEmpty() ? "—" : value));
        l.setTextSize(14);
        l.setTextColor(cText);
        r.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView edit = new TextView(this);
        edit.setText("تغيير");
        edit.setTextColor(cBrand);
        edit.setTextSize(13);
        edit.setOnClickListener(v -> textPrompt(title, value, false, s -> {
            setter.accept(s);
            changed();
            buildEditorControls();
        }));
        r.addView(edit);
        return r;
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new ViewGroup.LayoutParams(1, dp(h)));
        return v;
    }

    private void pickCountdownTarget() {
        final Calendar cal = Calendar.getInstance();
        if (cfg.targetMillis > 0) cal.setTimeInMillis(cfg.targetMillis);
        DatePickerDialog dpd = new DatePickerDialog(this, (view, y, m, d) -> {
            TimePickerDialog tpd = new TimePickerDialog(this, (tv, h, min) -> {
                Calendar c = Calendar.getInstance();
                c.set(y, m, d, h, min, 0);
                cfg.targetMillis = c.getTimeInMillis();
                changed();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true);
            tpd.show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dpd.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dpd.show();
    }

    private void applyPreset(int idx) {
        cfg.glass = true;
        cfg.bgRadius = 26;
        cfg.contentPad = 14;
        switch (idx) {
            case 0: // كريستال — زجاج شفاف نقي
                cfg.bgMode = 1;
                cfg.bgGradA = "#F2F7FA";
                cfg.bgGradB = "#C8DCE6";
                cfg.textColor = "#16303C";
                cfg.bgOpacity = 56;
                break;
            case 1: // زمردي
                cfg.bgMode = 1;
                cfg.bgGradA = "#087F5B";
                cfg.bgGradB = "#12B886";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 58;
                break;
            case 2: // ليلي
                cfg.bgMode = 1;
                cfg.bgGradA = "#0B2447";
                cfg.bgGradB = "#19376D";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 64;
                break;
            case 3: // ورقي
                cfg.bgMode = 0;
                cfg.bgColor = "#FFF3CF";
                cfg.textColor = "#4A3600";
                cfg.bgOpacity = 68;
                break;
            case 4: // غروب
                cfg.bgMode = 1;
                cfg.bgGradA = "#C4452A";
                cfg.bgGradB = "#F0A75E";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 60;
                break;
            case 5: // بنفسجي
                cfg.bgMode = 1;
                cfg.bgGradA = "#64208C";
                cfg.bgGradB = "#B843D6";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 60;
                break;
            case 6: // بحري
                cfg.bgMode = 1;
                cfg.bgGradA = "#155E9E";
                cfg.bgGradB = "#19A7CE";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 60;
                break;
            case 7: // ذهبي
                cfg.bgMode = 1;
                cfg.bgGradA = "#3F2E3E";
                cfg.bgGradB = "#D4A373";
                cfg.textColor = "#FFF1DB";
                cfg.bgOpacity = 64;
                break;
            case 8: // فحمي
                cfg.bgMode = 0;
                cfg.bgColor = "#1B2630";
                cfg.textColor = "#E6F4EF";
                cfg.bgOpacity = 66;
                break;
            case 9: // نيون — ساعة متوهّجة
                cfg.bgMode = 1;
                cfg.bgGradA = "#06121F";
                cfg.bgGradB = "#0E7490";
                cfg.textColor = "#E6FEFF";
                cfg.bgOpacity = 62;
                cfg.clockStyle = 1;
                cfg.fontIndex = 15; // Orbitron
                break;
            case 10: // كومكس — ألوان بوب آرت
                cfg.bgMode = 1;
                cfg.bgGradA = "#F59E0B";
                cfg.bgGradB = "#EF4444";
                cfg.textColor = "#FFFFFF";
                cfg.bgOpacity = 90;
                cfg.clockStyle = 5;
                cfg.batteryStyle = 1;
                cfg.fontIndex = 10; // لاله زار
                cfg.bgRadius = 20;
                break;
            case 11: // ملكي — ساعة تناظرية ذهبية
                cfg.bgMode = 1;
                cfg.bgGradA = "#2A1B0F";
                cfg.bgGradB = "#B98B4E";
                cfg.textColor = "#FFF3DA";
                cfg.bgOpacity = 70;
                cfg.clockStyle = 4;
                cfg.batteryStyle = 4;
                cfg.fontIndex = 4; // أميري
                break;
            default: // سايبر — حلقة مضيئة
                cfg.bgMode = 1;
                cfg.bgGradA = "#11123A";
                cfg.bgGradB = "#7C3AED";
                cfg.textColor = "#EDE9FE";
                cfg.bgOpacity = 66;
                cfg.clockStyle = 2;
                cfg.batteryStyle = 2;
                cfg.fontIndex = 19; // JetBrains Mono
        }
        changed();
        buildEditorControls();
    }

    // ================= التثبيت على الشاشة الرئيسية =================

    private void pinWidget() {
        WidgetStore.saveDraft(this, cfg);
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        android.content.ComponentName cn = WidgetRenderer.providerFor(currentType, getPackageName());

        if (Build.VERSION.SDK_INT >= 26 && mgr.isRequestPinAppWidgetSupported()) {
            android.os.Bundle extras = null;
            try {
                android.widget.RemoteViews preview = WidgetRenderer.build(this, cfg, 180, 72, false);
                extras = new android.os.Bundle();
                if (Build.VERSION.SDK_INT >= 31) {
                    extras.putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, preview);
                }
            } catch (Exception ignored) {
            }
            boolean ok = mgr.requestPinAppWidget(cn, extras, null);
            if (ok) {
                Toast.makeText(this, "أكّد الإضافة في النافذة المنبثقة", Toast.LENGTH_LONG).show();
            } else {
                showManualAddDialog();
            }
        } else {
            showManualAddDialog();
        }
    }

    private void showManualAddDialog() {
        new AlertDialog.Builder(this)
                .setTitle("إضافة الودجت")
                .setMessage("إضافتها اليدوية:\n\n1) اضغط مطولًا على فراغ في الشاشة الرئيسية.\n2) اختر «ودجت» من القائمة.\n3) ابحث عن «ودجتس كوكب» واختر «" + currentType.title + "».\n\nسيأخذ الودجت تصميمك المحفوظ تلقائيًا.")
                .setPositiveButton("فهمت", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (widgetMode) {
            setResult(RESULT_CANCELED);
        }
        super.onBackPressed();
    }
}
