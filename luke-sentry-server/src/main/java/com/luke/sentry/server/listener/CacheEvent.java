package com.luke.sentry.server.listener;

import java.io.Serializable;
import lombok.Data;

/**
 * 缓存事件
 */
@Data
public class CacheEvent implements Serializable {

    private String action;

    private String cacheKey;

    private String clsName;

    private String happenTime;
}
