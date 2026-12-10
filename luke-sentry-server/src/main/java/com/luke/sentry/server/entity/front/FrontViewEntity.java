package com.luke.sentry.server.entity.front;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import java.io.Serializable;
import lombok.Data;

/**
 * pv/uv
 */
@Data
public class FrontViewEntity extends FrontMetaEntity {

    @PointTag
    private String newStatus; //n_uv（新⽤户）、o_uv（⽼⽤户今天⾸次进⼊）、o（⽼⽤户今天⾮⾸次进⼊）

    @PointField
    private String pageTitle; //⻚⾯标题，会⾃动获取 document.title，单⻚⾯有可能都⼀样

    @PointTag
    private String type; // PV UV
}
