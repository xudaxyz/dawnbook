package com.dawnbook.xxd.common;

import lombok.Data;

/**
 * 通用分页请求
 */
@Data
public class PageRequest {
    /**
     * 当前页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页条数
     */
    private Integer pageSize = 10;
    
    /**
     * 排序字段
     */
    private String sortBy;
    
    /**
     * 排序方式: ASC 或 DESC
     */
    private String sortOrder;
    
    /**
     * 获取分页偏移量
     * @return 偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}