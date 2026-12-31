package com.kawkap.widgets;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** طبقة التخزين المحلية: مسوّدات الاستوديو، إعدادات كل ودجت، المهام، الإعدادات العامة. */
public class WidgetStore {

    private static final String PREFS = "kawkap_widgets_prefs";

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- مسوّدات الاستوديو (لكل نوع) ----------

    public static WidgetConfig loadDraft(Context ctx, String type) {
        String raw = prefs(ctx).getString("draft_" + type, null);
        if (raw != null) {
            try {
                WidgetConfig c = WidgetConfig.fromJson(new JSONObject(raw));
                if (type.equals(c.type)) return c;
            } catch (Exception ignored) {
            }
        }
        return WidgetConfig.draftFor(type);
    }

    public static void saveDraft(Context ctx, WidgetConfig cfg) {
        prefs(ctx).edit().putString("draft_" + cfg.type, cfg.toJson().toString()).apply();
    }

    // ---------- الودجت المرتبطة فعليًا ----------

    public static WidgetConfig loadForWidget(Context ctx, String type, int widgetId) {
        String raw = prefs(ctx).getString("widget_" + widgetId, null);
        if (raw != null) {
            try {
                WidgetConfig c = WidgetConfig.fromJson(new JSONObject(raw));
                if (type.equals(c.type)) return c;
            } catch (Exception ignored) {
            }
        }
        // أول مرة: خذ المسوّد الحالي لهذا النوع
        WidgetConfig c = loadDraft(ctx, type).copy();
        c.widgetId = widgetId;
        saveForWidget(ctx, c);
        return c;
    }

    public static void saveForWidget(Context ctx, WidgetConfig cfg) {
        prefs(ctx).edit().putString("widget_" + cfg.widgetId, cfg.toJson().toString()).apply();
    }

    public static void deleteForWidget(Context ctx, int widgetId) {
        prefs(ctx).edit().remove("widget_" + widgetId).apply();
    }

    public static List<WidgetConfig> allWidgets(Context ctx) {
        List<WidgetConfig> out = new ArrayList<>();
        java.util.Map<String, ?> all = prefs(ctx).getAll();
        for (java.util.Map.Entry<String, ?> e : all.entrySet()) {
            if (e.getKey().startsWith("widget_") && e.getValue() instanceof String) {
                try {
                    out.add(WidgetConfig.fromJson(new JSONObject((String) e.getValue())));
                } catch (Exception ignored) {
                }
            }
        }
        return out;
    }

    public static boolean hasAnyWidgetOf(Context ctx, String type) {
        for (WidgetConfig c : allWidgets(ctx)) {
            if (type.equals(c.type)) return true;
        }
        return false;
    }

    // ---------- المهام (قائمة عامة تشاركها ودجات المهام) ----------

    public static List<boolean[]> rawTasks(Context ctx) {
        // كل عنصر: [نص, منجز؟] كنصين متتاليين لتجنب فئات إضافية
        List<boolean[]> meta = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString("tasks", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t = arr.optJSONObject(i);
                if (t != null) meta.add(new boolean[]{t.optBoolean("done", false)});
            }
        } catch (Exception ignored) {
        }
        return meta;
    }

    public static List<String> taskTexts(Context ctx) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString("tasks", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t = arr.optJSONObject(i);
                if (t != null) out.add(t.optString("t", ""));
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public static List<Task> tasks(Context ctx) {
        List<Task> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString("tasks", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t = arr.optJSONObject(i);
                if (t != null) out.add(new Task(t.optString("t", ""), t.optBoolean("done", false)));
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public static void saveTasks(Context ctx, List<Task> tasks) {
        try {
            JSONArray arr = new JSONArray();
            for (Task t : tasks) {
                JSONObject o = new JSONObject();
                o.put("t", t.text);
                o.put("done", t.done);
                arr.put(o);
            }
            prefs(ctx).edit().putString("tasks", arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    /** مهمة بسيطة: نص + حالة إنجاز. */
    public static class Task {
        public String text;
        public boolean done;

        public Task(String text, boolean done) {
            this.text = text;
            this.done = done;
        }
    }

    // ---------- إعدادات عامة ----------

    public static int themeMode(Context ctx) {
        return prefs(ctx).getInt("theme_mode", 0); // 0 تلقائي، 1 فاتح، 2 داكن
    }

    public static void setThemeMode(Context ctx, int mode) {
        prefs(ctx).edit().putInt("theme_mode", mode).apply();
    }

    // ---------- نسخ احتياطي ----------

    public static String exportAll(Context ctx) {
        try {
            JSONObject o = new JSONObject();
            o.put("kind", "kawkap-widgets-backup");
            o.put("version", 1);
            java.util.Map<String, ?> all = prefs(ctx).getAll();
            JSONObject data = new JSONObject();
            for (java.util.Map.Entry<String, ?> e : all.entrySet()) {
                Object v = e.getValue();
                if (v instanceof Integer) data.put(e.getKey(), (int) v);
                else if (v instanceof Boolean) data.put(e.getKey(), (boolean) v);
                else if (v instanceof String) data.put(e.getKey(), (String) v);
            }
            o.put("data", data);
            return o.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    public static boolean importAll(Context ctx, String json) {
        try {
            JSONObject o = new JSONObject(json);
            if (!"kawkap-widgets-backup".equals(o.optString("kind"))) return false;
            JSONObject data = o.optJSONObject("data");
            if (data == null) return false;
            SharedPreferences.Editor ed = prefs(ctx).edit();
            ed.clear();
            java.util.Iterator<String> keys = data.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                Object v = data.get(k);
                if (v instanceof Integer) ed.putInt(k, (int) v);
                else if (v instanceof Boolean) ed.putBoolean(k, (boolean) v);
                else if (v instanceof String) ed.putString(k, (String) v);
            }
            ed.apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
