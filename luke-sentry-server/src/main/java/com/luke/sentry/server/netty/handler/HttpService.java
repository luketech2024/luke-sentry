package com.luke.sentry.server.netty.handler;

import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.invoker.ApiInvoker;
import com.luke.sentry.server.invoker.ApiProvider;
import com.luke.sentry.server.invoker.RespResultWrap;
import com.luke.sentry.server.invoker.Result;
import com.luke.sentry.server.service.common.FrontRequestTiming;
import com.luke.sentry.server.service.common.RequestContext;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.server.util.TokenUtil;
import com.luke.sentry.storage.entity.User;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadPoolExecutor;

import static com.luke.sentry.server.netty.head.HttpHeadParameter.JSON_CONTENT_TYPE;

/**
 *
 * @since 2025/9/25 19:18
 */
@Slf4j
@RequiredArgsConstructor
public class HttpService {

    private final ThreadPoolExecutor workThreadPool;

    /** 为 true 时：业务池未配置或已满导致在 IO 线程同步处理时打 WARN */
    private final boolean performanceDebugLog;

    public void execute(ChannelHandlerContext channelHandlerContext, FullHttpRequest fullHttpRequest) throws Exception {
        String requestBody = fullHttpRequest.content().toString(StandardCharsets.UTF_8);
        // Netty 已读完 body 并转为字符串的时刻（仍在 IO 线程或当前线程）
        long nettyBodyReadyMs = System.currentTimeMillis();
        HttpHeaders headers = fullHttpRequest.headers();
        String uri = fullHttpRequest.uri();
        boolean keepAlive = HttpUtil.isKeepAlive(fullHttpRequest);
        // 线程池未设置，直接用 IO 线程同步处理当前请求（可能阻塞 EventLoop）
        if (this.workThreadPool == null) {
            if (performanceDebugLog) {
                log.warn("Netty 项目程池未配置(work.threads=0)，请求在 IO 线程同步处理 thread={} uri={}",
                        Thread.currentThread().getName(), uri);
            }
            process(channelHandlerContext, uri, requestBody, headers, keepAlive, nettyBodyReadyMs);
        } else {
            // 仅当项目程池队列已满时才回退 IO 线程；active==max 只表示线程在跑，仍应 submit 排队
            int remaining = workThreadPool.getQueue() != null ? workThreadPool.getQueue().remainingCapacity() : 0;
            if (remaining <= 0) {
                if (performanceDebugLog) {
                    log.warn("Netty 项目程池队列已满，回退 IO 线程同步处理 thread={} uri={} active={} max={} queueSize={} remaining={}",
                            Thread.currentThread().getName(),
                            uri,
                            workThreadPool.getActiveCount(),
                            workThreadPool.getMaximumPoolSize(),
                            workThreadPool.getQueue().size(),
                            remaining);
                }
                process(channelHandlerContext, uri, requestBody, headers, keepAlive, nettyBodyReadyMs);
            } else {
                workThreadPool.submit(() -> process(channelHandlerContext, uri, requestBody, headers, keepAlive, nettyBodyReadyMs));
            }
        }
    }

    private void process(ChannelHandlerContext channelHandlerContext, String uri, String requestBody, HttpHeaders headers, boolean keepAlive,
                         long nettyBodyReadyMs) {
        FrontRequestTiming.onProcessBegin(nettyBodyReadyMs);
        try {
            RequestContext.setHead(headers);
            if (uri.startsWith("/api")) {
                String token = headers.get("token");
                // 校验token是否有效
                if (StringUtils.isBlank(token)) {
                    writeResponseOK(channelHandlerContext, keepAlive, new RespResultWrap(RespCodeEnum.SESSION_INVALIDATION.instanceException()).getValue());
                } else {
                    User user = TokenUtil.decode(token);
                    if (user == null) {
                        writeResponseOK(channelHandlerContext, keepAlive, new RespResultWrap(RespCodeEnum.SESSION_INVALIDATION.instanceException()).getValue());
                    } else {
                        UserContext.set(user);
                        doInvoke(channelHandlerContext, uri, requestBody, keepAlive);
                        UserContext.clean();
                    }
                }
            } else if (uri.startsWith("/agent") || uri.startsWith("/openApi")) {
                doInvoke(channelHandlerContext, uri, requestBody, keepAlive);
            } else if (uri.startsWith("/arthas")) {
                doInvoke(channelHandlerContext, uri, requestBody, keepAlive);
            } else {
                // 404：资源不存在
                // log.warn("请求资源不存在：{}", uri);
                writerResponse(channelHandlerContext, HttpResponseStatus.NOT_FOUND);
            }
        } finally {
            RequestContext.clean();
            FrontRequestTiming.clear();
        }
    }

    private void doInvoke(ChannelHandlerContext channelHandlerContext, String uri, String requestBody, boolean keepAlive) {
        ApiInvoker invoker = ApiProvider.lookup(uri);
        if (invoker != null) {
            Result result;
            try {
                result = invoker.execute(requestBody);
                writeResponseOK(channelHandlerContext, keepAlive, result.getValue());
            } catch (Throwable e) {
                // 500：服务器内部错误
                log.error("服务器内部异常", e);
                writerResponse(channelHandlerContext, HttpResponseStatus.INTERNAL_SERVER_ERROR);
            }
        } else {
            // 404：资源不存在
            log.warn("请求资源不存在：{}", uri);
            writerResponse(channelHandlerContext, HttpResponseStatus.NOT_FOUND);
        }
    }


    public static void writeResponseOK(ChannelHandlerContext ctx, boolean keepAlive, Object responseObj) {
        FullHttpResponse response = (FullHttpResponse) responseObj;
        if (keepAlive) {
            response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.KEEP_ALIVE);
        }
        ctx.writeAndFlush(response);
    }

    public static void writerResponse(ChannelHandlerContext ctx, HttpResponseStatus status) {
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, status);
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, JSON_CONTENT_TYPE);
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        ctx.writeAndFlush(response);
    }
}
