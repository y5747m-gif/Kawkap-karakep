package com.kawkap.widgets;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextClock;

/** TextClock بخط قابل للاختيار وقت التشغيل — للأشكال الخرافية للساعة. */
public class FontTextClock extends TextClock {

    private String fontKey = "";

    public FontTextClock(Context context) {
        super(context);
    }

    public FontTextClock(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FontTextClock(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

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
