package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Counter — فئة استقبال بسيطة تحدد نوعها. */
public class CounterWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.COUNTER;
    }
}
