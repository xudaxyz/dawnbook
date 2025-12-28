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
 * 文章标签实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Tag extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签名称
     */
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 30, message = "标签名称长度不能超过30个字符")
    private String name;

    /**
     * 标签颜色
     */
    @Size(max = 10, message = "标签颜色长度不能超过10个字符")
    private String color;

    /**
     * 使用次数
     */
    @Min(value = 0, message = "使用次数不能为负数")
    private Long useCount;

    /**
     * 标签描述
     */
    @Size(max = 100, message = "标签描述长度不能超过100个字符")
    private String description;

    /**
     * 创建者ID
     */
    private Long createUserId;

    /**
     * 标签状态
     */
    private Integer status;

    /**
     * 排序值
     */
    @Min(value = 0, message = "排序值不能为负数")
    private Integer sort;

}