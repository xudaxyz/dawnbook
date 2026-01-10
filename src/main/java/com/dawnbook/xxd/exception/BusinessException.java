package com.dawnbook.xxd.exception;

import com.dawnbook.xxd.common.ResponseCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 业务异常
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BusinessException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    private int code;  // 错误码
    private String message;  // 错误信息

    public BusinessException() {
        this.code = 500;
        this.message = ResponseCode.INTERNAL_SERVER_ERROR.getMessage();
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    public BusinessException(ResponseCode responseCode) {
        super(responseCode.getMessage());
        this.message = responseCode.getMessage();
    }

    public BusinessException(ResponseCode responseCode, Throwable cause) {
        super(responseCode.getMessage(), cause);
        this.message = responseCode.getMessage();
    }

    public BusinessException(ResponseCode responseCode, String message) {
        super(responseCode.format(responseCode.getMessage(), message));
        this.message = responseCode.format(responseCode.getMessage(), message);
    }

    public BusinessException(ResponseCode responseCode, String message, Throwable cause) {
        super(responseCode.format(responseCode.getMessage(), message), cause);
        this.message = responseCode.format(responseCode.getMessage(), message);
    }

    /**
     * 创建带有格式化消息的业务异常
     */
    public BusinessException(ResponseCode responseCode, Object... args) {
        super(responseCode.format(responseCode.getMessage(), args));
        this.message = responseCode.format(responseCode.getMessage(), args);
    }

}