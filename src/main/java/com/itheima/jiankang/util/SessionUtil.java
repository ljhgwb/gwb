package com.itheima.jiankang.util;

import jakarta.servlet.http.HttpSession;

/**
 * Session 工具类
 */
public class SessionUtil {

    /** Session 中存储登录用户的 key */
    public static final String LOGIN_USER_KEY = "loginUser";

    /**
     * 从 Session 获取当前登录用户 ID
     */
    public static Long getCurrentUserId(HttpSession session) {
        Object obj = session.getAttribute(LOGIN_USER_KEY);
        if (obj == null) {
            return null;
        }
        // 存储的是 User.id
        if (obj instanceof Long) {
            return (Long) obj;
        }
        return null;
    }

    /**
     * 设置登录用户到 Session
     */
    public static void setLoginUser(HttpSession session, Long userId) {
        session.setAttribute(LOGIN_USER_KEY, userId);
    }

    /**
     * 从 Session 移除登录用户
     */
    public static void removeLoginUser(HttpSession session) {
        session.removeAttribute(LOGIN_USER_KEY);
        session.invalidate();
    }
}
