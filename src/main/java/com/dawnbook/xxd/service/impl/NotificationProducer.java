package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.config.RabbitMQConfig;
import com.dawnbook.xxd.dto.NotificationMessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * 通知生产者, 用于发送通知到RabbitMQ队列
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送通知消息到RabbitMQ队列
     * @param messageDTO 通知消息DTO
     */
    public void sendNotification(NotificationMessageDTO messageDTO) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MESSAGE_EXCHANGE,
                    RabbitMQConfig.MESSAGE_ROUTING_KEY,
                    messageDTO
            );
            log.info("通知消息发送成功: receiverId={}, messageType={}", messageDTO.getReceiverId(), messageDTO.getMessageType());
        } catch (Exception e) {
            log.error("通知消息发送失败: {}", e.getMessage(), e);
        }
    }
}
