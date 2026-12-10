package com.luke.sentry.server.arthas.web;

import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.arthas.AgentClusterInfo;
import com.luke.sentry.server.arthas.cluster.TunnelClusterStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author hengyunabc 2020-11-03
 */
@Slf4j
@ApiController(urlPath = "/arthas/api", note = "arthas详情")
@RequiredArgsConstructor
public class DetailAPIController implements InitializingBean {

    private final ObjectProvider<TunnelClusterStore> tunnelClusterStoreProvider;

    private TunnelClusterStore tunnelClusterStore;

    @Override
    public void afterPropertiesSet() {
        tunnelClusterStore = tunnelClusterStoreProvider.getIfAvailable();
    }

    @ApiRequest(value = "/tunnelApps", note = "查找应用")
    public Set<String> tunnelApps() {

        Set<String> result = new HashSet<String>();

        if (tunnelClusterStore != null) {
            Collection<String> agentIds = tunnelClusterStore.allAgentIds();

            for (String id : agentIds) {
                String appName = findAppNameFromAgentId(id);
                if (appName != null) {
                    result.add(appName);
                } else {
                    log.warn("illegal agentId: {}", id);
                }
            }

        }

        return result;
    }

    @ApiRequest(value = "/tunnelAgentInfo", note = "查找节点信息")
    public Map<String, AgentClusterInfo> tunnelAgentIds(AppDTO request) {
        if (tunnelClusterStore != null) {
            return tunnelClusterStore.agentInfo(request.getApp());
        }

        return Collections.emptyMap();
    }

    @ApiRequest(value = "/agentInfo", note = "查找节点信息")
    public List<AgentClusterInfo> agentInfo(AppDTO request) {
        if (tunnelClusterStore != null) {
            Map<String, AgentClusterInfo> agentInfos = tunnelClusterStore.agentInfo(request.getApp());

            return agentInfos.entrySet().stream()
                    .map(entry -> {
                        AgentClusterInfo info = entry.getValue();
                        info.setAgentId(entry.getKey());
                        return info;
                    }).collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    private static String findAppNameFromAgentId(String id) {
        int index = id.indexOf('_');
        if (index < 0 || index >= id.length()) {
            return null;
        }

        return id.substring(0, index);
    }
}
