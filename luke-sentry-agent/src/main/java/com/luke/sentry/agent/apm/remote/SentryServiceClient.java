package com.luke.sentry.agent.apm.remote;

import com.luke.sentry.sdk.AppMeta;
import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryEventType;
import com.luke.sentry.sdk.report.SentryReporter;
import java.util.Date;
import org.apache.skywalking.apm.agent.core.boot.BootService;
import org.apache.skywalking.apm.agent.core.boot.DefaultImplementor;
import org.apache.skywalking.apm.agent.core.logging.api.ILog;
import org.apache.skywalking.apm.agent.core.logging.api.LogManager;

@DefaultImplementor
public class SentryServiceClient implements BootService {

    private static final ILog logger = LogManager.getLogger(SentryServiceClient.class);

    /**
     * 最大批次条数
     */
    private static final int MAX_SIZE = 1000;


     /**
      * 初始化
      * @throws Throwable
      */
    @Override
    public void prepare() throws Throwable {

    }

     /**
      * 启动
      * @throws Throwable
      */
    @Override
    public void boot() throws Throwable {
        try {
            EventObject eventObj = SentryEventType.start.getEventObj(new AppMeta(new Date()));
            SentryReporter.report(eventObj);
        } catch (Exception e) {
            logger.error("SentryServiceClient boot exception", e);
        }
    }

    @Override
    public void onComplete() throws Throwable {}

     /**
      * 关闭
      * @throws Throwable
      */
    @Override
    public void shutdown() throws Throwable {
        try {
            EventObject eventObj = SentryEventType.stop.getEventObj(new AppMeta(new Date()));
            SentryReporter.report(eventObj);
        } catch (Exception e) {
            logger.error("SentryServiceClient shutdown exception", e);
        }
    }
}
