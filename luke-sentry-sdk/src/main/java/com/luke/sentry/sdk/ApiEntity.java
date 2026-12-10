package com.luke.sentry.sdk;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.luke.sentry.sdk.utils.AppUtil;
import java.util.Date;

/**
 * 接口实体
 */
public class ApiEntity {

    /**
     * 应用名称
     */
    private static final String appName = AppUtil.getAppName();

    /**
     * 实例名称
     */
    private static final String instanceName = AppUtil.getInstanceName();

    /**
     * 获取入参
     */
    private boolean obtainArgs = true;

    /**
     * 获取响应
     */
    private boolean obtainReturn = true;

    /**
     * 目标接口
     */
    private String targetApi;

    /**
     * 接口说明
     */
    private String apiNote;

    /**
     * 请求参数（json格式）
     */
    @JsonRawValue
    private String args;

    /**
     * 响应参数（json格式）
     */
    @JsonRawValue
    private String returnVal;

    /**
     * 方法入栈时间
     */
    private Date entryTime;

    /**
     * 方法出栈时间
     */
    private Date outTime;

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
    private boolean successed = true;

    /**
     * 失败原因
     */
    private String failureReason;

    public String getAppName() {
        return appName;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public String getTargetApi() {
        return targetApi;
    }

    public void setTargetApi(String targetApi) {
        this.targetApi = targetApi;
    }

    public String getApiNote() {
        return apiNote;
    }

    public void setApiNote(String apiNote) {
        this.apiNote = apiNote;
    }

    public void setArgs(String args) {
        this.args = args;
    }

    public String getArgs() {
        return args;
    }

    public void setReturnVal(String returnVal) {
        this.returnVal = returnVal;
    }

    public String getReturnVal() {
        return returnVal;
    }

    public Date getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public Date getOutTime() {
        return outTime;
    }

    public void setOutTime(Date outTime) {
        this.outTime = outTime;
    }

    public long getElpasedTime() {
        return this.elpasedTime;
    }

    public void setElpasedTime(long elpasedTime) {
        this.elpasedTime = elpasedTime;
    }

    public String getTraceID() {
        return traceID;
    }

    public void setTraceID(String traceID) {
        this.traceID = traceID;
    }

    public boolean isSuccessed() {
        return successed;
    }

    public void setSuccessed(boolean successed) {
        this.successed = successed;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public void setObtainArgs(boolean obtainArgs) {
        this.obtainArgs = obtainArgs;
    }

    public void setObtainReturn(boolean obtainReturn) {
        this.obtainReturn = obtainReturn;
    }

    public boolean isObtainArgs() {
        return obtainArgs;
    }

    public boolean isObtainReturn() {
        return obtainReturn;
    }
}
