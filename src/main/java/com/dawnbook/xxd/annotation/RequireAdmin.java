package com.dawnbook.xxd.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义权限注解 - 需要管理员权限
 * 用于标记需要管理员权限才能访问的接口方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAdmin {
    // 可以添加一些属性, 例如错误消息等
    String message() default "需要管理员权限";
}