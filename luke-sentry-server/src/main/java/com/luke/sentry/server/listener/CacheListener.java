package com.luke.sentry.server.listener;

import com.alibaba.fastjson.JSON;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.service.common.AbstractCacheBuilder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * 多实例缓存同步：某个实例修改了配置类数据后，通过 Redis pub/sub 广播失效事件，各实例刷新本地缓存。
 */
@Slf4j
@Configuration
public class CacheListener implements MessageListener {

    @Autowired
    private List<AbstractCacheBuilder> cacheBuilders;

    @Bean
    public RedisMessageListenerContainer cacheEventListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(this, new ChannelTopic(Constants.cache_topic));
        return container;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String event = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("缓存刷新，监听到事件：{}", event);
        try {
            CacheEvent cacheEvent = JSON.parseObject(event, CacheEvent.class);
            for (AbstractCacheBuilder cacheBuilder : cacheBuilders) {
                if (cacheBuilder.getClass().getName().startsWith(cacheEvent.getClsName())) {
                    cacheBuilder.remove(cacheEvent.getCacheKey());
                    if ("add".equalsIgnoreCase(cacheEvent.getAction())) {
                        cacheBuilder.refresh(cacheEvent.getCacheKey());
                    }
                    return;
                }
            }
        } catch (Exception e) {
            log.warn("缓存刷新，消费事件：{}，出现异常", event, e);
        }
    }
}
