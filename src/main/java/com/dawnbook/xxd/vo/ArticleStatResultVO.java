package com.dawnbook.xxd.vo;

import lombok.Data;

import java.util.List;

/**
 * 文章统计结果VO
 */
@Data
public class ArticleStatResultVO {
    
    /**
     * 总览数据
     */
    private OverviewStatVO overview;
    
    /**
     * 趋势数据
     */
    private List<ArticleStatVO> trends;
    
    /**
     * 总览数据VO
     */
    @Data
    public static class OverviewStatVO {
        
        /**
         * 总文章数
         */
        private Long totalArticles;
        
        /**
         * 总浏览量
         */
        private Long totalViews;
        
        /**
         * 总点赞数
         */
        private Long totalLikes;
        
        /**
         * 总评论数
         */
        private Long totalComments;
        
        /**
         * 总收藏数
         */
        private Long totalCollects;
        
        /**
         * 总转发数
         */
        private Long totalShares;
        
        /**
         * 平均阅读量
         */
        private Long avgViews;
        
        /**
         * 平均点赞数
         */
        private Long avgLikes;
        
        /**
         * 平均评论数
         */
        private Long avgComments;
        
        /**
         * 平均收藏数
         */
        private Long avgCollects;
        
        /**
         * 平均转发数
         */
        private Long avgShares;
    }
}
