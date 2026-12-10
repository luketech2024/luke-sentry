package com.luke.sentry.server.listener;

import com.luke.sentry.server.entity.EndPointEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.GcLogEntity;
import com.luke.sentry.server.entity.GcLogEntityParser;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.AppListService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 接口调用监听
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "luke-sentry.kafka", name = "enabled", havingValue = "true")
public class GcMonitorListener {

    private static  final String CONSUMER_GROUP = "luke-sentry-gc-monitor-consumer";

//    private ExpiringHashMap<String,String> podIpMap = new ExpiringHashMap();
//
//    //一天毫秒数
//    private static long oneDayTimes = 24 * 60 * 60 * 1000;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AppListService appListService;

//    @Autowired
//    private K8sService k8sService;


    @Autowired
    private CollectService<GcLogEntity> collectService;


    /**
     * max.poll.interval.ms 拉取消息时间间隔
     * consumer.max-poll-records 拉取批次数据条数
     * TPS = 单次拉取数据条数/拉取时间间隔，如果消费耗时超出了拉取间隔会出现: CommitFailedException 异常
     * @param msgList
     */
    @KafkaListener(topics = "jvm-gc-monitor-log", properties = "max.poll.interval.ms=10000", groupId = CONSUMER_GROUP)
    public void consumer(List<String> msgList) {

//        log.info("gc msgList:{}",msgList);

        List<GcLogEntity> gcLogEntities = new ArrayList<>();

        for (String item : msgList) {

            JSONObject jsonObject = JSON.parseObject(item);
            String message = jsonObject.getString("message");
            String source = jsonObject.getString("source");

            Pattern instanceNamePattern = Pattern.compile("gc-(.*)\\.log");
            Matcher instanceNamePatternMatcher = instanceNamePattern.matcher(source);
            //实例名
            String instanceName = null;
            if (instanceNamePatternMatcher.find()) {
                instanceName = instanceNamePatternMatcher.group(1);
            }
            if (StringUtils.isEmpty(instanceName)){
                log.warn("source:{}  非更新gc日志文件",source);
                continue;
            }

            Pattern gcPattern = Pattern.compile(".*\\[(GC|Full\\sGC)\\s.*");
            Matcher gcMatcher = gcPattern.matcher(message);

            if (gcMatcher.find()) {
                // 匹配到GC日志
//                log.info("GC日志:{}",message);
                GcLogEntity gcLogEntity = getGcLogEntity(message,instanceName);
                if (gcLogEntity != null){
                    gcLogEntities.add(gcLogEntity);
                }
            } else {
                // 不是GC日志 应用启动日志
                log.info("其他GC日志:{}",message);
            }
        }

        if (gcLogEntities.size()>0){
//            log.info("gcLogEntities:{}",JSON.toJSONString(gcLogEntities));
            collectService.batchSubmit(gcLogEntities);
        }

    }


    public GcLogEntity getGcLogEntity(String message,String instanceName) {

        //应用名
        String appName = null;

        int index = instanceName.lastIndexOf("-");

        for (int i = 0; i < 2 && index > 0; i++) {
            index = instanceName.lastIndexOf("-", index - 1);
            appName = index > 0 ? instanceName.substring(0, index) : instanceName;
        }

        //项目
        String projectKey = appListService.resolveProjectKey(appName, EndPointEnum.BACK);


        int startIndex = 0;
        if (message.contains("[GC")) {
            startIndex = message.indexOf("[GC");
        }

        if (message.contains("[Full GC")) {
            startIndex = message.indexOf("[Full GC");

        }

        String timeStr = message.substring(0, 23);
        String gcStr = message.substring(startIndex, message.length() - 1);


        GcLogEntity gcLogEntity = GcLogEntityParser.parse(gcStr);

        gcLogEntity.setAppName(appName);
        gcLogEntity.setInstanceName(instanceName);
        gcLogEntity.setProjectKey(projectKey);
        gcLogEntity.setMeasurement(String.format("gc.%s.collect", appName));

        gcLogEntity.setCollectTime(new Date());

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
        Date gcDate = null;
        try {
            gcDate = dateFormat.parse(timeStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        gcLogEntity.setGcTime(gcDate.getTime());
        gcLogEntity.setOrigin(message);

        getPodIpAndNodeIp(gcLogEntity);

        return gcLogEntity;
    }


    public void getPodIpAndNodeIp(GcLogEntity gcLogEntity){

        String podIp = redisTemplate.opsForValue().get(Constants.INSTANCE_IP.concat(gcLogEntity.getInstanceName()));

        log.info("instanceName:{} podIp:{}",gcLogEntity.getInstanceName(),podIp);

        gcLogEntity.setHostIP(podIp);

    }

}
