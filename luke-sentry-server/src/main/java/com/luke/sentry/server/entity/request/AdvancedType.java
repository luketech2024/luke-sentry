package com.luke.sentry.server.entity.request;

import com.alibaba.fastjson.JSONObject;
import java.lang.reflect.Type;

public enum AdvancedType {

    API_INVOKE(AdvancedApiCondition.class),

    ;

    private Class<? extends UserListReq> conditionType;

    AdvancedType(Class<? extends UserListReq> conditionType) {
        this.conditionType = conditionType;
    }

    public Class<? extends UserListReq> getConditionType() {
        return conditionType;
    }

    public <T extends UserListReq> T transCondition(String condition) {
        return (T) JSONObject.parseObject(condition,  this.getConditionType());
    }
}
