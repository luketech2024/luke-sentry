package com.luke.sentry.server.job;

import com.luke.sentry.server.service.common.AlerterCpuScanService;
import com.luke.sentry.server.service.common.AlerterGcScanService;
import com.luke.sentry.server.service.common.AlerterJvmScanService;
import com.luke.sentry.server.service.common.AlerterScanService;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 定时任务（告警扫描、数据清理）。
 *
 * <p>多实例部署时通过 Redis 锁保证同一任务同一时刻只在一个实例上执行。
 * 执行周期可通过 {@code luke-sentry.job.*} 配置，设置 {@code luke-sentry.job.enabled=false} 可整体关闭。
 */
@Slf4j
@Component
@EnableScheduling
@ConditionalOnProperty(prefix = "luke-sentry.job", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ScheduledJobs {

    private static final String LOCK_PREFIX = "luke-sentry:job-lock:";

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end", Long.class);

    @Autowired
    private AlerterScanService alerterScanService;

    @Autowired
    private AlerterCpuScanService alerterCpuScanService;

    @Autowired
    private AlerterJvmScanService alerterJvmScanService;

    @Autowired
    private AlerterGcScanService alerterGcScanService;

    @Autowired
    private DataCleanJob dataCleanJob;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /** 单次执行的锁超时时间，需大于任务最长耗时 */
    @Value("${luke-sentry.job.lock-timeout-seconds:300}")
    private long lockTimeoutSeconds;

    /** 异常规则告警扫描 */
    @Scheduled(cron = "${luke-sentry.job.alert-scan-cron:0 * * * * ?}")
    public void alertScan() {
        runExclusively("alertScan", alerterScanService::scanAlt);
    }

    /** 接口阈值告警 */
    @Scheduled(cron = "${luke-sentry.job.threshold-scan-cron:10 * * * * ?}")
    public void thresholdScan() {
        runExclusively("thresholdScan", alerterScanService::thresholdCheck);
    }

    /** CPU 阈值告警（依赖 Prometheus） */
    @Scheduled(cron = "${luke-sentry.job.cpu-threshold-cron:20 * * * * ?}")
    public void cpuThreshold() {
        runExclusively("cpuThreshold", alerterCpuScanService::thresholdCheck);
    }

    /** JVM 阈值告警 */
    @Scheduled(cron = "${luke-sentry.job.jvm-threshold-cron:30 * * * * ?}")
    public void jvmThreshold() {
        runExclusively("jvmThreshold", alerterJvmScanService::thresholdCheck);
    }

    /** GC 阈值告警 */
    @Scheduled(cron = "${luke-sentry.job.gc-threshold-cron:40 * * * * ?}")
    public void gcThreshold() {
        runExclusively("gcThreshold", alerterGcScanService::thresholdCheck);
    }

    /** 历史数据清理 */
    @Scheduled(cron = "${luke-sentry.job.data-clean-cron:0 0 2 * * ?}")
    public void dataClean() {
        runExclusively("dataClean", dataCleanJob::execute);
    }

    private void runExclusively(String jobName, Runnable task) {
        String key = LOCK_PREFIX + jobName;
        String token = UUID.randomUUID().toString();
        Boolean locked;
        try {
            locked = redisTemplate.opsForValue().setIfAbsent(key, token, lockTimeoutSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("任务 {} 获取 Redis 锁失败，本次跳过", jobName, e);
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.debug("任务 {} 正在其他实例执行，本次跳过", jobName);
            return;
        }
        long start = System.currentTimeMillis();
        try {
            task.run();
            log.info("任务 {} 执行完成，耗时 {}ms", jobName, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("任务 {} 执行异常", jobName, e);
        } finally {
            try {
                redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(key), token);
            } catch (Exception e) {
                log.warn("任务 {} 释放 Redis 锁失败，将在超时后自动释放", jobName, e);
            }
        }
    }
}
