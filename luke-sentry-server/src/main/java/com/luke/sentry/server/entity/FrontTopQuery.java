package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class FrontTopQuery implements Serializable {

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    private FrontTopItem item;

    @NotEmpty(message = "指定时间啊不能为空")
    private String date;

    private int topNum;
}
