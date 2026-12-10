package com.luke.sentry.server.controller;

import com.luke.sentry.server.service.common.ApiEntityProcessor;
import com.luke.sentry.server.service.common.JvmMonitorProcessor;
import java.util.ArrayList;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.ApiEntity;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.UserIdInfo;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.server.entity.front.FrontMonitorEntity;
import com.luke.sentry.server.service.AppService;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.RequestContext;
import com.luke.sentry.server.util.IPUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
@ApiController(urlPath = "/agent", note = "信息采集")
public class CollectController {

    @Autowired
    private CollectService<ApiEntity> collectService;

    @Autowired
    private CollectService<FrontMonitorEntity> frontCollectService;

    @Autowired
    private AppService appService;

    @Autowired
    private ApiEntityProcessor apiEntityProcessor;

    @Autowired
    private JvmMonitorProcessor jvmMonitorProcessor;

    private String REQ_HEAD_AGENT = "User-Agent";

    @ApiRequest(value = "/backApi/submit", note = "后端监控数据上传")
    public boolean backApiSubmit(List<ApiEntity> entityList) {
        if (entityList == null || entityList.isEmpty()) {
            return true;
        }
        List<ApiEntity> processed = new ArrayList<>(entityList.size());
        for (ApiEntity entity : entityList) {
            ApiEntity item = apiEntityProcessor.process(entity);
            if (item != null) {
                processed.add(item);
            }
        }
        if (!processed.isEmpty()) {
            collectService.batchSubmit(processed);
        }
        return true;
    }

    @ApiRequest(value = "/jvm/submit", note = "JVM 指标上传（HTTP 直连）")
    public boolean jvmSubmit(String body) {
        if (StringUtils.isBlank(body)) {
            return true;
        }
        JSONArray array = JSON.parseArray(body);
        List<String> msgList = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            msgList.add(JSON.toJSONString(array.get(i)));
        }
        jvmMonitorProcessor.process(msgList);
        return true;
    }

    @ApiRequest(value = "/frontApi/batchSubmit", note = "前端监控数据上传")
    public boolean frontApiBatchSubmit(List<FrontMonitorEntity> entityList) {
        for (FrontMonitorEntity entity : entityList) {
            try {
                frontApiSubmit(entity);
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        return true;
    }

    @ApiRequest(value = "/frontApi/submit", note = "前端监控数据上传")
    public boolean frontApiSubmit(FrontMonitorEntity monitorEntity) {
        // 判断前端传送monitorEntity是否有效
        if (monitorEntity == null || monitorEntity.getAgentType() == null
                || monitorEntity.getMetaData() == null || monitorEntity.getAgentData() == null) {
            log.warn("前端监控数据上传异常，数据错误：{}", JSON.toJSONString(monitorEntity));
            throw new SentryException(RespCodeEnum.DATA_ERROR);
        }
//        log.info("前端上传正确信息:{}",JSON.toJSONString(monitorEntity));
        // 获取请求客户端ip地址
        String ip = IPUtil.getClientIP(RequestContext.getHead());
        monitorEntity.getMetaData().setMonitorIp(ip);
        // 根据请求客户端ip地址获取真实地址
        String address = IPUtil.getAddress(ip);
        try {
            // 设置元数据中的省份
            monitorEntity.getMetaData().setProvince(address.split("-")[0].replaceAll("省|市", ""));
        } catch (Exception e) {
            monitorEntity.getMetaData().setProvince("未知");
        }
        // 设置元数据中的真实地址
        monitorEntity.getMetaData().setAddress(address);
        monitorEntity.getMetaData().setServerIp(IPUtil.getServerIP(RequestContext.getHead()));
        if (StringUtils.isNotBlank(monitorEntity.getMetaData().getRouteName())) {
            monitorEntity.getMetaData().setCompeleteUrl(monitorEntity.getMetaData().getRouteName());
        }
        // 降低 tag 基数：compeleteUrl/httpUrl 去掉 query/fragment，仅保留 path
        monitorEntity.getMetaData().setCompeleteUrl(normalizeUrlPath(monitorEntity.getMetaData().getCompeleteUrl()));
        if (monitorEntity.getAgentType() == FrontAgentType.API_INVOKE) {
            monitorEntity.setAgentData(normalizeAgentDataHttpUrl(monitorEntity.getAgentData()));
        } else if (monitorEntity.getAgentType() == FrontAgentType.JS_ERROR) {
            monitorEntity.setAgentData(normalizeAgentDataJsErrorMessage(monitorEntity.getAgentData()));
        } else if (monitorEntity.getAgentType() == FrontAgentType.LOADER_RESOURCE) {
            monitorEntity.setAgentData(normalizeAgentDataSourceUrl(monitorEntity.getAgentData()));
        }
        // 设置userAgent
        String userAgent = RequestContext.getHead().get(REQ_HEAD_AGENT);
        monitorEntity.getMetaData().setUserAgent(StringUtils.defaultIfBlank(userAgent,"未知"));
        frontCollectService.submit(monitorEntity);
        return true;
    }

    private String normalizeAgentDataHttpUrl(String agentData) {
        if (StringUtils.isBlank(agentData)) {
            return agentData;
        }
        try {
            JSONObject obj = JSON.parseObject(agentData);
            String httpUrl = obj.getString("httpUrl");
            if (StringUtils.isNotBlank(httpUrl)) {
                obj.put("httpUrl", normalizeUrlPath(httpUrl));
                return obj.toJSONString();
            }
        } catch (Exception e) {
            log.error("httpUrl转换出错",e);
        }
        return agentData;
    }

    private String normalizeAgentDataJsErrorMessage(String agentData) {
        if (StringUtils.isBlank(agentData)) {
            return agentData;
        }
        try {
            JSONObject obj = JSON.parseObject(agentData);
            String message = obj.getString("message");
            if (StringUtils.isBlank(message)) {
                return agentData;
            }
            obj.put("messageRaw", message);
            obj.put("message", normalizeJsErrorMessage(message));
            return obj.toJSONString();
        } catch (Exception e) {
            // ignore，保持原始数据
        }
        return agentData;
    }

    private String normalizeJsErrorMessage(String message) {
        if (StringUtils.isBlank(message)) {
            return "unknown_error";
        }
        String s = message.trim();
        // 只取第一行，避免把长堆栈/多行拼进 tag
        int nl = s.indexOf('\n');
        if (nl >= 0) {
            s = s.substring(0, nl).trim();
        }
        // 常见高噪声/高变化模式归一化
        if (s.startsWith("Converting circular structure to JSON")) {
            s = "Converting circular structure to JSON";
        }
        s = s.replaceAll("Loading chunk [^ ]+ failed\\..*", "Loading chunk failed.");
        s = s.replaceAll("Cannot read properties of undefined \\(reading ['\\\"][^'\\\"]+['\\\"]\\)", "Cannot read properties of undefined (reading '{prop}')");
        s = s.replaceAll("Cannot read properties of null \\(reading ['\\\"][^'\\\"]+['\\\"]\\)", "Cannot read properties of null (reading '{prop}')");
        s = s.replaceAll("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}", "{uuid}");
        s = s.replaceAll("0x[0-9a-fA-F]+", "{hex}");
        s = s.replaceAll("\\b\\d{3,}\\b", "{num}");
        // 限长，避免超长 tag
        if (s.length() > 200) {
            s = s.substring(0, 200);
        }
        return StringUtils.defaultIfBlank(s, "unknown_error");
    }

    private String normalizeAgentDataSourceUrl(String agentData) {
        if (StringUtils.isBlank(agentData)) {
            return agentData;
        }
        try {
            JSONObject obj = JSON.parseObject(agentData);
            String sourceUrl = obj.getString("sourceUrl");
            if (StringUtils.isBlank(sourceUrl)) {
                return agentData;
            }
            obj.put("sourceUrlRaw", sourceUrl);
            obj.put("sourceUrl", normalizeStaticAssetUrl(sourceUrl));
            return obj.toJSONString();
        } catch (Exception e) {
            // ignore，保持原始数据
        }
        return agentData;
    }

    /**
     * 静态资源 URL 归一化，降低 tag 基数：
     * - 保留 scheme/host（若存在）
     * - 去掉 query/fragment
     * - 去掉文件名里的 hash/时间戳段：chunk-vendors.1770689816205.js -> chunk-vendors.js
     */
    private String normalizeStaticAssetUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return url;
        }
        String s = url.trim();
        // strip query/fragment first (keep scheme/host/path)
        int qIdx = s.indexOf('?');
        if (qIdx >= 0) {
            s = s.substring(0, qIdx);
        }
        int hashIdx = s.indexOf('#');
        if (hashIdx >= 0) {
            s = s.substring(0, hashIdx);
        }

        String origin = "";
        String path = s;
        int schemeIdx = s.indexOf("://");
        if (schemeIdx > 0) {
            int pathIdx = s.indexOf('/', schemeIdx + 3);
            if (pathIdx > 0) {
                origin = s.substring(0, pathIdx);
                path = s.substring(pathIdx);
            } else {
                origin = s;
                path = "/";
            }
        }

        if (StringUtils.isBlank(path) || "/".equals(path)) {
            return origin + path;
        }
        // 只处理最后一个 path segment 的“点分隔 hash”
        int lastSlash = path.lastIndexOf('/');
        String dir = lastSlash >= 0 ? path.substring(0, lastSlash + 1) : "";
        String file = lastSlash >= 0 ? path.substring(lastSlash + 1) : path;

        int dot = file.lastIndexOf('.');
        if (dot <= 0) {
            return path;
        }
        String ext = file.substring(dot + 1);
        String base = file.substring(0, dot);

        // 若 base 形如 name.hash 或 name.timestamp 或 chunk-xxx.hash，移除最后一段
        int dot2 = base.lastIndexOf('.');
        if (dot2 > 0) {
            String last = base.substring(dot2 + 1);
            if (last.matches("[0-9a-fA-F]{6,}") || last.matches("\\d{8,}")) {
                base = base.substring(0, dot2);
            }
        }
        return origin + dir + base + "." + ext;
    }

    private String normalizeUrlPath(String url) {
        if (StringUtils.isBlank(url)) {
            return url;
        }
        String s = url.trim();
        // strip scheme+host if present
        int schemeIdx = s.indexOf("://");
        if (schemeIdx > 0) {
            int pathIdx = s.indexOf('/', schemeIdx + 3);
            s = pathIdx > 0 ? s.substring(pathIdx) : "/";
        }
        int qIdx = s.indexOf('?');
        if (qIdx >= 0) {
            s = s.substring(0, qIdx);
        }
        int hashIdx = s.indexOf('#');
        if (hashIdx >= 0) {
            s = s.substring(0, hashIdx);
        }
        return StringUtils.defaultIfBlank(s, "/");
    }

    @ApiRequest(value = "/frontApi/userSupple")
    public boolean frontUserSupple(UserIdInfo userIdInfo) {
        // 补充
        return frontCollectService.userSupple(userIdInfo);
    }

}
