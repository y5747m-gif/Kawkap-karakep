package com.kawkap.widgets;

import org.json.JSONObject;

/**
 * إعدادات الودجت بالكامل. كل القيم قابلة للتخصيص من الاستوديو.
 * تُحفظ بصيغة JSON في التخزين المحلي.
 */
public class WidgetConfig {

    // عام
    public int widgetId = -1;
    public String type = "clock";
    public String name = "";

    // الخلفية
    public int bgMode = 0;            // 0 = لون واحد، 1 = تدرّج لوني
    public String bgColor = "#087F5B";
    public String bgGradA = "#087F5B";
    public String bgGradB = "#12B886";
    public int gradAngle = 0;         // 0 عمودي، 1 أفقي، 2 قطري، 3 قطري معكوس
    public int bgOpacity = 100;       // 20..100
    public int bgRadius = 22;         // 0..40 dp
    public int contentPad = 12;       // 4..24 dp
    public boolean glass = true;      // تأثير الزجاج المصنفر (إطار مضيء + لمعة + ظل ناعم)

    // النصوص
    public String textColor = "#FFFFFF";
    public int textSizePct = 100;     // 60..200
    public int fontIndex = 0;         // 0 = النظام، 1..11 عربية، 12..20 إنجليزية
    public boolean bold = true;

    // أشكال متقدمة
    public int clockStyle = 0;        // 0 زجاجي، 1 نيون، 2 حلقة، 3 منفصل، 4 تناظري، 5 كومكس
    public int batteryStyle = 0;      // 0 شريط، 1 بطارية واقعية، 2 حلقة، 3 شرائح، 4 نصف دائرة
    public String comicText = "أنت البطل اليوم! 🦸";
    public int comicBadge = 0;        // 0..5
    public int align = 0;             // 0 مركز، 1 بداية

    // خصائص كل نوع
    public boolean showSeconds = false;
    public boolean use24h = true;
    public boolean showDateLine = true;
    public String labelText = "";

    public int dateStyle = 0;         // 0 كامل، 1 مختصر، 2 يوم فقط

    public boolean showBar = true;
    public boolean showBatteryIcon = true;
    public String batteryLabel = "البطارية";

    public String noteTitle = "ملاحظة";
    public String noteText = "اكتب ملاحظتك هنا…";

    public String counterLabel = "عدّاد";
    public int counterValue = 0;
    public int counterGoal = 8;
    public int counterStep = 1;
    public boolean showGoal = true;

    public long targetMillis = 0L;
    public String countdownTitle = "العد التنازلي";
    public String endText = "انتهى الوقت!";

    public boolean showNextTask = true;

    public int quoteSet = 0;
    public boolean showQuoteAuthor = true;

    public static WidgetConfig draftFor(String type) {
        WidgetConfig c = new WidgetConfig();
        c.type = type;
        c.bgRadius = 26;
        c.contentPad = 14;
        switch (type) {
            case "clock":
                c.name = "ساعتي";
                c.bgMode = 1; c.bgGradA = "#0B2447"; c.bgGradB = "#19376D";
                c.bgOpacity = 62;
                break;
            case "date":
                c.name = "التاريخ";
                c.bgMode = 1; c.bgGradA = "#3F2E3E"; c.bgGradB = "#6B4F6B";
                c.bgOpacity = 60;
                break;
            case "battery":
                c.name = "البطارية";
                c.bgColor = "#12463A";
                c.bgOpacity = 60;
                break;
            case "note":
                c.name = "ملاحظة سريعة";
                c.bgColor = "#FFF7D6";
                c.textColor = "#463300";
                c.bgOpacity = 72;
                break;
            case "counter":
                c.name = "عدّادي";
                c.bgMode = 1; c.bgGradA = "#5B1A82"; c.bgGradB = "#9D38C4";
                c.bgOpacity = 62;
                c.counterLabel = "كوب الماء";
                c.counterGoal = 8;
                break;
            case "countdown":
                c.name = "العد التنازلي";
                c.bgMode = 1; c.bgGradA = "#7B2424"; c.bgGradB = "#C44A3C";
                c.bgOpacity = 62;
                c.countdownTitle = "عيد ميلادي";
                c.targetMillis = System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000;
                break;
            case "tasks":
                c.name = "مهام اليوم";
                c.bgMode = 1; c.bgGradA = "#0A6E5C"; c.bgGradB = "#12B886";
                c.bgOpacity = 60;
                break;
            case "quote":
                c.name = "اقتباس اليوم";
                c.bgMode = 1; c.bgGradA = "#1F2937"; c.bgGradB = "#3B556E";
                c.bgOpacity = 62;
                break;
            case "comic":
                c.name = "كومكس";
                c.bgMode = 1; c.bgGradA = "#F59E0B"; c.bgGradB = "#EF4444";
                c.textColor = "#FFFFFF";
                c.bgOpacity = 88;
                c.fontIndex = 10; // لاله زار — خط عرض كومكس عربي
                c.comicText = "أنت البطل اليوم! 🦸";
                break;
        }
        return c;
    }

    public WidgetConfig copy() {
        try {
            return fromJson(new JSONObject(toJson().toString()));
        } catch (Exception e) {
            WidgetConfig c = new WidgetConfig();
            c.type = type;
            return c;
        }
    }

    public JSONObject toJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("widgetId", widgetId);
            o.put("type", type);
            o.put("name", name);
            o.put("bgMode", bgMode);
            o.put("bgColor", bgColor);
            o.put("bgGradA", bgGradA);
            o.put("bgGradB", bgGradB);
            o.put("gradAngle", gradAngle);
            o.put("bgOpacity", bgOpacity);
            o.put("bgRadius", bgRadius);
            o.put("contentPad", contentPad);
            o.put("glass", glass);
            o.put("textColor", textColor);
            o.put("textSizePct", textSizePct);
            o.put("fontIndex", fontIndex);
            o.put("bold", bold);
            o.put("align", align);
            o.put("clockStyle", clockStyle);
            o.put("batteryStyle", batteryStyle);
            o.put("comicText", comicText);
            o.put("comicBadge", comicBadge);
            o.put("showSeconds", showSeconds);
            o.put("use24h", use24h);
            o.put("showDateLine", showDateLine);
            o.put("labelText", labelText);
            o.put("dateStyle", dateStyle);
            o.put("showBar", showBar);
            o.put("showBatteryIcon", showBatteryIcon);
            o.put("batteryLabel", batteryLabel);
            o.put("noteTitle", noteTitle);
            o.put("noteText", noteText);
            o.put("counterLabel", counterLabel);
            o.put("counterValue", counterValue);
            o.put("counterGoal", counterGoal);
            o.put("counterStep", counterStep);
            o.put("showGoal", showGoal);
            o.put("targetMillis", targetMillis);
            o.put("countdownTitle", countdownTitle);
            o.put("endText", endText);
            o.put("showNextTask", showNextTask);
            o.put("quoteSet", quoteSet);
            o.put("showQuoteAuthor", showQuoteAuthor);
            return o;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static WidgetConfig fromJson(JSONObject o) {
        WidgetConfig c = new WidgetConfig();
        try {
            c.widgetId = o.optInt("widgetId", -1);
            c.type = o.optString("type", "clock");
            c.name = o.optString("name", "");
            c.bgMode = o.optInt("bgMode", 0);
            c.bgColor = o.optString("bgColor", "#087F5B");
            c.bgGradA = o.optString("bgGradA", "#087F5B");
            c.bgGradB = o.optString("bgGradB", "#12B886");
            c.gradAngle = o.optInt("gradAngle", 0);
            c.bgOpacity = o.optInt("bgOpacity", 100);
            c.bgRadius = o.optInt("bgRadius", 22);
            c.contentPad = o.optInt("contentPad", 12);
            c.glass = o.optBoolean("glass", true);
            c.textColor = o.optString("textColor", "#FFFFFF");
            c.textSizePct = o.optInt("textSizePct", 100);
            c.fontIndex = o.optInt("fontIndex", 0);
            c.bold = o.optBoolean("bold", true);
            c.align = o.optInt("align", 0);
            c.clockStyle = o.optInt("clockStyle", 0);
            c.batteryStyle = o.optInt("batteryStyle", 0);
            c.comicText = o.optString("comicText", "أنت البطل اليوم! 🦸");
            c.comicBadge = o.optInt("comicBadge", 0);
            c.showSeconds = o.optBoolean("showSeconds", false);
            c.use24h = o.optBoolean("use24h", true);
            c.showDateLine = o.optBoolean("showDateLine", true);
            c.labelText = o.optString("labelText", "");
            c.dateStyle = o.optInt("dateStyle", 0);
            c.showBar = o.optBoolean("showBar", true);
            c.showBatteryIcon = o.optBoolean("showBatteryIcon", true);
            c.batteryLabel = o.optString("batteryLabel", "البطارية");
            c.noteTitle = o.optString("noteTitle", "ملاحظة");
            c.noteText = o.optString("noteText", "اكتب ملاحظتك هنا…");
            c.counterLabel = o.optString("counterLabel", "عدّاد");
            c.counterValue = o.optInt("counterValue", 0);
            c.counterGoal = o.optInt("counterGoal", 8);
            c.counterStep = o.optInt("counterStep", 1);
            c.showGoal = o.optBoolean("showGoal", true);
            c.targetMillis = o.optLong("targetMillis", 0L);
            c.countdownTitle = o.optString("countdownTitle", "العد التنازلي");
            c.endText = o.optString("endText", "انتهى الوقت!");
            c.showNextTask = o.optBoolean("showNextTask", true);
            c.quoteSet = o.optInt("quoteSet", 0);
            c.showQuoteAuthor = o.optBoolean("showQuoteAuthor", true);
        } catch (Exception ignored) {
        }
        return c;
    }
}
