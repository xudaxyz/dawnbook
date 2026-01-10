package com.dawnbook.xxd.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章用户请求体
 */
@Data
public class ArticleUserVO {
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
     * 封面图片URL
     */
    private String coverImage;
    /**
     * 浏览量
     */
    private Integer viewCount;
    /**
     * 点赞数
     */
    private Integer likeCount;
    /**
     * 收藏数
     */
    private Integer collectCount;
    /**
     * 分享数
     */
    private Integer shareCount;
    /**
     * 评论数
     */
    private Integer commentCount;
    /**
     * 文章状态
     */
    private Integer articleStatus;
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 用户id
     */
    private Long userId;
    /**
     * 用户昵称
     */
    private String nickname;
    /**
     * 用户名
     */
    private String username;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 用户头像
     */
    private String avatar;
    /**
     * 用户状态
     */
    private Integer userStatus;

}
