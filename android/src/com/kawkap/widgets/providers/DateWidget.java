package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Date — فئة استقبال بسيطة تحدد نوعها. */
public class DateWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.DATE;
    }
}
