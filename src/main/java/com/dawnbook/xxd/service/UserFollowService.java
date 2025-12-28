package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.User;

import java.util.List;

/**
 * 用户关注服务接口
 */
public interface UserFollowService {

    /**
     * 关注用户
     * @param followerId 关注者ID
     * @param followingId 被关注者ID
     */
    void followUser(Long followerId, Long followingId);

    /**
     * 取消关注
     * @param followerId 关注者ID
     * @param followingId 被关注者ID
     */
    void unfollowUser(Long followerId, Long followingId);

    /**
     * 检查是否已关注
     * @param followerId 关注者ID
     * @param followingId 被关注者ID
     * @return 是否已关注
     */
    boolean isFollowing(Long followerId, Long followingId);

    /**
     * 获取关注数量
     * @param followerId 关注者ID
     * @return 关注数量
     */
    long getFollowingCount(Long followerId);

    /**
     * 获取粉丝数量
     * @param followingId 被关注者ID
     * @return 粉丝数量
     */
    long getFollowerCount(Long followingId);
    
    /**
     * 获取用户的关注者详细列表, 支持分页
     * @param followerId 关注者ID
     * @param page 当前页码
     * @param pageSize 每页数量
     * @return 关注者详细列表
     */
    List<User> getFollowingList(Long followerId, int page, int pageSize);
    
    /**
     * 获取用户的粉丝详细列表, 支持分页
     * @param followingId 被关注者ID
     * @param page 当前页码
     * @param pageSize 每页数量
     * @return 粉丝详细列表
     */
    List<User> getFollowerList(Long followingId, int page, int pageSize);
}