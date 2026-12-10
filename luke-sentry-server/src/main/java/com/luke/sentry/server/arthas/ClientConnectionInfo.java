package com.luke.sentry.server.arthas;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.Promise;
import lombok.Data;

/**
 * 
 * @author hengyunabc 2019-08-27
 *
 */
@Data
public class ClientConnectionInfo {

    @JsonIgnore
    private ChannelHandlerContext channelHandlerContext;

    private String agentId;
    private String host;
    private int port;

    /**
     * wait for agent connect
     */
    @JsonIgnore
    private Promise<Channel> promise;

}
