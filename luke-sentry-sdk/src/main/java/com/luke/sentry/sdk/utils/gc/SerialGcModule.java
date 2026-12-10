package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

public class SerialGcModule extends GcModule {
    public SerialGcModule(List<GarbageCollectorMXBean> beans) {
        super(beans);
    }

    @Override
    protected String getOldGcName() {
        return "MarkSweepCompact";
    }

    @Override
    protected String getYoungGcName() {
        return "Copy";
    }
}

