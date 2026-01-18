package com.dawnbook.xxd.vo;

import lombok.Data;

/**
 * 后台仪表盘统计数据VO
 */
@Data
public class DashboardStatsVO {
    
    /**
     * 文章统计
     */
    private Long articleTotalCount;
    private Long articleTodayCount;
    private Double articleGrowthRate;
    
    /**
     * 用户统计
     */
    private Long userTotalCount;
    private Long userTodayCount;
    private Double userGrowthRate;
    
    /**
     * 评论统计
     */
    private Long commentTotalCount;
    private Long commentTodayCount;
    private Double commentGrowthRate;
    
    /**
     * 点赞统计
     */
    private Long likeTotalCount;
    private Long likeTodayCount;
    private Double likeGrowthRate;
    

}