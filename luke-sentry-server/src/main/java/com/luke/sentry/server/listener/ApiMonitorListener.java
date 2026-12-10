package com.luke.sentry.server.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryEventType;
import com.luke.sentry.sdk.utils.ExceptionUtil;
import com.luke.sentry.server.entity.ApiEntity;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.server.service.common.ApiEntityProcessor;
import com.luke.sentry.storage.entity.ExcepRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 接口调用监听
 * 支持 Java 和 Python 应用的日志处理
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "luke-sentry.kafka", name = "enabled", havingValue = "true")
public class ApiMonitorListener {

    @Autowired
    private CollectService<ApiEntity> collectService;

    @Autowired
    private ApiEntityProcessor apiEntityProcessor;

    private static  final String CONSUMER_GROUP = "luke-sentry-monitor-consumer";

    /**
     * max.poll.interval.ms 拉取消息时间间隔
     * consumer.max-poll-records 拉取批次数据条数
     * TPS = 单次拉取数据条数/拉取时间间隔，如果消费耗时超出了拉取间隔会出现: CommitFailedException 异常
     * @param msgList
     */
    @KafkaListener(topics = "api-monitor-log", properties = "max.poll.interval.ms=10000", groupId = CONSUMER_GROUP)
    public void consumer(List<String> msgList) {

        String currentThread = Thread.currentThread().getName();
        long startTime = System.currentTimeMillis();
        Date kafkaConsumeTime = new Date();

        List<ApiEntity> apiEntities = getApiEntities(msgList);

        if (CollectionUtil.isNotEmpty(apiEntities)){
            apiEntities.forEach(e -> e.setKafkaConsumeTime(kafkaConsumeTime));
            collectService.batchSubmit(apiEntities);
        } else {
            log.warn("线程:{} 解析apiEntities为空，原始消息数:{}", currentThread, msgList.size());
        }
        log.info("线程:{} 处理完成 - 原始数量:{} 总耗时:{}ms", currentThread, msgList.size(), System.currentTimeMillis() - startTime);

    }


    /**
     * 解析 API 实体，支持 Java 和 Python 日志（处理机制一致）
     * appType 字段用于标识应用类型，但不影响处理逻辑
     * @param msgList 消息列表
     * @return API 实体列表
     */
    public List<ApiEntity> getApiEntities(List<String> msgList) {

        List<ApiEntity> apiEntities = Collections.synchronizedList(new ArrayList<>());

        msgList.parallelStream().forEach(msg -> {

            try {
                //尝试解析消息为 JSON，如果解析失败，将抛出异常，快速跳过
                JSONObject jsonBody = JSON.parseObject(msg);

                EventObject eventObject = JSON.parseObject(msg, EventObject.class);
                if (eventObject.getObj() == null) {
                    String msgBody = JSON.parseObject(msg).getString("message");
                    if(StringUtils.isNotBlank(msgBody)) {
                        msgBody = msgBody.replaceAll("\"\\[", "[");
                        msgBody = msgBody.replaceAll("\\]\"", "]");
                        msgBody = msgBody.replaceAll("\"\\{", "{");
                        msgBody = msgBody.replaceAll("}\"", "}");
                        eventObject = new EventObject(jsonBody.getObject("type", SentryEventType.class), jsonBody.getObject("obj", Object.class));
                    }
                }
                if (eventObject.getType() == SentryEventType.api_invoke) {
                    ApiEntity apiEntity = new ApiEntity();
                    Object returnVal = ((JSONObject) eventObject.getObj()).getObject("returnVal", Object.class);
                    if (returnVal instanceof JSON) {
                        BeanUtil.copyProperties(eventObject.getObj(), apiEntity);
                    } else {
                        BeanUtil.copyProperties(eventObject.getObj(), apiEntity, "returnVal");
                        JSONArray array = new JSONArray();
                        array.add(returnVal);
                        apiEntity.setReturnVal(array);
                    }
                    ApiEntity processed = apiEntityProcessor.process(apiEntity);
                    if (processed != null) {
                        apiEntities.add(processed);
                    }
                } else {
                    log.warn("消费：api-monitor-log，数据：{}，暂时无法解析！", msg);
                }
            } catch (Exception e) {
                log.warn("消费：api-monitor-log，数据：{}，转换异常, 原因：{}", msg, e.getMessage(),e);
            }

        });

        return apiEntities;
    }

}
