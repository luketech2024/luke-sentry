package com.luke.sentry.server.service.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.luke.sentry.server.entity.ApiEntity;
import com.luke.sentry.server.entity.EndPointEnum;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiEntityProcessorTest {

    @Mock
    private AppListService appListService;

    @Mock
    private ExcepRuleService ruleService;

    @InjectMocks
    private ApiEntityProcessor processor;

    private static ApiEntity entity(String app) {
        ApiEntity e = new ApiEntity();
        e.setAppName(app);
        e.setTargetApi("OrderController.detail");
        e.setEntryTime(1_700_000_000_000L);
        return e;
    }

    @Test
    void unregisteredAppIsDropped() {
        when(appListService.resolveProjectKey("ghost", EndPointEnum.BACK)).thenReturn(null);
        assertNull(processor.process(entity("ghost")));
    }

    @Test
    void registeredAppGetsProjectAndNanoTime() {
        when(appListService.resolveProjectKey("order", EndPointEnum.BACK)).thenReturn("default");
        when(ruleService.list(anyString(), anyString())).thenReturn(Collections.emptyList());
        ApiEntity out = processor.process(entity("order"));
        assertEquals("default", out.getProjectKey());
        long nanos = out.getEntryTime();
        assertTrue(nanos >= 1_700_000_000_000L * 1_000_000 && nanos < (1_700_000_000_000L + 1) * 1_000_000, "entryTime=" + nanos);
    }
}
