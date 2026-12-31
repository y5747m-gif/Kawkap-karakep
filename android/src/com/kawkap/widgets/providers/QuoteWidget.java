package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Quote — فئة استقبال بسيطة تحدد نوعها. */
public class QuoteWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.QUOTE;
    }
}
