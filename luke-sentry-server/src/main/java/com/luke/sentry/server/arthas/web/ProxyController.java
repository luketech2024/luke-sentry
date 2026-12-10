package com.luke.sentry.server.arthas.web;

import com.alibaba.arthas.tunnel.common.MethodConstants;
import com.alibaba.arthas.tunnel.common.SimpleHttpResponse;
import com.alibaba.arthas.tunnel.common.URIConstans;
import com.luke.sentry.server.arthas.AgentInfo;
import com.luke.sentry.server.arthas.ArthasTunnelService;
import com.luke.sentry.server.arthas.configuration.ArthasProperties;
import com.luke.sentry.server.netty.handler.HttpService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.concurrent.GlobalEventExecutor;
import io.netty.util.concurrent.Promise;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 代理http请求到具体的 arthas agent里
 *
 * @author hengyunabc 2020-10-22
 */
@Slf4j
@RequiredArgsConstructor
public class ProxyController {

    private final ArthasTunnelService arthasTunnelService;

    //    @RequestMapping("/arthas/api/proxy/{agentId}/**")
    public void execute(ChannelHandlerContext ctx, FullHttpRequest request) throws InterruptedException, ExecutionException, TimeoutException {
        String fullPath = request.uri();

        UriComponents components = UriComponentsBuilder.fromUriString(fullPath).build();
        List<String> pathSegments = components.getPathSegments();
        if (pathSegments.size() < 4) {
            HttpService.writerResponse(ctx, HttpResponseStatus.NOT_FOUND);
            return;
        }

        ArthasProperties arthasProperties = arthasTunnelService.getArthasProperties();
        String agentId = pathSegments.get(3);
        String targetUrl = fullPath.substring((arthasProperties.getServer().getProxyPath() + "/").length() + agentId.length());

        log.info("http proxy, agentId: {}, targetUrl: {}", agentId, targetUrl);

        Optional<AgentInfo> findAgent = arthasTunnelService.findAgent(agentId);

        if (findAgent.isPresent()) {
            String requestId = RandomStringUtils.random(20, true, true).toUpperCase();

            ChannelHandlerContext agentCtx = findAgent.get().getChannelHandlerContext();

            Promise<SimpleHttpResponse> httpResponsePromise = GlobalEventExecutor.INSTANCE.newPromise();

            arthasTunnelService.addProxyRequestPromise(requestId, httpResponsePromise);

            URI uri = UriComponentsBuilder.newInstance().scheme(URIConstans.RESPONSE).path("/")
                    .queryParam(URIConstans.METHOD, MethodConstants.HTTP_PROXY).queryParam(URIConstans.ID, agentId)
                    .queryParam(URIConstans.TARGET_URL, targetUrl).queryParam(URIConstans.PROXY_REQUEST_ID, requestId)
                    .build().toUri();

            agentCtx.channel().writeAndFlush(new TextWebSocketFrame(uri.toString()));
            log.info("waiting for arthas agent http proxy, agentId: {}, targetUrl: {}", agentId, targetUrl);

            SimpleHttpResponse simpleHttpResponse = httpResponsePromise.get(15, TimeUnit.SECONDS);

            FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.valueOf(simpleHttpResponse.getStatus()), Unpooled.wrappedBuffer(simpleHttpResponse.getContent()));
            for (Entry<String, String> entry : simpleHttpResponse.getHeaders().entrySet()) {
                response.headers().set(entry.getKey(), entry.getValue());
            }
            ctx.writeAndFlush(response);
        } else {
            log.error("can not find agent by agentId: {}", agentId);
            HttpService.writerResponse(ctx, HttpResponseStatus.NOT_FOUND);
        }


    }
}
