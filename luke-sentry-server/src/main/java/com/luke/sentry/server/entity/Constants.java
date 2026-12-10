package com.luke.sentry.server.entity;

public interface Constants {

    String apiExceptionRules = "api_exception_rules";

    String api_prefix = "[api]";

    String jvm_prefix = "[jvm]";

    String cpu_prefix = "[cpu]";

    String gc_prefix = "[gc]";

    String status_prefix = "[status]";

    String front_prefix = "[agent]";

    String alerter_prefix = "[alt]";

    String cq_prefix = "[cq]";

    String successful_suffix = "_succful";

    String failure_suffix = "_failure";

    String cq_alt = cq_prefix + "alt_";

    String minute = "_minute";

    String hour = "_hour";

    String day = "_day";

    String any = "*";

    /** 缓存失效广播的 Redis 频道 */
    String cache_topic = "luke-sentry:cache-event";

    String jsonBasePath = "$.[?(%s)]";

    String INSTANCE_IP = "luke-sentry:instanceName:ip:";

    String INSTANCE_STATUS = "luke-sentry:instanceName:status:";

}
