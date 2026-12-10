package com.luke.sentry.server.service.common;

import com.luke.sentry.server.entity.EndPointEnum;
import com.alibaba.fastjson.JSON;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.JvmEntity;
import com.luke.sentry.server.enums.JvmTypeEnum;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.AlerterThreshold;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * JVM 指标处理（Kafka 通道与 HTTP 直连通道共用）
 */
@Slf4j
@Component
public class JvmMonitorProcessor {

    @Autowired
    private AppListService appListService;

    @Autowired
    private CollectService<JvmEntity> collectService;

    @Autowired
    private AlerterThresholdService alerterThresholdService;

    @Autowired
    private AlerterNoticeService noticeService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * @param msgList 每个元素为一条 JVM 指标 JSON
     */
    public void process(List<String> msgList) {

        List<JvmEntity> jvmEntities = getJvmEntities(msgList);

        if (jvmEntities.size()>0){
            collectService.batchSubmit(jvmEntities);
        }

    }


    public List<JvmEntity> getJvmEntities(List<String> msgList) {
        List<JvmEntity> apiEntities = new ArrayList<>();
        for (String msg : msgList) {
            try {

                if (!msg.contains(JvmTypeEnum.RUN.getCode())){
                    log.warn("应用启动或结束日志，发出通知，存另外的表 msg:{}",msg);
                    appStartAndEnd(msg);
                    continue;
                }

                JvmEntity item = JSON.parseObject(msg,JvmEntity.class);
                setAppInstancePodIp(item);
                item.setMeasurement(String.format("jvm.%s.collect", item.getAppName()));
                String projectKey = appListService.resolveProjectKey(item.getAppName(), EndPointEnum.BACK);
                if (projectKey != null) {
                    item.setProjectKey(projectKey);
                    apiEntities.add(item);
                } else {
                    log.warn("消费：jvm-monitor-log，数据：{}，暂时无法解析！", msg);
                }

            } catch (Exception e) {
                log.warn("消费：jvm-monitor-log，数据：{}，转换异常, 原因：{}", msg, e.getMessage());
            }
        }
        return apiEntities;
    }


    private void setAppInstancePodIp(JvmEntity item){
        String podIp = redisTemplate.opsForValue().get(Constants.INSTANCE_IP.concat(item.getInstanceName()));
        if (StringUtils.isEmpty(podIp)){
            redisTemplate.opsForValue().set(Constants.INSTANCE_IP.concat(item.getInstanceName()), item.getHostIP(), 1L, TimeUnit.DAYS);
        }
    }

    public void appStartAndEnd(String msg){

        JvmEntity item = JSON.parseObject(msg,JvmEntity.class);
        setAppInstancePodIp(item);
        String noticeStr = "应用：%s，实例名：%s，在：%s，启动完成，请关注！";
        if (msg.contains(JvmTypeEnum.START.getCode())){
            log.info("应用启动日志：{}",msg);
            noticeStr = "应用：%s，实例名：%s，在：%s，启动完成，请关注！";

        }

        if (msg.contains(JvmTypeEnum.END.getCode())){
            log.info("应用终止日志：{}",msg);
            noticeStr = "应用：%s，实例名：%s，在：%s，应用关闭，请关注！";
        }


        AlerterThreshold alerterThreshold = alerterThresholdService.enableAppStatus(item.getAppName());

        if (alerterThreshold != null){

            String targetKey = Constants.status_prefix.concat(item.getInstanceName());
            AlerterRule alerterRule = new AlerterRule();
            alerterRule.setId(0);
            alerterRule.setHitCount(1);
            alerterRule.setAlerterName(alerterThreshold.getAlerterName());
            alerterRule.setAppName(alerterThreshold.getAppName());
            alerterRule.setTargetKey(targetKey);
            alerterRule.setCheckCycle(alerterThreshold.getCheckCycle());
            alerterRule.setCheckNumber(alerterThreshold.getCheckNumber());
            alerterRule.setNoticeMethod(alerterThreshold.getNoticeMethod());
            alerterRule.setNoticeUsers(alerterThreshold.getNoticeUsers());
            alerterRule.setNoticeConfig(alerterThreshold.getNoticeConfig());
            String msgInfo = String.format(noticeStr, alerterRule.getAppName(), alerterRule.getTargetKey(), item.getCollectTime());
            alerterRule.setMsgTemplate(msgInfo);
            noticeService.noticeMsg("1", new Date(), alerterRule,msgInfo, "null");

        }

    }




}
