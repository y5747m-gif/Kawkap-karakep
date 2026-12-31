package com.kawkap.widgets;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

/** قراءة مستوى البطارية الحالي من الإرسال اللاصق للنظام. */
public final class BatteryReader {

    private BatteryReader() {
    }

    public static int currentLevel(Context ctx) {
        try {
            Intent sticky = ctx.registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (sticky != null) {
                int level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    return Math.round(level * 100f / scale);
                }
            }
            android.os.BatteryManager bm = (android.os.BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int v = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (v > 0 && v <= 100) return v;
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    /** حالة الشحن؟ */
    public static boolean charging(Context ctx) {
        try {
            Intent sticky = ctx.registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (sticky != null) {
                int status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                return status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}
