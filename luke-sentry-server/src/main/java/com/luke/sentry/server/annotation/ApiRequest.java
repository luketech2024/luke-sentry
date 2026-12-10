package com.luke.sentry.server.annotation;

import java.lang.annotation.*;

/**
 * API请求处理注解
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiRequest {

    /**
     * 请求地址
     * @return
     */
    String value();

    /**
     * 说明
     * @return
     */
    String note() default "";
}
