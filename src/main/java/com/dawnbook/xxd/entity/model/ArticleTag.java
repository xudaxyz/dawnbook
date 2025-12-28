package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文章标签关联实体类
 * 用于处理文章和标签的多对多关系
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleTag extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 文章ID
     */
    @NotNull(message = "文章ID不能为空")
    @Min(value = 1, message = "文章ID必须大于0")
    private Long articleId;

    /**
     * 标签ID
     */
    @NotNull(message = "标签ID不能为空")
    @Min(value = 1, message = "标签ID必须大于0")
    private Long tagId;

}