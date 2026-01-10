package com.dawnbook.xxd.exception;

import java.io.Serial;

/**
 * 权限不足异常
 */
public class ForbiddenException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    
    public ForbiddenException() {
        super("权限不足");
    }
    
    public ForbiddenException(String message) {
        super(message);
    }
    
}