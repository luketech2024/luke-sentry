package com.luke.sentry.server.entity;

/**
 * 应用端
 */
public enum EndPointEnum {

    BACK("后端应用"),

    FRONT("前端应用"),

    ;

    private String desc;

    EndPointEnum(String desc) {
        this.desc = desc;
    }
}
