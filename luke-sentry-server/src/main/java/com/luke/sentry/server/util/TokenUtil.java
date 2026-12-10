package com.luke.sentry.server.util;

import com.alibaba.fastjson.JSON;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.luke.sentry.storage.entity.User;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TokenUtil {

    private static volatile JWTVerifier jwtVerifier;

    private static final String USER_ALIAS = "sys_user";

    private static volatile String secret;

    /**
     * 由 {@link com.luke.sentry.server.config.JwtConfig} 在启动时注入签名密钥
     */
    public static void init(String jwtSecret) {
        secret = jwtSecret;
        jwtVerifier = null;
    }

    public static String encode(User user) {
        // 令牌中不携带密码
        User claimUser = JSON.parseObject(JSON.toJSONString(user), User.class);
        claimUser.setPassword(null);
        return JWT.create().withAudience(user.getUserAccount()).withClaim(USER_ALIAS, JSON.toJSONString(claimUser)).sign(getAlgorithm());
    }

    public static User decode(String token) {
        if (jwtVerifier == null) {
            jwtVerifier = JWT.require(getAlgorithm()).build();
        }
        try {
            DecodedJWT jwt = jwtVerifier.verify(token);
            String userStr = jwt.getClaim(USER_ALIAS).asString();
            return JSON.parseObject(userStr, User.class);
        } catch (Exception e) {
            log.warn("token 校验/解析失败：{}", e.getMessage());
        }
        return null;
    }

    /**
     * 签名&加密算法
     * @return
     */
    private static Algorithm getAlgorithm() {
        if (secret == null) {
            throw new IllegalStateException("JWT 密钥未初始化，请配置 luke-sentry.jwt.secret");
        }
        return Algorithm.HMAC512(secret);
    }
}
