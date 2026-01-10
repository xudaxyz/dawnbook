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

    public static <T> Result<T> success() {
        return new Result<>(200, ResponseCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(int code) {
        return new Result<>(code, ResponseCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(String message) {
        return new Result<>(200, message, null);
    }

    public static <T> Result<T> success(ResponseCode responseCode) {
        return new Result<>(200, responseCode.getMessage(), null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, ResponseCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> success(ResponseCode responseCode, T data) {
        return new Result<>(200, responseCode.getMessage(), data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    public static <T> Result<T> success(ResponseCode responseCode, Object... args) {
        return new Result<>(200, responseCode.format(responseCode.getMessage(), args), null);
    }

    public static <T> Result<T> error(int code) {
        return new Result<>(code, ResponseCode.INTERNAL_SERVER_ERROR.getMessage(), null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    public static <T> Result<T> error(ResponseCode responseCode) {
        return new Result<>(500, responseCode.getMessage(), null);
    }

    public static <T> Result<T> error(ResponseCode responseCode, Object... args) {
        return new Result<>(500, responseCode.format(responseCode.getMessage(), args), null);
    }

    public static <T> Result<T> error(int code, ResponseCode responseCode, String message) {
        return new Result<>(code, responseCode.getMessage(), null);
    }

    public static Result<String> error(int code, ResponseCode responseCode) {
        return new Result<>(code, responseCode.getMessage(), null);
    }


}