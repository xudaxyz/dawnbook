package com.dawnbook.xxd.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT配置类
 * 用于读取application.yml中的JWT配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    private Rsa rsa = new Rsa();

    @Data
    public static class Rsa {
        /**
         * 直接配置Base64编码的私钥
         */
        private String privateKey;

        /**
         * 直接配置Base64编码的公钥
         */
        private String publicKey;

        /**
         * 私钥文件路径
         */
        private String privateKeyFile;

        /**
         * 公钥文件路径
         */
        private String publicKeyFile;
    }
}
