package com.luke.sentry.server.annotation;

import java.lang.annotation.*;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

/**
 * 请求控制器注解
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Component
@Documented
public @interface ApiController {

    /**
     * bean name
     * @return
     */
    @AliasFor(annotation = Component.class)
    String value() default "";

    /**
     * 请求根目录
     * @return
     */
    String urlPath();

    /**
     * 备注说明
     * @return
     */
    String note() default "";
}
