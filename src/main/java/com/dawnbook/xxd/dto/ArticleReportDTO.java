package com.dawnbook.xxd.dto;

import lombok.Data;

@Data
public class ArticleReportDTO {

    /**
     * 被举报的文章ID
     */
    private Long articleId;

    /**
     * 举报人ID
     */
    private Long reporterId;

    /**
     * 举报原因: 0-违规内容, 1-广告垃圾, 2-政治敏感, 3-其他
     */
    private Integer reportReason;

    /**
     * 举报描述
     */
    private String reportDescription;
}
