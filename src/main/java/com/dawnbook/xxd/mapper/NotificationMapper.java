package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知Mapper
 */
@Mapper
public interface NotificationMapper {

    /**
     * 添加通知
     *
     * @param notification 通知实体
     * @return 影响行数
     */
    int insert(Notification notification);

    /**
     * 更新通知状态(标记已读)
     *
     * @param id 通知ID
     */
    void markAsRead(@Param("id") Long id);

    /**
     * 将用户所有通知标记为已读
     *
     * @param receiverId 接收用户ID
     */
    void markAllAsRead(@Param("receiverId") Long receiverId);

    /**
     * 删除通知
     *
     * @param id 通知ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 批量删除通知
     *
     * @param ids 通知ID列表
     */
    void batchDelete(@Param("ids") List<Long> ids);

    /**
     * 获取用户通知列表
     *
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit  每页数量
     * @return 通知列表
     */
    List<Notification> selectByUserId(@Param("receiverId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取用户未读通知数量
     *
     * @param receiverId 用户ID
     * @return 未读通知数量
     */
    long countUnreadByReceiverId(@Param("receiverId") Long receiverId);

    /**
     * 获取用户通知总数
     *
     * @param receiverId 用户ID
     * @return 通知总数
     */
    long countByReceiverId(@Param("receiverId") Long receiverId);
}
