package com.rooh.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** المذكرة الصوتية: تسجيل بالمايكروفون وحفظ محلي داخل التطبيق. */
public class VoiceActivity extends Activity {
    private static final int REQ_MIC = 7;

    private Store store;
    private final Handler h = new Handler(Looper.getMainLooper());

    private MediaRecorder rec;
    private boolean recording;
    private String recId;
    private File recFile;
    private String recTitle;
    private long startedAt;

    private MediaPlayer player;
    private String playingId;

    private EditText titleEt;
    private TextView timer;
    private TextView status;
    private TextView recBtn;
    private LinearLayout list;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!recording) return;
            timer.setText(Ui.fmtDuration(SystemClock.elapsedRealtime() - startedAt));
            h.postDelayed(this, 250);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        setContentView(build());
        refreshList();
    }

    private View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BLUSH);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(Ui.header(this, "المذكرة الصوتية", null, this::finish, null));

        ScrollView sv = new ScrollView(this);
        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        titleEt = Ui.input(this, "عنوان التسجيل (اختياري)", 16, false);
        col.addView(titleEt, Ui.matchWrap(this, 4));

        timer = Ui.text(this, "00:00", 46, Ui.BURGUNDY, true);
        timer.setGravity(Gravity.CENTER);
        col.addView(timer, Ui.matchWrap(this, 18));

        status = Ui.text(this, "اضغط الدائرة لبدء التسجيل", 14, Ui.MUTED, false);
        status.setGravity(Gravity.CENTER);
        col.addView(status, Ui.matchWrap(this, 4));

        recBtn = Ui.text(this, "●", 34, Ui.WHITE, false);
        recBtn.setGravity(Gravity.CENTER);
        recBtn.setClickable(true);
        recBtn.setOnClickListener(v -> toggleRecord());
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(Ui.dp(this, 120), Ui.dp(this, 120));
        rlp.gravity = Gravity.CENTER_HORIZONTAL;
        rlp.topMargin = Ui.dp(this, 16);
        col.addView(recBtn, rlp);
        setRecUi();

        TextView heading = Ui.text(this, "تسجيلاتي", 18, Ui.BURGUNDY, true);
        col.addView(heading, Ui.matchWrap(this, 28));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        col.addView(list, Ui.matchWrap(this, 8));

        sv.addView(col);
        root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void setRecUi() {
        recBtn.setBackground(Ui.shape(recording ? Ui.DANGER : Ui.BURGUNDY, Ui.dp(this, 60)));
        recBtn.setText(recording ? "■" : "●");
        if (recording) {
            status.setText("جارٍ التسجيل… اضغط للإيقاف والحفظ");
        } else {
            status.setText("اضغط الدائرة لبدء التسجيل");
        }
    }

    private void toggleRecord() {
        if (recording) {
            stopRecording(true);
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        startRecording();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code != REQ_MIC) return;
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        } else {
            Ui.toast(this, "لازم تسمح بالمايكروفون عشان تسجّل مذكرتك الصوتية");
        }
    }

    private void startRecording() {
        stopPlayer();
        recId = Store.newId();
        recFile = new File(store.voiceDir(), recId + ".m4a");
        recTitle = titleEt.getText().toString().trim();
        rec = new MediaRecorder();
        try {
            rec.setAudioSource(MediaRecorder.AudioSource.MIC);
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            rec.setAudioSamplingRate(44100);
            rec.setAudioEncodingBitRate(128000);
            rec.setOutputFile(recFile.getAbsolutePath());
            rec.prepare();
            rec.start();
        } catch (IOException | RuntimeException e) {
            releaseRec();
            //noinspection ResultOfMethodCallIgnored
            recFile.delete();
            Ui.toast(this, "تعذّر بدء التسجيل على هذا الجهاز");
            return;
        }
        recording = true;
        startedAt = SystemClock.elapsedRealtime();
        timer.setText("00:00");
        setRecUi();
        h.post(tick);
    }

    private void stopRecording(boolean save) {
        if (!recording) return;
        recording = false;
        h.removeCallbacks(tick);
        long dur = SystemClock.elapsedRealtime() - startedAt;
        try {
            rec.stop();
        } catch (RuntimeException e) {
            save = false;
        }
        releaseRec();
        if (save && dur >= 1000) {
            store.put(Store.VOICE, Store.obj(
                    "id", recId,
                    "title", recTitle,
                    "file", recFile.getName(),
                    "duration", dur,
                    "createdAt", System.currentTimeMillis()));
            Ui.toast(this, "تم حفظ التسجيل على جهازك");
        } else {
            //noinspection ResultOfMethodCallIgnored
            recFile.delete();
            if (save) Ui.toast(this, "التسجيل قصير جدًا ولم يُحفظ");
        }
        timer.setText("00:00");
        titleEt.setText("");
        setRecUi();
        refreshList();
    }

    private void releaseRec() {
        if (rec != null) {
            try {
                rec.release();
            } catch (RuntimeException ignored) {
            }
            rec = null;
        }
    }

    private void refreshList() {
        list.removeAllViews();
        List<JSONObject> items = new ArrayList<>(store.all(Store.VOICE));
        Collections.sort(items, (a, b) -> Long.compare(b.optLong("createdAt"), a.optLong("createdAt")));
        if (items.isEmpty()) {
            TextView empty = Ui.text(this, "لا توجد تسجيلات بعد.", 14, Ui.MUTED, false);
            empty.setGravity(Gravity.CENTER);
            list.addView(empty, Ui.matchWrap(this, 8));
            return;
        }
        for (JSONObject v : items) {
            list.addView(row(v), Ui.matchWrap(this, 10));
        }
    }

    private View row(JSONObject v) {
        String id = v.optString("id");
        boolean isPlaying = id.equals(playingId);

        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        TextView play = Ui.text(this, isPlaying ? "■" : "▶", 16, Ui.WHITE, false);
        play.setGravity(Gravity.CENTER);
        play.setBackground(Ui.shape(isPlaying ? Ui.DEEP : Ui.BURGUNDY, Ui.dp(this, 22)));
        play.setClickable(true);
        play.setOnClickListener(x -> togglePlay(v));
        card.addView(play, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        String t = v.optString("title");
        info.addView(Ui.text(this, t.isEmpty() ? "تسجيل صوتي" : t, 15, Ui.BURGUNDY, true));
        info.addView(Ui.text(this,
                Ui.fmtDateTime(v.optLong("createdAt")) + " · " + Ui.fmtDuration(v.optLong("duration")),
                12, Ui.MUTED, false));
        card.addView(info, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView del = Ui.linkButton(this, "حذف", Ui.DANGER);
        del.setOnClickListener(x -> confirmDelete(v));
        card.addView(del);
        return card;
    }

    private void togglePlay(JSONObject v) {
        String id = v.optString("id");
        if (id.equals(playingId)) {
            stopPlayer();
            refreshList();
            return;
        }
        if (recording) {
            Ui.toast(this, "أوقف التسجيل أولًا");
            return;
        }
        stopPlayer();
        File f = new File(store.voiceDir(), v.optString("file"));
        try {
            player = new MediaPlayer();
            player.setDataSource(f.getAbsolutePath());
            player.prepare();
            player.setOnCompletionListener(mp -> {
                stopPlayer();
                refreshList();
            });
            player.start();
            playingId = id;
        } catch (IOException | RuntimeException e) {
            stopPlayer();
            Ui.toast(this, "تعذّر تشغيل هذا التسجيل");
        }
        refreshList();
    }

    private void stopPlayer() {
        if (player != null) {
            try {
                player.stop();
            } catch (RuntimeException ignored) {
            }
            player.release();
            player = null;
        }
        playingId = null;
    }

    private void confirmDelete(JSONObject v) {
        new AlertDialog.Builder(this)
                .setMessage("تحذف هذا التسجيل نهائيًا؟")
                .setPositiveButton("حذف", (d, w) -> {
                    if (v.optString("id").equals(playingId)) stopPlayer();
                    store.remove(Store.VOICE, v.optString("id"));
                    //noinspection ResultOfMethodCallIgnored
                    new File(store.voiceDir(), v.optString("file")).delete();
                    refreshList();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (recording) stopRecording(true);
        stopPlayer();
        refreshList();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        h.removeCallbacksAndMessages(null);
        releaseRec();
        stopPlayer();
    }
}
