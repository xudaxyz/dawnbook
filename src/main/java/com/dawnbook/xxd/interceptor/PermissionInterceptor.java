package com.dawnbook.xxd.interceptor;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.exception.ForbiddenException;
import com.dawnbook.xxd.exception.UnauthorizedException;
import com.dawnbook.xxd.util.UserUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.lang.reflect.Method;

/**
 * 权限拦截器
 * 用于拦截带有@RequireAuth和@RequireAdmin注解的方法, 检查用户是否有权限访问
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        // 检查handler是否为HandlerMethod类型
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        Method method = handlerMethod.getMethod();

        // 检查方法上是否有@RequireAuth注解
        if (method.isAnnotationPresent(RequireAuth.class)) {
            RequireAuth requireAuth = method.getAnnotation(RequireAuth.class);
            if (requireAuth.required() && isAuthenticated()) {
                throw new UnauthorizedException("请先登录");
            }
        }

        // 检查方法上是否有@RequireAdmin注解
        if (method.isAnnotationPresent(RequireAdmin.class)) {
            RequireAdmin requireAdmin = method.getAnnotation(RequireAdmin.class);
            if (isAdmin()) {
                throw new ForbiddenException(requireAdmin.message());
            }
        }

        // 检查类上是否有@RequireAuth注解
        if (handlerMethod.getBeanType().isAnnotationPresent(RequireAuth.class)) {
            RequireAuth requireAuth = handlerMethod.getBeanType().getAnnotation(RequireAuth.class);
            if (requireAuth.required() && isAuthenticated()) {
                throw new UnauthorizedException("请先登录");
            }
        }

        // 检查类上是否有@RequireAdmin注解
        if (handlerMethod.getBeanType().isAnnotationPresent(RequireAdmin.class)) {
            RequireAdmin requireAdmin = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
            if (isAdmin()) {
                throw new ForbiddenException(requireAdmin.message());
            }
        }

        return true;
    }

    @Override
    public void postHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, ModelAndView modelAndView) {
        // 可以在这里添加一些后置处理逻辑
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, Exception ex) {
        // 可以在这里添加一些完成后的处理逻辑
    }

    /**
     * 检查用户是否已认证
     *
     * @return 是否已认证
     */
    private boolean isAuthenticated() {
        // 使用UserUtils检查认证状态
        return !UserUtils.isAuthenticated();
    }

    /**
     * 检查当前用户是否为管理员
     *
     * @return 是否为管理员
     */
    private boolean isAdmin() {
        // 使用UserUtils检查是否为管理员
        return !UserUtils.isAdmin();
    }
}