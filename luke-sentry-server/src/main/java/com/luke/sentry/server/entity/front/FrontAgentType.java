package com.luke.sentry.server.entity.front;


import java.io.Serializable;
import java.util.Arrays;

/**
 * 前端监控类型
 */
public enum FrontAgentType implements Serializable {

    /**
     * js 报错
     */
    JS_ERROR(JsErrorEntity.class),

    /**
     * pv、uv 数据
     */
    PV_UV(FrontViewEntity.class),

    /**
     * api 接口调用日志
     */
    API_INVOKE(FrontApiEntity.class),

    /**
     * 页面加载数据
     */
    PAGE_LOADER(PageLoaderEntity.class),

    /**
     * 用户行为数据
     */
    USER_ACTION(UserActionEntity.class),

    /**
     * 资源加载数据
     */
    LOADER_RESOURCE(LoaderResource.class),

    /**
     * 自定义事件
     */
    CUSTOM_EVENT(CustomEvent.class),

    ;

    private Class<? extends FrontMetaEntity> type;

    FrontAgentType(Class<? extends FrontMetaEntity> type) {
        this.type = type;
    }

    public Class<? extends FrontMetaEntity> getType() {
        return type;
    }

    public static FrontAgentType getAgentByType(String type) {
        return Arrays.stream(FrontAgentType.values()).filter(f -> f.name().equalsIgnoreCase(type)).findFirst().orElse(null);
    }
}
