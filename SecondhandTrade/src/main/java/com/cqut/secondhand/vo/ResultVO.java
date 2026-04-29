package com.cqut.secondhand.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一返回结果类
 */
@Data
public class ResultVO<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    // 状态码常量
    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int INTERNAL_SERVER_ERROR = 500;

    private Integer code;    // 状态码
    private String message;  // 返回消息
    private T data;          // 返回数据
    private Long timestamp;  // 时间戳

    public ResultVO() {
        this.timestamp = System.currentTimeMillis();
    }

    public ResultVO(Integer code, String message) {
        this.code = code;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public ResultVO(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // --------------------- 成功相关方法 ---------------------

    /**
     * 成功（无数据）
     */
    public static <T> ResultVO<T> success() {
        return new ResultVO<>(SUCCESS, "操作成功");
    }

    /**
     * 成功（带消息）
     */
    public static <T> ResultVO<T> success(String message) {
        return new ResultVO<>(SUCCESS, message);
    }

    /**
     * 成功（带数据）
     */
    public static <T> ResultVO<T> success(T data) {
        ResultVO<T> result = new ResultVO<>(SUCCESS, "操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功（带消息和数据）
     */
    public static <T> ResultVO<T> success(String message, T data) {
        return new ResultVO<>(SUCCESS, message, data);
    }

    // --------------------- 失败相关方法 ---------------------

    /**
     * 失败（默认消息）
     */
    public static <T> ResultVO<T> error() {
        return new ResultVO<>(INTERNAL_SERVER_ERROR, "操作失败");
    }

    /**
     * 失败（自定义消息）
     */
    public static <T> ResultVO<T> error(String message) {
        return new ResultVO<>(INTERNAL_SERVER_ERROR, message);
    }

    /**
     * 失败（自定义状态码和消息）
     */
    public static <T> ResultVO<T> error(Integer code, String message) {
        return new ResultVO<>(code, message);
    }

    // --------------------- 通用状态码方法 ---------------------

    /**
     * 请求参数错误
     */
    public static <T> ResultVO<T> badRequest(String message) {
        return new ResultVO<>(BAD_REQUEST, message);
    }

    /**
     * 未授权
     */
    public static <T> ResultVO<T> unauthorized(String message) {
        return new ResultVO<>(UNAUTHORIZED, message);
    }

    /**
     * 禁止访问
     */
    public static <T> ResultVO<T> forbidden(String message) {
        return new ResultVO<>(FORBIDDEN, message);
    }

    /**
     * 资源不存在
     */
    public static <T> ResultVO<T> notFound(String message) {
        return new ResultVO<>(NOT_FOUND, message);
    }

    /**
     * 服务器内部错误
     */
    public static <T> ResultVO<T> internalError(String message) {
        return new ResultVO<>(INTERNAL_SERVER_ERROR, message);
    }

    // --------------------- 便捷方法 ---------------------

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return SUCCESS == this.code;
    }

    /**
     * 获取数据，如果成功返回数据，否则返回null
     */
    public T getDataOrNull() {
        return isSuccess() ? data : null;
    }
}