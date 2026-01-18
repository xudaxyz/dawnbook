package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.NotificationType;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.entity.model.UserFollow;
import com.dawnbook.xxd.mapper.UserFollowMapper;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.service.NotificationService;
import com.dawnbook.xxd.service.UserFollowService;
import com.dawnbook.xxd.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户关注服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl implements UserFollowService {

    private final UserFollowMapper userFollowMapper;
    private final UserMapper userMapper;
    private final RedisUtil redisUtil;
    private final NotificationService notificationService;

    public static final String USER_ID_KEY = "user:id:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void followUser(Long followerId, Long followingId) {
        // 检查是否已经关注
        if (isFollowing(followerId, followingId)) {
            return;
        }

        // 添加关注记录
        UserFollow userFollow = new UserFollow();
        userFollow.setFollowerId(followerId);
        userFollow.setFollowingId(followingId);
        LocalDateTime now = LocalDateTime.now();
        userFollow.setCreateTime(now);
        userFollow.setUpdateTime(now);
        userFollow.setDeleted(DawnConstant.NOT_DELETED);
        int result = userFollowMapper.insert(userFollow);

        if(result > 0){
            // 更新关注者的关注数
            userMapper.updateFollowingCount(followerId, 1);

            // 更新被关注者的粉丝数
            userMapper.updateFollowerCount(followingId, 1);
            // 更新成功后清除缓存
            redisUtil.delete(USER_ID_KEY + followerId);
            redisUtil.delete(USER_ID_KEY + followingId);
            
            // 发送关注通知 (如果关注者不是被关注者自己) 
            if (!followerId.equals(followingId)) {
                notificationService.sendNotification(
                        followingId, // 接收者ID (被关注者) 
                        followerId, // 发送者ID (关注者) 
                        NotificationType.FOLLOW, // 通知类型：关注
                        followerId, // 相关对象ID (关注者ID) 
                        "用户关注通知", // 通知标题
                        "您被新用户关注了！" // 通知内容
                );
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollowUser(Long followerId, Long followingId) {
        // 检查是否已经关注
        if (!isFollowing(followerId, followingId)) {
            return;
        }

        // 删除关注记录
        int result = userFollowMapper.deleteByFollowerIdAndFollowingId(followerId, followingId);

        if (result > 0) {
            // 更新关注者的关注数
            userMapper.updateFollowingCount(followerId, -1);

            // 更新被关注者的粉丝数
            userMapper.updateFollowerCount(followingId, -1);

            // 更新成功后清除缓存
            redisUtil.delete(USER_ID_KEY + followerId);
            redisUtil.delete(USER_ID_KEY + followingId);
        }

    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        int count = userFollowMapper.countByFollowerIdAndFollowingId(followerId, followingId);
        return count > 0;
    }

    @Override
    public long getFollowingCount(Long followerId) {
        return userFollowMapper.countFollowingByFollowerId(followerId);
    }

    @Override
    public long getFollowerCount(Long followingId) {
        return userFollowMapper.countFollowersByFollowingId(followingId);
    }

    @Override
    public List<User> getFollowingList(Long followerId, int page, int pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        return userFollowMapper.selectFollowingList(followerId, offset, pageSize);
    }

    @Override
    public List<User> getFollowerList(Long followingId, int page, int pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        return userFollowMapper.selectFollowerList(followingId, offset, pageSize);
    }
}