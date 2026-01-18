package com.dawnbook.xxd.vo;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.entity.model.Notification;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通知结果VO, 包含分页信息和未读通知数量
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NotificationResultVO extends PageResult<Notification> {
    /**
     * 未读通知数量
     */
    private Long unreadCount;

    /**
     * 带参构造器
     *
     * @param total             总记录数
     * @param pageNum           当前页码
     * @param pageSize          每页条数
     * @param pages             总页数
     * @param record            数据列表
     * @param isFirstPage       是否为首页
     * @param isLastPage        是否为末页
     * @param prePage           前一页页码
     * @param nextPage          后一页页码
     * @param navigatePages     导航页码列表
     * @param navigateFirstPage 导航起始页码
     * @param navigateLastPage  导航结束页码
     * @param unreadCount       未读通知数量
     */
    public NotificationResultVO(Long total, Integer pageNum, Integer pageSize, Integer pages, List<Notification> record, Boolean isFirstPage, Boolean isLastPage, Integer prePage, Integer nextPage, List<Integer> navigatePages, Integer navigateFirstPage, Integer navigateLastPage, Long unreadCount) {
        super(total, pageNum, pageSize, pages, record, isFirstPage, isLastPage, prePage, nextPage, navigatePages, navigateFirstPage, navigateLastPage);
        this.unreadCount = unreadCount;
    }

    /**
     * 构建通知结果VO
     *
     * @param record      通知列表
     * @param total       总通知数量
     * @param unreadCount 未读通知数量
     * @param pageNum     当前页码
     * @param pageSize    每页大小
     * @return 通知结果VO
     */
    public static NotificationResultVO build(List<Notification> record, Long total, Long unreadCount, Integer pageNum, Integer pageSize) {
        // 调用父类的build方法构建分页信息
        PageResult<Notification> pageResult = PageResult.build(record, total, pageNum, pageSize);

        // 创建并返回NotificationResultVO对象
        return new NotificationResultVO(
                pageResult.getTotal(),
                pageResult.getPageNum(),
                pageResult.getPageSize(),
                pageResult.getPages(),
                pageResult.getRecord(),
                pageResult.getIsFirstPage(),
                pageResult.getIsLastPage(),
                pageResult.getPrePage(),
                pageResult.getNextPage(),
                pageResult.getNavigatePages(),
                pageResult.getNavigateFirstPage(),
                pageResult.getNavigateLastPage(),
                unreadCount
        );
    }
}