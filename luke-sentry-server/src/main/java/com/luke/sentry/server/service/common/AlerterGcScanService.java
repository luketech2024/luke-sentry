package com.luke.sentry.server.service.common;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.ApiIndexItem;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.IndexDateUnit;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.AlerterThreshold;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class AlerterGcScanService {


    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private AppListService appListService;

    @Autowired
    private EndPointService endPointService;


    @Autowired
    private AlerterNoticeService alerterNoticeService;

    @Autowired
    private AlerterThresholdService alerterThresholdService;

    private static final String msg = "应用：%s，实例名：%s，异常规则：%s，最近%s内，出现%s次 Full GC，请关注！";

    /**
     * 检查GC阈值
     */
    public void thresholdCheck() {
        List<AlerterThreshold> thresholdList = alerterThresholdService.enableGcList();
//        log.info("thresholdList:{}",JSON.toJSONString(thresholdList));
        if (thresholdList != null && !thresholdList.isEmpty()) {
            DateTime now = DateTime.now();

            Map<String, List<AlerterThreshold>> alertList = thresholdList.stream().collect(Collectors.groupingBy(k -> appListService.getProjectKey(k.getAppName())));
//            log.info("alertList {}",JSON.toJSONString(alertList));
            alertList.entrySet().parallelStream().forEach(f -> {
//                log.info("f.getKey() {}",f.getKey());
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(f.getKey());
                for (AlerterThreshold alerterThreshold : f.getValue()) {
                    String dbname = endPointService.getDatabaseName(EndPointEnum.BACK, alerterThreshold.getAppName());
                    InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);

                    IndexDateUnit dateUnit = IndexDateUnit.valueOf(alerterThreshold.getCheckCycle());
                    DateTime beforTime = DateUtil.offset(now, dateUnit.getField(), -alerterThreshold.getCheckNumber());
                    String beforTimeStr = DateUtil.formatDateTime(beforTime);
                    QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, beforTimeStr);
                    queryCondition.group("instanceName");

                    // GC 告警的 target_key 格式是 "gc.saas-admin.collect"，但数据在 JVM 表中
                    // 表名格式是 "[jvm]jvm.saas-admin.collect"，所以需要使用 appName 而不是 targetKey
                    // 或者从 targetKey 中提取应用名：gc.saas-admin.collect -> saas-admin
                    String appName = alerterThreshold.getAppName();
//                    log.info("GC告警检查 - 应用名: {}, targetKey: {}, 数据库: {}", appName, alerterThreshold.getTargetKey(), dbname);

                    List<Map<String, Object>> result = ApiIndexItem.GC_RATE.realTimeQuery(influxBuild, appName, queryCondition);
                    log.info("gc result: {}",JSON.toJSONString(result));

                    fullGcAlerter(result,alerterThreshold,now);

                }

            });
        }
    }


    //FULL GC 告警
    private void fullGcAlerter(List<Map<String, Object>> result,AlerterThreshold alerterThreshold,DateTime now){

        //FULL GC 告警
        if (result != null && !result.isEmpty()) {

            IndexDateUnit dateUnit = IndexDateUnit.valueOf(alerterThreshold.getCheckCycle());
            for (Map<String, Object> item : result) {

                BigDecimal fullGcCount = new BigDecimal(String.valueOf(item.get("fullGcCount")));
                @SuppressWarnings("unchecked")
                Map<String, String> tags = (Map<String, String>) item.get("tags");
                String targetKey = Constants.gc_prefix.concat(String.valueOf(tags.get("instanceName")));


                if (alerterThreshold.getThresholdValue().compareTo(fullGcCount) == -1){

                    // 重复性检查
                    DateTime beforTime = DateUtil.offset(now, dateUnit.getField(), -alerterThreshold.getCheckNumber());
                    String nowStr = DateUtil.formatDateTime(now);
                    if (alerterNoticeService.duplicateCheck(alerterThreshold.getId(), targetKey, beforTime)){
                        log.warn("重复的告警信息，检查时间：{}，内容：{}", nowStr, JSON.toJSONString(alerterThreshold));
                        return;
                    }

                    //FULL GC 大于阈值，告警
                    AlerterRule alerterRule = new AlerterRule();
                    alerterRule.setId(alerterThreshold.getId());
                    alerterRule.setHitCount(fullGcCount.intValue());
                    alerterRule.setAlerterName(alerterThreshold.getAlerterName());
                    alerterRule.setAppName(alerterThreshold.getAppName());
                    alerterRule.setTargetKey(targetKey);
                    alerterRule.setCheckCycle(alerterThreshold.getCheckCycle());
                    alerterRule.setCheckNumber(alerterThreshold.getCheckNumber());
                    alerterRule.setNoticeMethod(alerterThreshold.getNoticeMethod());
                    alerterRule.setNoticeUsers(alerterThreshold.getNoticeUsers());
                    alerterRule.setNoticeConfig(alerterThreshold.getNoticeConfig());
                    String checkCycleStr = alerterRule.getCheckNumber() + IndexDateUnit.getMsg(alerterRule.getCheckCycle());
                    String msgInfo = String.format(msg, alerterRule.getAppName(), alerterRule.getTargetKey(), alerterRule.getAlerterName(), checkCycleStr, fullGcCount);
                    alerterRule.setMsgTemplate(msgInfo);
                    alerterNoticeService.noticeMsg(String.valueOf(fullGcCount), new Date(), alerterRule,msgInfo, "null");
                }
            }
        }

    }


}
