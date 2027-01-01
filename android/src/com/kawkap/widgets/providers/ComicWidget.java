package com.kawkap.widgets.providers;

import com.kawkap.widgets.WidgetProvider;
import com.kawkap.widgets.WidgetTypes;

/** ودجت كومكس — فئة استقبال تحدد نوعها. */
public class ComicWidget extends WidgetProvider {
    @Override
    public WidgetTypes type() {
        return WidgetTypes.COMIC;
    }
}
