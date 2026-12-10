package com.luke.sentry.storage.repository;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.storage.config.SentryProperties;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PromTemplate {

    public static final String SUCCESS = "success";
    public static final String QUERY = "query";
    public static final String MATCH = "match[]";
    public static final String SERIES = "series";
    public static final String QUERY_RANGE = "query_range";

    @Autowired
    private SentryProperties properties;

    /**主机系统信息*/
    public static final String NODE_UNAME_INFO = "node_uname_info";

    /**
     * url 地址
     */
    private static final Map<String, String> urlMap = new ConcurrentHashMap<>();


    public String getBaseUrl(String project) {
        return urlMap.computeIfAbsent(project, k -> {
            SentryProperties.Prometheus cfg = properties.prometheusOf(k);
            if (!cfg.isEnabled() || StringUtils.isBlank(cfg.getUrl())) {
                log.warn("项目：{}，prometheus 未启用或未配置 url", k);
                throw new SentryException("Prometheus 未启用，请配置 luke-sentry.prometheus.enabled 和 url");
            }
            String url = StringUtils.removeEnd(cfg.getUrl().trim(), "/");
            return url.endsWith("/api/v1") ? url + "/" : url + "/api/v1/";
        });
    }

    private int timeout(String project) {
        return properties.prometheusOf(project).getTimeout();
    }


    public JSONArray matchPromResult(String projectKey, String format, long start, long end){
        Map<String, Object> params = new HashMap<>();
        params.put(MATCH,format);
        params.put("start", start);
        params.put("end", end);
        String jsonString = HttpUtil.get(getBaseUrl(projectKey).concat(SERIES), params, timeout(projectKey));
        JSONObject object = JSONObject.parseObject(jsonString);
        String status = (String) object.get("status");
        if(!"success".equals(status)) {
            log.error("prometheus请求失败，响应内容：{}", object.toJSONString());
            throw new RuntimeException("prometheus请求失败");
        }
        return object.getJSONArray("data");
    }

    public JSONObject query(String projectKey, String queryParams, long start, long end){
        Map<String, Object> params = new HashMap<>();
        params.put(QUERY, queryParams);
        params.put("start", start);
        params.put("end", end);
        String jsonString = HttpUtil.get(getBaseUrl(projectKey).concat(QUERY), params, timeout(projectKey));
        JSONObject object = JSONObject.parseObject(jsonString);
        String status = (String) object.get("status");
        if(!"success".equals(status)) {
            log.error("prometheus请求失败，响应内容：{}", object.toJSONString());
            throw new RuntimeException("prometheus请求失败");
        }
        JSONArray result = object.getJSONObject("data").getJSONArray("result");
        if (result == null || result.isEmpty()) {
            return null;
        }
        return result.getJSONObject(0);
    }


    public JSONArray queryRange(String projectKey, String queryParams, long start, long end, String step) {
        Map<String, Object> params = new HashMap<>();
        params.put(QUERY, queryParams);
        params.put("start", start);
        params.put("end", end);
        params.put("step", step);
        String jsonString = HttpUtil.get(getBaseUrl(projectKey).concat(QUERY_RANGE), params, timeout(projectKey));
        JSONObject object = JSONObject.parseObject(jsonString);
        String status = (String) object.get("status");
        if(!"success".equals(status)) {
            log.error("prometheus请求失败，响应内容：{}", object.toJSONString());
            throw new RuntimeException("prometheus请求失败");
        }
        JSONArray result = object.getJSONObject("data").getJSONArray("result");
        if (result == null || result.isEmpty()) {
            return null;
        }
        return result.getJSONObject(0).getJSONArray("values");
    }

}
