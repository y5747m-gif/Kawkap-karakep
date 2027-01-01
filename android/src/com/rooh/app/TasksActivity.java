package com.rooh.app;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** مهام يومية: كل يوم له قائمته، ويمكن التنقل بين الأيام. */
public class TasksActivity extends Activity {
    private Store store;
    private Calendar day;

    private TextView dayLabel;
    private TextView progressText;
    private ProgressBar progress;
    private EditText input;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        day = Calendar.getInstance();
        clampToMidnight(day);
        setContentView(build());
        refresh();
    }

    private static void clampToMidnight(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    private String dayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(day.getTime());
    }

    private View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BLUSH);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(Ui.header(this, "مهام اليوم", null, this::finish, null));

        ScrollView sv = new ScrollView(this);
        LinearLayout col = Ui.column(this);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        TextView prev = Ui.linkButton(this, "‹ السابق", Ui.BURGUNDY);
        prev.setOnClickListener(v -> shift(-1));
        nav.addView(prev);
        dayLabel = Ui.text(this, "", 15, Ui.BURGUNDY, true);
        dayLabel.setGravity(Gravity.CENTER);
        nav.addView(dayLabel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView next = Ui.linkButton(this, "التالي ›", Ui.BURGUNDY);
        next.setOnClickListener(v -> shift(1));
        nav.addView(next);
        col.addView(nav, Ui.matchWrap(this, 0));

        progressText = Ui.text(this, "", 13, Ui.MUTED, false);
        progressText.setGravity(Gravity.CENTER);
        col.addView(progressText, Ui.matchWrap(this, 10));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(ColorStateList.valueOf(Ui.BURGUNDY));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(Ui.LINE));
        col.addView(progress, Ui.matchWrap(this, 6));

        LinearLayout addRow = new LinearLayout(this);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setGravity(Gravity.CENTER_VERTICAL);
        input = Ui.input(this, "أضف مهمة جديدة…", 15, false);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setOnEditorActionListener((v, a, e) -> { addTask(); return true; });
        addRow.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView add = Ui.button(this, "إضافة", Ui.BURGUNDY, Ui.WHITE);
        add.setOnClickListener(v -> addTask());
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        alp.setMarginStart(Ui.dp(this, 8));
        addRow.addView(add, alp);
        col.addView(addRow, Ui.matchWrap(this, 16));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        col.addView(list, Ui.matchWrap(this, 16));

        sv.addView(col);
        root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void shift(int days) {
        day.add(Calendar.DAY_OF_MONTH, days);
        refresh();
    }

    private void addTask() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        store.put(Store.TASKS, Store.obj(
                "id", Store.newId(),
                "date", dayKey(),
                "text", text,
                "done", false,
                "createdAt", System.currentTimeMillis()));
        input.setText("");
        refresh();
    }

    private void toggle(JSONObject t, boolean done) {
        try {
            t.put("done", done);
        } catch (org.json.JSONException ignored) {
        }
        store.put(Store.TASKS, t);
        refresh();
    }

    private void refresh() {
        String todayKey = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
        Calendar now = Calendar.getInstance();
        clampToMidnight(now);
        long diff = (day.getTimeInMillis() - now.getTimeInMillis()) / (24L * 60 * 60 * 1000);
        String suffix = diff == 0 ? " (اليوم)" : diff == -1 ? " (أمس)" : diff == 1 ? " (غدًا)" : "";
        dayLabel.setText(Ui.fmtDay(day.getTimeInMillis()) + suffix);

        String key = dayKey();
        List<JSONObject> tasks = new ArrayList<>();
        for (JSONObject t : store.all(Store.TASKS)) {
            if (key.equals(t.optString("date"))) tasks.add(t);
        }
        Collections.sort(tasks, (a, b) -> {
            int c = Boolean.compare(a.optBoolean("done"), b.optBoolean("done"));
            return c != 0 ? c : Long.compare(a.optLong("createdAt"), b.optLong("createdAt"));
        });

        int done = 0;
        for (JSONObject t : tasks) if (t.optBoolean("done")) done++;
        progressText.setText(tasks.isEmpty() ? "لا توجد مهام لهذا اليوم" : "أنجزت " + done + " من " + tasks.size());
        progress.setProgress(tasks.isEmpty() ? 0 : (done * 100) / tasks.size());

        list.removeAllViews();
        for (JSONObject t : tasks) {
            list.addView(row(t), Ui.matchWrap(this, 8));
        }
    }

    private View row(JSONObject t) {
        boolean done = t.optBoolean("done");
        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        CheckBox cb = new CheckBox(this);
        cb.setChecked(done);
        cb.setButtonTintList(ColorStateList.valueOf(Ui.BURGUNDY));
        cb.setOnCheckedChangeListener((v, checked) -> {
            if (checked != done) toggle(t, checked);
        });
        card.addView(cb);

        TextView tv = Ui.text(this, t.optString("text"), 16, done ? Ui.MUTED : Ui.INK, false);
        if (done) tv.setPaintFlags(tv.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        tv.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
        card.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView del = Ui.linkButton(this, "✕", Ui.DANGER);
        del.setOnClickListener(v -> {
            store.remove(Store.TASKS, t.optString("id"));
            refresh();
        });
        card.addView(del);
        return card;
    }
}
