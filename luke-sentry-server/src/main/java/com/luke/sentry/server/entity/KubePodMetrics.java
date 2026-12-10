package com.luke.sentry.server.entity;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Data;

/**
 * k8s 中pod容器指标
 */
@Data
public class KubePodMetrics implements Serializable {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * pod 容器名称
     */
    private String pod;

    /**
     * cpu 指标信息
     */
    private Map<Long, KubeResource> cpuMetrics = new ConcurrentHashMap<>();

    /**
     * 内存指标信息
     */
    private Map<Long, KubeResource> memoryMetrics = new ConcurrentHashMap<>();
}
