package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.RefreshToken;
import org.apache.ibatis.annotations.Mapper;

/**
 * 刷新令牌Mapper接口
 */
@Mapper
public interface RefreshTokenMapper {
    
    /**
     * 根据令牌字符串查询刷新令牌
     * @param refreshToken 刷新令牌字符串
     * @return 刷新令牌对象
     */
    RefreshToken selectByToken(String refreshToken);
    
    /**
     * 根据用户ID查询刷新令牌
     * @param userId 用户ID
     * @return 刷新令牌对象
     */
    RefreshToken selectByUserId(Long userId);
    
    /**
     * 新增刷新令牌
     * @param refreshToken 刷新令牌对象
     * @return 影响行数
     */
    int insert(RefreshToken refreshToken);
    
    /**
     * 更新刷新令牌
     * @param refreshToken 刷新令牌对象
     * @return 影响行数
     */
    int update(RefreshToken refreshToken);
    
    /**
     * 撤销刷新令牌
     * @param userId 用户ID
     * @return 影响行数
     */
    int revokeByUserId(Long userId);
    
    /**
     * 撤销指定的刷新令牌
     * @param refreshToken 刷新令牌字符串
     * @return 影响行数
     */
    int revokeByToken(String refreshToken);
}
