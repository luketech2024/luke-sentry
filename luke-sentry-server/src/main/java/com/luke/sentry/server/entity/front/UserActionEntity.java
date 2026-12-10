package com.luke.sentry.server.entity.front;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import java.io.Serializable;
import lombok.Data;

/**
 * 用户行为：点击事件
 */
@Data
public class UserActionEntity extends FrontMetaEntity {
    @PointTag
    private String behaviorType;// ⾏为类型
    @PointField
    private String className;// 元素的类名
    @PointField
    private String tagName;// 元素标签
    @PointField
    private String innerText;// 元素包含的内容
}
