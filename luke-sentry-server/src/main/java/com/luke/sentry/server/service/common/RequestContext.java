package com.luke.sentry.server.service.common;

import io.netty.handler.codec.http.HttpHeaders;

public class RequestContext {

    private static ThreadLocal<HttpHeaders> headersThreadLocal = new InheritableThreadLocal<>();

    public static void setHead(HttpHeaders head) {
        headersThreadLocal.set(head);
    }

    public static HttpHeaders getHead() {
        return headersThreadLocal.get();
    }

    public static void clean() {
        if (headersThreadLocal != null) {
            headersThreadLocal.remove();
        }
    }
}
