package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

public class G1GcModule extends GcModule {
    public G1GcModule(List<GarbageCollectorMXBean> beans) {
        super(beans);
    }

    @Override
    protected String getOldGcName() {
        return "G1 Old Generation";
    }

    @Override
    protected String getYoungGcName() {
        return "G1 Young Generation";
    }
}

