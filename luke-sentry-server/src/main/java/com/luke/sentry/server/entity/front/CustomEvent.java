package com.luke.sentry.server.entity.front;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import lombok.Data;

@Data
public class CustomEvent extends FrontMetaEntity {

    /**
     * 事件描述
     */
    @PointField
    private String eventDesc;

    /**
     * 事件类型
     */
    @PointTag
    private String eventType;

    /**
     * 事件数据
     */
    @PointField
    private String eventData;

}
