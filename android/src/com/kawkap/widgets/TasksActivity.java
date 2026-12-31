package com.kawkap.widgets;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** إدارة قائمة المهام التي تظهر في ودجت المهام. */
public class TasksActivity extends Activity {

    private List<WidgetStore.Task> tasks = new ArrayList<>();
    private ListView list;
    private TaskAdapter adapter;
    private boolean dark = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        dark = resolveDark(this);
        setTheme(dark ? R.style.KawkapThemeDark : R.style.KawkapThemeLight);
        super.onCreate(savedInstanceState);
        tasks = WidgetStore.tasks(this);
        setContentView(buildUI());
    }

    static boolean resolveDark(Activity a) {
        int mode = WidgetStore.themeMode(a);
        if (mode == 1) return false;
        if (mode == 2) return true;
        return (a.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private View buildUI() {
        int bg = dark ? Color.parseColor("#0B1512") : Color.parseColor("#F7FAF9");
        int card = dark ? Color.parseColor("#12241E") : Color.WHITE;
        int text = dark ? Color.parseColor("#E6F4EF") : Color.parseColor("#12211C");
        int sub = dark ? Color.parseColor("#9FBAB1") : Color.parseColor("#5A6B65");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.parseColor("#05603F"));
        bar.setPadding(dp(16), dp(14), dp(16), dp(14));
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("→");
        back.setTextSize(22);
        back.setTextColor(Color.WHITE);
        back.setPadding(dp(4), dp(4), dp(16), dp(4));
        back.setOnClickListener(v -> finish());
        bar.addView(back);

        TextView title = new TextView(this);
        title.setText("مهامي اليومية");
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        bar.addView(title);
        root.addView(bar);

        TextView hint = new TextView(this);
        hint.setText("تُشارك هذه القائمة مع كل ودجات المهام على الشاشة الرئيسية.");
        hint.setTextSize(13);
        hint.setTextColor(sub);
        hint.setPadding(dp(16), dp(12), dp(16), dp(4));
        root.addView(hint);

        list = new ListView(this);
        adapter = new TaskAdapter(card, text, sub);
        list.setAdapter(adapter);
        list.setDivider(null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lp.setMargins(dp(12), dp(8), dp(12), 0);
        root.addView(list, lp);

        TextView add = new TextView(this);
        add.setText("＋ إضافة مهمة");
        add.setTextSize(16);
        add.setTypeface(null, Typeface.BOLD);
        add.setTextColor(Color.WHITE);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#087F5B"));
        g.setCornerRadius(dp(14));
        add.setBackground(g);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ap.setMargins(dp(12), dp(10), dp(12), dp(16));
        root.addView(add, ap);
        add.setOnClickListener(v -> promptNew());

        return root;
    }

    private void promptNew() {
        final EditText input = new EditText(this);
        input.setHint("مثال: مراجعة الدرس الأول");
        input.setTextSize(15);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(20), dp(10), dp(20), 0);
        wrap.addView(input);
        new AlertDialog.Builder(this)
                .setTitle("مهمة جديدة")
                .setView(wrap)
                .setPositiveButton("إضافة", (d, w) -> {
                    String t = input.getText().toString().trim();
                    if (!t.isEmpty()) {
                        tasks.add(new WidgetStore.Task(t, false));
                        persist();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void persist() {
        WidgetStore.saveTasks(this, tasks);
        adapter.notifyDataSetChanged();
        WidgetProvider.refreshAll(this, WidgetTypes.TASKS);
        Toast.makeText(this, "تم التحديث", Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private class TaskAdapter extends BaseAdapter {
        final int card, text, sub;

        TaskAdapter(int card, int text, int sub) {
            this.card = card;
            this.text = text;
            this.sub = sub;
        }

        @Override
        public int getCount() {
            return tasks.size();
        }

        @Override
        public Object getItem(int position) {
            return tasks.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            WidgetStore.Task t = tasks.get(position);
            LinearLayout row = new LinearLayout(TasksActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));

            GradientDrawable g = new GradientDrawable();
            g.setColor(card);
            g.setCornerRadius(dp(12));
            row.setBackground(g);

            TextView mark = new TextView(TasksActivity.this);
            mark.setText(t.done ? "✔" : "○");
            mark.setTextSize(18);
            mark.setTextColor(t.done ? Color.parseColor("#12B886") : sub);
            mark.setPadding(0, 0, dp(12), 0);
            row.addView(mark);

            TextView txt = new TextView(TasksActivity.this);
            txt.setText(t.text);
            txt.setTextSize(15);
            txt.setTextColor(text);
            if (t.done) txt.setPaintFlags(txt.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(txt, tp);

            TextView del = new TextView(TasksActivity.this);
            del.setText("حذف");
            del.setTextSize(13);
            del.setTextColor(Color.parseColor("#FF8787"));
            del.setPadding(dp(10), dp(6), 0, dp(6));
            del.setOnClickListener(v -> {
                tasks.remove(position);
                persist();
            });
            row.addView(del);

            TextView toggle = new TextView(TasksActivity.this);
            toggle.setText(t.done ? "تراجع" : "إنجاز");
            toggle.setTextSize(13);
            toggle.setTextColor(Color.parseColor("#087F5B"));
            toggle.setPadding(dp(10), dp(6), 0, dp(6));
            toggle.setOnClickListener(v -> {
                t.done = !t.done;
                persist();
            });
            row.addView(toggle);

            return row;
        }
    }
}
