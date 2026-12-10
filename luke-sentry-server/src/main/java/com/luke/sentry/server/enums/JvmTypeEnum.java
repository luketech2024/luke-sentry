package com.luke.sentry.server.enums;

public enum JvmTypeEnum {


    START("START", "应用启动"),
    RUN("RUN", "应用运行"),
    END("END", "应用停止")
    ;
    private String code;
    private String desc;


    JvmTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
