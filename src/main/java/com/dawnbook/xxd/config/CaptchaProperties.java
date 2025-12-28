package com.dawnbook.xxd.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 验证码配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "captcha")
public class CaptchaProperties {

    /**
     * 验证码长度
     */
    private int length;

    /**
     * 验证码字符集
     */
    private String chars;

    /**
     * 验证码过期时间(分钟)
     */
    private int expirationMinutes;

    /**
     * 验证码图片宽度
     */
    private int width;

    /**
     * 验证码图片高度
     */
    private int height;

    /**
     * 验证码干扰线
     */
    private int interferenceLines;

    /**
     * 验证码干扰点
     */
    private int interferenceDots;

}
