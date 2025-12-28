package com.dawnbook.xxd.dto.admin;

import lombok.Data;

/**
 * 管理员修改用户信息DTO
 */
@Data
public class UserModifyDTO {

    /**
     * 用户状态
     */
    private Integer status;

    /**
     * 用户角色
     */
    private Integer role;
}
