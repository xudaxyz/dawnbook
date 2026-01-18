package com.dawnbook.xxd.util;

import com.dawnbook.xxd.common.PageRequest;
import com.dawnbook.xxd.common.PageResult;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import java.util.List;

/**
 * 分页工具类
 * 提供与PageHelper的集成,简化分页操作
 */
public class PageUtil {

    /**
     * 启用PageHelper分页
     *
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param sortBy    排序字段
     * @param sortOrder 排序方式
     */
    public static void startPage(Integer pageNum, Integer pageSize, String sortBy, String sortOrder) {
        // 默认值处理和参数校验
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;

        // 确保页码和每页条数在合理范围内
        pageNum = Math.max(1, pageNum);
        pageSize = Math.max(1, Math.min(100, pageSize)); // 每页条数限制在1-100之间

        // 构建排序字符串
        String orderBy = buildOrderBy(sortBy, sortOrder);

        // 启用PageHelper分页
        PageHelper.startPage(pageNum, pageSize, orderBy);
    }

    /**
     * 启用PageHelper分页 (使用PageRequestDTO) 
     *
     * @param pageRequestDTO 分页请求DTO
     */
    public static void startPage(PageRequest pageRequestDTO) {
        if (pageRequestDTO == null) {
            startPage(1, 10, null, null);
            return;
        }

        startPage(
                pageRequestDTO.getPageNum(),
                pageRequestDTO.getPageSize(),
                pageRequestDTO.getSortBy(),
                pageRequestDTO.getSortOrder()
        );
    }

    /**
     * 构建排序字符串
     *
     * @param sortBy    排序字段
     * @param sortOrder 排序方式
     * @return 排序字符串, 如 "create_time DESC"
     */
    private static String buildOrderBy(String sortBy, String sortOrder) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return "";
        }

        // 排序方式默认ASC
        String order = "ASC";
        if (("DESC".equalsIgnoreCase(sortOrder) || "desc".equalsIgnoreCase(sortOrder))) {
            order = "DESC";
        }

        return sortBy + " " + order;
    }

    /**
     * 从PageHelper的Page对象构建PageResult
     *
     * @param page PageHelper的Page对象
     * @param <T>  数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> buildPageResult(Page<T> page) {
        if (page == null) {
            return buildPageResult(null, 0L, 1, 10);
        }

        return PageResult.build(
                page.getResult(),
                page.getTotal(),
                page.getPageNum(),
                page.getPageSize()
        );
    }

    /**
     * 从List和total构建PageResult (不使用PageHelper时) 
     *
     * @param records  数据列表
     * @param total    总记录数
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param <T>      数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> buildPageResult(List<T> records, Long total, Integer pageNum, Integer pageSize) {
        return PageResult.build(records, total, pageNum, pageSize);
    }

    /**
     * 从List构建PageResult (自动从List中获取total) 
     * 注意：此方法仅适用于PageHelper返回的List (实际类型为Page) 
     *
     * @param list PageHelper返回的List
     * @param <T>  数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> buildPageResult(List<T> list) {
        if (list instanceof Page<T> page) {
            return buildPageResult(page);
        }

        // 非PageHelper返回的List, 使用列表大小作为total
        return buildPageResult(list, (long) list.size(), 1, list.size());
    }

    /**
     * 计算分页偏移量
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 偏移量
     */
    public static int calculateOffset(Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;

        return (pageNum - 1) * pageSize;
    }

    /**
     * 计算分页偏移量 (使用PageRequestDTO) 
     *
     * @param pageRequestDTO 分页请求DTO
     * @return 偏移量
     */
    public static int calculateOffset(PageRequest pageRequestDTO) {
        if (pageRequestDTO == null) {
            return calculateOffset(1, 10);
        }

        return calculateOffset(
                pageRequestDTO.getPageNum(),
                pageRequestDTO.getPageSize()
        );
    }

    /**
     * 计算总页数
     *
     * @param total    总记录数
     * @param pageSize 每页条数
     * @return 总页数
     */
    public static int calculatePages(Long total, Integer pageSize) {
        if (total == null || total <= 0) {
            return 0;
        }

        pageSize = pageSize == null || pageSize <= 0 ? 10 : pageSize;

        return (int) Math.ceil((double) total / pageSize);
    }

    /**
     * 验证页码是否有效
     *
     * @param pageNum 当前页码
     * @param pages   总页数
     * @return 有效的页码
     */
    public static int validatePageNum(Integer pageNum, Integer pages) {
        if (pageNum == null) {
            return 1;
        }

        // 确保页码不小于1
        pageNum = Math.max(1, pageNum);

        // 确保页码不大于总页数
        if (pages != null && pages > 0) {
            pageNum = Math.min(pages, pageNum);
        }

        return pageNum;
    }
}
