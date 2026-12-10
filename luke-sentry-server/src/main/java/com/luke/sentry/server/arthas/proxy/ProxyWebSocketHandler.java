package com.luke.sentry.server.arthas.proxy;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshakerFactory;
import io.netty.handler.codec.http.websocketx.WebSocketVersion;
import io.netty.util.concurrent.Promise;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

/**
 *
 * @since 2025/9/28 11:13
 */
@Slf4j
@RequiredArgsConstructor
public class ProxyWebSocketHandler extends SimpleChannelInboundHandler<Object> {

    private final String backendHost;

    private final int backendPort;

    private final String frontendUri;

    private final Promise<Channel> promise;

    private WebSocketClientHandshaker handshaker;

    private URI uri;

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        uri = URI.create(String.format("ws://%s:%s%s", backendHost, backendPort, frontendUri));
        handshaker = WebSocketClientHandshakerFactory.newHandshaker(uri, WebSocketVersion.V13, null, true, new DefaultHttpHeaders());
        handshaker.handshake(ctx.channel());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
        if (!handshaker.isHandshakeComplete()) {
            handshaker.finishHandshake(ctx.channel(), (FullHttpResponse) msg);
            log.info("后端{}服务握手成功", uri);
            promise.setSuccess(ctx.channel());
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("后端{}连接异常", uri, cause);
        promise.setFailure(cause);
        ctx.close();
    }
}