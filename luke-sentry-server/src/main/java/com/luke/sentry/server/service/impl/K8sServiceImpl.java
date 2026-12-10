package com.luke.sentry.server.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.service.K8sService;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.storage.repository.PromTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class K8sServiceImpl implements K8sService {

    @Autowired
    private PromTemplate promTemplate;

    @Autowired
    private AppListService appListService;


    public Map<Long, String> getCpuRequests(String projectKey, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (kube_pod_container_resource_requests{job=\"kube-state-metrics\", namespace=~\"%s.*\", resource=\"cpu\", pod=\"%s\"})", projectKey, pod);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getLong(0), v -> v.getString(1)));
    }

    public Map<Long, String> getMemoryRequests(String projectKey, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (kube_pod_container_resource_requests{job=\"kube-state-metrics\", cluster=\"\", namespace=~\"%s.*\", resource=\"memory\", pod=\"%s\"})", projectKey, pod);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getLong(0), v -> {
            // bytes --> KB -- > MB
            String byteVal = v.getString(1);
            return new BigDecimal(byteVal).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).toPlainString();
        }));
    }

    public Map<Long, String> getMemoryLimits(String projectKey, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (kube_pod_container_resource_limits{job=\"kube-state-metrics\", cluster=\"\", namespace=~\"%s.*\", resource=\"memory\", pod=\"%s\"})", projectKey, pod);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getLong(0), v -> {
            // bytes --> KB -- > MB
            String byteVal = v.getString(1);
            return new BigDecimal(byteVal).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).toPlainString();
        }));
    }

    public Map<Long, String> getCpuLimits(String projectKey, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (kube_pod_container_resource_limits{job=\"kube-state-metrics\", cluster=\"\", namespace=~\"%s.*\", resource=\"cpu\", pod=\"%s\"})", projectKey, pod);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getLong(0), v -> v.getString(1)));
    }

    /**
     * pod内存使用情况，单位：MB
     * @param projectKey
     * @param pod
     * @param start
     * @param end
     * @return
     */
    public Map<String, String> getMemoryUsage(String projectKey, String appName, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (container_memory_usage_bytes{job=\"kubelet\", cluster=\"\", namespace=~\"%s.*\", pod=\"%s\", container=~\"%s.*\"})", projectKey, pod, appName);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getString(0), v -> {
            // bytes --> KB -- > MB
            String byteVal = v.getString(1);

            return new BigDecimal(byteVal).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).divide(BigDecimal.valueOf(1024), 2, RoundingMode.CEILING).toPlainString();
        }, (o,n) -> n, LinkedHashMap::new));
    }

    @Override
    public Map<String, String> getMemoryUsage(String projectKey, PodBaseQuery query) {
        DateTime beginDateTime = DateUtil.parseDateTime(query.getBeginDateTime());
        DateTime endDateTime = DateUtil.parseDateTime(query.getEndDateTime());
        long start =  beginDateTime.getTime() / 1000;
        long end  = endDateTime.getTime() / 1000;
        String step = getStep(beginDateTime, endDateTime);
        return getMemoryUsage(projectKey, query.getAppName(), query.getPod(), start, end, step);
    }

    /**
     * 获取CPU使用比率
     * @param projectKey
     * @param pod
     * @param start
     * @param end
     * @return
     */
    public Map<String, String> getCpuUsage(String projectKey, String appName, String pod, long start, long end, String step) {
        String params = String.format("sum by(container) (irate(container_cpu_usage_seconds_total{job=\"kubelet\", cluster=\"\", namespace=~\"%s.*\", image!=\"\", pod=\"%s\", container=~\"%s.*\"}[4m]))", projectKey, pod, appName);
        JSONArray result = promTemplate.queryRange(projectKey, params, start, end, step);
        if (result == null) {
            return new HashMap<>();
        }
        return result.stream().map(m -> (JSONArray)m).collect(Collectors.toMap(k -> k.getString(0), v -> v.getString(1), (o,n) -> n, LinkedHashMap::new));
    }


    /**
     * 获取指定时间范围内在运行的Pod容器名称
     * 示例：{"container":"order-service","image":"registry.example.com/order-service:1.0.0","pod":"order-service-7d9f8c6b5-x2k4p",...}
     * @param projectKey
     * @param start
     * @param end
     * @return
     */
    public Map<String, String> getPodList(String projectKey, String appName, long start, long end) {
        String format = String.format("kube_pod_info{namespace=~\"%s.*\", pod=~\"%s.*\"}", projectKey, appName);
        JSONArray promResult = promTemplate.matchPromResult(projectKey, format, start, end);
        return promResult.stream().map(m -> (JSONObject)m)
                .collect(Collectors.toMap(k -> k.getString("pod"),
                        v -> String.join("，", "Node节点：".concat((String)v.getOrDefault("node", "未知")), "PodIP：".concat((String)v.getOrDefault("pod_ip", "未知"))),
                        (o,n) -> n));
    }

    public Map<String, String> getPodIps(String projectKey, String instanceName, long start, long end) {
        String format = String.format("kube_pod_info{namespace=~\"%s.*\", pod=~\"%s.*\"}", projectKey, instanceName);
        JSONArray promResult = promTemplate.matchPromResult(projectKey, format, start, end);
        return promResult.stream().map(m -> (JSONObject)m)
                .collect(Collectors.toMap(k -> k.getString("pod"),
                        v ->  (String) v.getOrDefault("pod_ip", "未知"),
                        (o,n) -> n));
    }

    @Override
    public KubePodInfo getPodInfo(String projectKey, AppBaseQuery query) {
        KubePodInfo kubePodInfo = new KubePodInfo();
        kubePodInfo.setAppName(query.getAppName());
        kubePodInfo.setAppNote(appListService.getAppByName(query.getAppName()).getAppNote());
        DateTime beginDateTime = DateUtil.parseDateTime(query.getBeginDateTime());
        DateTime endDateTime = DateUtil.parseDateTime(query.getEndDateTime());
        long start =  beginDateTime.getTime() / 1000;
        long end  = endDateTime.getTime() / 1000;
        Map<String, String> pods = getPodList(projectKey, query.getAppName(), start, end);
        kubePodInfo.setPods(pods);
        if (pods == null || pods.isEmpty()) {
            kubePodInfo.setCpuRequests("0");
            kubePodInfo.setCpuLimits("0");
            kubePodInfo.setMemoryRequests("0");
            kubePodInfo.setMemoryLimits("0");
        } else {
            pods.entrySet().parallelStream().forEach(pod -> {
               // 查询重启次数与原因
                int total = restartsTotal(projectKey, query.getAppName(), pod.getKey(), start, end);
                String reason = terminatedReason(projectKey, query.getAppName(), pod.getKey(), start, end);
                pod.setValue(String.join("，", pod.getValue(), "重启次数：" + total, "重启原因：" + reason));
            });
            String firstPod = pods.keySet().stream().findFirst().get();
            String step = getStep(beginDateTime, endDateTime);
            Map<Long, String> cpuRequests = getCpuRequests(projectKey, firstPod, start, end, step);
            kubePodInfo.setCpuRequests(cpuRequests.values().stream().findFirst().orElse("0"));
            Map<Long, String> cpuLimits = getCpuLimits(projectKey, firstPod, start, end, step);
            kubePodInfo.setCpuLimits(cpuLimits.values().stream().findFirst().orElse("0"));
            Map<Long, String> memoryRequests = getMemoryRequests(projectKey, firstPod, start, end, step);
            kubePodInfo.setMemoryRequests(memoryRequests.values().stream().findFirst().orElse("0"));
            Map<Long, String> memoryLimits = getMemoryLimits(projectKey, firstPod, start, end, step);
            kubePodInfo.setMemoryLimits(memoryLimits.values().stream().findFirst().orElse("0"));
        }
        return kubePodInfo;
    }

    @Override
    public Map<String, String> getCpuUsage(String projectKey, PodBaseQuery query) {
        DateTime beginDateTime = DateUtil.parseDateTime(query.getBeginDateTime());
        DateTime endDateTime = DateUtil.parseDateTime(query.getEndDateTime());
        long start =  beginDateTime.getTime() / 1000;
        long end  = endDateTime.getTime() / 1000;
        String step = getStep(beginDateTime, endDateTime);
        return getCpuUsage(projectKey,  query.getAppName(), query.getPod(), start, end, step);
    }

    /**
     * kube_pod_container_status_restarts_total
     * @param projectKey
     * @param appName
     * @param pod
     * @param start
     * @param end
     * @return
     */
    @Override
    public int restartsTotal(String projectKey, String appName, String pod, long start, long end) {
        String format = String.format("kube_pod_container_status_restarts_total{namespace=~\"%s.*\", pod=\"%s\"}", projectKey, pod);
        JSONObject promResult = promTemplate.query(projectKey, format, start, end);
        JSONArray valueObj;
        if (promResult == null ||  (valueObj = promResult.getJSONArray("value")) == null) {
            return 0;
        }
        return  valueObj.getIntValue(1);
    }

    @Override
    public String terminatedReason(String projectKey, String appName, String pod, long start, long end) {
        String format = String.format("kube_pod_container_status_last_terminated_reason{namespace=~\"%s.*\", pod=\"%s\"}>0", projectKey, pod);
        JSONObject promResult = promTemplate.query(projectKey, format, start, end);
        JSONObject metric;
        if (promResult == null || (metric = promResult.getJSONObject("metric")) == null) {
            return "-";
        }
        return metric.getString("reason");
    }

    /**
     * 根据起止时间 计算步长
     * @param beginDateTime
     * @param endDatetime
     * @return
     */
    public String getStep(DateTime beginDateTime, DateTime endDatetime) {
        long betweenMinute = DateUtil.between(beginDateTime, endDatetime, DateUnit.MINUTE);
        if (betweenMinute <= 30) {
            return "1m";
        } else if (betweenMinute <= 150) {
            return "5m";
        } else if (betweenMinute <= 300) {
            return "10m";
        } else if (betweenMinute <= 450) {
            return "15m";
        } else if (betweenMinute <= 900) {
            return "30m";
        } else if (betweenMinute <= 1800){
            return "1h";
        } else if (betweenMinute <= 3600) {
            return "2h";
        } else if (betweenMinute <= 7200) {
            return "4h";
        } else if (betweenMinute <= 14400) {
            return "8h";
        } else if (betweenMinute <= 21600) {
            return "12h";
        } else {
            return "1d";
        }
    }
}
