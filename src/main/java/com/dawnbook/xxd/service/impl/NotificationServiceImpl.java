package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Notification;
import com.dawnbook.xxd.mapper.NotificationMapper;
import com.dawnbook.xxd.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendNotification(Long receiverId, Long senderId, Integer messageType, Long relatedId, String title, String content) {
        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setSenderId(senderId);
        notification.setMessageType(messageType);
        notification.setRelatedId(relatedId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setStatus(DawnConstant.ENABLED);
        notification.setDeleted(DawnConstant.NOT_DELETED);
        notification.setCreateTime(LocalDateTime.now());
        notification.setUpdateTime(LocalDateTime.now());

        notificationMapper.insert(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        notificationMapper.markAsRead(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        notificationMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        notificationMapper.batchDelete(ids);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId, int page, int pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        return notificationMapper.selectByUserId(userId, offset, pageSize);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationMapper.countUnreadByReceiverId(userId);
    }

    @Override
    public long getTotalCount(Long userId) {
        return notificationMapper.countByReceiverId(userId);
    }
}
