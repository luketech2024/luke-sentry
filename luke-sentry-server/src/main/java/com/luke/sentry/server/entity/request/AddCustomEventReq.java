package com.luke.sentry.server.entity.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AddCustomEventReq extends QueryCustomEventReq{

    @NotBlank(message = "埋点类型不能为空")
    private String eventType;

    @NotBlank(message = "埋点说明不能为空")
    private String eventDesc;

}
