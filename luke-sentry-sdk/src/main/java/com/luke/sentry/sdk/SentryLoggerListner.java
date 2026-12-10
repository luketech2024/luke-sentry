package com.luke.sentry.sdk;

import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryListner;
import com.luke.sentry.sdk.report.SentryReporter;
import com.luke.sentry.sdk.utils.JsonUtil;

public class SentryLoggerListner implements SentryListner {

    public static SentryListner getInstance() {
        return SentryLoggerListner.Holder.INSTANCE;
    }

    private static class Holder {
        private static final SentryListner INSTANCE = new SentryLoggerListner();
    }

    private SentryLoggerListner() {}

    @Override
    public void consumer(EventObject object) {
        SentryReporter.report(object);
    }
}
