package com.luke.sentry.sdk.event;

import com.luke.sentry.sdk.ApiEntity;
import com.luke.sentry.sdk.AppMeta;

public enum SentryEventType {

    start("app_start", AppMeta.class),

    stop("app_stop", AppMeta.class),

    api_invoke("api_invoke", ApiEntity.class),

    ;

    private String keyword;

    private Class<?> objCls;

    SentryEventType(String keyword, Class objCls) {
        this.keyword = keyword;
        this.objCls = objCls;
    }

    public EventObject getEventObj(Object obj) {
        return new EventObject(this, obj);
    }
}
