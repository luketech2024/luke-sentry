package com.luke.sentry.server.arthas.web;


import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.arthas.AgentClusterInfo;
import com.luke.sentry.server.arthas.ArthasTunnelService;
import com.luke.sentry.server.arthas.cluster.TunnelClusterStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApiController(urlPath = "/arthas/api/cluster", note = "arthas集群相关接口")
@RequiredArgsConstructor
public class ClusterController {

    private final ArthasTunnelService arthasTunnelService;

    @ApiRequest(value = "/findHost", note = "查找集群主机")
    public String execute(AgentDTO agent) {
        TunnelClusterStore tunnelClusterStore = arthasTunnelService.getTunnelClusterStore();

        String host = null;
        if (tunnelClusterStore != null) {
            AgentClusterInfo info = tunnelClusterStore.findAgent(agent.getAgentId());
            host = info.getClientConnectHost();
        }

        if (host == null) {
            host = "";
        }

        log.info("arthas cluster findHost, agentId: {}, host: {}", agent.getAgentId(), host);

        return host;
    }
}
