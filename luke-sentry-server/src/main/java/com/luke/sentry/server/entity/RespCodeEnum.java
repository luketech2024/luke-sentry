package com.luke.sentry.server.entity;

import com.luke.sentry.common.exception.ErrorCode;
import com.luke.sentry.common.exception.SentryException;

public enum RespCodeEnum implements ErrorCode {

    SUCCESS("00000", "处理成功"),
    SYSTEM_ERROR("00001", "系统异常"),
    UNAUTHORIZED("00002", "非法请求"),
    FORBIDDEN("00003", "请求被拒绝"),
    API_NOT_FOUND("00004", "接口不匹配"),
    LOGIN_FAILED("00005", "用户名或密码错误"),
    SESSION_INVALIDATION("00006", "会话已失效"),
    USER_EXISTED("00007", "用户名已存在"),
    DATA_ERROR("00008", "数据错误"),
    PARAMETER_ERROR("00009", "参数错误"),
    UNSUPPORTED_INDEX_ITEM("00010", "不支持的统计项"),
    APP_EXISTED("00011", "该应用已存在"),
    REPEAT_REQEUST("00013", "重复的请求"),
    TOO_MANY_REQUEST("00014", "请求太过频繁，请稍后再试"),
    DATA_LOAD_ERROR("00015", "数据加载异常"),
    OLD_PWD_ERROR("00016", "旧密码不匹配"),

            ;

    /**
     * 错误码
     */
    private String code;


    /**
     * 错误描述
     */
    private String msg;

    RespCodeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }

    public SentryException instanceException() {
        return new SentryException(this);
    }

    public SentryException instanceException(String addMsg) {
        return new SentryException(this, this.msg.concat(addMsg));
    }
}
