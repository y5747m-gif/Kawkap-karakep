package com.kawkap.widgets;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.Build;

import java.util.HashMap;
import java.util.Map;

/** تحميل خطوط APK المضمّنة (res/font) مع تخزين مؤقت. */
final class Fonts {

    private static final Map<String, Typeface> CACHE = new HashMap<>();

    private Fonts() {
    }

    static Typeface typeface(Context ctx, String key) {
        if (key == null || key.isEmpty()) return null;
        Typeface cached = CACHE.get(key);
        if (cached != null) return cached;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null;
        try {
            Resources res = ctx.getResources();
            int id = res.getIdentifier(key, "font", ctx.getPackageName());
            if (id == 0) return null;
            Typeface tf = res.getFont(id);
            if (tf != null) CACHE.put(key, tf);
            return tf;
        } catch (Throwable t) {
            return null;
        }
    }
}
