package com.luke.sentry.common.exception;

/**
 * 错误码定义，业务错误码枚举实现此接口。
 */
public interface ErrorCode {

    /**
     * 通用系统错误码
     */
    String SYSTEM_ERROR_CODE = "00001";

    String getCode();

    String getMsg();
}
