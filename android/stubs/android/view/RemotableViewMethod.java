package android.view;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * نسخة تجميع فقط (compile-only) من تعليق الإطار المخفي
 * android.view.RemotableViewMethod. لا تُحزم داخل APK إطلاقًا؛
 * وقت التشغيل يُحلّ التعليق من مسار إقلاع أندرويد الحقيقي،
 * لذا تقبل RemoteViews استدعاء setFontKey على واجهات الودجت.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RemotableViewMethod {
}
