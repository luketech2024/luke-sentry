package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ApiIndexQuery implements Serializable {

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    /**
     * 接口名称
     */
    @NotEmpty(message = "应用接口不能为空")
    private String apiName;

    private ApiIndexItem indexItem;

    private IndexDuration duration;
}
