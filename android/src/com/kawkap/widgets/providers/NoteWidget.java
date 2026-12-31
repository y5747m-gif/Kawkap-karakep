package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Note — فئة استقبال بسيطة تحدد نوعها. */
public class NoteWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.NOTE;
    }
}
