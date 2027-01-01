package com.rooh.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** قائمة مذكرات الكتابة. */
public class NotesActivity extends Activity {
    private Store store;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        setContentView(build());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (store != null && list != null) refresh();
    }

    private View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BLUSH);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(Ui.header(this, "مذكرة الكتابة", null, this::finish, null));

        ScrollView sv = new ScrollView(this);
        LinearLayout col = Ui.column(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        col.addView(list);
        sv.addView(col);
        root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView add = Ui.button(this, "+ مذكرة جديدة", Ui.BURGUNDY, Ui.WHITE);
        add.setOnClickListener(v -> startActivity(new Intent(this, NoteEditActivity.class)));
        LinearLayout bottom = Ui.column(this);
        bottom.addView(add, Ui.matchWrap(this, 0));
        root.addView(bottom);
        return root;
    }

    private void refresh() {
        list.removeAllViews();
        List<JSONObject> items = new ArrayList<>(store.all(Store.NOTES));
        Collections.sort(items, (a, b) -> Long.compare(b.optLong("updatedAt"), a.optLong("updatedAt")));
        if (items.isEmpty()) {
            TextView empty = Ui.text(this, "ما فيش مذكرات لسه. ابدأ اكتب يومك ✍️", 14, Ui.MUTED, false);
            empty.setGravity(Gravity.CENTER);
            list.addView(empty, Ui.matchWrap(this, 12));
            return;
        }
        for (JSONObject n : items) {
            list.addView(row(n), Ui.matchWrap(this, 12));
        }
    }

    private View row(JSONObject n) {
        LinearLayout card = Ui.card(this);
        card.setClickable(true);
        card.setOnClickListener(v -> {
            Intent i = new Intent(this, NoteEditActivity.class);
            i.putExtra("id", n.optString("id"));
            startActivity(i);
        });

        String title = n.optString("title").trim();
        String body = n.optString("body").trim();
        if (title.isEmpty()) title = body.isEmpty() ? "مذكرة بدون عنوان" : firstLine(body);
        card.addView(Ui.text(this, title, 16, Ui.BURGUNDY, true));

        if (!body.isEmpty()) {
            TextView preview = Ui.text(this, body.length() > 110 ? body.substring(0, 110) + "…" : body, 13, Ui.INK, false);
            preview.setPadding(0, Ui.dp(this, 4), 0, 0);
            card.addView(preview);
        }

        TextView date = Ui.text(this, Ui.fmtDateTime(n.optLong("updatedAt")), 11, Ui.MUTED, false);
        date.setPadding(0, Ui.dp(this, 8), 0, 0);
        card.addView(date);
        return card;
    }

    private static String firstLine(String s) {
        int i = s.indexOf('\n');
        String f = i >= 0 ? s.substring(0, i) : s;
        return f.length() > 40 ? f.substring(0, 40) + "…" : f;
    }
}
