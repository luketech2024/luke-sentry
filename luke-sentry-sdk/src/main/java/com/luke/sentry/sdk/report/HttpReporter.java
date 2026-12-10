package com.luke.sentry.sdk.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.fasterxml.jackson.databind.util.RawValue;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * HTTP 直连上报：内存队列 + 后台线程批量发送。
 * 队列满时直接丢弃，发送失败不重试，保证不阻塞、不拖垮业务线程。
 */
final class HttpReporter {

    private static final int QUEUE_CAPACITY = 10000;
    private static final int BATCH_SIZE = 200;
    private static final long FLUSH_INTERVAL_MS = 1000;
    private static final int TIMEOUT_MS = 3000;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String endpoint;
    private final BlockingQueue<Object> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final boolean wrapApiFields;
    private final AtomicLong dropped = new AtomicLong();

    /**
     * @param wrapApiFields 是否把 args / returnVal 中的非对象值包装为数组（服务端按 JSON 结构解析）
     */
    HttpReporter(String serverUrl, String path, boolean wrapApiFields, String threadName) {
        String base = serverUrl.endsWith("/") ? serverUrl.substring(0, serverUrl.length() - 1) : serverUrl;
        this.endpoint = base + path;
        this.wrapApiFields = wrapApiFields;
        Thread worker = new Thread(this::loop, threadName);
        worker.setDaemon(true);
        worker.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::drainOnce, threadName + "-shutdown"));
    }

    void offer(Object item) {
        if (!queue.offer(item)) {
            long n = dropped.incrementAndGet();
            if (n == 1 || n % 10000 == 0) {
                System.err.println("[luke-sentry] report queue full, dropped " + n + " items: " + endpoint);
            }
        }
    }

    private void loop() {
        List<Object> batch = new ArrayList<>(BATCH_SIZE);
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Object first = queue.poll(FLUSH_INTERVAL_MS, TimeUnit.MILLISECONDS);
                if (first == null) {
                    continue;
                }
                batch.add(first);
                queue.drainTo(batch, BATCH_SIZE - 1);
                send(batch);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Throwable t) {
                // 上报失败不影响业务
            } finally {
                batch.clear();
            }
        }
    }

    private void drainOnce() {
        List<Object> batch = new ArrayList<>(BATCH_SIZE);
        queue.drainTo(batch, BATCH_SIZE);
        if (!batch.isEmpty()) {
            try {
                send(batch);
            } catch (Throwable ignore) {
                // 关闭阶段尽力发送
            }
        }
    }

    private void send(List<Object> batch) throws Exception {
        ArrayNode array = MAPPER.createArrayNode();
        for (Object item : batch) {
            JsonNode node = MAPPER.valueToTree(item);
            if (wrapApiFields && node instanceof ObjectNode) {
                wrap((ObjectNode) node, "args");
                wrap((ObjectNode) node, "returnVal");
            }
            array.add(node);
        }
        byte[] body = MAPPER.writeValueAsBytes(array);
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body);
            }
            int code = conn.getResponseCode();
            if (code / 100 != 2) {
                System.err.println("[luke-sentry] report failed, HTTP " + code + ": " + endpoint);
            }
            conn.getInputStream().close();
        } finally {
            conn.disconnect();
        }
    }

    /**
     * args / returnVal 规范化：已序列化的 JSON 字符串还原为 JSON；其他非对象值包装为单元素数组
     */
    static void wrap(ObjectNode node, String field) {
        JsonNode v = node.get(field);
        String text = null;
        if (v != null && v.isTextual()) {
            text = v.asText();
        } else if (v instanceof POJONode && ((POJONode) v).getPojo() instanceof RawValue) {
            // SDK 实体以 @JsonRawValue 输出 args / returnVal，原样文本可能是 JSON，也可能是普通字符串
            text = String.valueOf(((RawValue) ((POJONode) v).getPojo()).rawValue());
        }
        if (text != null) {
            String trimmed = text.trim();
            if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                try {
                    JsonNode parsed = MAPPER.readTree(trimmed);
                    if (parsed.isContainerNode()) {
                        node.set(field, parsed);
                        return;
                    }
                } catch (Exception ignore) {
                    // 不是合法 JSON，按普通字符串处理
                }
            }
            ArrayNode arr = node.arrayNode();
            arr.add(text);
            node.set(field, arr);
            return;
        }
        if (v != null && !v.isNull() && !v.isContainerNode()) {
            ArrayNode arr = node.arrayNode();
            arr.add(v);
            node.set(field, arr);
        }
    }
}
