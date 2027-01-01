package com.rooh.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * التخزين المحلي بالكامل: ملفات JSON داخل مجلد التطبيق الخاص (filesDir).
 * لا يوجد أي اتصال بالشبكة.
 */
final class Store {
    static final String NOTES = "notes.json";
    static final String VOICE = "voice.json";
    static final String TASKS = "tasks.json";

    private static final Random RND = new Random();

    private final File dir;

    Store(Context c) {
        this.dir = c.getFilesDir();
    }

    File voiceDir() {
        File d = new File(dir, "voice");
        d.mkdirs();
        return d;
    }

    static String newId() {
        return System.currentTimeMillis() + "-" + Integer.toHexString(RND.nextInt(0x10000));
    }

    static JSONObject obj(Object... kv) {
        JSONObject o = new JSONObject();
        try {
            for (int i = 0; i < kv.length; i += 2) {
                o.put((String) kv[i], kv[i + 1]);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return o;
    }

    private JSONArray read(String name) {
        File f = new File(dir, name);
        if (!f.exists()) return new JSONArray();
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            return new JSONArray(bo.toString("UTF-8"));
        } catch (IOException | JSONException e) {
            return new JSONArray();
        }
    }

    private void write(String name, JSONArray arr) {
        File tmp = new File(dir, name + ".tmp");
        try (OutputStream out = new FileOutputStream(tmp)) {
            out.write(arr.toString().getBytes("UTF-8"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (!tmp.renameTo(new File(dir, name))) {
            throw new RuntimeException("فشل حفظ الملف");
        }
    }

    List<JSONObject> all(String name) {
        JSONArray arr = read(name);
        List<JSONObject> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) out.add(o);
        }
        return out;
    }

    /** إضافة أو تحديث عنصر بنفس المعرف. */
    synchronized void put(String name, JSONObject item) {
        String id = item.optString("id");
        JSONArray arr = read(name);
        JSONArray next = new JSONArray();
        boolean replaced = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            if (!replaced && id.equals(o.optString("id"))) {
                next.put(item);
                replaced = true;
            } else {
                next.put(o);
            }
        }
        if (!replaced) next.put(item);
        write(name, next);
    }

    synchronized void remove(String name, String id) {
        JSONArray arr = read(name);
        JSONArray next = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && !id.equals(o.optString("id"))) next.put(o);
        }
        write(name, next);
    }
}
