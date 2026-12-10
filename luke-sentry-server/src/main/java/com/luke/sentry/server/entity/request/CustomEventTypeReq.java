package com.luke.sentry.server.entity.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

@Data
public class CustomEventTypeReq implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

}
