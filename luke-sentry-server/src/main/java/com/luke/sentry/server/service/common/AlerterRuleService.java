package com.luke.sentry.server.service.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.IndexDateUnit;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.ExcepRule;
import com.luke.sentry.storage.handle.query.ContinuousQuery;
import com.luke.sentry.storage.handle.query.CountFunc;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import com.luke.sentry.storage.repository.mapper.AlerterRuleMapper;
import java.io.Serializable;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class AlerterRuleService extends AbstractCacheBuilder<AlerterRuleMapper, AlerterRule> {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private AppListService appListService;

    @Autowired
    private EndPointService endPointService;

    public Integer only(AlerterRule alerterRule) {
        LambdaQueryWrapper<AlerterRule> queryWrapper = new LambdaQueryWrapper<AlerterRule>();
        queryWrapper.eq(AlerterRule::getAppName, alerterRule.getAppName());
        queryWrapper.eq(AlerterRule::getTargetKey, alerterRule.getTargetKey());
        queryWrapper.eq(AlerterRule::getExcepRuleId, alerterRule.getExcepRuleId());
        queryWrapper.eq(AlerterRule::getCheckCycle, alerterRule.getCheckCycle());
        queryWrapper.eq(AlerterRule::getHitCount, alerterRule.getHitCount());
        queryWrapper.eq(AlerterRule::getNoticeMethod, alerterRule.getNoticeMethod());
        return getObj(queryWrapper, t -> StringUtils.isBlank(String.valueOf(t)) ? null : Integer.valueOf(String.valueOf(t)));
    }

    public List<AlerterRule> list(String appName, String targetKey) {
        Object obj = get(appName.concat(":").concat(targetKey));
        return obj == null ? null : (List<AlerterRule>) obj;
    }

    public List<AlerterRule> enableList() {
        LambdaQueryWrapper<AlerterRule> eq = new LambdaQueryWrapper<AlerterRule>()
                .eq(AlerterRule::getEnableStatus, 1);
        return list(eq);
    }

    public List<AlerterRule> enableList(String appName, String targetKey) {
        LambdaQueryWrapper<AlerterRule> eq = new LambdaQueryWrapper<AlerterRule>()
                .eq(AlerterRule::getAppName, appName).eq(AlerterRule::getTargetKey, targetKey)
                .eq(AlerterRule::getEnableStatus, 1);
        return list(eq);
    }

    public List<AlerterRule> getList(String appName, String targetKey) {
        LambdaQueryWrapper<AlerterRule> eq = new LambdaQueryWrapper<AlerterRule>()
                .eq(AlerterRule::getAppName, appName).eq(AlerterRule::getTargetKey, targetKey);
        return list(eq);
    }

    public int countByApp(String appName) {
        LambdaQueryWrapper<AlerterRule> eq = new LambdaQueryWrapper<AlerterRule>()
                .eq(AlerterRule::getAppName, appName);
        return (int) count(eq);
    }

    private void checkOnly(AlerterRule rule) {
        if (only(rule) != null) {
            throw RespCodeEnum.DATA_ERROR.instanceException(",已存在对应的告警配置");
        }
    }

    @Override
    public boolean updateById(AlerterRule entity) {
        Integer id = only(entity);
        if (id == null || id.equals(entity.getId())) {
            createCQ(entity, null, true);
            boolean result = super.updateById(entity);
            if (result) {
                push("update", entity.getAppName().concat(":").concat(entity.getTargetKey()));
            }
            return result;
        } else {
            throw RespCodeEnum.DATA_ERROR.instanceException(",已存在对应的告警配置");
        }
    }

    public boolean changeState(Integer id, Integer status) {
        AlerterRule alerterRule = getById(id);
        if (alerterRule == null) return false;
        LambdaUpdateWrapper<AlerterRule> updateWrapper = new UpdateWrapper<AlerterRule>().lambda().set(AlerterRule::getEnableStatus, status).eq(AlerterRule::getId, id);
        boolean result = update(updateWrapper);
        if (result) {
            push("update", alerterRule.getAppName().concat(":").concat(alerterRule.getTargetKey()));
        }
        return result;
    }


    @Override
    public boolean save(AlerterRule entity) {
        entity.setId(null);
        checkOnly(entity);
        boolean result = super.save(entity);
        if (result) {
            createCQ(entity, null, false);
            push("add", entity.getAppName().concat(":").concat(entity.getTargetKey()));
        }
        return result;
    }

    @Override
    public boolean removeById(Serializable id) {
        AlerterRule alerterRule = getById(id);
        String projectKey = appListService.getProjectKey(alerterRule.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, alerterRule.getAppName());
        influxTemplate.influxBuild(dbName).deleteCQ("cq_alt_"+alerterRule.getId());
        boolean result = super.removeById(id);
        if (result) {
            push("delete", alerterRule.getAppName().concat(":").concat(alerterRule.getTargetKey()));
        }
        return result;
    }

    /**
     * 创建持续查询，统计异常数据
     * @param entity
     */
    public void createCQ(AlerterRule entity, InfluxTemplate.Builder influxBuild, boolean force) {
        Integer ruleId = entity.getId();
        if (ruleId == null) {
            ruleId = only(entity);
        }
        if (influxBuild == null) {
            String projectKey = appListService.getProjectKey(entity.getAppName());
            InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
            String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, entity.getAppName());
            influxBuild = influxTemplate.influxBuild(dbName);
        }
        String cqName = "cq_alt_" + ruleId;
        if (force) {
            influxBuild.deleteCQ(cqName);
        }
        if (!influxBuild.existCQ(cqName)) {
            ContinuousQuery cq = new ContinuousQuery();
            cq.setName(cqName);
            // 来源失败记录表
            cq.setSource(Constants.api_prefix.concat(entity.getTargetKey()));
            cq.setInto(Constants.cq_alt + ruleId);
            QueryCondition queryCondition = new QueryCondition("successed", SqlCondition.eq, "false");
            queryCondition.and(new QueryCondition("ruleId", SqlCondition.eq, String.valueOf(entity.getExcepRuleId())));
            cq.setQueryCondition(queryCondition);
            CountFunc countFunc = new CountFunc("apiNote", "hit_count");
            cq.setFunc(countFunc);
            cq.setInterval(entity.getCheckNumber() + IndexDateUnit.getUnit(entity.getCheckCycle()));
            influxBuild.createCQ(cq);
        }

    }

    @Override
    public List<AlerterRule> loadData(String key) {
        String[] keys = key.split(":");
        LambdaQueryWrapper<AlerterRule> eq = new LambdaQueryWrapper<AlerterRule>()
                .eq(AlerterRule::getAppName, keys[0]).eq(AlerterRule::getTargetKey, keys[1]);
        List<AlerterRule> dataList = list(eq);
        if (dataList == null || dataList.isEmpty()) {
            return null;
        }
        return dataList;
    }
}
