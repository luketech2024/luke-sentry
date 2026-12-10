package com.luke.sentry.storage.handle.point;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.NumberUtil;
import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointWarp;
import java.lang.reflect.Field;
import java.util.Date;

public class PointFieldProcess extends AbstractPointProcess {

    /**
     * rfc3339_like_date_time_string
     * YYYY-MM-DD HH:MM:SS.nnnnnnnnn
     * 其中HH:MM:SS.nnnnnnnnn是可选的，如果不填写会被设置为00:00:00.000000000。所以查询时可以设置到天、小时、分钟、秒等不同精度。这种时间格式同样要求被单括号括起来。
     */
    private static final String DATE_FMT = "yyyy-MM-dd HH:mm:ss.SSS";

    public PointFieldProcess() {
        super(PointField.class);
    }

    @Override
    public PointWarp work(PointWarp pointWarp, Pair<Field, Object> fieldObj) {
        if (fieldObj.getValue() != null) {
            Object val = fieldObj.getValue();
            // 时间类型，转为epoch_time 存储,
            // 理论一些的解释是从协调世界时（Thursday, 1 January 1970）开始至今过去的时间。
            // 比如我们在java程序中使用System.currentTimeMillis()得到的就是这个时间。一般情况下为毫秒级（ms）精度，即13位Long类型。
            // 在InfluxDB中，时间戳的精度可以达到纳秒级（ns）即19位Long类型。
            if (fieldObj.getValue() instanceof Date) {
                val = DateUtil.format((Date) fieldObj.getValue(), DATE_FMT);
            } else if (!NumberUtil.isNumber(String.valueOf(fieldObj.getValue()))) {
                val = String.valueOf(fieldObj.getValue());
            }
            pointWarp.addField(fieldObj.getKey().getName(), val);
        }
        return pointWarp;
    }
}
