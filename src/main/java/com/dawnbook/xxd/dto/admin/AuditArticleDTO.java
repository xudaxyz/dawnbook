package com.dawnbook.xxd.dto.admin;

import lombok.Data;

/**
 * 审核文章请求DTO
 */
@Data
public class AuditArticleDTO {
    /**
     * 审核状态：1-通过, 3-拒绝
     */
    private Integer status;

    /**
     * 拒绝原因, 仅在拒绝时需要
     */
    private String reason;
}
