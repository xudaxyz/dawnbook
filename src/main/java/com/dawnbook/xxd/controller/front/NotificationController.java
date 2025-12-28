package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.Notification;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.NotificationService;
import com.dawnbook.xxd.vo.NotificationResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台通知Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取当前用户通知列表
     *
     * @param page        页码, 默认1
     * @param pageSize    每页数量, 默认10
     * @param currentUser 当前登录用户
     * @return 通知列表
     */
    @GetMapping
    @RequireAuth
    public Result<NotificationResultVO> getMyNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @CurrentUser User currentUser) {
        // 获取用户通知列表
        List<Notification> notifications = notificationService.getUserNotifications(currentUser.getId(), page, pageSize);
        // 获取用户未读通知数量
        long unreadCount = notificationService.getUnreadCount(currentUser.getId());
        // 获取用户通知总数
        long totalCount = notificationService.getTotalCount(currentUser.getId());

        // 构建返回结果
        NotificationResultVO result = NotificationResultVO.build(notifications, totalCount, unreadCount, page, pageSize);

        return Result.success(result);
    }

    /**
     * 获取当前用户未读通知数量
     *
     * @param currentUser 当前登录用户
     * @return 未读通知数量
     */
    @GetMapping("/unreadCount")
    @RequireAuth
    public Result<Long> getUnreadCount(@CurrentUser User currentUser) {
        long unreadCount = notificationService.getUnreadCount(currentUser.getId());
        return Result.success(unreadCount);
    }

    /**
     * 标记通知为已读
     *
     * @param id 通知ID
     * @return 操作结果
     */
    @PutMapping("/{id}/read")
    @RequireAuth
    public Result<?> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success(ResponseCode.NOTIFICATION_MARK_READ_SUCCESS);
    }

    /**
     * 将所有通知标记为已读
     *
     * @param currentUser 当前登录用户
     * @return 操作结果
     */
    @PutMapping("/read-all")
    @RequireAuth
    public Result<?> markAllAsRead(@CurrentUser User currentUser) {
        notificationService.markAllAsRead(currentUser.getId());
        return Result.success(ResponseCode.NOTIFICATION_MARK_READ_SUCCESS);
    }

    /**
     * 删除通知
     *
     * @param id 通知ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequireAuth
    public Result<?> deleteById(@PathVariable Long id) {
        notificationService.deleteById(id);
        return Result.success(ResponseCode.NOTIFICATION_DELETE_SUCCESS);
    }

    /**
     * 批量删除通知
     *
     * @param ids 通知ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    @RequireAuth
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        notificationService.batchDelete(ids);
        return Result.success(ResponseCode.NOTIFICATION_DELETE_SUCCESS);
    }
}