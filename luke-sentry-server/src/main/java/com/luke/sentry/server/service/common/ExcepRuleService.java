package com.luke.sentry.server.service.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.RuleItem;
import com.luke.sentry.server.entity.RuleOperator;
import com.luke.sentry.storage.entity.ExcepRule;
import com.luke.sentry.storage.repository.mapper.ExcepRuleMapper;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ExcepRuleService extends AbstractCacheBuilder<ExcepRuleMapper, ExcepRule> {

    public List<ExcepRule> list(String appName, String targetKey) {
        Object obj = get(appName.concat(":").concat(targetKey));
        return obj == null ? null : (List<ExcepRule>)obj;
    }

    public List<ExcepRule> enableList(String appName, String targetKey) {
        Object obj = get(appName.concat(":").concat(targetKey));
        if (obj == null) {
            return null;
        }
        return ((List<ExcepRule>)obj).stream().filter(f -> f.getEnableStatus() == 1).collect(Collectors.toList());
    }

    public List<ExcepRule> getList(String appName, String targetKey) {
        LambdaQueryWrapper<ExcepRule> queryWrapper = new LambdaQueryWrapper<ExcepRule>()
                .eq(ExcepRule::getAppName, appName).orderByAsc(ExcepRule::getPriority);
        if (!"*".equals(targetKey)) {
            queryWrapper.eq(ExcepRule::getTargetKey, targetKey);
        }
        return list(queryWrapper);
    }

    public List match(List list, ExcepRule rule) {
        List matchObj = JsonPath.parse(JSON.toJSONString(list)).read(rule.getExpression());
        return matchObj;
    }

    public int countByApp(String appName) {
        LambdaQueryWrapper<ExcepRule> eq = new LambdaQueryWrapper<ExcepRule>()
                .eq(ExcepRule::getAppName, appName);
        return (int) count(eq);
    }

    public void setRule(DocumentContext context, ExcepRule rule) {
        context.put(rule.getExpression(), "ruleId", rule.getId());
        context.put(rule.getExpression(), "successed",  rule.getEnableStatus() == 0 ? "true" : "false");
    }

    public <T> List<T> match(List<T> list, RuleItem item) {
        List<T> matchList = new ArrayList<>();
        RuleOperator rule = RuleOperator.getByCode(item.getOperator());
        if (rule == null) {
            log.warn("通过操作符：{}，无法找到对应的规则", item.getOperator());
        } else {
            try {
                String rulePath = String.format("[%s]", rule.parse(item.getFieldName(), item.getConditionVal()));
                matchList.addAll((List<T>) JSONPath.eval(list, rulePath));
            } catch (Exception e) {
                log.warn("规则：{} 匹配异常，原因", JSON.toJSONString(item), e);
            }
        }
        return matchList;
    }

    @Override
    public boolean save(ExcepRule entity) {
        entity.setId(null);
        checkOnly(entity);
        boolean result = super.save(entity);
        if (result) {
            push("add", entity.getAppName().concat(":").concat(entity.getTargetKey()));
        }
        return result;
    }

    @Override
    public boolean removeById(Serializable id) {
        boolean result = false;
        ExcepRule excepRule = getById(id);
        if (excepRule != null) {
            result = super.removeById(id);
            if (result) {
                push("delete", excepRule.getAppName().concat(":").concat(excepRule.getTargetKey()));
            }
        }
        return result;
    }

    @Override
    public boolean updateById(ExcepRule entity) {
        Integer id = only(entity);
        if (id == null || id.equals(entity.getId())) {
            boolean result = super.updateById(entity);
            if (result) {
                push("update", entity.getAppName().concat(":").concat(entity.getTargetKey()));
            }
            return result;
        } else {
            throw RespCodeEnum.DATA_ERROR.instanceException(",已存在对应的规则");
        }
    }

    public boolean changeState(Integer id, Integer status) {
        ExcepRule excepRule = getById(id);
        if (excepRule == null) return false;
        LambdaUpdateWrapper<ExcepRule> updateWrapper = new UpdateWrapper<ExcepRule>().lambda().set(ExcepRule::getEnableStatus, status).eq(ExcepRule::getId, id);
        boolean result = update(updateWrapper);
        if (result) {
            push("update", excepRule.getAppName().concat(":").concat(excepRule.getTargetKey()));
        }
        return result;
    }

    public Integer only(ExcepRule rule) {
        LambdaQueryWrapper<ExcepRule> eq = new LambdaQueryWrapper<ExcepRule>()
                .eq(ExcepRule::getAppName, rule.getAppName())
                .eq(ExcepRule::getTargetKey, rule.getTargetKey())
                .eq(ExcepRule::getRuleItem, rule.getRuleItem());
        return getObj(eq, t -> StringUtils.isBlank(String.valueOf(t)) ? null : Integer.valueOf(String.valueOf(t)));
    }

    public void checkOnly(ExcepRule rule) {
        if (only(rule) != null) {
            throw RespCodeEnum.DATA_ERROR.instanceException(",已存在对应的规则");
        }
    }

    @Override
    public List<ExcepRule> loadData(String key) {
        String[] keys = key.split(":");
        LambdaQueryWrapper<ExcepRule> eq = new LambdaQueryWrapper<ExcepRule>()
                .eq(ExcepRule::getAppName, keys[0]).eq(ExcepRule::getTargetKey, keys[1]).orderByAsc(ExcepRule::getPriority);
        List<ExcepRule> dataList = list(eq);
        return dataList;
    }

    public String buidlExpression(List<RuleItem> items) {
        String ruleParse = ruleParse(items);
        return String.format(Constants.jsonBasePath, ruleParse);
    }

    public String ruleParse(List<RuleItem> items) {
        String exp = "";
        if (items == null || items.isEmpty()) {
            return exp;
        }
        RuleItem firstItem = items.get(0);
        String file = StringUtils.isBlank(firstItem.getVarName()) ? firstItem.getFieldName() : firstItem.getFieldName().concat(".").concat(firstItem.getVarName());
        exp = RuleOperator.getByCode(firstItem.getOperator()).parse(file, firstItem.getConditionVal());
        if (StringUtils.isNotBlank(firstItem.getLinker())) {
            if ("AND".equals(firstItem.getLinker())) {
                exp = " && " + exp;
            } else {
                exp = " || " + exp;
            }
        }
        exp += ruleParse(items.subList(1, items.size()));
        return exp;
    }
}
