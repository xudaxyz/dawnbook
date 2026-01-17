package com.dawnbook.xxd.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报响应VO
 */
@Data
public class ArticleReportVO {
    
    /**
     * 举报ID
     */
    private Long id;
    
    /**
     * 文章ID
     */
    private Long articleId;
    
    /**
     * 文章标题
     */
    private String articleTitle;

    /**
     * 被举报人姓名
     */
    private String accusedName;
    
    /**
     * 举报人ID
     */
    private Long reporterId;
    
    /**
     * 举报人昵称
     */
    private String reporterName;
    
    /**
     * 举报原因
     */
    private Integer reportReason;
    
    /**
     * 举报原因文本
     */
    private String reportReasonText;
    
    /**
     * 举报描述
     */
    private String reportDescription;
    
    /**
     * 举报状态
     */
    private Integer status;
    
    /**
     * 举报状态文本
     */
    private String statusText;
    
    /**
     * 处理结果
     */
    private String handleResult;
    
    /**
     * 处理人ID
     */
    private Long handlerId;
    
    /**
     * 处理人昵称
     */
    private String handlerName;
    
    /**
     * 举报时间
     */
    private LocalDateTime reportTime;
    
    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}