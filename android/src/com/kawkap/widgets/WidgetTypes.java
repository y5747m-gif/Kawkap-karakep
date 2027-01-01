package com.kawkap.widgets;

/** أنواع الودجت المتاحة مع فئة الاستقبال الخاصة بكل نوع. */
public enum WidgetTypes {
    CLOCK("clock", "ساعة رقمية", "⏰"),
    DATE("date", "التاريخ", "📅"),
    BATTERY("battery", "البطارية", "🔋"),
    NOTE("note", "ملاحظة", "📝"),
    COUNTER("counter", "عدّاد", "🔢"),
    COUNTDOWN("countdown", "عد تنازلي", "⏳"),
    TASKS("tasks", "المهام", "✅"),
    QUOTE("quote", "اقتباس اليوم", "💡"),
    COMIC("comic", "كومكس", "💥");

    public final String key;
    public final String title;
    public final String emoji;

    WidgetTypes(String key, String title, String emoji) {
        this.key = key;
        this.title = title;
        this.emoji = emoji;
    }

    public static WidgetTypes fromKey(String key) {
        if (key != null) {
            for (WidgetTypes t : values()) {
                if (t.key.equals(key)) return t;
            }
        }
        return CLOCK;
    }

    public String layoutName() {
        return "widget_" + key;
    }
}
