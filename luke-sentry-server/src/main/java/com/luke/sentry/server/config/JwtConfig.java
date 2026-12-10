package com.luke.sentry.server.config;

import com.luke.sentry.server.util.TokenUtil;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 登录令牌签名密钥配置。密钥必须配置，且生产环境应使用足够长的随机字符串。
 */
@Slf4j
@Configuration
public class JwtConfig {

    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${luke-sentry.jwt.secret:}")
    private String secret;

    @PostConstruct
    public void init() {
        if (StringUtils.isBlank(secret)) {
            throw new IllegalStateException("缺少配置 luke-sentry.jwt.secret（建议使用 32 位以上随机字符串，例如 openssl rand -hex 32）");
        }
        if (secret.length() < MIN_SECRET_LENGTH) {
            log.warn("luke-sentry.jwt.secret 长度小于 {}，建议使用更长的随机字符串", MIN_SECRET_LENGTH);
        }
        TokenUtil.init(secret);
    }
}
