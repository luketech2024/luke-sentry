package com.luke.sentry.server.arthas;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author hengyunabc 2020-10-30
 */
@Data
@NoArgsConstructor
@ToString
public class AgentClusterInfo {
    /**
     * agent本身以哪个ip连接到 tunnel server
     */
    private String host;
    private int port;
    private String arthasVersion;

    /**
     * agent 连接到的 tunnel server 的ip
     */
    private String clientConnectHost;

    private String agentId;

    private String connectionString;

    public AgentClusterInfo(AgentInfo agentInfo, String clientConnectHost) {
        this.host = agentInfo.getHost();
        this.port = agentInfo.getPort();
        this.arthasVersion = agentInfo.getArthasVersion();
        this.clientConnectHost = clientConnectHost;

    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
        this.connectionString = String.format("/arthas/?targetServer=%s&agentId=%s", clientConnectHost, agentId);
    }
}
