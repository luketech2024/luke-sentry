package com.luke.sentry.sdk.event;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * 监听管理器
 */
public class SentryEventManager {

    /**
     * 事件监听者
     */
    private static final HashMap<SentryEventType, Set<SentryListner>> listeners = new HashMap<>();

    /**
     * 订阅
     * @param
     */
    public synchronized static void subscribe(SentryListner listner, SentryEventType ... types) {
        for (SentryEventType type : types) {
            listeners.computeIfAbsent(type, t -> new HashSet<>());
            listeners.get(type).add(listner);
        }
    }

    /**
     * 取消订阅
     * @param listner
     */
    public synchronized static void unsubscribe(SentryListner listner, SentryEventType ... types) {
        for (SentryEventType type : types) {
            Set<SentryListner> sentryListners = listeners.get(type);
            if (sentryListners != null) {
                sentryListners.remove(listner);
            }
        }
    }

    /**
     * 发布通知
     */
    public static void publish(EventObject eventObject) {
        Set<SentryListner> sentryListners = listeners.get(eventObject.getType());
        if (sentryListners != null) {
            sentryListners.parallelStream().forEach(s -> s.consumer(eventObject));
        }
    }
}
