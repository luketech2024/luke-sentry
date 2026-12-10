package com.luke.sentry.server.service.common;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.AlerterThreshold;
import com.luke.sentry.storage.handle.query.LastFunc;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.handle.query.QueryFunc;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.influxdb.dto.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AlerterScanService {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private AppListService appListService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private AlerterRuleService alerterRuleService;

    @Autowired
    private AlerterNoticeService alerterNoticeService;

    @Autowired
    private AlerterThresholdService alerterThresholdService;

    public void scanAlt() {
        List<AlerterRule> alerterRuleList = alerterRuleService.enableList();
        if (alerterRuleList != null && !alerterRuleList.isEmpty()) {
            Map<String, List<AlerterRule>> alertRuleList = alerterRuleList.stream().collect(Collectors.groupingBy(k -> appListService.getProjectKey(k.getAppName())));
            alertRuleList.entrySet().parallelStream().forEach(f -> {
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(f.getKey());
                for (AlerterRule alerterRule : f.getValue()) {
                    String databaseName = endPointService.getDatabaseName(EndPointEnum.BACK, alerterRule.getAppName());
                    InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(databaseName);
                    // 取最新一条记录
                    List<Map<String, Object>> hit_result = influxBuild.query(Constants.cq_alt + alerterRule.getId(), null, " order by time desc limit 1 ");
                    Date now = new Date();
                    if (hit_result != null && !hit_result.isEmpty()) {
                        hit_result.forEach(h -> {
                            int curCount = new BigDecimal(String.valueOf(h.getOrDefault("hit_count","0"))).intValue();
                            if (curCount >= alerterRule.getHitCount()) {
                                String lastTid = getLastTid(influxBuild, alerterRule);
                                alerterNoticeService.notice(String.valueOf(curCount), now, alerterRule, lastTid);
                                String tabStr = Constants.cq_prefix.concat(alerterRule.getTargetKey()).concat(Constants.hour);
                                Point point = Point.measurement(tabStr)
                                        .addField("alt_count", 1).time(now.getTime(), TimeUnit.MILLISECONDS).build();
                                influxBuild.write(point);
                                // 已告警，将数据命中次数改为0
                                String time = String.valueOf(h.getOrDefault("time", "")).replace("T", " ");
                                if (time.contains("+")) {
                                    time = time.substring(0, time.indexOf("+"));
                                }
                                Point updatePoint = Point.measurement(Constants.cq_alt + alerterRule.getId()).addField("hit_count", 0).time(DateUtil.parseDateTime(time).getTime(), TimeUnit.MILLISECONDS).build();
                                influxBuild.write(updatePoint);
                            }
                        });
                    }
                    // 删除历史记录
                    try {
                        influxBuild.delete(Constants.cq_alt + alerterRule.getId(), new QueryCondition("time", SqlCondition.lt, now));
                    } catch (Exception e) {
                        log.warn("删除数据历史告警数据id:{} 异常，原因：{}", alerterRule.getId(), e.getMessage());
                    }
                }
            });
        }
    }

    /**
     * 检查阈值
     */
    public void thresholdCheck() {
        List<AlerterThreshold> thresholdList = alerterThresholdService.enableSuccessList();
        if (thresholdList != null && !thresholdList.isEmpty()) {
            String today = DateUtil.today();
            DateTime now = DateTime.now();
            String nowStr = DateUtil.formatDateTime(now);
            Map<String, List<AlerterThreshold>> alertList = thresholdList.stream().collect(Collectors.groupingBy(k -> appListService.getProjectKey(k.getAppName())));
            alertList.entrySet().parallelStream().forEach(f -> {
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(f.getKey());
                for (AlerterThreshold alerterThreshold : f.getValue()) {
                    String dbname = endPointService.getDatabaseName(EndPointEnum.BACK, alerterThreshold.getAppName());
                    InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
                    QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, today);
                    queryCondition.and("time", SqlCondition.lt, nowStr);
                    IndexDateUnit dateUnit = IndexDateUnit.valueOf(alerterThreshold.getCheckCycle());
                    queryCondition.group("time("+alerterThreshold.getCheckNumber()+dateUnit.getUnit()+") fill(0) order by time desc  limit 1 ");
                    List<Map<String, Object>> result = ApiIndexItem.SUCC_RATE.realTimeQuery(influxBuild, alerterThreshold.getTargetKey(), queryCondition);
                    if (result != null && !result.isEmpty()) {
                        BigDecimal val = new BigDecimal(String.valueOf(result.get(0).get("val")));
                        // 低于阈值，触发告警
                        if (val.compareTo(alerterThreshold.getThresholdValue()) == -1) {
                            // 重复性检查
                            DateTime beforTime = DateUtil.offset(now, dateUnit.getField(), -alerterThreshold.getCheckNumber());
                            if (alerterNoticeService.duplicateCheck(0, alerterThreshold.getTargetKey(), beforTime)){
                                log.warn("重复的告警信息，检查时间：{}，内容：{}", nowStr, JSON.toJSONString(alerterThreshold));
                                return;
                            }
                            AlerterRule alerterRule = new AlerterRule();
                            alerterRule.setId(0);
                            alerterRule.setHitCount(1);
//                            String reson = ThresholdTypeEnum.valueOf(alerterThreshold.getThresholdType()).getDesc().concat("低于").concat(alerterThreshold.getThresholdValue().toPlainString());
                            alerterRule.setAlerterName(alerterThreshold.getAlerterName());
                            alerterRule.setAppName(alerterThreshold.getAppName());
                            alerterRule.setTargetKey(alerterThreshold.getTargetKey());
                            alerterRule.setCheckCycle(alerterThreshold.getCheckCycle());
                            alerterRule.setCheckNumber(alerterThreshold.getCheckNumber());
                            alerterRule.setNoticeMethod(alerterThreshold.getNoticeMethod());
                            alerterRule.setNoticeUsers(alerterThreshold.getNoticeUsers());
                            alerterRule.setNoticeConfig(alerterThreshold.getNoticeConfig());
                            alerterNoticeService.notice("1", new Date(), alerterRule, "null");
                            String tabStr = Constants.cq_prefix.concat(alerterRule.getTargetKey()).concat(Constants.hour);
                            Point point = Point.measurement(tabStr)
                                    .addField("alt_count", 1).time(System.currentTimeMillis(), TimeUnit.MILLISECONDS).build();
                            influxBuild.write(point);
                        }
                    }
                }
            });
        }
    }

    /**
     * 获取最近一条告警信息的Tid
     * @return
     */
    public String getLastTid(InfluxTemplate.Builder influxBuild, AlerterRule alerterRule) {
        QueryCondition queryCondition = new QueryCondition("ruleId", SqlCondition.eq, String.valueOf(alerterRule.getExcepRuleId()));
        queryCondition.and("time", SqlCondition.ge, DateUtil.format(DateUtil.yesterday(), DatePattern.NORM_DATE_PATTERN));
        QueryFunc func = new LastFunc("traceID");
        List<String> lastTid = influxBuild.func(Constants.api_prefix + alerterRule.getTargetKey(), queryCondition, String.class, func);
        if (CollectionUtil.isEmpty(lastTid)) {
            return "null";
        }
        return (String)JSONObject.parseObject(lastTid.get(0)).getOrDefault("last", "null");
    }
}
