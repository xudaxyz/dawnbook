package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文章分类实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Category extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;
    
    /**
     * 分类描述
     */
    @Size(max = 200, message = "分类描述长度不能超过200个字符")
    private String description;

    /**
     * 分类状态
     */
    private Integer status;
    
    /**
     * 父分类ID
     */
    private Long parentId;
    
    /**
     * 文章数量
     */
    private Long articleCount;
    
    /**
     * 排序值
     */
    @Min(value = 0, message = "排序值不能为负数")
    private Integer sort;
    
}