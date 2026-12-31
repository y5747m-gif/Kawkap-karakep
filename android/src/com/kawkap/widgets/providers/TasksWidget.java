package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت Tasks — فئة استقبال بسيطة تحدد نوعها. */
public class TasksWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.TASKS;
    }
}
