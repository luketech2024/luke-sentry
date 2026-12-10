package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

public class ParallelGcModule extends GcModule {
    public ParallelGcModule(List<GarbageCollectorMXBean> beans) {
        super(beans);
    }

    @Override
    protected String getOldGcName() {
        return "PS MarkSweep";
    }

    @Override
    protected String getYoungGcName() {
        return "PS Scavenge";
    }
}

