package com.luke.sentry.server.entity.resp;

import cn.hutool.core.date.DatePattern;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class UserListResp implements Serializable {

    private String userId;

    private String userTag;

    private String userAgent;

    private String customerKey;

    /**
     * 页面
     */
    private String compeleteUrl;

    /**
     * ip
     */
    private String monitorIp;

    /**
     * 地址
     */
    private String address;

    private String pageTitle;

    private String os;

    /**
     * 浏览器名称
     */
    private String browserName;

    private String deviceName;

    private String deviceSize;

    /**
     * 时间
     */
    @JSONField(format = DatePattern.NORM_DATETIME_MS_PATTERN)
    private Date time;
}
