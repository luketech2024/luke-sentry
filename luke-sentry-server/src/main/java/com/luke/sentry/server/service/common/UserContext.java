package com.luke.sentry.server.service.common;

import com.luke.sentry.storage.entity.User;

/**
 * 用户信息上下文保存
 */
public class UserContext {

    private static ThreadLocal<User> userThreadLocal = new InheritableThreadLocal<>();

    public static void set(User user) {
        userThreadLocal.set(user);
    }

    public static User get() {
        return userThreadLocal.get();
    }

    public static void clean() {
        if (userThreadLocal != null) {
            userThreadLocal.remove();
        }
    }
}
