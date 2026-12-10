package com.luke.sentry.server.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.ExcepRuleEntity;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.RuleItem;
import com.luke.sentry.server.entity.request.ChangeStateReq;
import com.luke.sentry.server.entity.request.QueryRuleReq;
import com.luke.sentry.server.service.common.ExcepRuleService;
import com.luke.sentry.storage.entity.ExcepRule;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/exepRule", note = "异常规则")
public class RuleController {

    @Autowired
    private ExcepRuleService excepRuleService;

    @ApiRequest(value = "/add", note = "添加异常规则")
    public boolean add(ExcepRuleEntity ruleEntity) {
        ExcepRule excepRule = new ExcepRule();
        BeanUtil.copyProperties(ruleEntity, excepRule);
        excepRule.setRuleItem(JSON.toJSONString(ruleEntity.getItems()));
        excepRule.setExpression(excepRuleService.buidlExpression(ruleEntity.getItems()));
        return excepRuleService.save(excepRule);
    }

    @ApiRequest(value = "/update", note = "修改异常规则")
    public boolean update(ExcepRuleEntity ruleEntity) {
        if (ruleEntity.getId() == null) {
            log.warn("修改异常规则失败，id不能为空");
            throw RespCodeEnum.PARAMETER_ERROR.instanceException(",id不能为空");
        }
        ExcepRule excepRule = new ExcepRule();
        BeanUtil.copyProperties(ruleEntity, excepRule);
        excepRule.setRuleItem(JSON.toJSONString(ruleEntity.getItems()));
        excepRule.setExpression(excepRuleService.buidlExpression(ruleEntity.getItems()));
        return excepRuleService.updateById(excepRule);
    }

    @ApiRequest(value = "/delete", note = "删除异常规则")
    public boolean delete(String ruleId) {
        return excepRuleService.removeById(ruleId);
    }
    
    @ApiRequest(value = "/getList", note = "查询异常规则列表")
    public List<ExcepRuleEntity> getList(QueryRuleReq ruleReq) {
        List<ExcepRule> ruleList = excepRuleService.getList(ruleReq.getAppName(), ruleReq.getTargetKey());
        return conver(ruleList);
    }

    public List<ExcepRuleEntity> conver(List<ExcepRule> ruleList) {
        List<ExcepRuleEntity> result = new ArrayList<>();
        if (ruleList != null && !ruleList.isEmpty()) {
            for (ExcepRule excepRule : ruleList) {
                ExcepRuleEntity entity = new ExcepRuleEntity();
                BeanUtil.copyProperties(excepRule, entity);
                entity.setItems(JSON.parseArray(excepRule.getRuleItem(), RuleItem.class));
                result.add(entity);
            }
        }
        return result;
    }

    @ApiRequest(value = "/pageQry", note = "分页查询异常规则列表")
    public PageResult<ExcepRuleEntity> pageQry(QueryRuleReq ruleReq) {
        Page<ExcepRule> page = new Page(ruleReq.getPage(), ruleReq.getPageSize());
        LambdaQueryWrapper<ExcepRule> queryWrapper = new LambdaQueryWrapper<ExcepRule>().eq(ExcepRule::getAppName, ruleReq.getAppName());
        if (!"*".equals(ruleReq.getTargetKey())) {
            queryWrapper.eq(ExcepRule::getTargetKey, ruleReq.getTargetKey());
        }
        if (StringUtils.isNotBlank(ruleReq.getRuleName())) {
            queryWrapper.like(ExcepRule::getRuleName, ruleReq.getRuleName());
        }
        if (StringUtils.isNotBlank(ruleReq.getStatus())) {
            queryWrapper.eq(ExcepRule::getEnableStatus, ruleReq.getStatus());
        }
        Page<ExcepRule> rulePage = excepRuleService.page(page, queryWrapper);
        PageResult<ExcepRuleEntity> result = new PageResult<>(rulePage.getCurrent(), rulePage.getSize(), rulePage.getTotal());
        result.setRecords(conver(rulePage.getRecords()));
        return result;
    }

    @ApiRequest(value = "/changeState", note = "状态修改")
    public boolean changeState(ChangeStateReq req) {
        return excepRuleService.changeState(req.getId(), req.getEnableStatus());
    }
}

