package com.luke.sentry.server.netty.handler;

import com.luke.sentry.server.arthas.ArthasTunnelService;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.core.io.ResourceLoader;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Http 流水线
 */
public class HttpPipelineInitializer extends ChannelInitializer<Channel> {

    private final ThreadPoolExecutor workThreadPool;

    private final ArthasTunnelService arthasService;

    private final ResourceLoader resourceLoader;

    /** 业务池回退 IO 线程时是否打日志，透传给 {@link ProtocolRouterHandler} */
    private final boolean performanceDebugLog;

    public HttpPipelineInitializer(ThreadPoolExecutor workThreadPool, ArthasTunnelService arthasService,
            ResourceLoader resourceLoader, boolean performanceDebugLog) {
        this.workThreadPool = workThreadPool;
        this.arthasService = arthasService;
        this.resourceLoader = resourceLoader;
        this.performanceDebugLog = performanceDebugLog;
    }

    /**
     * 处理器组装
     *
     * @param channel
     */
    @Override
    protected void initChannel(Channel channel) {
        ChannelPipeline pipeline = channel.pipeline();
        // 心跳检查，超过两分钟的空闲连接将被关闭
        pipeline.addLast(new IdleStateHandler(0L, 0L, 120L, TimeUnit.SECONDS));
        // 请求、响应转码
        pipeline.addLast("codec", new HttpServerCodec());
        // 消息聚合
        pipeline.addLast("aggregator", new HttpObjectAggregator(1024 * 1024));

        // 添加协议路由器来处理HTTP/WebSocket路由
        pipeline.addLast("router", new ProtocolRouterHandler(workThreadPool, arthasService, resourceLoader, performanceDebugLog));
    }
}
