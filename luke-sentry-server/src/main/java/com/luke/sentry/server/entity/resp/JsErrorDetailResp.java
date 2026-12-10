package com.luke.sentry.server.entity.resp;

import com.luke.sentry.server.entity.TopEntity;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class JsErrorDetailResp implements Serializable {

    /**
     * 原始错误信息（高基数，来自 messageRaw field）
     */
    private String messageRaw;

    private String stack;

    private List<TopEntity> deviceTop;

    private List<TopEntity> deviceSizeTop;

    private List<TopEntity> osTop;

    private Map<String, String> interval = new LinkedHashMap<>();
}
