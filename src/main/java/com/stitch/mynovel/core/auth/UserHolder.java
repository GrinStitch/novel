package com.stitch.mynovel.core.auth;


public class UserHolder {

    /**
     * 当前线程用户ID
     */
    private static final ThreadLocal<Long> userIdTL = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        userIdTL.set(userId);
    }

    public static Long getUserId() {
        return userIdTL.get();
    }
    public static void clear() {
        userIdTL.remove();
    }
}
