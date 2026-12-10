package com.luke.sentry.server.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


/**
 * 异步任务执行器
 */
public class AsyncExecutor {


    /**
     * 异步线程池
     */
    public static final ExecutorService executor;

    static {
        int maxPoolSize = 40;
        executor = new ThreadPoolExecutor(maxPoolSize, maxPoolSize,
                0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(), new ThreadPoolExecutor.CallerRunsPolicy());
    }
}
