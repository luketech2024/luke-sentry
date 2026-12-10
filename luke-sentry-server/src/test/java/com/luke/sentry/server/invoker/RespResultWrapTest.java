package com.luke.sentry.server.invoker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.server.entity.RespCodeEnum;
import io.netty.handler.codec.http.FullHttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class RespResultWrapTest {

    private static JSONObject body(Object returnVal) {
        FullHttpResponse resp = new RespResultWrap(returnVal).getValue();
        return JSON.parseObject(resp.content().toString(StandardCharsets.UTF_8));
    }

    @Test
    void successWrapsData() {
        JSONObject body = body("hello");
        assertEquals(RespCodeEnum.SUCCESS.getCode(), body.getString("code"));
        assertEquals("hello", body.getString("data"));
    }

    @Test
    void unknownExceptionHidesDetails() {
        JSONObject body = body(new NullPointerException("internal detail"));
        assertEquals(RespCodeEnum.SYSTEM_ERROR.getCode(), body.getString("code"));
        assertEquals(RespCodeEnum.SYSTEM_ERROR.getMsg(), body.getString("message"));
        assertNull(body.get("data"));
    }

    @Test
    void sentryExceptionKeepsCode() {
        SentryException e = RespCodeEnum.UNAUTHORIZED.instanceException();
        JSONObject body = body(e);
        assertEquals(RespCodeEnum.UNAUTHORIZED.getCode(), body.getString("code"));
        assertEquals(RespCodeEnum.UNAUTHORIZED.getMsg(), body.getString("message"));
    }

    @Test
    void plainMessageExceptionUsesSystemCode() {
        JSONObject body = body(new SentryException("自定义错误"));
        assertEquals("00001", body.getString("code"));
        assertEquals("自定义错误", body.getString("message"));
    }
}
