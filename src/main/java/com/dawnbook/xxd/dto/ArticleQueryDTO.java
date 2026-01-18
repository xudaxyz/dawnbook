package com.dawnbook.xxd.dto;

import com.dawnbook.xxd.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 文章查询请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleQueryDTO extends PageRequest {
    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 文章类型(热门文章、推荐文章、最新文章等)
     */
    private String articleType;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 标签ID
     */
    private Long tagId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 是否置顶
     */
    private Boolean top;

    /**
     * 查询天数
     */
    private Integer days;

    /**
     * 是否查询回收站
     */
    private Boolean isRecycled;

    /**
     * 文章状态列表 (支持多状态查询) 
     */
    private List<Integer> statusList;
}
