package com.dawnbook.xxd.exception;

import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理未授权异常
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Result<?>> handleUnauthorizedException(UnauthorizedException e) {
        log.error("未授权异常: {}", e.getMessage(), e);
        return createResponseEntity(401, ResponseCode.UNAUTHORIZED, e.getMessage());
    }

    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Result<?>> handleForbiddenException(ForbiddenException e) {
        log.error("权限不足异常: {}", e.getMessage(), e);
        return createResponseEntity(403, ResponseCode.FORBIDDEN, e.getMessage());
    }

    /**
     * 处理资源未找到异常
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Result<?>> handleResourceNotFoundException(ResourceNotFoundException e) {
        log.error("资源未找到异常: {}", e.getMessage(), e);
        return createResponseEntity(404, ResponseCode.NOT_FOUND, e.getMessage());
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<?>> handleBusinessException(BusinessException e) {
        log.error("业务异常: 错误码[{}], 错误信息[{}]", e.getCode(), e.getMessage(), e);
        return createBadRequestResponse(e.getCode(), e.getMessage());
    }

    /**
     * 处理请求参数验证失败异常(@Validated 注解)和参数绑定失败异常(@RequestParam 或 @PathVariable 注解)
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Result<?>> handleValidationExceptions(Exception e) {
        log.error("请求参数验证失败: {}", e.getMessage(), e);

        String errorMessage = extractValidationErrorMessage(e);
        return createBadRequestResponse(ResponseCode.DATA_VALIDATION_ERROR, errorMessage);
    }

    /**
     * 处理请求体解析失败异常(如 JSON 格式错误)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<?>> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error("请求体解析失败: {}", e.getMessage(), e);
        return createBadRequestResponse(ResponseCode.BAD_REQUEST, "请求体格式错误, 请检查请求数据");
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<?>> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.error("参数类型不匹配: 参数名[{}], 期望类型[{}], 实际值[{}]",
                e.getName(), e.getRequiredType(), e.getValue(), e);
        String errorMessage = String.format("参数[%s]类型错误, 期望类型为[%s]",
                e.getName(), e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : null);
        return createBadRequestResponse(ResponseCode.BAD_REQUEST, errorMessage);
    }

    /**
     * 处理Spring Security认证相关异常
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Result<?>> handleAuthenticationException(AuthenticationException e) {
        log.error("认证异常: {}", e.getMessage(), e);
        String errorMessage = e.getMessage();
        // 根据不同的认证异常返回不同的错误信息
        switch (e) {
            case BadCredentialsException badCredentialsException -> errorMessage = "用户名或密码错误";
            case DisabledException disabledException -> errorMessage = "账号已禁用";
            case LockedException lockedException -> errorMessage = "账号已锁定";
            case AccountExpiredException accountExpiredException -> errorMessage = "账号已过期";
            case CredentialsExpiredException credentialsExpiredException -> errorMessage = "密码已过期";
            default -> {
            }
        }
        return createResponseEntity(401, errorMessage);
    }

    /**
     * 处理其他所有异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleException(Exception e) {
        log.error("系统内部异常: {}", e.getMessage(), e);
        return createResponseEntity(500, ResponseCode.INTERNAL_SERVER_ERROR, "系统内部错误, 请稍后重试");
    }

    /**
     * 辅助方法: 提取验证异常的错误信息
     */
    private String extractValidationErrorMessage(Exception e) {
        List<FieldError> fieldErrors;
        if (e instanceof MethodArgumentNotValidException) {
            fieldErrors = ((MethodArgumentNotValidException) e).getBindingResult().getFieldErrors();
        } else if (e instanceof BindException) {
            fieldErrors = ((BindException) e).getBindingResult().getFieldErrors();
        } else {
            return "参数验证失败";
        }

        return fieldErrors.stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
    }

    /**
     * 辅助方法: 创建带状态码的响应实体
     * 统一返回200状态码, 将实际错误码放在响应体中
     */
    private ResponseEntity<Result<?>> createResponseEntity(int statusCode, ResponseCode responseCode, String message) {
        Result<?> result = Result.error(responseCode, message);
        // 统一返回200状态码, 便于前端统一处理
        return ResponseEntity.ok().body(result);
    }

    private ResponseEntity<Result<?>> createResponseEntity(int statusCode, String message) {
        Result<?> result = Result.error(statusCode, message);
        // 统一返回200状态码, 便于前端统一处理
        return ResponseEntity.ok().body(result);
    }

    /**
     * 辅助方法: 创建400 Bad Request响应
     * 统一返回200状态码, 将实际错误码放在响应体中
     */
    private ResponseEntity<Result<?>> createBadRequestResponse(ResponseCode responseCode, String message) {
        Result<?> result = Result.error(responseCode, message);
        // 统一返回200状态码, 便于前端统一处理
        return ResponseEntity.ok().body(result);
    }

    /**
     * 辅助方法: 创建带自定义错误码的400 Bad Request响应
     * 统一返回200状态码, 将实际错误码放在响应体中
     */
    private ResponseEntity<Result<?>> createBadRequestResponse(int code, String message) {
        Result<?> result = Result.error(code, message);
        // 统一返回200状态码, 便于前端统一处理
        return ResponseEntity.ok().body(result);
    }
}