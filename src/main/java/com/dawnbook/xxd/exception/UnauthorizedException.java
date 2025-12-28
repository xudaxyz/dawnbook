package com.dawnbook.xxd.exception;

import java.io.Serial;

/**
 * 未授权访问异常
 */
public class UnauthorizedException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    
    public UnauthorizedException() {
        super("未授权访问");
    }
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public UnauthorizedException(Throwable cause) {
        super(cause);
    }
}