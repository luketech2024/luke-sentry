package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class QueryRuleReq implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

    @NotEmpty(message = "目标键不能为空")
    private String targetKey;

    private String ruleName;

    private String status;

    private int page;

    private int pageSize;
}
