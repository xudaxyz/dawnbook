package com.dawnbook.xxd.service;

import com.dawnbook.xxd.dto.RegisterDTO;
import com.dawnbook.xxd.dto.ResetPasswordDTO;
import com.dawnbook.xxd.entity.model.UserAuth;
import com.dawnbook.xxd.security.UserDetailsImpl;

/**
 * 用户认证Service接口
 */
public interface UserAuthService {

    /**
     * 根据认证类型和认证标识查询用户认证信息
     *
     * @param authType 认证类型
     * @param authKey  认证标识
     * @return 用户认证对象
     */
    UserAuth getUserAuthByTypeAndKey(String authType, String authKey);

    /**
     * 创建用户
     *
     * @param registerDto 用户注册请求对象
     * @return 创建结果
     */
    boolean createUser(RegisterDTO registerDto);

    /**
     * 通过邮箱重置密码
     *
     * @param resetPasswordDto 重置密码请求对象
     * @return 重置结果
     */
    boolean resetPasswordByEmail(ResetPasswordDTO resetPasswordDto);

    /**
     * 更新用户认证信息
     *
     * @param userAuth 用户认证对象
     * @return 更新结果
     */
    boolean updateUserAuth(UserAuth userAuth);

    /**
     * 删除用户认证信息
     *
     * @param id 认证ID
     * @return 删除结果
     */
    boolean deleteUserAuth(Long id);

    /**
     * 根据用户ID删除所有认证信息
     *
     * @param userId 用户ID
     * @return 删除结果
     */
    boolean deleteUserAuthsByUserId(Long userId);

    /**
     * 验证RefreshToken并获取用户详情
     *
     * @param refreshToken 刷新令牌
     * @return 用户详情对象
     */
    UserDetailsImpl verifyRefreshToken(String refreshToken);
}
