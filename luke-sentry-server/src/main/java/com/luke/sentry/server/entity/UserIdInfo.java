package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserIdInfo implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

    @NotEmpty(message = "自定义key不能为空")
    private String customerKey;

    @NotEmpty(message = "用户Id不能为空")
    private String userId;

}
