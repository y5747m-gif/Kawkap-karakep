package com.rooh.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

/** محرر المذكرة: يحفظ تلقائيًا عند الخروج، ويمكن حذفها. */
public class NoteEditActivity extends Activity {
    private Store store;
    private String id;
    private long createdAt;
    private boolean deleted;

    private EditText titleEt;
    private EditText bodyEt;
    private TextView dateTv;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        id = getIntent().getStringExtra("id");
        JSONObject existing = null;
        if (id != null) {
            for (JSONObject n : store.all(Store.NOTES)) {
                if (id.equals(n.optString("id"))) existing = n;
            }
        }
        if (existing == null) {
            id = Store.newId();
            createdAt = System.currentTimeMillis();
        } else {
            createdAt = existing.optLong("createdAt", System.currentTimeMillis());
        }
        setContentView(build(existing));
        if (existing != null) {
            titleEt.setText(existing.optString("title"));
            bodyEt.setText(existing.optString("body"));
        }
    }

    private View build(JSONObject existing) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BLUSH);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(Ui.header(this, "مذكرة", "حفظ", this::finish, this::finish));

        ScrollView sv = new ScrollView(this);
        LinearLayout col = Ui.column(this);

        dateTv = Ui.text(this, Ui.fmtDateTime(createdAt), 12, Ui.MUTED, false);
        col.addView(dateTv, Ui.matchWrap(this, 0));

        titleEt = Ui.input(this, "عنوان المذكرة", 18, false);
        titleEt.setTypeface(Ui.font(this), android.graphics.Typeface.BOLD);
        col.addView(titleEt, Ui.matchWrap(this, 10));

        bodyEt = Ui.input(this, "اكتب ما في قلبك…", 16, true);
        bodyEt.setLineSpacing(0, 1.35f);
        col.addView(bodyEt, Ui.matchWrap(this, 10));

        if (existing != null) {
            TextView del = Ui.linkButton(this, "حذف المذكرة", Ui.DANGER);
            del.setOnClickListener(v -> confirmDelete());
            LinearLayout.LayoutParams lp = Ui.matchWrap(this, 16);
            lp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            col.addView(del, lp);
        }

        sv.addView(col);
        root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void save() {
        String title = titleEt.getText().toString().trim();
        String body = bodyEt.getText().toString();
        if (title.isEmpty() && body.trim().isEmpty()) return;
        store.put(Store.NOTES, Store.obj(
                "id", id,
                "title", title,
                "body", body,
                "createdAt", createdAt,
                "updatedAt", System.currentTimeMillis()));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage("تحذف هذه المذكرة نهائيًا؟")
                .setPositiveButton("حذف", (d, w) -> {
                    deleted = true;
                    store.remove(Store.NOTES, id);
                    finish();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!deleted) save();
    }
}
