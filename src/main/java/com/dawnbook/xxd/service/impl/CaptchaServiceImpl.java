package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.config.CaptchaProperties;
import com.dawnbook.xxd.dto.CaptchaDTO;
import com.dawnbook.xxd.service.CaptchaService;
import com.dawnbook.xxd.util.CaptchaUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {

    private final StringRedisTemplate redisTemplate;
    private final CaptchaUtil captchaUtil;
    private final CaptchaProperties captchaProperties;

    @Override
    public CaptchaDTO generateCaptcha() {
        // 生成验证码ID
        String captchaId = UUID.randomUUID().toString();

        // 生成验证码文本
        String captchaText = captchaUtil.generateCaptcha();

        // 将验证码文本存入Redis, 设置过期时间
        redisTemplate.opsForValue().set(
            "captcha:" + captchaId, 
            captchaText,
            captchaProperties.getExpirationMinutes(), 
            TimeUnit.MINUTES
        );

        // 生成验证码图片
        String captchaImageBase64 = captchaUtil.generateCaptchaImage(captchaText);

        // 构建返回结果
        CaptchaDTO captchaDto = new CaptchaDTO();
        captchaDto.setCaptchaId(captchaId);
        captchaDto.setCaptchaImage("data:image/png;base64," + captchaImageBase64);

        log.info("Generated captcha with ID: {}", captchaId);
        log.info("Generated captchaText: {}", captchaText);
        return captchaDto;
    }

    @Override
    public boolean validateCaptcha(String captchaId, String captchaCode) {
        if (captchaId == null || captchaCode == null) {
            return false;
        }

        // 从Redis获取验证码
        String storedCaptcha = redisTemplate.opsForValue().get("captcha:" + captchaId);

        if (storedCaptcha == null) {
            log.debug("Captcha not found or expired for ID: {}", captchaId);
            return false; // 验证码已过期或不存在
        }

        // 验证成功后删除验证码
        redisTemplate.delete("captcha:" + captchaId);

        // 验证码不区分大小写
        boolean isValid = storedCaptcha.equalsIgnoreCase(captchaCode);
        log.debug("Captcha validation for ID {}: {}", captchaId, isValid ? "success" : "failed");
        return isValid;
    }
}
