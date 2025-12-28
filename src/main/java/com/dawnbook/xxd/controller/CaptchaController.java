package com.dawnbook.xxd.controller;

import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.dto.CaptchaDTO;
import com.dawnbook.xxd.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 验证码控制器
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class CaptchaController {

    private final CaptchaService captchaService;

    /**
     * 生成验证码
     *
     * @return 验证码信息
     */
    @Operation(summary = "获取验证码")
    @GetMapping("/captcha")
    public Result<CaptchaDTO> getCaptcha() {
        CaptchaDTO captchaDto = captchaService.generateCaptcha();
        return Result.success(captchaDto);
    }

    /**
     * 验证验证码
     *
     * @param captchaId   验证码ID
     * @param captchaCode 用户输入的验证码
     * @return 验证结果
     */
    @Operation(summary = "验证验证码")
    @GetMapping("/captcha/validate")
    public Result<Boolean> validateCaptcha(
            @RequestParam String captchaId,
            @RequestParam String captchaCode) {
        log.info("验证验证码, 验证码ID：{}", captchaId);
        boolean isValid = captchaService.validateCaptcha(captchaId, captchaCode);
        log.debug("验证码验证结果：{}", isValid);
        return Result.success(isValid);
    }
}
