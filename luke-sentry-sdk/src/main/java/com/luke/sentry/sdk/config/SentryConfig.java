package com.luke.sentry.sdk.config;

/**
 * SDK 配置。每项依次读取：JVM 系统属性 → 环境变量 → 默认值。
 *
 * <table>
 *   <tr><th>系统属性</th><th>环境变量</th><th>说明</th></tr>
 *   <tr><td>luke.sentry.app-name</td><td>LUKE_SENTRY_APP_NAME</td><td>应用名，未配置时依次取 spring.application.name、app.id、project.name</td></tr>
 *   <tr><td>luke.sentry.reporter</td><td>LUKE_SENTRY_REPORTER</td><td>上报方式：log（默认，写日志由 filebeat 推 Kafka）、http（直连服务端）、both</td></tr>
 *   <tr><td>luke.sentry.server-url</td><td>LUKE_SENTRY_SERVER_URL</td><td>http 上报的服务端地址，如 http://sentry.example.com:8080</td></tr>
 * </table>
 */
public final class SentryConfig {

    public static final String REPORTER_LOG = "log";
    public static final String REPORTER_HTTP = "http";
    public static final String REPORTER_BOTH = "both";

    private SentryConfig() {
    }

    public static String get(String property, String defaultValue) {
        String v = System.getProperty(property);
        if (isBlank(v)) {
            v = System.getenv(property.toUpperCase().replace('.', '_').replace('-', '_'));
        }
        return isBlank(v) ? defaultValue : v.trim();
    }

    public static String appName() {
        String name = get("luke.sentry.app-name", null);
        if (name == null) {
            name = firstNonBlank(System.getProperty("spring.application.name"),
                    System.getProperty("app.id"),
                    System.getProperty("project.name"));
        }
        return name == null ? "unknown-app" : name;
    }

    public static String reporter() {
        return get("luke.sentry.reporter", REPORTER_LOG).toLowerCase();
    }

    public static boolean logEnabled() {
        String r = reporter();
        return !REPORTER_HTTP.equals(r);
    }

    public static boolean httpEnabled() {
        String r = reporter();
        return REPORTER_HTTP.equals(r) || REPORTER_BOTH.equals(r);
    }

    public static String serverUrl() {
        return get("luke.sentry.server-url", null);
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (!isBlank(v)) {
                return v.trim();
            }
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
