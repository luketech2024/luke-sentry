package com.luke.sentry.server.entity.front;


import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * js 报错信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JsErrorEntity extends FrontMetaEntity {

    @PointTag
    private String infoType = "on_error";

    @PointTag
    private String message;

    @PointField
    private String messageRaw;

    @PointField
    private String stack;
}
