package com.luke.sentry.server.service;

import com.luke.sentry.server.entity.AppBaseQuery;
import com.luke.sentry.server.entity.KubePodInfo;
import com.luke.sentry.server.entity.PodBaseQuery;
import java.util.Map;

public interface K8sService {


    KubePodInfo getPodInfo(String projectKey, AppBaseQuery query);

    /**
     * kube_pod_container_status_restarts_total
     * kube_pod_container_status_restarts_total{container="order-service",job="kube-state-metrics",namespace="default",pod="order-service-7d9f8c6b5-x2k4p"}
     *
     * kube_pod_container_status_last_terminated_reason
     *
     * kube_pod_container_status_terminated;
     */
    int restartsTotal(String projectKey, String appName, String pod, long start, long end);

    /**
     * pod容器关闭原因：
     */
    String terminatedReason(String projectKey, String appName, String pod, long start, long end);

    /**
     * 获取Pod容器名称
     * @param projectKey
     * @param start
     * @param end
     * @return
     */
    Map<String, String> getPodList(String projectKey, String appName, long start, long end);

    Map<String, String> getMemoryUsage(String projectKey, String appName, String pod, long start, long end, String step);

    Map<String, String> getMemoryUsage(String projectKey, PodBaseQuery query);

    Map<Long, String> getMemoryRequests(String projectKey, String pod, long start, long end, String step);

    Map<Long, String> getMemoryLimits(String projectKey, String pod, long start, long end, String step);

    Map<Long, String> getCpuLimits(String projectKey, String pod, long start, long end, String step);

    Map<String, String> getCpuUsage(String projectKey, String appName, String pod, long start, long end, String step);

    Map<String, String> getCpuUsage(String projectKey, PodBaseQuery query);

    Map<Long, String> getCpuRequests(String projectKey, String pod, long start, long end, String step);

    Map<String, String> getPodIps(String projectKey, String instanceName, long start, long end);

}
