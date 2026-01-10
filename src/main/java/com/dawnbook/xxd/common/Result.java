package com.dawnbook.xxd.common;

import lombok.Data;

/**
 * 统一响应类
 */
@Data
public class Result<T> {
    /**
     * 状态码
     */
    private int code;
    /**
     * 消息
     */
    private String message;
    /**
     * 数据
     */
    private T data;

    // 构造方法
    public Result() {
    }

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(ResponseCode responseCode) {
        return new Result<>(responseCode.getCode(), responseCode.getMessage(), null);
    }

    // 静态方法, 成功响应
    public static <T> Result<T> success(T data) {
        return new Result<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> success() {
        return new Result<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMessage(), null);
    }

    /**
     * 带自定义消息的成功响应
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResponseCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 带自定义消息的成功响应(无数据)
     */
    public static <T> Result<T> success(String message) {
        return new Result<>(ResponseCode.SUCCESS.getCode(), message, null);
    }

    /**
     * 带自定义消息的成功响应(无数据)
     */
    public static <T> Result<T> success(ResponseCode responseCode, Object... args) {
        return new Result<>(ResponseCode.SUCCESS.getCode(), responseCode.format(responseCode.getMessage(), args), null);
    }

    // 静态方法, 错误响应
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    // 使用枚举的错误响应
    public static <T> Result<T> error(ResponseCode responseCode) {
        return new Result<>(responseCode.getCode(), responseCode.getMessage(), null);
    }

    // 带自定义消息的错误响应
    public static <T> Result<T> error(ResponseCode responseCode, String message) {
        return new Result<>(responseCode.getCode(), message, null);
    }

    /**
     * 参数错误响应
     */
    public static <T> Result<T> badRequest(String message) {
        return new Result<>(ResponseCode.BAD_REQUEST.getCode(), message, null);
    }

    /**
     * 未授权响应
     */
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(ResponseCode.UNAUTHORIZED.getCode(), message, null);
    }

    /**
     * 权限不足响应
     */
    public static <T> Result<T> forbidden(String message) {
        return new Result<>(ResponseCode.FORBIDDEN.getCode(), message, null);
    }

    /**
     * 资源不存在响应
     */
    public static <T> Result<T> notFound(String message) {
        return new Result<>(ResponseCode.NOT_FOUND.getCode(), message, null);
    }
}