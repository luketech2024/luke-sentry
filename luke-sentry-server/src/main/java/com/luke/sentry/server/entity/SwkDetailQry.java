package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class SwkDetailQry implements Serializable {

    @NotEmpty(message = "实例名称不能为空")
    private String instanceName;

    @NotEmpty(message = "traceID不能为空")
    private String traceID;
}
