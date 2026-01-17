package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 消息通知实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Notification extends BaseEntity implements Serializable {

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

    /**
     * 消息状态: 0-未读, 1-已读
     */
    private Integer status;

    /**
     * 获取通知是否已读
     * @return true-已读, false-未读
     */
    public boolean getIsRead() {
        return status != null && status.equals(1);
    }

} 
