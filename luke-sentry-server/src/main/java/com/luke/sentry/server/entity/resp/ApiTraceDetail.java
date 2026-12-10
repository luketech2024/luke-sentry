package com.luke.sentry.server.entity.resp;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.annotation.JSONType;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.Setter;

@Data
public class ApiTraceDetail implements Serializable {

    private String instanceName;

    /**
     * 接口说明
     */
    private String apiNote;

    /**
     * 请求参数（json格式）
     */
    private String args;

    /**
     * 响应参数（json格式）
     */
    private String returnVal;

    /**
     * 方法进入时间
     */
    private Long entryTime;

    /**
     * 方法返回时间
     */
    private Date outTime;

    @JSONField(deserializeUsing = NanoTimeSerializer.class)
    private Date time;

    /**
     * 方法耗时
     */
    private long elpasedTime;

    /**
     * skyWalking 追踪ID
     */
    private String traceID;

    /**
     * 调用情况：成功、失败
     */
    private boolean successed;

    /**
     * 失败原因
     */
    private String failureReason;

    private long ruleId;

    /**
     * skywalking 链路追踪地址
     */
    private String skwData;
}
