package com.dawnbook.xxd.util;

import com.dawnbook.xxd.config.CaptchaProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

/**
 * 验证码工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CaptchaUtil {

    private final CaptchaProperties captchaProperties;
    private final Random random = new Random();

    /**
     * 生成验证码文本
     * @return 验证码文本
     */
    public String generateCaptcha() {
        StringBuilder captchaText = new StringBuilder();
        String chars = captchaProperties.getChars();
        int length = captchaProperties.getLength();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(chars.length());
            captchaText.append(chars.charAt(index));
        }

        return captchaText.toString();
    }

    /**
     * 生成验证码图片
     * @param captchaText 验证码文本
     * @return Base64编码的图片
     */
    public String generateCaptchaImage(String captchaText) {
        int width = captchaProperties.getWidth();
        int height = captchaProperties.getHeight();

        // 创建图像
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // 设置渲染提示, 使图像更清晰
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // 填充背景色
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // 添加干扰线
        g2d.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < captchaProperties.getInterferenceLines(); i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g2d.drawLine(x1, y1, x2, y2);
        }

        // 添加干扰点
        for (int i = 0; i < captchaProperties.getInterferenceDots(); i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            g2d.setColor(random.nextBoolean() ? Color.BLACK : Color.WHITE);
            g2d.fillOval(x, y, 1, 1);
        }

        // 绘制验证码文本
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 25));

        // 计算文本位置, 使其居中
        FontMetrics fontMetrics = g2d.getFontMetrics();
        int textWidth = fontMetrics.stringWidth(captchaText);
        int textHeight = fontMetrics.getHeight();
        int x = (width - textWidth) / 2;
        int y = (height - textHeight) / 2 + fontMetrics.getAscent();

        // 每个字符使用不同的颜色和轻微的旋转
        char[] chars = captchaText.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            // 随机颜色
            g2d.setColor(new Color(random.nextInt(150), random.nextInt(150), random.nextInt(150)));

            // 轻微旋转
            double angle = (random.nextDouble() - 0.5) * 0.4;
            g2d.rotate(angle, x + i * ((double) textWidth / chars.length), y);

            // 绘制字符
            int x1 = x + i * (textWidth / chars.length);
            g2d.drawString(String.valueOf(chars[i]), x1, y);

            // 恢复旋转
            g2d.rotate(-angle, x + i * ((double) textWidth / chars.length), y);
        }

        // 释放资源
        g2d.dispose();

        // 将图片转换为Base64编码
        return imageToBase64(image);
    }

    /**
     * 将图片转换为Base64编码
     * @param image 图片
     * @return Base64编码字符串
     */
    private String imageToBase64(BufferedImage image) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            log.error("生成验证码图片失败", e);
            throw new RuntimeException("生成验证码图片失败", e);
        }
    }
}
