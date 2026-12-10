package com.luke.sentry.server.netty;

import com.luke.sentry.server.arthas.ArthasTunnelService;
import com.luke.sentry.server.netty.handler.HttpPipelineInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Netty服务端
 */
@Component
@Slf4j
public class NettyServer implements ApplicationRunner, Ordered {

    /**
     * 服务端口
     */
    @Value("${port:8080}")
    private int port;

    /**
     * 指定工作线程数
     */
    @Value("${work.threads:0}")
    private int workThreads;

    /**
     * Netty 项目程池队列大小：当队列满时才触发回退 IO 同步处理，避免仅因 active=max 就阻塞 IO。
     */
    @Value("${netty.http.work.queue-size:1000}")
    private int workQueueSize;

    /**
     * 是否开启端到端拆解日志
     */
    @Value("${performance.debug.log:false}")
    private boolean performanceDebugLog;

    @Resource
    private ArthasTunnelService arthasService;

    @Resource
    private ResourceLoader resourceLoader;

    /**
     * 服务启动，监听端口
     *
     * @param args
     * @throws Exception
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (port != 0) {
            // Boss 线程，负责服务启动时监听端口
            EventLoopGroup bossGroup = new NioEventLoopGroup(1, new DefaultThreadFactory("Sentry-Boss", true));
            // IO 工作线程，处理IO连接、读写操作
            EventLoopGroup ioGroup = new NioEventLoopGroup(getIOThreads(), new DefaultThreadFactory("Sentry-IO", true));
            // work 线程，处理业务请求
            ThreadPoolExecutor workThreadPool = getWorkThreadPool();
            ServerBootstrap boot = new ServerBootstrap();
            boot.group(bossGroup, ioGroup)
                    .channel(NioServerSocketChannel.class)
                    .localAddress(port)
                    .childHandler(new HttpPipelineInitializer(workThreadPool, arthasService, resourceLoader, performanceDebugLog));
            ChannelFuture channelFuture = boot.bind().sync();
            log.info("监听端口：{}，服务启动成功！", port);
            // 启动Netty 服务端, 阻塞当前主线程, 监听端口请求
            try {
                channelFuture.channel().closeFuture().sync();
            } catch (Exception e) {
                log.error("服务监听异常，原因：{}", e.getMessage());
            } finally {
                try {
                    if (workThreadPool != null) {
                        workThreadPool.shutdown();
                    }
                    ioGroup.shutdownGracefully().sync();
                    bossGroup.shutdownGracefully().sync();
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 获取IO线程数
     *
     * @return
     */
    private int getIOThreads() {
        return Runtime.getRuntime().availableProcessors() * 2;
    }

    /**
     * work 线程池
     */
    public ThreadPoolExecutor getWorkThreadPool() {
        return workThreads > 0 ? new ThreadPoolExecutor(workThreads, workThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(workQueueSize),
                new DefaultThreadFactory("Sentry-Work", false),
                new ThreadPoolExecutor.DiscardPolicy()) : null;
    }

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }
}
