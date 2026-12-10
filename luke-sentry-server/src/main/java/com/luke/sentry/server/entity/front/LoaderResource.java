package com.luke.sentry.server.entity.front;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源加载
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LoaderResource extends FrontMetaEntity {

    @PointTag
    private String sourceUrl;// 静态资源的请求路径

    @PointField
    private String sourceUrlRaw; // 原始静态资源请求路径（高基数，便于排查）

    @PointField
    private String compeleteUrl; //  是- b64EncodeUnicode(encodeURIComponent(window.location.href)) 【必填】 ⻚⾯的url
}
