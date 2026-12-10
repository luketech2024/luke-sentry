package com.luke.sentry.storage.annotation;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PointTab {

    String prefix() default "";

    String suffix() default "";
}
