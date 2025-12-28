package com.dawnbook.xxd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 验证码请求体
 */
@Data
public class CaptchaDTO {
    /**
     * 验证码ID
     */
    @NotBlank(message = "验证码ID不能为空")
    private String captchaId;

    /**
     * 验证码图片(Base64编码)
     */
    @NotBlank(message = "验证码图片不能为空")
    private String captchaImage;
}