package com.luke.sentry.storage.config;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * luke-sentry 外部组件配置。
 *
 * <p>Influx / Prometheus / SkyWalking 使用全局默认配置，可在 {@code luke-sentry.projects.<projectKey>} 下按项目覆盖：
 * <pre>
 * luke-sentry:
 *   influx:
 *     url: http://localhost:8086
 *   projects:
 *     order:
 *       influx:
 *         url: http://influx-order:8086
 * </pre>
 */
@Data
@ConfigurationProperties(prefix = "luke-sentry")
public class SentryProperties {

    /**
     * 未登记项目的应用上报数据时，自动归入的项目；为空时丢弃这类数据。
     */
    private String autoRegisterProject = "default";

    private Influx influx = new Influx();

    private Prometheus prometheus = new Prometheus();

    private Skywalking skywalking = new Skywalking();

    /**
     * 按项目覆盖的配置，key 为 projectKey。
     */
    private Map<String, ProjectOverride> projects = new LinkedHashMap<>();

    public Influx influxOf(String project) {
        ProjectOverride o = projects.get(project);
        return o != null && o.getInflux() != null && StringUtils.isNotBlank(o.getInflux().getUrl()) ? o.getInflux() : influx;
    }

    public Prometheus prometheusOf(String project) {
        ProjectOverride o = projects.get(project);
        return o != null && o.getPrometheus() != null && StringUtils.isNotBlank(o.getPrometheus().getUrl()) ? o.getPrometheus() : prometheus;
    }

    public Skywalking skywalkingOf(String project) {
        ProjectOverride o = projects.get(project);
        return o != null && o.getSkywalking() != null && StringUtils.isNotBlank(o.getSkywalking().getUrl()) ? o.getSkywalking() : skywalking;
    }

    @Data
    public static class Influx {
        /** InfluxDB 1.x HTTP 地址 */
        private String url = "http://localhost:8086";
        private String username;
        private String password;
    }

    @Data
    public static class Prometheus {
        /** 是否启用（K8s 资源监控依赖 Prometheus + kube-state-metrics） */
        private boolean enabled = false;
        /** Prometheus 地址，如 http://localhost:9090 */
        private String url;
        /** 请求超时毫秒 */
        private int timeout = 10000;
    }

    @Data
    public static class Skywalking {
        /** 是否启用链路详情查询 */
        private boolean enabled = false;
        /** SkyWalking OAP GraphQL 地址，如 http://localhost:12800/graphql */
        private String url;
    }

    @Data
    public static class ProjectOverride {
        private Influx influx;
        private Prometheus prometheus;
        private Skywalking skywalking;
    }
}
