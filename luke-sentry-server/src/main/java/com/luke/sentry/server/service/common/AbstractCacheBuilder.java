package com.luke.sentry.server.service.common;


import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.listener.CacheEvent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

@Slf4j
public abstract class AbstractCacheBuilder<M extends BaseMapper<T>, T>  extends ServiceImpl<M, T> {

    protected Map<String, Object> cache;

    @PostConstruct
    public void init() {
        cache = new ConcurrentHashMap<>();
    }

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 加载缓存数据
     * @param key
     * @return
     */
    public abstract Object loadData(String key);

    /**
     * 获取缓存信息
     * @param key
     * @return
     */
    public Object get(String key) {
        try {
            return cache.computeIfAbsent(key, k -> loadData(key));
        } catch (Exception e) {
            log.warn("通过key:{}, 获取缓存信息失败，原因: {}", key, e.getMessage());
        }
        return null;
    }

    public Object refresh(String key) {
        try {
            return cache.put(key, loadData(key));
        } catch (Exception e) {
            log.warn("通过key:{}, 获取缓存信息失败，原因: {}", key, e.getMessage());
        }
        return null;
    }

    /**
     * 刷新缓存
     * @param refreshKey
     */
    public void remove(String refreshKey) {
        cache.remove(refreshKey);
        log.info("删除缓存键：{} 成功！", refreshKey);
    }

    public void push(String action, String cacheKey) {
        CacheEvent event = new CacheEvent();
        try {
            event.setHappenTime(DateUtil.now());
            event.setCacheKey(cacheKey);
            event.setAction(action);
            event.setClsName(this.getClass().getName());
            redisTemplate.convertAndSend(Constants.cache_topic, JSON.toJSONString(event));
        } catch (Exception e) {
            log.warn("发送缓存事件：{} 失败， 原因：{}", JSON.toJSONString(event), e.getMessage());
        }
    }
}
