package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.dto.LoginDTO;
import com.dawnbook.xxd.dto.RegisterDTO;
import com.dawnbook.xxd.dto.ResetPasswordDTO;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.security.UserDetailsImpl;
import com.dawnbook.xxd.service.CaptchaService;
import com.dawnbook.xxd.service.UserAuthService;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.util.IPUtil;
import com.dawnbook.xxd.util.JwtUtil;
import com.dawnbook.xxd.util.RedisUtil;
import com.dawnbook.xxd.vo.LoginResponseVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器, 处理登录、注册等认证相关功能
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final UserAuthService userAuthService;

    private final UserService userService;

    private final JwtUtil jwtUtil;

    private final CaptchaService captchaService;

    private final RedisUtil redisUtil;


    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public Result<LoginResponseVO> userLogin(@RequestBody LoginDTO loginDto) {
        log.info("用户登录, 用户名：{}", loginDto.getUsername());
        if (!captchaService.validateCaptcha(loginDto.getCaptchaId(), loginDto.getCaptchaCode())) {
            log.warn("验证码错误, 用户名：{}", loginDto.getUsername());
            return Result.error(ResponseCode.CAPTCHA_ERROR);
        }
        // 通过用户名和密码进行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword())
        );

        // 设置认证信息到上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 生成双token
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetailsImpl userDetails)) {
            throw new BusinessException(ResponseCode.AUTH_USER_FAILED);
        }

        // 生成AccessToken和RefreshToken
        String accessToken = jwtUtil.generateAccessToken(authentication);
        String refreshToken = jwtUtil.generateRefreshToken(authentication);

        // 安全处理：不返回密码
        User user = userDetails.getUser();
        user.setPassword(null);

        // 更新用户登录信息：登录IP和登录时间
        String loginIp = IPUtil.getClientIp();
        LocalDateTime loginTime = LocalDateTime.now();
        userService.updateLoginInfo(user.getId(), loginIp, loginTime);

        // 重新获取最新的用户信息, 确保avatar是完整URL
        User updatedUser = userService.getUserById(user.getId());
        if (updatedUser != null) {
            updatedUser.setPassword(null);
        } else {
            updatedUser = user;
        }

        // 构建响应
        LoginResponseVO response = new LoginResponseVO();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUser(updatedUser);

        log.info("用户登录成功, 用户：{}", updatedUser);
        return Result.success(response);
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterDTO registerDto) {
        // 验证验证码
        if (!captchaService.validateCaptcha(registerDto.getCaptchaId(), registerDto.getCaptchaCode())) {
            return Result.error(ResponseCode.CAPTCHA_ERROR);
        }

        // 验证密码一致性
        if (registerDto.getPassword() == null || !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            return Result.error(ResponseCode.PASSWORD_NOT_MATCH);
        }

        // 验证注册认证类型
        String authType = registerDto.getAuthType();
        if (authType == null) {
            return Result.error(ResponseCode.REGISTER_TYPE_EMPTY);
        }
        // 验证用户名
        String username = registerDto.getUsername();
        if (username == null || username.trim().isEmpty()) {
            return Result.error(ResponseCode.USERNAME_EMPTY);
        }


        boolean success = userAuthService.createUser(registerDto);
        if (!success) {
            return Result.error(ResponseCode.REGISTER_FAILED);
        }

        return Result.success();
    }

    /**
     * 重置密码
     */
    @PostMapping("/resetPassword")
    public Result<?> resetPassword(@RequestBody ResetPasswordDTO resetPasswordDto) {
        // 验证密码一致性
        if (resetPasswordDto.getNewPassword() == null || !resetPasswordDto.getNewPassword().equals(resetPasswordDto.getConfirmPassword())) {
            return Result.error(ResponseCode.PASSWORD_NOT_MATCH);
        }

        boolean success = userAuthService.resetPasswordByEmail(resetPasswordDto);
        if (!success) {
            return Result.error(ResponseCode.REGISTER_FAILED, "密码重置失败");
        }

        return Result.success();
    }

    /**
     * 刷新token - 使用RefreshToken获取新的AccessToken
     */
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refreshToken(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        // 从Authorization头中获取RefreshToken
        String refreshToken = null;
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            refreshToken = authorizationHeader.substring(7);
        }

        if (refreshToken == null || refreshToken.isEmpty()) {
            return Result.error(ResponseCode.MISSING_TOKEN, "Refresh token is required");
        }

        try {
            // 验证RefreshToken并获取用户信息
            UserDetailsImpl userDetails = userAuthService.verifyRefreshToken(refreshToken);
            if (userDetails == null) {
                return Result.error(ResponseCode.INVALID_TOKEN, "Invalid refresh token");
            }

            // 生成新的AccessToken
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            String newAccessToken = jwtUtil.generateAccessToken(authentication);

            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("tokenType", "Bearer");

            log.info("Token refreshed successfully for user: {}", userDetails.getUsername());
            return Result.success(response);
        } catch (Exception e) {
            log.error("Failed to refresh token: {}", e.getMessage());
            return Result.error(ResponseCode.INVALID_TOKEN, "Invalid refresh token");
        }
    }

    /**
     * 登出接口
     */
    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        // 从Authorization头中获取AccessToken
        String accessToken = null;
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            accessToken = authorizationHeader.substring(7);
        }

        try {
            // 将AccessToken添加到黑名单
            if (accessToken != null && !accessToken.isEmpty()) {
                // 解析token获取过期时间
                String blacklistKey = "token:blacklist:" + accessToken;
                long expirationTime = jwtUtil.getAccessTokenExpirationTime();

                // 将token添加到黑名单, 过期时间与token的过期时间一致
                redisUtil.set(blacklistKey, "1", expirationTime);
                log.info("Token added to blacklist: {}", accessToken);
            }

            // 清除当前用户的SecurityContext
            SecurityContextHolder.clearContext();

            log.info("User logged out successfully");
            return Result.success(ResponseCode.LOGOUT_SUCCESS);
        } catch (Exception e) {
            log.error("Failed to logout: {}", e.getMessage());
            // 登出失败也返回成功, 避免前端处理异常
            return Result.success(ResponseCode.LOGOUT_SUCCESS);
        }
    }
}