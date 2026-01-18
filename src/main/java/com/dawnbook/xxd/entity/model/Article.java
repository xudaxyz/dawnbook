package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Article extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 文章标题
     */
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 255, message = "文章标题长度不能超过255个字符")
    private String title;

    /**
     * 文章内容
     */
    @NotBlank(message = "文章内容不能为空")
    private String content;

    /**
     * 文章摘要
     */
    @Size(max = 500, message = "文章摘要长度不能超过500个字符")
    private String summary;

    /**
     * 文章封面图
     */
    private String coverImage;

    /**
     * 作者ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 浏览量
     */
    private Long viewCount;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 收藏数
     */
    private Long collectCount;

    /**
     * 转发数
     */
    private Long shareCount;

    /**
     * 文章状态: 草稿-0, 已发布-1, 已删除-2, 审核中-3
     */
    private Integer status;

    /**
     * 置顶状态: 0-未置顶, 1-已置顶
     */
    private Integer top;

    /**
     * 可见性: 0-私有, 1-公开
     */
    private Integer visible;

    /**
     * 允许转发: 0-不允许, 1-允许
     */
    private Integer allowForward;

    /**
     * 是否原创: 0-转载, 1-原创
     */
    private Integer original;

    /**
     * 原文链接
     */
    @Size(max = 255, message = "原文链接长度不能超过255个字符")
    private String originalUrl;

    /**
     * 文章关键词
     */
    @Size(max = 100, message = "文章关键词长度不能超过100个字符")
    private String keywords;

    /**
     * 最后编辑时间
     */
    private LocalDateTime lastEditTime;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
}