package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

public class CmsGcModule extends GcModule {
    public CmsGcModule(List<GarbageCollectorMXBean> beans) {
        super(beans);
    }

    @Override
    protected String getOldGcName() {
        return "ConcurrentMarkSweep";
    }

    @Override
    protected String getYoungGcName() {
        return "ParNew";
    }
}

