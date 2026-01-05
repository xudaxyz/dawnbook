package com.dawnbook.xxd.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章管理视图对象
 */
@Data
public class ArticleManageVO {
    /**
     * 文章ID
     */
    private Long id;
    /**
     * 文章标题
     */
    private String title;
    /**
     * 文章摘要
     */
    private String summary;
    /**
     * 分类ID
     */
    private Long categoryId;
    /**
     * 分类名称
     */
    private String categoryName;
    /**
     * 作者ID
     */
    private Long userId;
    /**
     * 浏览数
     */
    private Integer viewCount;
    /**
     * 点赞数
     */
    private Integer likeCount;
    /**
     * 评论数
     */
    private Integer commentCount;
    /**
     * 收藏数
     */
    private Integer articleCollectCount;
    /**
     * 转发数
     */
    private Integer shareCount;
    /**
     * 置顶状态: 0-未置顶，1-已置顶
     */
    private Integer top;
    /**
     * 文章状态
     */
    private Integer articleStatus;
    /**
     * 文章发布时间
     */
    private LocalDateTime publishTime;
    /**
     * 用户名
     */
    private String username;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 用户头像
     */
    private String avatar;
}
