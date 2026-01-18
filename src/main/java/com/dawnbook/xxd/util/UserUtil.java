package com.dawnbook.xxd.util;

import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.security.UserDetailsImpl;
import com.dawnbook.xxd.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 用户工具类, 用于安全地获取当前用户信息
 * 封装了获取SecurityContext中认证用户的逻辑, 提供安全的空值检查
 */
@Slf4j
@Component
public class UserUtil {
    
    private static UserService userService;
    
    @Autowired
    public void setUserService(UserService userService) {
        UserUtil.userService = userService;
    }

    /**
     * 获取当前认证信息
     *
     * @return 当前认证信息, 如果不存在则返回null
     */
    public static Authentication getCurrentAuthentication() {
        log.info("Getting current authentication information");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.debug("Current authentication: {}", authentication);
        return authentication;
    }

    /**
     * 检查用户是否已认证
     *
     * @return 是否已认证
     */
    public static boolean isAuthenticated() {
        log.info("Checking if current user is authenticated");
        Authentication authentication = getCurrentAuthentication();
        boolean authenticated = authentication != null && authentication.isAuthenticated() &&
                !(authentication.getPrincipal() instanceof String && "anonymousUser".equals(authentication.getPrincipal()));
        log.debug("Current user authenticated: {}", authenticated);
        return authenticated;
    }

    /**
     * 安全地获取当前用户的UserDetailsImpl对象
     *
     * @return Optional包装的UserDetailsImpl对象, 如果未认证或类型不匹配则返回empty
     */
    public static Optional<UserDetailsImpl> getCurrentUserDetails() {
        log.info("Getting current user details");
        try {
            Authentication authentication = getCurrentAuthentication();
            if (authentication == null) {
                log.debug("No authenticated user found");
                return Optional.empty();
            }
            
            // 检查是否为UserDetailsImpl类型 (普通登录) 
            if (authentication.getPrincipal() instanceof UserDetailsImpl userDetails) {
                log.debug("Found user details from UserDetailsImpl: {}", userDetails.getUsername());
                return Optional.of(userDetails);
            }
            
            // 检查是否为JwtAuthenticationToken类型 (OAuth2 JWT认证) 
            if (authentication instanceof org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken jwtAuthToken) {
                log.debug("Found JwtAuthenticationToken, extracting user details");
                
                // 从JWT中获取用户名
                String username = jwtAuthToken.getName();

                // 从数据库中获取完整的User对象
                if (userService == null) {
                    log.error("UserService not initialized, cannot fetch user details");
                    return Optional.empty();
                }
                
                User user = userService.getUserByUsername(username);
                if (user == null) {
                    log.debug("User not found in database: {}", username);
                    return Optional.empty();
                }
                
                // 创建UserDetailsImpl对象 (权限由构造器内部处理) 
                UserDetailsImpl userDetails = new UserDetailsImpl(user);
                log.debug("Created UserDetailsImpl from JWT: {}", userDetails.getUsername());
                return Optional.of(userDetails);
            }
            
            log.debug("Principal type not supported: {}", authentication.getPrincipal());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error occurred while getting user details: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * 安全地获取当前用户对象
     *
     * @return Optional包装的User对象, 如果未认证或无法获取则返回empty
     */
    public static Optional<User> getCurrentUser() {
        log.info("Getting current user object");
        Optional<User> user = getCurrentUserDetails().map(UserDetailsImpl::getUser);
        log.debug("Found current user: {}", user.isPresent() ? "yes" : "no");
        return user;
    }

    /**
     * 获取当前用户ID
     *
     * @return Optional包装的用户ID, 如果未认证则返回empty
     */
    public static Optional<Long> getCurrentUserId() {
        log.info("Getting current user ID");
        Optional<Long> userId = getCurrentUser().map(User::getId);
        log.debug("Current user ID: {}", userId.orElse(null));
        return userId;
    }

    /**
     * 获取当前用户名
     *
     * @return Optional包装的用户名, 如果未认证则返回empty
     */
    public static Optional<String> getCurrentUsername() {
        log.info("Getting current username");
        Authentication authentication = getCurrentAuthentication();
        if (authentication == null) {
            log.debug("No authentication found");
            return Optional.empty();
        }

        // 优先从UserDetailsImpl获取
        if (authentication.getPrincipal() instanceof UserDetailsImpl) {
            String username = ((UserDetailsImpl) authentication.getPrincipal()).getUsername();
            log.debug("Retrieved username from UserDetailsImpl: {}", username);
            return Optional.of(username);
        }

        // 如果是其他类型, 尝试获取name
        String name = authentication.getName();
        log.debug("Retrieved username from authentication: {}", name);
        return Optional.ofNullable(name);
    }

    /**
     * 检查当前用户是否为管理员
     *
     * @return 是否为管理员
     */
    public static boolean isAdmin() {
        log.info("Checking if current user is admin");
        boolean isAdmin = getCurrentUser()
                .map(user -> user.getRole() != null && UserRoleConstant.ADMIN.equals(user.getRole()))
                .orElse(false);
        log.debug("Current user is admin: {}", isAdmin);
        return isAdmin;
    }

    /**
     * 检查当前用户是否有权限访问指定用户ID的资源
     *
     * @param targetUserId 目标用户ID
     * @return 是否有权限
     */
    public static boolean hasPermissionToAccessUser(Long targetUserId) {
        log.info("Checking permission to access user with ID: {}", targetUserId);
        // 如果是管理员, 或者是用户自己, 则有权限
        boolean hasPermission = isAdmin() || getCurrentUserId().map(id -> id.equals(targetUserId)).orElse(false);
        log.debug("User has permission to access target user: {}", hasPermission);
        return hasPermission;
    }

    /**
     * 获取当前用户并进行安全处理(移除敏感信息)
     *
     * @return 经过安全处理的用户对象, 如果未认证则返回null
     */
    public static User getCurrentUserWithSecurity() {
        log.info("Getting current user with security processing");
        try {
            return getCurrentUser()
                    .map(user -> {
                        log.debug("Processing user object for security, removing sensitive fields");
                        // 深拷贝用户对象以避免修改原始对象
                        User safeUser = new User();
                        safeUser.setId(user.getId());
                        safeUser.setUsername(user.getUsername());
                        safeUser.setNickname(user.getNickname());
                        safeUser.setEmail(user.getEmail());
                        safeUser.setAvatar(user.getAvatar());
                        safeUser.setRole(user.getRole());
                        safeUser.setStatus(user.getStatus());
                        safeUser.setCreateTime(user.getCreateTime());
                        safeUser.setUpdateTime(user.getUpdateTime());
                        // 不设置密码
                        safeUser.setPassword(null);
                        log.debug("Created safe user object for user ID: {}", safeUser.getId());
                        return safeUser;
                    })
                    .orElse(null);
        } catch (Exception e) {
            log.error("Error occurred while getting current user with security: {}", e.getMessage(), e);
            return null;
        }
    }
}