package com.luke.sentry.server.service.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.storage.config.SentryProperties;
import com.luke.sentry.storage.entity.AppList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

class AppListServiceTest {

    private AppListService service;
    private SentryProperties props;

    @BeforeEach
    void setUp() {
        service = spy(new AppListService());
        service.init();
        props = new SentryProperties();
        ReflectionTestUtils.setField(service, "sentryProperties", props);
    }

    @Test
    void registeredAppReturnsItsProject() {
        doReturn("order").when(service).getProjectKey("order-service");
        assertEquals("order", service.resolveProjectKey("order-service", EndPointEnum.BACK));
        verify(service, never()).save(any());
    }

    @Test
    void unregisteredAppIsAutoRegisteredToDefaultProject() {
        doReturn(null).doReturn("default").when(service).getProjectKey("new-app");
        doReturn(true).when(service).save(any());
        doReturn(null).when(service).refresh("new-app");

        assertEquals("default", service.resolveProjectKey("new-app", EndPointEnum.FRONT));

        ArgumentCaptor<AppList> captor = ArgumentCaptor.forClass(AppList.class);
        verify(service).save(captor.capture());
        assertEquals("default", captor.getValue().getProjectKey());
        assertEquals("front", captor.getValue().getEndPoint());
    }

    @Test
    void autoRegisterDisabledDropsUnknownApp() {
        props.setAutoRegisterProject("");
        doReturn(null).when(service).getProjectKey("new-app");
        assertNull(service.resolveProjectKey("new-app", EndPointEnum.BACK));
        verify(service, never()).save(any());
    }
}
