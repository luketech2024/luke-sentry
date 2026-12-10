package com.luke.sentry.server.arthas.cluster;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luke.sentry.server.arthas.AgentClusterInfo;
import com.luke.sentry.server.arthas.ClientConnectionInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisClusterConnection;
import org.springframework.data.redis.connection.RedisClusterNode;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author hengyunabc 2020-10-27
 */
public class RedisTunnelClusterStore implements TunnelClusterStore {
    private final static Logger logger = LoggerFactory.getLogger(RedisTunnelClusterStore.class);
    // 定义jackson对象
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final static String AGENT_PREFIX = "arthas-tunnel-agent-";
    private final static String CONNECT_PREFIX = "arthas-tunnel-connectId-";

    private StringRedisTemplate redisTemplate;

    @Override
    public AgentClusterInfo findAgent(String agentId) {
        try {
            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
            String infoStr = opsForValue.get(AGENT_PREFIX + agentId);
            AgentClusterInfo info = MAPPER.readValue(infoStr, AgentClusterInfo.class);
            return info;
        } catch (Throwable e) {
            logger.error("try to read agentInfo error. agentId:{}", agentId, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeAgent(String agentId) {
        ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
        opsForValue.getOperations().delete(AGENT_PREFIX + agentId);
    }

    @Override
    public void addAgent(String agentId, AgentClusterInfo info, long timeout, TimeUnit timeUnit) {
        try {
            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
            String infoStr = MAPPER.writeValueAsString(info);
            opsForValue.set(AGENT_PREFIX + agentId, infoStr, timeout, timeUnit);
        } catch (Throwable e) {
            logger.error("try to add agentInfo error. agentId:{}", agentId, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addClientConnectionInfo(String connectId, ClientConnectionInfo info, long timeout, TimeUnit timeUnit) {
        try {
            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
            String infoStr = MAPPER.writeValueAsString(info);
            opsForValue.set(CONNECT_PREFIX + connectId, infoStr, timeout, timeUnit);
        } catch (Throwable e) {
            logger.error("try to add ClientConnectionInfo error. connectId:{}", connectId, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public ClientConnectionInfo findClientConnectionInfo(String connectId) {
        try {
            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
            String infoStr = opsForValue.get(CONNECT_PREFIX + connectId);
            if (infoStr == null) {
                return null;
            }
            ClientConnectionInfo info = MAPPER.readValue(infoStr, ClientConnectionInfo.class);
            return info;
        } catch (Throwable e) {
            logger.error("try to read agentInfo error. connectId:{}", connectId, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeClientConnectionInfo(String connectId) {
        ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
        opsForValue.getOperations().delete(CONNECT_PREFIX + connectId);
    }

    public StringRedisTemplate getRedisTemplate() {
        return redisTemplate;
    }

    public void setRedisTemplate(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Collection<String> allAgentIds() {
        Set<String> result = new HashSet<String>();

        int length = AGENT_PREFIX.length();
        for (String value : scan(AGENT_PREFIX + "*")) {
            result.add(value.substring(length));

        }
        return result;
    }

    @Override
    public Map<String, AgentClusterInfo> agentInfo(String appName) {
        try {

            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();

            Set<String> keys = new HashSet<String>();

            String prefixWithAppName = AGENT_PREFIX + appName + "_";

            for (String value : scan(prefixWithAppName + "*")) {
                keys.add(value);

            }

            List<String> values = opsForValue.getOperations().opsForValue().multiGet(keys);

            Map<String, AgentClusterInfo> result = new HashMap<>();

            Iterator<String> iterator = values.iterator();

            for (String key : keys) {
                String infoStr = iterator.next();
                AgentClusterInfo info = MAPPER.readValue(infoStr, AgentClusterInfo.class);
                String agentId = key.substring(AGENT_PREFIX.length());
                result.put(agentId, info);
            }

            return result;
        } catch (Throwable e) {
            logger.error("try to query agentInfo error. appName:{}", appName, e);
            throw new RuntimeException(e);
        }
    }

    private Set<String> scan(String pattern) {
        ScanOptions options = ScanOptions.scanOptions()
                .count(2000)
                .match(pattern)
                .build();
        RedisConnectionFactory factory = redisTemplate.getConnectionFactory();
        RedisClusterConnection rc = null;
        Set<String> result = new HashSet<>();

        try {
            rc = Objects.requireNonNull(factory).getClusterConnection();
            for (RedisClusterNode node : rc.clusterGetNodes()) {
                if (node.isMaster()) {
                    try (Cursor<byte[]> cursor = rc.scan(node, options)) {
                        while (cursor.hasNext()) {
                            result.add(new String(cursor.next()));
                        }
                    }
                }
            }
            return result;
        } finally {
            try {
                if (rc != null) {
                    RedisConnectionUtils.releaseConnection(rc, factory);
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

    }

}
