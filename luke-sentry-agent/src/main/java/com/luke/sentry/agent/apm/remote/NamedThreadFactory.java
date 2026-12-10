package com.luke.sentry.agent.apm.remote;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自定义线程工厂
 */
public class NamedThreadFactory implements ThreadFactory {

    private static final AtomicInteger BOOT_SERVICE_SEQ = new AtomicInteger(0);

    private final AtomicInteger threadSeq = new AtomicInteger(0);

    private final String namePrefix;

    public NamedThreadFactory(String name) {
        this.namePrefix = "SentryAgent-" + BOOT_SERVICE_SEQ.incrementAndGet() + "-" + name + "-";
    }

    public Thread newThread(Runnable r) {
        Thread t = new Thread(r, this.namePrefix + this.threadSeq.getAndIncrement());
        t.setDaemon(true);
        return t;
    }
}
