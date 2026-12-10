package com.luke.sentry.common.exception;

/**
 * 业务异常，携带错误码，由接口层统一转换为响应。
 */
public class SentryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private static final ErrorCode SYSTEM_ERROR = new ErrorCode() {
        @Override
        public String getCode() {
            return SYSTEM_ERROR_CODE;
        }

        @Override
        public String getMsg() {
            return "系统异常";
        }
    };

    private final ErrorCode errorCode;

    public SentryException(ErrorCode errorCode) {
        super(errorCode.getMsg());
        this.errorCode = errorCode;
    }

    public SentryException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public SentryException(String message) {
        super(message);
        this.errorCode = SYSTEM_ERROR;
    }

    public SentryException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = SYSTEM_ERROR;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
