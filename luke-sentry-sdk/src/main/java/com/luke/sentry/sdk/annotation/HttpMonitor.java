package com.luke.sentry.sdk.annotation;

import java.lang.annotation.*;

/**
 * @HttpMonitor(value = {@Api(url = "xx", note = "yy"), @Api(url = "aa", note = "bb")})
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface HttpMonitor {

    Api[] value();

    boolean obtainArgs() default false;

    boolean obtainReturn() default false;
}
