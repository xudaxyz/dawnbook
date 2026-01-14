package com.dawnbook.xxd.vo;

import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.serializer.AvatarUrlSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章详情响应体
 */
@Data
public class ArticleDetailVO {

    /**
     * 文章ID
     */
    private Long id;
    /**
     * 文章标题
     */
    private String title;
    /**
     * 文章内容
     */
    private String content;
    /**
     * 文章摘要
     */
    private String summary;
    /**
     * 文章封面图
     */
    private String coverImage;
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
    private Integer collectCount;
    /**
     * 转发数
     */
    private Integer shareCount;
    /**
     * 文章状态
     */
    private Integer status;

    /**
     * 是否置顶 1-置顶 0-不置顶
     */
    private Integer top;

    /**
     * 是否可见 1-可见 0-不可见
     */
    private Integer visible;

    /**
     * 是否允许转发 1-允许 0-不允许
     */
    private Integer allowForward;

    /**
     * 是否原创 1-原创 0-转载
     */
    private Integer original;

    /**
     * 文章创建时间
     */
    private LocalDateTime createTime;

    /**
     * 文章更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 发布时间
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
     * 邮箱
     */
    private String email;
    /**
     * 电话
     */
    private String phone;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 头像URL
     */
    @JsonSerialize(using = AvatarUrlSerializer.class)
    private String avatar;
    /**
     * 个人简介
     */
    private String profile;
    /**
     * 用户粉丝数
     */
    private Integer fansCount;
    /**
     * 用户关注数
     */
    private Integer followCount;
    /**
     * 用户文章数
     */
    private Integer articleCount;
    /**
     * 文章标签列表
     */
    private List<Tag> tagList;
}