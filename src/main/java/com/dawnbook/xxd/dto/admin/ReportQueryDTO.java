package com.dawnbook.xxd.dto.admin;

import com.dawnbook.xxd.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 举报查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportQueryDTO extends PageRequest {
    
    /**
     * 文章标题
     */
    private String articleTitle;
    
    /**
     * 举报人名称
     */
    private String reporterName;

    /**
     * 举报原因
     */
    private Integer reportReason;
    
    /**
     * 举报状态
     */
    private Integer status;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}