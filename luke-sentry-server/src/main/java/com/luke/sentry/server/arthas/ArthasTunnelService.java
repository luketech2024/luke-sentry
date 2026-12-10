package com.luke.sentry.server.arthas;

import com.alibaba.arthas.tunnel.common.SimpleHttpResponse;
import com.luke.sentry.server.arthas.cluster.TunnelClusterStore;
import com.luke.sentry.server.arthas.configuration.ArthasProperties;
import io.netty.util.NettyRuntime;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import io.netty.util.concurrent.Promise;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Data
public class ArthasTunnelService implements InitializingBean, DisposableBean {

    private final Map<String, AgentInfo> agentInfoMap = new ConcurrentHashMap<>();

    private final Map<String, ClientConnectionInfo> clientConnectionInfoMap = new ConcurrentHashMap<>();

    private final Map<String, Promise<SimpleHttpResponse>> proxyRequestPromiseMap = new ConcurrentHashMap<>();

    private final EventExecutorGroup workerGroup = new DefaultEventExecutorGroup(NettyRuntime.availableProcessors() * 2);

    private final ArthasProperties arthasProperties;

    /**
     * 在集群部署时，保存agentId和host关系
     */
    private TunnelClusterStore tunnelClusterStore;

    @Override
    public void afterPropertiesSet() {
        workerGroup.scheduleWithFixedDelay(() -> {
            agentInfoMap.entrySet().removeIf(e -> !e.getValue().getChannelHandlerContext().channel().isActive());
            clientConnectionInfoMap.entrySet()
                    .removeIf(e -> !e.getValue().getChannelHandlerContext().channel().isActive());

            // 更新集群key信息
            String clientConnectHost = arthasProperties.getServer().getClientConnectHost();
            if (tunnelClusterStore != null && clientConnectHost != null) {
                try {
                    for (Entry<String, AgentInfo> entry : agentInfoMap.entrySet()) {
                        tunnelClusterStore.addAgent(entry.getKey(), new AgentClusterInfo(entry.getValue(), clientConnectHost), 60 * 60, TimeUnit.SECONDS);
                    }
                } catch (Throwable t) {
                    log.error("update tunnel info error", t);
                }
            }
        }, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() {
        workerGroup.shutdownNow();
    }

    public Optional<AgentInfo> findAgent(String id) {
        return Optional.ofNullable(this.agentInfoMap.get(id));
    }

    public void addAgent(String id, AgentInfo agentInfo) {
        agentInfoMap.put(id, agentInfo);
        if (this.tunnelClusterStore != null) {
            String clientConnectHost = arthasProperties.getServer().getClientConnectHost();
            this.tunnelClusterStore.addAgent(id, new AgentClusterInfo(agentInfo, clientConnectHost), 60 * 60, TimeUnit.SECONDS);
        }
    }

    public AgentInfo removeAgent(String id) {
        AgentInfo agentInfo = agentInfoMap.remove(id);
        if (this.tunnelClusterStore != null) {
            this.tunnelClusterStore.removeAgent(id);
        }
        return agentInfo;
    }

    public Optional<ClientConnectionInfo> findClientConnection(String id) {
        ClientConnectionInfo info = this.clientConnectionInfoMap.get(id);
        if (info == null && this.tunnelClusterStore != null) {
            info = tunnelClusterStore.findClientConnectionInfo(id);
        }
        return Optional.ofNullable(info);
    }

    public void addClientConnectionInfo(String id, ClientConnectionInfo clientConnectionInfo) {
        clientConnectionInfoMap.put(id, clientConnectionInfo);
        if (this.tunnelClusterStore != null) {
            this.tunnelClusterStore.addClientConnectionInfo(id, clientConnectionInfo, 60 * 60, TimeUnit.SECONDS);
        }
    }

    public ClientConnectionInfo removeClientConnectionInfo(String id) {
        if (this.tunnelClusterStore != null) {
            this.tunnelClusterStore.removeClientConnectionInfo(id);
        }
        return this.clientConnectionInfoMap.remove(id);
    }

    public void addProxyRequestPromise(String requestId, Promise<SimpleHttpResponse> promise) {
        this.proxyRequestPromiseMap.put(requestId, promise);
        // 把过期的proxy 请求删掉
        workerGroup.schedule(() -> removeProxyRequestPromise(requestId), 60, TimeUnit.SECONDS);
    }

    public void removeProxyRequestPromise(String requestId) {
        this.proxyRequestPromiseMap.remove(requestId);
    }

    public Promise<SimpleHttpResponse> findProxyRequestPromise(String requestId) {
        return this.proxyRequestPromiseMap.get(requestId);
    }
}