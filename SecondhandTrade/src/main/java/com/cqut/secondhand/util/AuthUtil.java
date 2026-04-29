package com.cqut.secondhand.util;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证辅助：从请求上下文读取当前登录用户信息与管理员权限。
 */
public class AuthUtil {

    /** 约定：userType=9 为管理员账号 */
    public static final int ADMIN_USER_TYPE = 9;

    private AuthUtil() {
    }

    public static Long getUserId(HttpServletRequest request) {
        Object uid = request.getAttribute("userId");
        return uid instanceof Number ? ((Number) uid).longValue() : null;
    }

    public static Integer getUserType(HttpServletRequest request) {
        Object t = request.getAttribute("userType");
        return t instanceof Number ? ((Number) t).intValue() : null;
    }

    public static boolean isAdmin(HttpServletRequest request) {
        Integer t = getUserType(request);
        return t != null && t == ADMIN_USER_TYPE;
    }
}

