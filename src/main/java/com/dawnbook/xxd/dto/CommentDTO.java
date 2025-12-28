package com.dawnbook.xxd.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 评论请求体
 */
@Data
public class CommentDTO {
    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容长度不能超过1000个字符")
    private String content;
    
    /**
     * 父评论ID(用于回复功能, 顶级评论为null)
     */
    private Long parentCommentId;
}