package com.luke.sentry.server.arthas.configuration;

import com.luke.sentry.server.arthas.utils.InetAddressUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author hengyunabc 2019-08-29
 */
@Component
@ConfigurationProperties(prefix = "arthas")
@Data
public class ArthasProperties {

    public static final String DEFAULT_ARTHAS_PATH = "/arthas";
    public static final String DEFAULT_WEBSOCKET_PATH = "/ws";
    public static final String DEFAULT_API_PATH = "/api";
    public static final String DEFAULT_PROXY_PATH = "/proxy";

    private Server server = new Server();

    @Data
    public static class Server {

        private int port = 8080;

        private String path = DEFAULT_ARTHAS_PATH;

        /**
         * 客户端连接的地址。也用于保存到redis里，当部署tunnel server集群里需要。不配置则会自动获取
         */
        private String clientConnectHost = InetAddressUtil.getInetAddress();

        public String getWebsocketPath() {
            return path + DEFAULT_WEBSOCKET_PATH;
        }

        public String getApiPath() {
            return path + DEFAULT_API_PATH;
        }

        public String getProxyPath() {
            return getApiPath() + DEFAULT_PROXY_PATH;
        }
    }

}
