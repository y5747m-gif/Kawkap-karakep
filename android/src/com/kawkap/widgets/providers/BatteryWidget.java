package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Battery — فئة استقبال بسيطة تحدد نوعها. */
public class BatteryWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.BATTERY;
    }
}
