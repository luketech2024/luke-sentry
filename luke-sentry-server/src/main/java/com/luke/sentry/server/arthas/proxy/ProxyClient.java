package com.luke.sentry.server.arthas.proxy;

import cn.hutool.core.thread.NamedThreadFactory;
import com.luke.sentry.server.arthas.*;
import com.luke.sentry.server.arthas.cluster.TunnelClusterStore;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.CloseWebSocketFrame;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;
import io.netty.util.concurrent.FutureListener;
import io.netty.util.concurrent.GlobalEventExecutor;
import io.netty.util.concurrent.Promise;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 *
 * @since 2025/9/28 15:47
 */
@Slf4j
@RequiredArgsConstructor
public class ProxyClient {

    private final ArthasTunnelService arthasService;

    public void connect(ChannelHandlerContext ctx, String agentId, String uri, String method, TunnelSocketFrameHandler handler) {
        TunnelClusterStore tunnelClusterStore = arthasService.getTunnelClusterStore();
        if (tunnelClusterStore == null) {
            responseError(ctx, () -> wrapMessage(method, "TunnelClusterStore == null"));
            return;
        }

        AgentClusterInfo info = tunnelClusterStore.findAgent(agentId);
        if (info == null || StringUtils.isEmpty(info.getClientConnectHost())) {
            responseError(ctx, () -> wrapMessage(method, "Can not find arthas agent by id: " + agentId));
            return;
        }

        String host = info.getClientConnectHost();
        NioEventLoopGroup worker = new NioEventLoopGroup(1, new NamedThreadFactory(agentId + "-" + method + "-PROXY-EPOLL", false));
        int port = arthasService.getArthasProperties().getServer().getPort();

        Promise<Channel> backendChannelPromise = GlobalEventExecutor.INSTANCE.newPromise();
        Bootstrap bootstrap = new Bootstrap()
                .channel(NioSocketChannel.class)
                .group(worker)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline pipeline = ch.pipeline();
                        pipeline.addLast(new HttpClientCodec());
                        pipeline.addLast(new HttpObjectAggregator(8192));
                        pipeline.addLast(WebSocketClientCompressionHandler.INSTANCE);
                        pipeline.addLast(new ProxyWebSocketHandler(host, port, uri, backendChannelPromise));
                    }
                });

        backendChannelPromise.addListener((FutureListener<Channel>) future -> {
            Channel backendChannel = future.getNow();
            if (future.isSuccess()) {
                ctx.pipeline().remove(handler);

                backendChannel.pipeline().removeLast();

                backendChannel.pipeline().addLast(new RelayHandler(ctx.channel()));
                ctx.pipeline().addLast(new RelayHandler(backendChannel));

                backendChannel.closeFuture()
                        .addListener((ChannelFutureListener) f -> ChannelUtils.closeOnFlush(ctx.channel()));
            } else {
                log.error(wrapMessage(method, "wait for open tunnel channelFuture error. agentIds: {}, info: {}"), agentId, info);
                ChannelUtils.closeOnFlush(ctx.channel());
            }
        });

        ChannelFuture channelFuture = bootstrap.connect(host, port);
        channelFuture.addListener((ChannelFutureListener) f -> {
            if (f.isSuccess()) {
                log.info(wrapMessage(method, "连接到后端服务成功: {}:{}{}"), host, port, uri);
            } else {
                log.error(wrapMessage(method, "连接到后端服务失败: {}:{}{}"), host, port, uri, f.cause());
                ChannelUtils.closeOnFlush(ctx.channel());
            }
        });

        boolean waitResult = backendChannelPromise.awaitUninterruptibly(20, TimeUnit.SECONDS);
        if (waitResult) {
            log.info(wrapMessage(method, "connect success, agentId: {}, info: {}"),
                    agentId, info);
        } else {
            log.error(wrapMessage(method, "connect timeout, agentId: {}, info: {}"),
                    agentId, info);
            ChannelUtils.closeOnFlush(ctx.channel());
        }

        ctx.channel().closeFuture().addListener(future -> worker.shutdownGracefully());
    }

    private static void responseError(ChannelHandlerContext tunnelSocketCtx, Supplier<String> errorMsg) {
        tunnelSocketCtx.channel().writeAndFlush(new CloseWebSocketFrame(2000, errorMsg.get()));
        throw new IllegalArgumentException(errorMsg.get());
    }

    private static String wrapMessage(String method, String message) {
        return String.format("[%s]%s", method, message);
    }
}
