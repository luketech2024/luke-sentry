package com.luke.sentry.server.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.ApiExcepRule;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.RuleOperator;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.server.service.RuleService;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Deprecated
@Slf4j
@Component
public class RuleServiceImpl implements RuleService {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService pointService;

    public boolean addRule(ApiExcepRule rule) {
        String dbName = pointService.getDatabaseName(EndPointEnum.BACK, rule.getAppName());
        rule.setIdNo(IdUtil.simpleUUID());
        rule.setStore(Constants.apiExceptionRules);
        try {
            InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate("");
            influxTemplate.influxBuild(dbName).insert(rule);
        } catch (Exception e) {
            log.error("异常规则数据:{},存储异常", JSON.toJSONString(rule),e);
            return false;
        }
        return true;
    }

    @Override
    public List<ApiExcepRule> getRuleList(String appName, String apiName) {

        return null;
    }

    @Override
    public <T> List<T> match(List<T> list, ApiExcepRule excepRule) {
        List<T> matchList = new ArrayList<>();
        RuleOperator rule = RuleOperator.getByCode(excepRule.getOperator());
        if (rule == null) {
            log.warn("通过操作符：{}，无法找到对应的规则", excepRule.getOperator());
        } else {
            try {
                String rulePath = String.format("[%s]", rule.parse(excepRule.getFieldName(), excepRule.getConditionVal()));
                matchList.addAll((List<T>)JSONPath.eval(list, rulePath));
            } catch (Exception e) {
                log.warn("规则：{} 匹配异常，原因", JSON.toJSONString(excepRule), e);
            }
        }
        return matchList;
    }


}
