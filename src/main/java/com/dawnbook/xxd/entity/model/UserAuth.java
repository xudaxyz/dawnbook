package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户认证实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserAuth extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    private Long userId;

    /**
     * 认证类型
     */
    private String authType;
    
    /**
     * 认证标识(用户名、邮箱、手机号、第三方ID等)
     */
    @NotBlank(message = "认证标识不能为空")
    @Size(max = 100, message = "认证标识长度不能超过100个字符")
    private String authKey;
    
    /**
     * 认证凭证(密码、第三方令牌等)
     */
    @NotBlank(message = "认证凭证不能为空")
    @Size(max = 200, message = "认证凭证长度不能超过200个字符")
    private String authCredential;
    
}
