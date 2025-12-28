package com.dawnbook.xxd.vo;

import lombok.Data;

/**
 * 文章统计VO
 */
@Data
public class ArticleStatVO {
    
    /**
     * 日期
     */
    private String date;
    
    /**
     * 文章发布数量
     */
    private Long articleCount;
    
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
}
