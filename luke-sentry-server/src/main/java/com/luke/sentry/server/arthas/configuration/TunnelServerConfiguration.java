package com.luke.sentry.server.arthas.configuration;

import com.luke.sentry.server.arthas.ArthasTunnelService;
import com.luke.sentry.server.arthas.cluster.TunnelClusterStore;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hengyunabc 2020-10-27
 */
@Configuration
@AutoConfigureAfter(RedisAutoConfiguration.class)
@RequiredArgsConstructor
public class TunnelServerConfiguration {

    @Value("${port:8080}")
    private int port;

    private final ArthasProperties arthasProperties;

    @Bean
    @ConditionalOnMissingBean
    public ArthasTunnelService tunnelServer(@Autowired(required = false) TunnelClusterStore tunnelClusterStore) {
        arthasProperties.getServer().setPort(port);
        ArthasTunnelService arthasService = new ArthasTunnelService(arthasProperties);

        if (tunnelClusterStore != null) {
            arthasService.setTunnelClusterStore(tunnelClusterStore);
        }
        return arthasService;
    }

}