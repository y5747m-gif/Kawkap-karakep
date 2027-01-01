package com.rooh.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.json.JSONObject;

/** الشاشة الرئيسية: ثلاث مذكرات — صوتية، كتابة، مهام. */
public class MainActivity extends Activity {
    private Store store;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        setContentView(build());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (store != null) setContentView(build());
    }

    private View build() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Ui.BLUSH);
        sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(Ui.dp(this, 20), Ui.dp(this, 36), Ui.dp(this, 20), Ui.dp(this, 24));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        logo.setAdjustViewBounds(true);
        col.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 150), Ui.dp(this, 150)));

        TextView title = Ui.text(this, "روح الروح", 34, Ui.BURGUNDY, true);
        title.setGravity(Gravity.CENTER);
        col.addView(title, Ui.matchWrap(this, 4));

        TextView sub = Ui.text(this, "مذكراتك اليومية، محفوظة على جهازك", 14, Ui.MUTED, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, Ui.matchWrap(this, 2));

        String day = Ui.fmtDay(System.currentTimeMillis());
        TextView date = Ui.text(this, day, 13, Ui.BURGUNDY, false);
        date.setGravity(Gravity.CENTER);
        date.setAlpha(0.8f);
        col.addView(date, Ui.matchWrap(this, 6));

        int voiceCount = store.all(Store.VOICE).size();
        int noteCount = store.all(Store.NOTES).size();
        int[] todo = todayCounts();

        col.addView(section("المذكرة الصوتية", "سجّل يومياتك بصوتك وأنت مرتاح",
                "🎙️", voiceCount + " تسجيل",
                v -> startActivity(new Intent(this, VoiceActivity.class))), Ui.matchWrap(this, 26));

        col.addView(section("مذكرة الكتابة", "اكتب يومك بالتفاصيل والأفكار",
                "✍️", noteCount + " مذكرة",
                v -> startActivity(new Intent(this, NotesActivity.class))), Ui.matchWrap(this, 14));

        col.addView(section("مهام اليوم", "خطّط ليومك وعلّم المنجز",
                "✅", todo[1] + " متبقية من " + todo[0],
                v -> startActivity(new Intent(this, TasksActivity.class))), Ui.matchWrap(this, 14));

        TextView foot = Ui.text(this, "بلا إنترنت · بلا حسابات · بياناتك على جهازك فقط", 12, Ui.MUTED, false);
        foot.setGravity(Gravity.CENTER);
        col.addView(foot, Ui.matchWrap(this, 28));

        sv.addView(col);
        return sv;
    }

    /** [عدد مهام اليوم، المتبقي منها]. */
    private int[] todayCounts() {
        String key = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
        List<JSONObject> tasks = store.all(Store.TASKS);
        int total = 0, left = 0;
        for (JSONObject t : tasks) {
            if (!key.equals(t.optString("date"))) continue;
            total++;
            if (!t.optBoolean("done")) left++;
        }
        return new int[]{total, left};
    }

    private LinearLayout section(String title, String desc, String icon, String count, View.OnClickListener open) {
        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setClickable(true);
        card.setOnClickListener(open);
        card.setForeground(Ui.ripple(Ui.shape(Color.TRANSPARENT, Ui.dp(this, 20))));

        TextView ic = Ui.text(this, icon, 26, Ui.WHITE, false);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(Ui.shape(Ui.BURGUNDY, Ui.dp(this, 30)));
        card.addView(ic, new LinearLayout.LayoutParams(Ui.dp(this, 60), Ui.dp(this, 60)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 6), 0);
        texts.addView(Ui.text(this, title, 18, Ui.BURGUNDY, true));
        texts.addView(Ui.text(this, desc, 13, Ui.MUTED, false));
        TextView c = Ui.text(this, count, 12, Ui.DEEP, true);
        c.setBackground(Ui.shape(Ui.SOFT_PILL, Ui.dp(this, 10)));
        c.setPadding(Ui.dp(this, 10), Ui.dp(this, 3), Ui.dp(this, 10), Ui.dp(this, 3));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(this, 6);
        texts.addView(c, clp);

        card.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }
}
