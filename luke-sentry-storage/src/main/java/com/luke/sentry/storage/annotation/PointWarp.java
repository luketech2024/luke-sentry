package com.luke.sentry.storage.annotation;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import lombok.Setter;
import org.influxdb.dto.Point;

@Setter
@Getter
public class PointWarp {

    private String tabStr;

    private Map<String, String> tags = new HashMap<>();

    private Map<String, Object> fields = new HashMap<>();

    private Long time;

    private TimeUnit timeUnit;

    public void addTag(String key, String value) {
        this.tags.put(key, value);
    }

    public void addField(String key, Object value) {
        this.fields.put(key, value);
    }

    public void setTime(Date date) {
        this.time = date.getTime();
    }

    public void setTime(Long time) {
        this.time = time;
    }

    // 将pointWrap对象转换为point对象
    public Point getPoint() {
        Point.Builder pointBuilder = Point.measurement(tabStr);
        if (!tags.isEmpty()) {
            pointBuilder.tag(tags);
        }
        pointBuilder.fields(fields);
        if (time != null) {
            pointBuilder.time(time, timeUnit);
        }
        return pointBuilder.build();
    }
}
