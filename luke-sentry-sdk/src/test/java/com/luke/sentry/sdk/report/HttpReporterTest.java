package com.luke.sentry.sdk.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

class HttpReporterTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void serializedJsonStringIsRestored() throws Exception {
        ObjectNode node = (ObjectNode) mapper.readTree("{\"args\":\"[{\\\"id\\\":1}]\",\"returnVal\":\"{\\\"code\\\":\\\"0\\\"}\"}");
        HttpReporter.wrap(node, "args");
        HttpReporter.wrap(node, "returnVal");
        assertTrue(node.get("args").isArray());
        assertEquals(1, node.get("args").get(0).get("id").asInt());
        assertEquals("0", node.get("returnVal").get("code").asText());
    }

    @Test
    void plainValuesAreWrappedInArray() throws Exception {
        ObjectNode node = (ObjectNode) mapper.readTree("{\"args\":\"hello\",\"returnVal\":42}");
        HttpReporter.wrap(node, "args");
        HttpReporter.wrap(node, "returnVal");
        assertEquals("[\"hello\"]", node.get("args").toString());
        assertEquals("[42]", node.get("returnVal").toString());
    }

    @Test
    void rawValuesFromSdkEntityAreNormalized() {
        com.luke.sentry.sdk.ApiEntity e = new com.luke.sentry.sdk.ApiEntity();
        e.setArgs("[{\"id\":1}]");
        e.setReturnVal("plain-text");
        ObjectNode node = mapper.valueToTree(e);
        HttpReporter.wrap(node, "args");
        HttpReporter.wrap(node, "returnVal");
        assertEquals("[{\"id\":1}]", node.get("args").toString());
        assertEquals("[\"plain-text\"]", node.get("returnVal").toString());
    }

    @Test
    void containersAndNullsUntouched() throws Exception {
        ObjectNode node = (ObjectNode) mapper.readTree("{\"args\":[1,2],\"returnVal\":null}");
        HttpReporter.wrap(node, "args");
        HttpReporter.wrap(node, "returnVal");
        assertEquals("[1,2]", node.get("args").toString());
        assertTrue(node.get("returnVal").isNull());
    }
}
