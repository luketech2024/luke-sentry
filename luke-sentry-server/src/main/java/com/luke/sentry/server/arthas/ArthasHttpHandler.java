package com.luke.sentry.server.arthas;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.luke.sentry.server.arthas.configuration.ArthasProperties;
import com.luke.sentry.server.arthas.web.ProxyController;
import com.luke.sentry.server.netty.handler.HttpService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 *
 * @since 2025/9/25 16:38
 */
@Slf4j
public class ArthasHttpHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    static {
        MIME_TYPES.put("html", "text/html; charset=UTF-8");
        MIME_TYPES.put("htm", "text/html; charset=UTF-8");
        MIME_TYPES.put("css", "text/css; charset=UTF-8");
        MIME_TYPES.put("js", "application/javascript; charset=UTF-8");
        MIME_TYPES.put("json", "application/json; charset=UTF-8");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("gif", "image/gif");
        MIME_TYPES.put("ico", "image/x-icon");
        MIME_TYPES.put("txt", "text/plain; charset=UTF-8");
        MIME_TYPES.put("xml", "application/xml; charset=UTF-8");
    }

    private final ProxyController proxyController;

    private final ArthasTunnelService arthasService;

    private final ResourceLoader resourceLoader;

    private final HttpService httpService;

    private final Cache<String, ResourceCache> resourceCache;

    public ArthasHttpHandler(ArthasTunnelService arthasService, ResourceLoader resourceLoader, ThreadPoolExecutor workPool) {
        this.arthasService = arthasService;
        this.resourceLoader = resourceLoader;
        this.httpService = new HttpService(workPool, false);
        this.proxyController = new ProxyController(arthasService);
        this.resourceCache = Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .build();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
        String uri = request.uri();
        ArthasProperties arthasProperties = arthasService.getArthasProperties();
        if (uri.startsWith(arthasProperties.getServer().getProxyPath())) {
            proxyController.execute(ctx, request);
        } else if (uri.startsWith(arthasProperties.getServer().getApiPath())) {
            httpService.execute(ctx, request);
        } else {
            accessStaticResource(ctx, request);
        }
    }

    private void accessStaticResource(ChannelHandlerContext ctx, FullHttpRequest request) {
        String uri = request.uri();
        if (!request.method().equals(HttpMethod.GET)) {
            HttpService.writerResponse(ctx, HttpResponseStatus.METHOD_NOT_ALLOWED);
            return;
        }

        String path = sanitizePath(uri);
        if (path == null) {
            HttpService.writerResponse(ctx, HttpResponseStatus.FORBIDDEN);
            return;
        }

        if (path.isEmpty() || path.equals("/")) {
            path = "/index.html";
        }

        serveResource(ctx, path);
    }

    private String sanitizePath(String uri) {
        try {
            // 解析路径，防止路径遍历攻击
            URI parsedUri = new URI(uri);
            String path = parsedUri.getPath();

            if (path == null || path.contains("..")) {
                return null;
            }

            String basePath = arthasService.getArthasProperties().getServer().getPath();
            if (path.startsWith(basePath)) {
                path = path.substring(basePath.length());
            }

            return path.isEmpty() ? "" : path;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    private void serveResource(ChannelHandlerContext ctx, String resourcePath) {
        String location = ResourceLoader.CLASSPATH_URL_PREFIX + "static" + resourcePath;

        ResourceCache cached = resourceCache.getIfPresent(location);
        if (cached != null) {
            sendResource(ctx, cached.content, cached.contentType, true);
            return;
        }

        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            log.warn("资源未找到: {}", location);
            HttpService.writerResponse(ctx, HttpResponseStatus.NOT_FOUND);
            return;
        }

        try (InputStream inputStream = resource.getInputStream()) {

            // 读取资源内容
            byte[] content = readAllBytes(inputStream);
            String contentType = getContentType(resourcePath);

            if (content.length < 1024 * 1024) {
                resourceCache.put(location, new ResourceCache(content, contentType));
            }

            sendResource(ctx, content, contentType, false);
        } catch (Exception e) {
            log.error("服务资源失败: {}", location, e);
            HttpService.writerResponse(ctx, HttpResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    private String getContentType(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "application/octet-stream";
        }

        String extension = filename.substring(lastDot + 1).toLowerCase();
        return MIME_TYPES.getOrDefault(extension, "application/octet-stream");
    }

    private void sendResource(ChannelHandlerContext ctx, byte[] content, String contentType, boolean fromCache) {
        ByteBuf contentBuf = Unpooled.wrappedBuffer(content);
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, contentBuf);

        response.headers().set(HttpHeaderNames.CONTENT_TYPE, contentType);
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, content.length);
        response.headers().set(HttpHeaderNames.CACHE_CONTROL, "public, max-age=300");

        if (!fromCache) {
            response.headers().set(HttpHeaderNames.LAST_MODIFIED,
                    DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now()));
        }

        ctx.writeAndFlush(response);
        log.debug("服务资源成功，大小: {} bytes, 类型: {}", content.length, contentType);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("静态资源处理异常", cause);
        ctx.close();
    }

    private static class ResourceCache {
        final byte[] content;
        final String contentType;

        ResourceCache(byte[] content, String contentType) {
            this.content = content;
            this.contentType = contentType;
        }
    }
}
