package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleReport extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
    @Size(max = 500, message = "举报描述长度不能超过500个字符")
    private String reportDescription;

    /**
     * 举报状态: 0-待处理, 1-已处理, 2-已忽略
     */
    private Integer status;

    /**
     * 处理结果
     */
    @Size(max = 500, message = "处理结果长度不能超过500个字符")
    private String handleResult;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private LocalDateTime reportTime;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}