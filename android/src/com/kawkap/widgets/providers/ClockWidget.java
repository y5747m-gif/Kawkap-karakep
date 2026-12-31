package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Clock — فئة استقبال بسيطة تحدد نوعها. */
public class ClockWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.CLOCK;
    }
}
