package com.luke.sentry.server.entity.front; //

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTag;
import java.io.Serializable;
import lombok.Data; //

/**
 * 前端页面加载
 */
@Data
public class PageLoaderEntity extends FrontMetaEntity {
    @PointField
    private long dns; // 是- DNS 解析耗时
    @PointField
    private long tcp; // 是- TCP 连接耗时
    @PointField
    private long ssl; // 是 SSL 安全连接耗时
    @PointField
    private long ttfb; // 是 Time to First Byte（TTFB），⽹络请求耗时
    @PointField
    private long trans; // 是- 数据传输耗时
    @PointField
    private long dom; // 是 DOM 解析耗时
    @PointField
    private long res; // 是 资源加载耗时
    @PointField
    private long firstbyte; // 是 ⾸包时间
    @PointField
    private long fpt; // 是 First Paint Time, ⾸次渲染时间 / ⽩屏时间
    @PointField
    private long tti; // 是 Time to Interact，⾸次可交互时间
    @PointField
    private long ready; // 是 HTML 加载完成时间
    @PointField
    private long load; // 是 ⻚⾯完全加载时间
    @PointTag
    private String navt; //通过什么⽅式加载的⻚⾯ TYPE_NAVIGATE｜TYPE_RELOAD｜TYPE_BACK_FORWARD ｜TYPE_RESERVED
}
