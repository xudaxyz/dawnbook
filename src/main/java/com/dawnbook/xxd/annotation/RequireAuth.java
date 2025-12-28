package com.dawnbook.xxd.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义权限注解 - 需要用户认证
 * 用于标记需要用户登录才能访问的接口方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAuth {
    // 可以添加一些属性, 例如是否需要记住登录等
    boolean required() default true;
}