package com.luke.sentry.server.service.common;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.*;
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
public class AlerterCpuScanService {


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


    private static final String msg = "应用：%s，实例名：%s，异常规则：%s，最近%s内，cpu最高使用率为： %s 超过阈值：%s，请关注！";

    /**
     * 检查阈值
     */
    public void thresholdCheck() {
        List<AlerterThreshold> thresholdList = alerterThresholdService.enableCpuList();
//        log.info("thresholdList:{}",JSON.toJSONString(thresholdList));
        if (thresholdList != null && !thresholdList.isEmpty()) {
            String today = DateUtil.today();
            DateTime now = DateTime.now();
            String nowStr = DateUtil.formatDateTime(now);
            Map<String, List<AlerterThreshold>> alertList = thresholdList.stream().collect(Collectors.groupingBy(k -> appListService.getProjectKey(k.getAppName())));
//            log.info("alertList {}",JSON.toJSONString(alertList));
            alertList.entrySet().parallelStream().forEach(f -> {
//                log.info("f.getKey() {}",f.getKey());
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(f.getKey());
                for (AlerterThreshold alerterThreshold : f.getValue()) {
                    String dbname = endPointService.getDatabaseName(EndPointEnum.BACK, alerterThreshold.getAppName());
                    InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
                    QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, today);
                    queryCondition.and("time", SqlCondition.lt, nowStr);
                    IndexDateUnit dateUnit = IndexDateUnit.valueOf(alerterThreshold.getCheckCycle());
                    queryCondition.group("instanceName,time("+alerterThreshold.getCheckNumber()+dateUnit.getUnit()+") fill(0) order by time desc limit 1");
                    List<Map<String, Object>> result = ApiIndexItem.CPU_RATE.realTimeQuery(influxBuild, alerterThreshold.getTargetKey(), queryCondition);
                    log.info("cpu result: {}",JSON.toJSONString(result));

                    if (result != null && !result.isEmpty()) {
                        for (Map<String, Object> item : result) {

                            JvmEntity jvmEntity = BeanUtil.copyProperties(item, JvmEntity.class);
                            String targetKey = Constants.cpu_prefix.concat(String.valueOf(item.get("instanceName")));
                            if (jvmEntity.getCpuUsage()>0 ){

                                //cpu使用百分比
                                if (alerterThreshold.getThresholdValue().compareTo(BigDecimal.valueOf(jvmEntity.getCpuUsage())) == -1){

                                    // 重复性检查
                                    DateTime beforTime = DateUtil.offset(now, dateUnit.getField(), -alerterThreshold.getCheckNumber());
                                    if (alerterNoticeService.duplicateCheck(alerterThreshold.getId(), targetKey, beforTime)){
                                        log.warn("重复的告警信息，检查时间：{}，内容：{}", nowStr, JSON.toJSONString(alerterThreshold));
                                        return;
                                    }

                                    //cpu使用大于阈值，告警
                                    AlerterRule alerterRule = new AlerterRule();
                                    alerterRule.setId(alerterThreshold.getId());
                                    alerterRule.setHitCount(1);
//                            String reson = ThresholdTypeEnum.valueOf(alerterThreshold.getThresholdType()).getDesc().concat("低于").concat(alerterThreshold.getThresholdValue().toPlainString());
                                    alerterRule.setAlerterName(alerterThreshold.getAlerterName());
                                    alerterRule.setAppName(alerterThreshold.getAppName());
                                    alerterRule.setTargetKey(targetKey);
                                    alerterRule.setCheckCycle(alerterThreshold.getCheckCycle());
                                    alerterRule.setCheckNumber(alerterThreshold.getCheckNumber());
                                    alerterRule.setNoticeMethod(alerterThreshold.getNoticeMethod());
                                    alerterRule.setNoticeUsers(alerterThreshold.getNoticeUsers());
                                    alerterRule.setNoticeConfig(alerterThreshold.getNoticeConfig());

                                    String checkCycleStr = alerterRule.getCheckNumber() + IndexDateUnit.getMsg(alerterRule.getCheckCycle());
                                    String msgInfo = String.format(msg, alerterRule.getAppName(), alerterRule.getTargetKey(), alerterRule.getAlerterName(), checkCycleStr,jvmEntity.getCpuUsage()+"%",alerterThreshold.getThresholdValue()+"%");
                                    alerterRule.setMsgTemplate(msgInfo);
                                    alerterNoticeService.noticeMsg("1", new Date(), alerterRule,msgInfo, "null");

                                }
                            }

                        }

                    }

                }
            });
        }
    }


}
