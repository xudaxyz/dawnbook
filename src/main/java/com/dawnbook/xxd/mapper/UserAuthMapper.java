package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.UserAuth;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户认证Mapper接口
 */
@Mapper
public interface UserAuthMapper {
    /**
     * 根据ID查询用户认证信息
     * @param id 认证ID
     * @return 用户认证对象
     */
    UserAuth selectById(Long id);

    /**
     * 根据用户ID查询用户认证信息列表
     * @param userId 用户ID
     * @return 用户认证信息列表
     */
    List<UserAuth> selectByUserId(Long userId);

    /**
     * 根据认证类型和认证标识查询用户认证信息
     * @param authType 认证类型
     * @param authKey 认证标识
     * @return 用户认证对象
     */
    UserAuth selectByAuthTypeAndKey(String authType, String authKey);

    /**
     * 新增用户认证信息
     * @param userAuth 用户认证对象
     * @return 影响行数
     */
    int insert(UserAuth userAuth);

    /**
     * 更新用户认证信息
     * @param userAuth 用户认证对象
     * @return 影响行数
     */
    int update(UserAuth userAuth);

    /**
     * 删除用户认证信息
     * @param id 认证ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据用户ID删除所有认证信息
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(Long userId);
}
