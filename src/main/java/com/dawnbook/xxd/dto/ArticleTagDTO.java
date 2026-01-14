package com.dawnbook.xxd.dto;

import com.dawnbook.xxd.entity.model.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章标签请求体
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ArticleTagDTO {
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
     * 作者ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 文章状态 0-草稿 1-审核中 2-已发布 3-已下架 4-回收站
     */
    private Integer articleStatus;

    /**
     * 是否置顶 0-不置顶 1-置顶
     */
    private Integer top;

    /**
     * 可见性(私有/公开) 0-私有 1-公开
     */
    private Integer visible;

    /**
     * 是否允许转发 0-不允许 1-允许
     */
    private Integer allowForward;

    /**
     * 是否原创 0-非原创 1-原创
     */
    private Integer original;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 当前文章的标签列表
     */
    private List<Tag> tagList;

}
