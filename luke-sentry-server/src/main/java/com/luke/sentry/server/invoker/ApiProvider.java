package com.luke.sentry.server.invoker;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

/**
 * API 服务提供者
 */
public class ApiProvider {

    /**
     * 所有的controller
     */
    private static final Map<String, ApiInvoker> allController = new ConcurrentHashMap<>();

    /**
     * URL 规则匹配器
     */
    public static final PathMatcher pathMatcher = new AntPathMatcher();

    /**
     * 查找服务提供者
     * @param url
     * @return
     */
    public static ApiInvoker lookup(String url) {
        // URLUtil.normalize(url); 地址补全
        // 精准查找
        ApiInvoker apiInvoker = allController.get(url);
        if (apiInvoker == null) {
            // 通配符查找
            apiInvoker = allController.keySet().stream().filter(f -> pathMatcher.match(f, url)).findFirst().map(m -> allController.get(m)).orElse(null);
        }
        return apiInvoker;
    }

    /**
     * 添加服务提供者
     * @param url
     * @param apiInvoker
     */
    public static void addProvider(String url, ApiInvoker apiInvoker) {
        allController.put(url, apiInvoker);
    }
}
