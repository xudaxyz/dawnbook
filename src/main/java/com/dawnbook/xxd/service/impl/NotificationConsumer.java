package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.config.RabbitMQConfig;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.dto.NotificationMessageDTO;
import com.dawnbook.xxd.entity.model.Notification;
import com.dawnbook.xxd.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 通知消费者, 用于从RabbitMQ队列接收通知并保存到数据库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationMapper notificationMapper;

    /**
     * 从RabbitMQ队列接收通知消息并保存到数据库
     * @param messageDTO 通知消息DTO
     */
    @RabbitListener(queues = RabbitMQConfig.MESSAGE_QUEUE)
    @Transactional(rollbackFor = Exception.class)
    public void receiveNotification(NotificationMessageDTO messageDTO) {
        try {
            log.info("接收到通知消息: receiverId={}, messageType={}", messageDTO.getReceiverId(), messageDTO.getMessageType());
            
            // 转换为实体类并保存到数据库
            Notification notification = new Notification();
            notification.setReceiverId(messageDTO.getReceiverId());
            notification.setSenderId(messageDTO.getSenderId());
            notification.setMessageType(messageDTO.getMessageType());
            notification.setTitle(messageDTO.getTitle());
            notification.setContent(messageDTO.getContent());
            notification.setRelatedId(messageDTO.getRelatedId());
            notification.setStatus(DawnConstant.MESSAGE_STATUS_UNREAD); // 设置为未读状态
            notification.setDeleted(DawnConstant.NOT_DELETED);
            notification.setCreateTime(LocalDateTime.now());
            notification.setUpdateTime(LocalDateTime.now());
            
            notificationMapper.insert(notification);
            log.info("通知保存成功: id={}", notification.getId());
        } catch (Exception e) {
            log.error("通知保存失败: {}", e.getMessage(), e);
            // 可以考虑添加重试机制
        }
    }
}
