package com.luke.sentry.server.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.entity.request.ChangeStateReq;
import com.luke.sentry.server.entity.request.QueryRuleReq;
import com.luke.sentry.server.service.common.AlerterRuleService;
import com.luke.sentry.server.service.common.ExcepRuleService;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.ExcepRule;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/alerterRule", note = "告警相关接口")
public class AlerterController {

    @Autowired
    private AlerterRuleService alerterRuleService;

    @Autowired
    private ExcepRuleService excepRuleService;

    @ApiRequest(value = "/add", note = "添加告警规则")
    public boolean addRule(AlerterRuleEntity ruleEntity) {
        AlerterRule alerterRule = new AlerterRule();
        BeanUtil.copyProperties(ruleEntity, alerterRule);
        alerterRule.setId(null);
        return alerterRuleService.save(alerterRule);
    }

    @ApiRequest(value = "/update", note = "修改告警规则")
    public boolean update(AlerterRuleEntity ruleEntity) {
        if (ruleEntity.getId() == null) {
            log.warn("修改告警规则失败，id不能为空");
            throw new SentryException(RespCodeEnum.PARAMETER_ERROR);
        }
        AlerterRule alerterRule = new AlerterRule();
        BeanUtil.copyProperties(ruleEntity, alerterRule);
        return alerterRuleService.updateById(alerterRule);
    }

    @ApiRequest(value = "/delete", note = "删除告警规则")
    public boolean delete(String ruleId) {
        return alerterRuleService.removeById(ruleId);
    }

    @ApiRequest(value = "/getList", note = "查询告警规则列表")
    public List<AlerterRule> getList(QueryRuleReq ruleReq) {
        List<AlerterRule> ruleList = alerterRuleService.getList(ruleReq.getAppName(), ruleReq.getTargetKey());
        addRuleName(ruleList);
        return ruleList;
    }

    @ApiRequest(value = "/enableList", note = "有效的告警规则列表")
    public List<AlerterRule> enableList(QueryRuleReq ruleReq) {
        List<AlerterRule> ruleList = alerterRuleService.enableList(ruleReq.getAppName(), ruleReq.getTargetKey());
        addRuleName(ruleList);
        return ruleList;
    }

    @ApiRequest(value = "/changeState", note = "状态修改")
    public boolean changeState(ChangeStateReq req) {
        return alerterRuleService.changeState(req.getId(), req.getEnableStatus());
    }

    @ApiRequest(value = "/pageQry", note = "分页查询告警规则列表")
    public PageResult<AlerterRule> pageQry(QueryRuleReq ruleReq) {
        Page<AlerterRule> page = new Page(ruleReq.getPage(), ruleReq.getPageSize());
        LambdaQueryWrapper<AlerterRule> queryWrapper = new LambdaQueryWrapper<AlerterRule>().eq(AlerterRule::getAppName, ruleReq.getAppName());
        if (!"*".equals(ruleReq.getTargetKey())) {
            queryWrapper.eq(AlerterRule::getTargetKey, ruleReq.getTargetKey());
        }
        if (StringUtils.isNotBlank(ruleReq.getRuleName())) {
            queryWrapper.like(AlerterRule::getAlerterName, ruleReq.getRuleName());
        }
        Page<AlerterRule> rulePage = alerterRuleService.page(page, queryWrapper);
        PageResult<AlerterRule> result = new PageResult<>(rulePage.getCurrent(), rulePage.getSize(), rulePage.getTotal());
        addRuleName(rulePage.getRecords());
        result.setRecords(rulePage.getRecords());
        return result;
    }


    public void addRuleName(List<AlerterRule> list) {
        if (list != null && !list.isEmpty()) {
            List<Integer> ruleIds = list.stream().map(m -> m.getExcepRuleId()).collect(Collectors.toList());
            List<ExcepRule> ruleList = excepRuleService.list(new QueryWrapper<ExcepRule>().lambda().in(ExcepRule::getId, ruleIds));
            if (ruleList != null && !ruleList.isEmpty()) {
                Map<Integer, String> ruleMap = ruleList.stream().collect(Collectors.toMap(m -> m.getId(), v -> v.getRuleName()));
                list.forEach(f -> {f.setExcepRuleName(ruleMap.get(f.getExcepRuleId()));});
            }
        }
    }
}


