package com.luke.sentry.server.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTab;
import com.luke.sentry.storage.annotation.PointTag;
import java.io.Serializable;
import lombok.Data;

@Data
public class ApiExcepRule implements Serializable {

    @JsonIgnore
    @PointTab
    private String store;

    @PointTag
    private String idNo;

    private String appName;

    @PointTag
    private String apiName;

    @PointField
    private String fieldName;

    @PointField
    private String operator;

    @PointField
    private String conditionVal;

    @PointField
    private String remark;

}
