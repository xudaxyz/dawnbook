package com.dawnbook.xxd.config;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.util.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 当前用户参数解析器, 用于处理@CurrentUser注解
 */
@Slf4j
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 检查参数是否带有@CurrentUser注解
        return parameter.hasParameterAnnotation(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(@NonNull MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  @NonNull NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {
        // 获取@CurrentUser注解
        CurrentUser currentUserAnnotation = parameter.getParameterAnnotation(CurrentUser.class);
        if (currentUserAnnotation == null) {
            throw new AuthenticationCredentialsNotFoundException("当前用户为空");
        }
        boolean required = currentUserAnnotation.required();

        log.debug("Resolving current user argument, required: {}", required);

        // 获取当前登录用户
        User user = UserUtils.getCurrentUserWithSecurity();

        log.debug("Current user resolved: {}", user != null ? user.getUsername() : "null");

        // 如果要求必须认证但用户未登录, 则抛出更合适的异常类型
        if (required && user == null) {
            log.warn("Required user argument not found, throwing exception");
            throw new AuthenticationCredentialsNotFoundException("用户未认证");
        }

        return user;
    }
}