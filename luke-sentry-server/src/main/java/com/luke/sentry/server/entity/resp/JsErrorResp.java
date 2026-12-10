package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

@Data
public class JsErrorResp implements Serializable {

    private String message;

    private String infoType;

    private Map<String, Long> osTop = new HashMap<>();

    private long peopleNum;

    /**
     * 发生次数
     */
    private long happenNum;
}
