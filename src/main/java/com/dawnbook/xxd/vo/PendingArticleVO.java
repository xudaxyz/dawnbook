package com.dawnbook.xxd.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PendingArticleVO {
    /**
     * 文章ID
     */
    private Long id;
    /**
     * 文章标题
     */
    private String title;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 文章状态
     */
    private Integer status;
    /**
     * 文章摘要
     */
    private String summary;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户名
     */
    private String username;
    /**
     * 用户昵称
     */
    private String nickname;
}
