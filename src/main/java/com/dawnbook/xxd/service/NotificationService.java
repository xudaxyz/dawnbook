package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.Notification;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送通知
     * @param receiverId 接收者ID
     * @param senderId 发送者ID
     * @param messageType 消息通知类型
     * @param relatedId 相关对象ID
     * @param content 通知内容
     */
    void sendNotification(Long receiverId, Long senderId, Integer messageType, Long relatedId, String title, String content);

    /**
     * 标记通知为已读
     * @param id 通知ID
     */
    void markAsRead(Long id);

    /**
     * 将用户所有通知标记为已读
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);

    /**
     * 删除通知
     * @param id 通知ID
     */
    void deleteById(Long id);

    /**
     * 批量删除通知
     * @param ids 通知ID列表
     */
    void batchDelete(List<Long> ids);

    /**
     * 获取用户通知列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 通知列表
     */
    List<Notification> getUserNotifications(Long userId, int page, int pageSize);

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    long getUnreadCount(Long userId);

    /**
     * 获取用户通知总数
     * @param userId 用户ID
     * @return 通知总数
     */
    long getTotalCount(Long userId);
}
