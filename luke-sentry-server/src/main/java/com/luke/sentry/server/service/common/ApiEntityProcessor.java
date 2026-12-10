package com.luke.sentry.server.service.common;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.luke.sentry.sdk.utils.ExceptionUtil;
import com.luke.sentry.server.entity.ApiEntity;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.storage.entity.ExcepRule;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 后端接口调用数据入库前的统一处理：解析项目、异常信息提取、异常规则过滤、时间精度处理。
 * Kafka 通道与 HTTP 直连通道共用。
 */
@Slf4j
@Component
public class ApiEntityProcessor {

    @Autowired
    private AppListService appListService;

    @Autowired
    private ExcepRuleService ruleService;

    /**
     * @return 处理后的实体；应用无法归属到项目时返回 null，调用方应丢弃该数据
     */
    public ApiEntity process(ApiEntity apiEntity) {
        String projectKey = appListService.resolveProjectKey(apiEntity.getAppName(), EndPointEnum.BACK);
        if (projectKey == null) {
            log.warn("应用 {} 未登记到任何项目，数据已丢弃（可配置 luke-sentry.auto-register-project 自动登记）", apiEntity.getAppName());
            return null;
        }
        apiEntity.setErrorMsg(ExceptionUtil.getErrorMsg(apiEntity.getFailureReason()));
        apiEntity = filter(apiEntity);
        // 毫秒时间补随机纳秒，避免同一毫秒多条数据在 Influx 中相互覆盖
        long nanoEntryTime = (apiEntity.getEntryTime() * 1000000) + RandomUtil.randomInt(0, 999999);
        apiEntity.setEntryTime(nanoEntryTime);
        apiEntity.setProjectKey(projectKey);
        return apiEntity;
    }

    private ApiEntity filter(ApiEntity apiEntity) {
        List<ExcepRule> ruleList = ruleService.list(apiEntity.getAppName(), apiEntity.getTargetApi());
        if (ruleList == null || ruleList.isEmpty()) {
            return apiEntity;
        }
        try {
            DocumentContext context = JsonPath.parse(JSON.toJSONString(apiEntity));
            for (int i = ruleList.size() - 1; i >= 0; i--) {
                ruleService.setRule(context, ruleList.get(i));
            }
            return JSON.parseObject(context.jsonString(), ApiEntity.class);
        } catch (Exception e) {
            log.warn("异常规则处理出错，原因：", e);
            return apiEntity;
        }
    }
}
