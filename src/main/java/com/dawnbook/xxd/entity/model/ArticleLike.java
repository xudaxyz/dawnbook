package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleLike extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 点赞时间
     */
    private LocalDateTime likeTime;
}
