package com.luke.sentry.storage.handle;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeHandler {

    /**
     * 将"2023-06-24T00:00:00+08:00"格式时间转换为localDateTime对象
     * @param timeZoneDateTimeStr
     * @return
     */
    public static LocalDateTime convertTimeZoneStringToLocalDateTime(String timeZoneDateTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
        OffsetDateTime offsetDateTime = OffsetDateTime.parse(timeZoneDateTimeStr, formatter);
        return offsetDateTime.toLocalDateTime();
    }

    // localDateTime对象转换为"yyyy-MM-dd"格式时间字符串
    public static String convertLocalDateTimeToStandardDateString(LocalDateTime localDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return localDateTime.format(formatter);
    }

}
