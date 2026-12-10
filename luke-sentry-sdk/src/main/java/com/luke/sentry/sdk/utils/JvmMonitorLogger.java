package com.luke.sentry.sdk.utils;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.OptionHelper;
import org.slf4j.LoggerFactory;


/**
 * 指标日志单独输出到monitor目录
 * 单例
 */
public class JvmMonitorLogger {

    final static private String FILE_NAME = "${logging.path}/monitor/JvmMonitor.log";

    final static private String FILE_NAME_PATTERN = "${logging.path}/monitor/JvmMonitor.%d{yyyy-MM-dd}";

    final static private int MAX_HISTORY = 2;

    final static private String TOTAL_SIZE_CAP = "30GB";

    public static org.slf4j.Logger getLogger() {
        return JvmMonitorLogger.Holder.INSTANCE.logger;
    }

    private final Logger logger;


    private JvmMonitorLogger() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        logger = context.getLogger(JvmMonitorLogger.class);
        logger.setAdditive(false);
        logger.addAppender(createRollingFileAppender());
        logger.addAppender(createConsoleAppender());
    }

    private FileAppender<ILoggingEvent> createRollingFileAppender() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        RollingFileAppender<ILoggingEvent> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("com.luke.sentry.JvmMonitor.file");
        appender.setFile(OptionHelper.substVars(FILE_NAME, context));
        appender.setAppend(true);
        appender.setPrudent(false);
        appender.setRollingPolicy(createRollingPolicy(context, appender));
        appender.setEncoder(createEncoder(context));
        appender.start();
        return appender;
    }

    private TimeBasedRollingPolicy<ILoggingEvent> createRollingPolicy(LoggerContext context,
                                                                             FileAppender<ILoggingEvent> appender) {
        TimeBasedRollingPolicy<ILoggingEvent> policy = new TimeBasedRollingPolicy<>();
        String fp = OptionHelper.substVars(FILE_NAME_PATTERN, context);
        policy.setFileNamePattern(fp);
        policy.setMaxHistory(MAX_HISTORY);
        policy.setTotalSizeCap(FileSize.valueOf(TOTAL_SIZE_CAP));
        policy.setParent(appender);
        policy.setContext(context);
        policy.start();
        return policy;
    }

    private static PatternLayoutEncoder createEncoder(LoggerContext context) {
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%msg%n");
        encoder.start();
        return encoder;
    }

    private ConsoleAppender<ILoggingEvent> createConsoleAppender() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        ConsoleAppender<ILoggingEvent> appender = new ConsoleAppender<>();
        appender.setContext(context);
        appender.setName("com.luke.sentry.JvmMonitor.console");
        appender.setEncoder(createEncoder(context));
        appender.start();
        return appender;
    }

    private static class Holder {
        private static final JvmMonitorLogger INSTANCE = new JvmMonitorLogger();
    }
}
