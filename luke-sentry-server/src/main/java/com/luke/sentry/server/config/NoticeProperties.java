package com.luke.sentry.server.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 告警通知渠道配置（luke-sentry.notice.*）。未配置的渠道在发送时会记录告警并返回失败，不影响其他渠道。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "luke-sentry.notice")
public class NoticeProperties {

    /** 告警标题前缀 */
    private String title = "luke-sentry 告警";

    /** 控制台地址，用于通知中的跳转链接，如 http://sentry.example.com */
    private String consoleUrl = "";

    private Email email = new Email();

    private WeChat wechat = new WeChat();

    private Gateway sms = new Gateway();

    private Gateway voice = new Gateway();

    @Data
    public static class Email {
        private String host;
        private int port = 465;
        private boolean ssl = true;
        private String username;
        private String password;
        /** 发件人，默认同 username */
        private String from;
    }

    /**
     * 企业微信应用消息
     */
    @Data
    public static class WeChat {
        private String corpId;
        private String corpSecret;
        private Integer agentId;
    }

    /**
     * 短信 / 语音 HTTP 网关。告警时向 url POST JSON：
     * {"phoneNumbers":["..."],"title":"...","content":"...","params":{...}}，HTTP 2xx 视为成功。
     */
    @Data
    public static class Gateway {
        private String url;
        /** 可选，作为请求头 Authorization 发送 */
        private String authorization;
        private int timeoutMs = 10000;
    }
}
