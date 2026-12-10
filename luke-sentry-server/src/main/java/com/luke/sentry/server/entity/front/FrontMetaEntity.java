package com.luke.sentry.server.entity.front;

import cn.hutool.core.date.DatePattern;
import com.alibaba.fastjson.annotation.JSONField;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTab;
import com.luke.sentry.storage.annotation.PointTag;
import com.luke.sentry.storage.annotation.PointTime;
import java.io.Serializable;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import lombok.Data;

/**
 * 前端元数据
 */
@Data
public class FrontMetaEntity implements Serializable {
    @PointTag
    private String webMonitorId; // 是- 探针标识，⽤来区分不同项⽬
    @PointField
    private String serverIp; // NG服务器IP，用作tag保证数据不重复
    @PointField
    private String userId; // 否- ⽤户的业务 id，可以通过该 ID 排查问题
    @PointField
    private String pid; // 否- 用户父编号（可能用户的企业编号）
    @PointField
    private String userAgent;
    @PointTab(prefix = Constants.front_prefix)
    private String uploadType; // 是- 指标类型 PV｜UV ｜JS_ERROR |
    @PointTime(unit = TimeUnit.MILLISECONDS)
    private Date hanppenTime; // 是- ⽇志产⽣的时间戳
    @PointField
    private String customerKey; // 是- ⽤户的唯⼀标识, 可以⽤（userId + ⽇期 / uuid + ⽇期）拼接， ⽤户启动程序就将customerKey的值存放在本地， 下次进⼊取本地的customerKey
    @PointTag
    private String compeleteUrl; //  是- b64EncodeUnicode(encodeURIComponent(window.location.href)) 【必填】 ⻚⾯的url
    @PointField
    private String routeName; // 否- 单⻚⾯⽤来区分动态路由的标识
    @PointTag
    private String projectVersion; // 否- 版本号，业务系统可以通过构建⼯具配置，构建⼀次就更新⼀个
    @PointField
    private String monitorIp; // 是- IP，待定，服务端应该可以查
    @PointTag
    private String province; // ip 所属省份
    @PointField
    private String address; // ip 详细地址
    @PointField
    private String deviceName; // 否- 设备名称，如 iPhone 10, 待定，服务端应该可以查
    @PointField
    private String deviceSize; // 否- "1080x760", // 设备尺⼨
    @PointField
    private String os; // 否- 系统信息
    @PointField
    private String browserName; // 否- 浏览器名称
    @JSONField(format = DatePattern.NORM_DATETIME_MS_PATTERN)
    private Date time;
    /**
     * Influx 入库时间，由 server 在写入前设置
     */
    @PointField
    private Date ingestTime;
}
