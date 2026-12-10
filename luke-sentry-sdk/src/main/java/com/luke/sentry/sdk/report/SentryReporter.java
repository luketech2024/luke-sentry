package com.luke.sentry.sdk.report;

import com.luke.sentry.sdk.config.SentryConfig;
import com.luke.sentry.sdk.entity.JvmEntity;
import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryEventType;
import com.luke.sentry.sdk.utils.ApiMonitorLogger;
import com.luke.sentry.sdk.utils.JsonUtil;
import com.luke.sentry.sdk.utils.JvmMonitorLogger;

/**
 * 监控数据统一出口。根据 {@link SentryConfig#reporter()} 写日志文件和/或通过 HTTP 直连上报服务端。
 */
public final class SentryReporter {

    private static final String API_PATH = "/agent/backApi/submit";
    private static final String JVM_PATH = "/agent/jvm/submit";

    private SentryReporter() {
    }

    /**
     * 上报接口调用、应用启停等事件
     */
    public static void report(EventObject event) {
        if (event == null) {
            return;
        }
        if (SentryConfig.logEnabled()) {
            ApiMonitorLogger.getLogger().info(JsonUtil.toJsonString(event));
        }
        // 服务端 HTTP 通道只接收接口调用事件；应用启停通过 JVM 指标中的 START/END 体现
        if (event.getType() == SentryEventType.api_invoke && Http.API != null) {
            Http.API.offer(event.getObj());
        }
    }

    /**
     * 上报 JVM 指标
     */
    public static void reportJvm(JvmEntity entity) {
        if (entity == null) {
            return;
        }
        if (SentryConfig.logEnabled()) {
            JvmMonitorLogger.getLogger().info(JsonUtil.toJsonString(entity));
        }
        if (Http.JVM != null) {
            Http.JVM.offer(entity);
        }
    }

    /**
     * 延迟初始化：仅在启用 http 上报时创建后台线程
     */
    private static final class Http {
        static final HttpReporter API;
        static final HttpReporter JVM;

        static {
            String serverUrl = SentryConfig.serverUrl();
            if (SentryConfig.httpEnabled() && serverUrl != null) {
                API = new HttpReporter(serverUrl, API_PATH, true, "luke-sentry-api-reporter");
                JVM = new HttpReporter(serverUrl, JVM_PATH, false, "luke-sentry-jvm-reporter");
            } else {
                if (SentryConfig.httpEnabled()) {
                    System.err.println("[luke-sentry] reporter=http but luke.sentry.server-url is not set, http reporting disabled");
                }
                API = null;
                JVM = null;
            }
        }
    }
}
