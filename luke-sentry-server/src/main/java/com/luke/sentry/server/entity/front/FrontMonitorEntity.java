package com.luke.sentry.server.entity.front;

import java.io.Serializable;
import lombok.Data;

@Data
public class FrontMonitorEntity implements Serializable {

    /**
     * 元数据
     */
    private FrontMetaEntity metaData;

    /**
     * 监控类型
     */
    private FrontAgentType agentType;

    /**
     * agent采集数据
     */
    private String agentData;

}
