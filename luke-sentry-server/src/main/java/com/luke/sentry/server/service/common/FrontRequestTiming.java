package com.luke.sentry.server.service.common;

/**
 * 前端上报请求在 Netty→项目程→Controller→写入队列 链路上的时间点（仅当前 worker 线程一次请求内有效）。
 * 须在 {@link com.luke.sentry.server.netty.handler.HttpService#process} 结束时 {@link #clear()}。
 */
public final class FrontRequestTiming {

    private static final ThreadLocal<Long> NETTY_BODY_READY_MS = new ThreadLocal<>();
    private static final ThreadLocal<Long> WORK_THREAD_ENTRY_MS = new ThreadLocal<>();
    private static final ThreadLocal<Long> LAST_ENQUEUE_MS = new ThreadLocal<>();

    private FrontRequestTiming() {
    }

    /**
     * @param nettyBodyReadyMs IO 线程在把 FullHttpRequest body 转成 String 之后打的墙钟（毫秒）
     */
    public static void onProcessBegin(long nettyBodyReadyMs) {
        NETTY_BODY_READY_MS.set(nettyBodyReadyMs);
        WORK_THREAD_ENTRY_MS.set(System.currentTimeMillis());
    }

    public static void recordEnqueueTimeMs(long enqueueTimeMs) {
        LAST_ENQUEUE_MS.set(enqueueTimeMs);
    }

    public static Long getNettyBodyReadyMs() {
        return NETTY_BODY_READY_MS.get();
    }

    public static Long getWorkThreadEntryMs() {
        return WORK_THREAD_ENTRY_MS.get();
    }

    public static Long getLastEnqueueTimeMs() {
        return LAST_ENQUEUE_MS.get();
    }

    public static void clear() {
        NETTY_BODY_READY_MS.remove();
        WORK_THREAD_ENTRY_MS.remove();
        LAST_ENQUEUE_MS.remove();
    }
}
