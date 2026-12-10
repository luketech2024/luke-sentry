package com.luke.sentry.server.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * k8s 中pod容器指标
 */
@Data
public class KubePodInfo implements Serializable {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用说明
     */
    private String appNote;

    /**
     * pod容器名称集合
     */
    private Map<String, String> pods;

    /**
     * 容器数量
     */
    private String podCount;

    /**
     * CPU 申请的资源大小
     */
    private String cpuRequests;

    /**
     * CPU 最大资源限制
     */
    private String cpuLimits;

    /**
     * memory 申请的资源大小
     */
    private String memoryRequests;

    /**
     * memory 最大资源限制
     */
    private String memoryLimits;
}
