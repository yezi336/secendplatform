package com.cqut.secondhand.util;

import com.cqut.secondhand.exception.BusinessException;
import org.springframework.util.StringUtils;

/**
 * 验证工具类
 */
public class ValidateUtil {

    /**
     * 验证对象是否为空
     */
    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new BusinessException(400, message);
        }
    }

    /**
     * 验证字符串是否为空
     */
    public static void notBlank(String str, String message) {
        if (!StringUtils.hasText(str)) {
            throw new BusinessException(400, message);
        }
    }

    /**
     * 验证条件是否为真
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException(400, message);
        }
    }

    /**
     * 验证条件是否为真（带状态码）
     */
    public static void isTrue(boolean condition, Integer code, String message) {
        if (!condition) {
            throw new BusinessException(code, message);
        }
    }
}