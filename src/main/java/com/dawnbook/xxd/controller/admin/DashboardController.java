package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.service.CommentService;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.vo.DashboardStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台仪表盘Controller
 */
@Slf4j
@RestController
@RequireAdmin
@RequiredArgsConstructor
@RequestMapping("/admin/dashboard")
public class DashboardController {
    
    private final ArticleService articleService;
    private final UserService userService;
    private final CommentService commentService;
    
    /**
     * 获取仪表盘统计数据
     * @return 仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<DashboardStatsVO> getDashboardStats() {
        log.info("获取后台仪表盘统计数据");
        
        // 构建仪表盘统计数据
        DashboardStatsVO dashboardStats = new DashboardStatsVO();
        
        // 获取文章统计数据
        long totalArticles = articleService.getTotalArticles();
        long todayArticles = articleService.getTodayNewArticles();
        long yesterdayArticles = articleService.getYesterdayNewArticles();
        // 设置文章统计数据
        dashboardStats.setArticleTotalCount(totalArticles);
        dashboardStats.setArticleTodayCount(todayArticles);
        // 计算文章增长率
        dashboardStats.setArticleGrowthRate(calculateGrowthRate(todayArticles, yesterdayArticles));
        
        // 获取用户统计数据
        long totalUsers = userService.getTotalUsers();
        long todayUsers = userService.getTodayNewUsers();
        long yesterdayUsers = userService.getYesterdayNewUsers();
        // 设置用户统计数据
        dashboardStats.setUserTotalCount(totalUsers);
        dashboardStats.setUserTodayCount(todayUsers);
        // 计算用户增长率
        dashboardStats.setUserGrowthRate(calculateGrowthRate(todayUsers, yesterdayUsers));
        
        // 获取评论统计数据
        long totalComments = commentService.getTotalComments();
        long todayComments = commentService.getTodayNewComments();
        long yesterdayComments = commentService.getYesterdayNewComments();
        // 设置评论统计数据
        dashboardStats.setCommentTotalCount(totalComments);
        dashboardStats.setCommentTodayCount(todayComments);
        // 计算评论增长率
        dashboardStats.setCommentGrowthRate(calculateGrowthRate(todayComments, yesterdayComments));
        
        // 设置点赞统计数据
        long totalLikes = articleService.getTotalLikes();
        long todayLikes = articleService.getTodayNewLikes();
        long yesterdayLikes = articleService.getYesterdayNewLikes();
        dashboardStats.setLikeTotalCount(totalLikes);
        dashboardStats.setLikeTodayCount(todayLikes);
        dashboardStats.setLikeGrowthRate(calculateGrowthRate(todayLikes, yesterdayLikes));
        
        return Result.success(dashboardStats);
    }
    
    /**
     * 计算增长率
     * @param today 今日新增数量
     * @param yesterday 昨日新增数量
     * @return 增长率 (保留两位小数) 
     */
    private Double calculateGrowthRate(long today, long yesterday) {
        // 处理除数为0的情况
        if (yesterday == 0) {
            if (today == 0) {
                return 0.0;
            } else {
                return 100.0; // 昨日为0, 今日新增, 增长率100%
            }
        }
        // 计算增长率：((今日 - 昨日) / 昨日) * 100
        double growthRate = ((today - yesterday) / (double) yesterday) * 100;
        // 保留两位小数
        return Math.round(growthRate * 100) / 100.0;
    }
}