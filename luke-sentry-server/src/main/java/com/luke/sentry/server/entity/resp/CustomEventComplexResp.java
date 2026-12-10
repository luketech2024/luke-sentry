package com.luke.sentry.server.entity.resp;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CustomEventComplexResp implements Serializable {

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 事件描述
     */
    private String eventDesc;

    /**
     * pv：页面浏览数量
     */
    private long pv;

    /**
     * uv: 访问用户数
     */
    private long uv;

    /**
     * puv：父级用户访问数
     */
    private long puv;
}
