package com.luke.sentry.server.util;

import java.util.HashMap;

public class ExpiringHashMap<K, V> {
    private final HashMap<K, Long> expirationMap;
    private final HashMap<K, V> dataMap;

    public ExpiringHashMap() {
        this.expirationMap = new HashMap<>();
        this.dataMap = new HashMap<>();
    }

    // 添加键值对，并设置过期时间
    public synchronized void put(K key, V value, long expirationTimeMs) {
        long expirationTimestamp = System.currentTimeMillis() + expirationTimeMs;
        expirationMap.put(key, expirationTimestamp);
        dataMap.put(key, value);
    }

    // 获取值
    public synchronized V get(K key) {
        if (!expirationMap.containsKey(key)) {
            return null;
        }
        if (isExpired(key)) {
            remove(key);
            //清除所有过期条目
            cleanUpExpiredEntries();
            return null;
        }
        return dataMap.get(key);
    }

    // 检查键是否过期
    private boolean isExpired(K key) {
        long currentTimestamp = System.currentTimeMillis();
        return expirationMap.getOrDefault(key, 0L) < currentTimestamp;
    }

    // 移除过期键值对
    private void remove(K key) {
        expirationMap.remove(key);
        dataMap.remove(key);
    }

    // 清理过期条目
    public synchronized void cleanUpExpiredEntries() {
        for (K key : dataMap.keySet()){
            if (isExpired(key)) {
                remove(key);
            }
        }
//        long currentTimestamp = System.currentTimeMillis();
//        expirationMap.entrySet().removeIf(entry -> entry.getValue() < currentTimestamp);
//        expirationMap.keySet().removeIf(this::isExpired); // 可以一次性清除过期的键值对
//        dataMap.keySet().removeIf(this::isExpired);
    }
}