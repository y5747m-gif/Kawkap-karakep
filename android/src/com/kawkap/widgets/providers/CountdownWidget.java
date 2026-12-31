package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Countdown — فئة استقبال بسيطة تحدد نوعها. */
public class CountdownWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.COUNTDOWN;
    }
}
