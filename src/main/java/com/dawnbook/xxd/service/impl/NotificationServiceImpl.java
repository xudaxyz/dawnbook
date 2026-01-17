package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.dto.NotificationMessageDTO;
import com.dawnbook.xxd.entity.model.Notification;
import com.dawnbook.xxd.mapper.NotificationMapper;
import com.dawnbook.xxd.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 通知服务实现类
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationProducer notificationProducer;

    @Override
    public void sendNotification(Long receiverId, Long senderId, Integer messageType, Long relatedId, String title, String content) {
        // 创建通知消息DTO并发送到RabbitMQ队列
        NotificationMessageDTO messageDTO = new NotificationMessageDTO();
        messageDTO.setReceiverId(receiverId);
        messageDTO.setSenderId(senderId);
        messageDTO.setMessageType(messageType);
        messageDTO.setRelatedId(relatedId);
        messageDTO.setTitle(title);
        messageDTO.setContent(content);
        
        notificationProducer.sendNotification(messageDTO);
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
