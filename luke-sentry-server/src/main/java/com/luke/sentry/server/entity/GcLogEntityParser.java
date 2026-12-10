package com.luke.sentry.server.entity;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GcLogEntityParser {


    public static GcLogEntity parse(String logLine) {
        GcLogEntity gcLogEntity = new GcLogEntity();

        // 匹配GC类型（Full GC或GC）和GC原因
        Pattern typePattern = Pattern.compile("(Full )?GC\\s+\\((.*?)\\)");
        Matcher typeMatcher = typePattern.matcher(logLine);
        if (typeMatcher.find()) {
            gcLogEntity.setType(typeMatcher.group(1) == null ? "GC" : "FullGC");
            gcLogEntity.setCause(typeMatcher.group(2));
        }

        // 匹配年轻代GC前后大小和总大小
        Pattern youngGenPattern = Pattern.compile("\\[PSYoungGen:\\s+(\\d+)K->(\\d+)K\\((\\d+)K\\)\\]");
        Matcher youngGenMatcher = youngGenPattern.matcher(logLine);
        if (youngGenMatcher.find()) {
            gcLogEntity.setYoungGenBefore(Long.parseLong(youngGenMatcher.group(1)));
            gcLogEntity.setYoungGenAfter(Long.parseLong(youngGenMatcher.group(2)));
            gcLogEntity.setYoungGenTotal(Long.parseLong(youngGenMatcher.group(3)));
        }

        // 匹配老年代GC前后大小和总大小
        gcLogEntity.setOldGenBefore(0L);
        gcLogEntity.setOldGenAfter(0L);
        gcLogEntity.setOldGenTotal(0L);
        Pattern oldGenPattern = Pattern.compile("\\[ParOldGen:\\s+(\\d+)K->(\\d+)K\\((\\d+)K\\)\\]");
        Matcher oldGenMatcher = oldGenPattern.matcher(logLine);
        if (oldGenMatcher.find()) {
            gcLogEntity.setOldGenBefore(Long.parseLong(oldGenMatcher.group(1)));
            gcLogEntity.setOldGenAfter(Long.parseLong(oldGenMatcher.group(2)));
            gcLogEntity.setOldGenTotal(Long.parseLong(oldGenMatcher.group(3)));
        }

        // 匹配堆内存GC前后大小和总大小  GC
        Pattern gcHeapPattern = Pattern.compile("\\[PSYoungGen: (\\d+)K->(\\d+)K\\((\\d+)K\\)] (\\d+)K->(\\d+)K\\((\\d+)K\\)");
        Matcher gcHeapMatcher = gcHeapPattern.matcher(logLine);
        if (gcHeapMatcher.find()) {
            gcLogEntity.setHeapBefore(Long.parseLong(gcHeapMatcher.group(4)));
            gcLogEntity.setHeapAfter(Long.parseLong(gcHeapMatcher.group(5)));
            gcLogEntity.setHeapTotal(Long.parseLong(gcHeapMatcher.group(6)));
        }

        // 匹配堆内存GC前后大小和总大小  FULL GC
        Pattern fullGcHeapPattern = Pattern.compile("\\[PSYoungGen: (\\d+)K->(\\d+)K\\((\\d+)K\\)] \\[ParOldGen: (\\d+)K->(\\d+)K\\((\\d+)K\\)] (\\d+)K->(\\d+)K\\((\\d+)K\\)");
        Matcher fullGcHeapMatcher = fullGcHeapPattern.matcher(logLine);
        if (fullGcHeapMatcher.find()) {
            gcLogEntity.setHeapBefore(Long.parseLong(fullGcHeapMatcher.group(7)));
            gcLogEntity.setHeapAfter(Long.parseLong(fullGcHeapMatcher.group(8)));
            gcLogEntity.setHeapTotal(Long.parseLong(fullGcHeapMatcher.group(9)));
        }

        // 匹配元空间GC前后大小和总大小
        gcLogEntity.setMetaBefore(0L);
        gcLogEntity.setMetaAfter(0L);
        gcLogEntity.setMetaTotal(0L);
        Pattern metaPattern = Pattern.compile("\\[Metaspace:\\s+(\\d+)K->(\\d+)K\\((\\d+)K\\)\\]");
        Matcher metaMatcher = metaPattern.matcher(logLine);
        if (metaMatcher.find()) {
            gcLogEntity.setMetaBefore(Long.parseLong(metaMatcher.group(1)));
            gcLogEntity.setMetaAfter(Long.parseLong(metaMatcher.group(2)));
            gcLogEntity.setMetaTotal(Long.parseLong(metaMatcher.group(3)));
        }

        // 匹配GC持续时间和用户空间/系统空间/真实时间
        Pattern timePattern = Pattern.compile("\\[Times:\\suser=([\\d\\.]+)\\ssys=([\\d\\.]+)?\\s*,\\sreal=([\\d\\.]+)\\ssecs\\]");
        Matcher timeMatcher = timePattern.matcher(logLine);
        if (timeMatcher.find()) {
            gcLogEntity.setUserTime(Double.parseDouble(timeMatcher.group(1)));
            gcLogEntity.setSysTime(Double.parseDouble(timeMatcher.group(2)));
            gcLogEntity.setRealTime(Double.parseDouble(timeMatcher.group(3)));
        }


        // 匹配GC持续时间
        Pattern durationPattern = Pattern.compile(",\\s+(\\d+\\.\\d+)\\s+secs\\]");
        Matcher durationMatcher = durationPattern.matcher(logLine);
        if (durationMatcher.find()) {
            gcLogEntity.setDuration(Double.parseDouble(durationMatcher.group(1)));
        }

        return gcLogEntity;

    }

//    public static void main(String[] args) {
//        String item = "[GC (Allocation Failure) [PSYoungGen: 2095584K->928K(2096128K)] 2275484K->180844K(3144704K), 0.0457436 secs] [Times: user=0.17 sys=0.00, real=0.05 secs]";
//        String item2 = "[Full GC (Ergonomics) [PSYoungGen: 58752K->0K(1994240K)] [ParOldGen: 970717K->485256K(1048576K)] 1029469K->485256K(3042816K), [Metaspace: 99425K->99425K(1140736K)], 0.2613726 secs] [Times: user=0.57 sys=0.00, real=0.26 secs]";
//
//
//        GcLogEntity parse = GcLogEntityParser.parse(item);
//        System.out.println("item:"+ item);
//        System.out.println("parse:"+ JSON.toJSONString(parse));
//
//
//        GcLogEntity parse2 = GcLogEntityParser.parse(item2);
//        System.out.println("item2:"+ item2);
//        System.out.println("parse2"+ JSON.toJSONString(parse2));
//
//    }
}
           
