package com.luke.sentry.server.entity.front;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import lombok.Data;

/**
 * 前端Api请求
 */
@Data
public class FrontApiEntity extends FrontMetaEntity {
    @PointTag
    private String httpUrl; //接⼝请求地址，b64EncodeUnicode(encodeURIComponent("请求地址"))
    @PointField
    private String status; // 接⼝请求的状态码，⾮200的状态码会归类在错误接⼝⾥200
    @PointField
    private String method; // 请求方法
    @PointField
    private String reqData; // 请求数据
    @PointField
    private String query; // url参数
    @PointTag
    private String statusText; // 请求状态Ok
    @PointField
    private String responseText; //响应数据
    @PointField
    private long loadTime; //接⼝耗时 ms
    @PointField
    private String tid;
}
