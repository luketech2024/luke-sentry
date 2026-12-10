package com.luke.sentry.server.netty.handler;

import com.taobao.arthas.common.ArthasConstants;
import com.luke.sentry.server.arthas.ArthasHttpHandler;
import com.luke.sentry.server.arthas.ArthasTunnelService;
import com.luke.sentry.server.arthas.TunnelSocketFrameHandler;
import com.luke.sentry.server.arthas.configuration.ArthasProperties;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpContentCompressor;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketServerCompressionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;

import java.util.concurrent.ThreadPoolExecutor;

/**
 *
 * @since 2025/9/25 16:38
 */
@Slf4j
public class ProtocolRouterHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    private final ArthasTunnelService arthasService;

    private final ThreadPoolExecutor workThreadPool;

    private final HttpServerHandler httpServerHandler;

    private final ResourceLoader resourceLoader;

    private final static String WEBSOCKET_COMPRESSION_HANDLER = "websocket-compression";
    private final static String WEBSOCKET_SERVER_HANDLER = "websocket-server";
    private final static String ARTHAS_SERVER_HANDLER = "arthas-server";
    private final static String ARTHAS_STATIC_SERVER_HANDLER = "arthas-static-server";
    private final static String HTTP_SERVER_HANDLER = "http-server";
    private final static String HTTP_COMPRESSOR_HANDLER = "http-compressor";

    public ProtocolRouterHandler(ThreadPoolExecutor workThreadPool, ArthasTunnelService arthasService, ResourceLoader resourceLoader, boolean performanceDebugLog) {
        this.resourceLoader = resourceLoader;
        this.arthasService = arthasService;
        this.workThreadPool = workThreadPool;
        this.httpServerHandler = new HttpServerHandler(workThreadPool, performanceDebugLog);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        ChannelPipeline pipeline = ctx.pipeline();
        if (isArthasWebSocketHandshake(request)) {
            addArthasWebsocketHandler(pipeline);
        } else if (isArthasHttp(request)) {
            addArthasHttpHandler(pipeline);
        } else {
            addHttpHandler(pipeline);
        }
        pipeline.remove(this);

        request.retain();
        ctx.fireChannelRead(request);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("路由处理异常", cause);
        ctx.close();
    }

    private void addArthasWebsocketHandler(ChannelPipeline pipeline) {
        pipeline.addLast(arthasService.getWorkerGroup(), WEBSOCKET_COMPRESSION_HANDLER, new WebSocketServerCompressionHandler());

        ArthasProperties arthasProperties = arthasService.getArthasProperties();
        pipeline.addLast(arthasService.getWorkerGroup(), WEBSOCKET_SERVER_HANDLER, new WebSocketServerProtocolHandler(arthasProperties.getServer().getWebsocketPath(), null, true, ArthasConstants.MAX_HTTP_CONTENT_LENGTH, false, true, 10000L));

        pipeline.addLast(arthasService.getWorkerGroup(), ARTHAS_SERVER_HANDLER, new TunnelSocketFrameHandler(arthasService));
    }

    private void addArthasHttpHandler(ChannelPipeline pipeline) {
        if (pipeline.get(ARTHAS_STATIC_SERVER_HANDLER) == null) {
            pipeline.addLast(arthasService.getWorkerGroup(), ARTHAS_STATIC_SERVER_HANDLER, new ArthasHttpHandler(arthasService, resourceLoader, workThreadPool));
        }
    }

    private void addHttpHandler(ChannelPipeline pipeline) {
        // 客户端响应压缩
        pipeline.addLast(HTTP_COMPRESSOR_HANDLER, new HttpContentCompressor());
        pipeline.addLast(HTTP_SERVER_HANDLER, httpServerHandler);
    }

    private boolean isArthasWebSocketHandshake(FullHttpRequest request) {
        ArthasProperties arthasProperties = arthasService.getArthasProperties();
        return request.method() == HttpMethod.GET
                && request.uri().startsWith(arthasProperties.getServer().getWebsocketPath())
                && request.headers().contains(HttpHeaderNames.UPGRADE)
                && "websocket".equalsIgnoreCase(request.headers().get(HttpHeaderNames.UPGRADE));
    }

    private boolean isArthasHttp(FullHttpRequest request) {
        ArthasProperties arthasProperties = arthasService.getArthasProperties();
        return request.uri().startsWith(arthasProperties.getServer().getPath());
    }
}
