package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.entity.model.UserFollow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户关注Mapper
 */
@Mapper
public interface UserFollowMapper {

    /**
     * 添加关注
     * @param userFollow 用户关注实体
     * @return 影响行数
     */
    int insert(UserFollow userFollow);

    /**
     * 取消关注
     * @param followerId 关注者ID
     * @param followingId 被关注者ID
     * @return 影响行数
     */
    int deleteByFollowerIdAndFollowingId(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    /**
     * 检查是否已关注
     * @param followerId 关注者ID
     * @param followingId 被关注者ID
     * @return 关注记录数量
     */
    int countByFollowerIdAndFollowingId(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    /**
     * 获取用户的关注列表
     * @param followerId 关注者ID
     * @return 关注列表
     */
    List<Long> selectFollowingIdsByFollowerId(@Param("followerId") Long followerId);
    
    /**
     * 获取用户的关注者详细列表, 支持分页
     * @param followerId 关注者ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 关注者详细列表
     */
    List<User> selectFollowingList(@Param("followerId") Long followerId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取用户的粉丝列表
     * @param followingId 被关注者ID
     * @return 粉丝列表
     */
    List<Long> selectFollowerIdsByFollowingId(@Param("followingId") Long followingId);
    
    /**
     * 获取用户的粉丝详细列表, 支持分页
     * @param followingId 被关注者ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 粉丝详细列表
     */
    List<User> selectFollowerList(@Param("followingId") Long followingId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取用户的关注数量
     * @param followerId 关注者ID
     * @return 关注数量
     */
    long countFollowingByFollowerId(@Param("followerId") Long followerId);

    /**
     * 获取用户的粉丝数量
     * @param followingId 被关注者ID
     * @return 粉丝数量
     */
    long countFollowersByFollowingId(@Param("followingId") Long followingId);
}