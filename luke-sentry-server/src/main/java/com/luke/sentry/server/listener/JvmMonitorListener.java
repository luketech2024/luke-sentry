package com.luke.sentry.server.listener;

import com.luke.sentry.server.service.common.JvmMonitorProcessor;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * JVM 指标 Kafka 消费（luke-sentry.kafka.enabled=true 时启用）
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "luke-sentry.kafka", name = "enabled", havingValue = "true")
public class JvmMonitorListener {

    private static final String CONSUMER_GROUP = "luke-sentry-jvm-monitor-consumer";

    @Autowired
    private JvmMonitorProcessor jvmMonitorProcessor;

    @KafkaListener(topics = "jvm-monitor-log", properties = "max.poll.interval.ms=5000", groupId = CONSUMER_GROUP)
    public void consumer(List<String> msgList) {
        jvmMonitorProcessor.process(msgList);
    }
}
