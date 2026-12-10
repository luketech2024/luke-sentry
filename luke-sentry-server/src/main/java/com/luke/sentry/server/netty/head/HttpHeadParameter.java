package com.luke.sentry.server.netty.head;

import cn.hutool.http.ContentType;

import java.nio.charset.Charset;

public interface HttpHeadParameter {
    String UTF_8 = "UTF-8";

    String JSON_CONTENT_TYPE = ContentType.build(ContentType.JSON.getValue(), Charset.forName(UTF_8));
}
