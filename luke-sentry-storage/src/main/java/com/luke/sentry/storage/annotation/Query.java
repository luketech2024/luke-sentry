package com.luke.sentry.storage.annotation;

import com.luke.sentry.common.db.SqlCondition;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Query {

    String alias() default "";

    SqlCondition condition();
}
