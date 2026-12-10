package com.luke.sentry.storage.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class SentryPropertiesTest {

    @Test
    void projectOverrideTakesPrecedence() {
        SentryProperties props = new SentryProperties();
        props.getInflux().setUrl("http://global:8086");
        SentryProperties.ProjectOverride order = new SentryProperties.ProjectOverride();
        SentryProperties.Influx influx = new SentryProperties.Influx();
        influx.setUrl("http://order:8086");
        order.setInflux(influx);
        props.getProjects().put("order", order);

        assertEquals("http://order:8086", props.influxOf("order").getUrl());
        assertEquals("http://global:8086", props.influxOf("other").getUrl());
    }

    @Test
    void blankOverrideFallsBackToGlobal() {
        SentryProperties props = new SentryProperties();
        SentryProperties.ProjectOverride o = new SentryProperties.ProjectOverride();
        o.setSkywalking(new SentryProperties.Skywalking());
        props.getProjects().put("p", o);
        assertSame(props.getSkywalking(), props.skywalkingOf("p"));
    }
}
