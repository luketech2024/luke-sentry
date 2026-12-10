package com.luke.sentry.server.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.AlerterThresholdEntity;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.request.ChangeStateReq;
import com.luke.sentry.server.entity.request.QueryRuleReq;
import com.luke.sentry.server.service.common.AlerterThresholdService;
import com.luke.sentry.storage.entity.AlerterThreshold;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/alerterThreshold", note = "阈值告警配置接口")
public class AlerterThresholdController {

    @Autowired
    private AlerterThresholdService alerterThresholdService;

    @ApiRequest(value = "/add", note = "添加告警规则")
    public boolean addRule(AlerterThresholdEntity ruleEntity) {
        AlerterThreshold alerterRule = new AlerterThreshold();
        BeanUtil.copyProperties(ruleEntity, alerterRule);
        alerterRule.setId(null);
        return alerterThresholdService.save(alerterRule);
    }

    @ApiRequest(value = "/update", note = "修改告警规则")
    public boolean update(AlerterThresholdEntity ruleEntity) {
        if (ruleEntity.getId() == null) {
            log.warn("修改告警规则失败，id不能为空");
            throw new SentryException(RespCodeEnum.PARAMETER_ERROR);
        }
        AlerterThreshold alerterRule = new AlerterThreshold();
        BeanUtil.copyProperties(ruleEntity, alerterRule);
        return alerterThresholdService.updateById(alerterRule);
    }

    @ApiRequest(value = "/delete", note = "删除告警规则")
    public boolean delete(String ruleId) {
        return alerterThresholdService.removeById(ruleId);
    }

    @ApiRequest(value = "/getList", note = "查询告警规则列表")
    public List<AlerterThreshold> getList(QueryRuleReq ruleReq) {
        List<AlerterThreshold> ruleList = alerterThresholdService.getList(ruleReq.getAppName(), ruleReq.getTargetKey());
        return ruleList;
    }

    @ApiRequest(value = "/changeState", note = "状态修改")
    public boolean changeState(ChangeStateReq req) {
        return alerterThresholdService.changeState(req.getId(), req.getEnableStatus());
    }

    @ApiRequest(value = "/pageQry", note = "分页查询告警规则列表")
    public PageResult<AlerterThreshold> pageQry(QueryRuleReq ruleReq) {
        Page<AlerterThreshold> page = new Page(ruleReq.getPage(), ruleReq.getPageSize());
        LambdaQueryWrapper<AlerterThreshold> queryWrapper = new LambdaQueryWrapper<AlerterThreshold>().eq(AlerterThreshold::getAppName, ruleReq.getAppName());
        if (!"*".equals(ruleReq.getTargetKey())) {
            queryWrapper.eq(AlerterThreshold::getTargetKey, ruleReq.getTargetKey());
        }
        if (StringUtils.isNotBlank(ruleReq.getRuleName())) {
            queryWrapper.like(AlerterThreshold::getAlerterName, ruleReq.getRuleName());
        }
        Page<AlerterThreshold> rulePage = alerterThresholdService.page(page, queryWrapper);
        PageResult<AlerterThreshold> result = new PageResult<>(rulePage.getCurrent(), rulePage.getSize(), rulePage.getTotal());
        result.setRecords(rulePage.getRecords());
        return result;
    }

}


