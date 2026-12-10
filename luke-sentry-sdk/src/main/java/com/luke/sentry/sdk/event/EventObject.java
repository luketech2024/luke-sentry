package com.luke.sentry.sdk.event;

public class EventObject {

    private SentryEventType type;

    private Object obj;

    public EventObject(SentryEventType type, Object obj) {
        this.type = type;
        this.obj = obj;
    }

    public Object getObj() {
        return obj;
    }

    public SentryEventType getType() {
        return type;
    }
}
