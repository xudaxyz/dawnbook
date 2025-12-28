package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 评论实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Comment extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 文章ID
     */
    @NotNull(message = "文章ID不能为空")
    @Min(value = 1, message = "文章ID必须大于0")
    private Long articleId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    private Long userId;

    /**
     * 父评论ID(用于回复功能, 顶级评论为0)
     */
    @Min(value = 0, message = "父评论ID不能为负数")
    private Long parentId;

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容长度不能超过1000个字符")
    private String content;

    /**
     * 点赞数
     */
    @Min(value = 0, message = "点赞数不能为负数")
    private Long likeCount;

    /**
     * 评论楼层
     */
    private Integer floor;

    /**
     * 当前用户是否点赞
     */
    private Boolean isLiked;

    /**
     * 评论状态
     */
    private Integer status;

}