package com.luke.sentry.server.entity;

import com.luke.sentry.server.entity.front.FrontIndexItem;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class FrontIndexQuery implements Serializable {

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    private FrontIndexItem indexItem;

    private IndexDuration duration;

    private boolean realTime;
}
