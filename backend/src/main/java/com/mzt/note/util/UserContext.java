package com.mzt.note.util;

/**
 * 保存当前请求的登录用户 ID（ThreadLocal，每个请求线程独立）
 */
public class UserContext {

    private static final ThreadLocal<Integer> USER_ID = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Integer userId) {
        USER_ID.set(userId);
    }

    public static Integer get() {
        return USER_ID.get();
    }

    public static void clear() {
        USER_ID.remove();
    }
}
