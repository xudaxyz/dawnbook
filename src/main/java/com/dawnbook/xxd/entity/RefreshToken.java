package com.dawnbook.xxd.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 刷新令牌实体类
 */
@Data
public class RefreshToken implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 刷新令牌字符串
     */
    private String refreshToken;
    
    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;
    
    /**
     * 创建时的IP地址
     */
    private String createdByIp;
    
    /**
     * 是否被撤销
     */
    private Boolean revoked;
    
    /**
     * 撤销时间
     */
    private LocalDateTime revokedAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}