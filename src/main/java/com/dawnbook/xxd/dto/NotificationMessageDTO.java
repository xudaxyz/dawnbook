package com.dawnbook.xxd.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通知消息DTO, 用于RabbitMQ消息传递
 */
@Data
public class NotificationMessageDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 接收者ID
     */
    private Long receiverId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 通知消息类型
     */
    private Integer messageType;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 相关对象ID
     */
    private Long relatedId;
}
