package com.dawnbook.xxd.vo;

import com.dawnbook.xxd.entity.model.User;
import lombok.Data;

/**
 * 登录响应VO
 */
@Data
public class LoginResponseVO {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 用户信息
     */
    private User user;

    /**
     * 令牌类型
     */
    private String tokenType = "Bearer";
}