package com.luke.sentry.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum GcTypeEnum {


    YOUNG_GC("GC", "年轻代GC"),
    FULL_GC("FullGC", "老年代GC")
    ;
    private String code;
    private String desc;


}
