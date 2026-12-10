package com.luke.sentry.sdk.annotation;

import java.lang.annotation.*;

/**
 * Api监控注解
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface ApiMonitor {

    /**
     * 接口说明
     * @return
     */
    String note();

    boolean obtainArgs() default true;

    boolean obtainReturn() default true;
}
