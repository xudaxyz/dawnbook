package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.LoginDTO;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.security.UserDetailsImpl;
import com.dawnbook.xxd.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 后端用户认证控制器, 处理登录功能
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private final AuthenticationManager authenticationManager;

    private final JwtUtils jwtUtils;

    /**
     * 管理员登录接口
     */
    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody LoginDTO loginDto) {
        String username = loginDto.getUsername();
        String password = loginDto.getPassword();
        log.info("管理员登录, 用户名：{}", username);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        // 设置认证信息到上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 生成双token
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetailsImpl userDetails)) {
            throw new BusinessException(ResponseCode.AUTH_USER_FAILED);
        }

        // 安全处理：不返回密码
        User user = userDetails.getUser();
        user.setPassword(null);
        if (!UserRoleConstant.ADMIN.equals(user.getRole())) {
            log.warn("非管理员用户尝试登录管理员界面, 用户名：{}", loginDto.getUsername());
            return Result.error(ResponseCode.AUTH_USER_FAILED);
        }
        // 生成AccessToken和RefreshToken
        String accessToken = jwtUtils.generateAccessToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(authentication);

        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("user", user);


        log.info("管理员登录成功, 用户ID:{}, 用户名:{}, 用户角色:{}", user.getId(), username, user.getRole());
        return Result.success(response);
    }


}
