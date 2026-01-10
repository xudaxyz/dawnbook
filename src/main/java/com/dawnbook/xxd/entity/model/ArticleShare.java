package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文章转发实体类
 * 记录用户对文章的转发记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleShare extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 转发时间
     */
    private LocalDateTime shareTime;

    /**
     * 转发渠道(如wechat、weibo等)
     */
    private String shareChannel;
}
