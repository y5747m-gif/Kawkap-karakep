package com.kawkap.widgets;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

/**
 * TextView يدعم اختيار الخط وقت التشغيل من الخطوط المضمّنة في APK.
 * يُستخدم داخل الودجت لأن RemoteViews لا يستطيع تمرير كائن Typeface مباشرة،
 * ولأن مراجع @font في XML تحتاج أندرويد ٨+ بينما يدعم التطبيق أندرويد ٦+.
 */
public class FontTextView extends TextView {

    private String fontKey = "";

    public FontTextView(Context context) {
        super(context);
    }

    public FontTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FontTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    /** يُنادى من RemoteViews.setString باسم الخط العربي أو الإنجليزي. */
    @android.view.RemotableViewMethod
    public void setFontKey(String key) {
        fontKey = key == null ? "" : key;
        Typeface tf = Fonts.typeface(getContext(), fontKey);
        setTypeface(tf == null ? Typeface.DEFAULT : tf);
    }

    public String getFontKey() {
        return fontKey;
    }
}
