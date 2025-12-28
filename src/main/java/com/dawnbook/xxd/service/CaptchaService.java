package com.dawnbook.xxd.service;

import com.dawnbook.xxd.dto.CaptchaDTO;

/**
 * 验证码服务接口
 */
public interface CaptchaService {
    /**
     * 生成验证码
     * @return 验证码数据传输对象
     */
    CaptchaDTO generateCaptcha();

    /**
     * 验证验证码是否正确
     * @param captchaId 验证码ID
     * @param captchaCode 用户输入的验证码
     * @return 验证结果
     */
    boolean validateCaptcha(String captchaId, String captchaCode);
}
