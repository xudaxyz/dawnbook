package com.dawnbook.xxd.util;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

/**
 * RSA密钥对生成器
 * 用于生成固定的RSA密钥对, 用于JWT签名和验证
 */
public class RsaKeyGenerator {

    public static void main(String[] args) throws Exception {
        // 生成RSA密钥对
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        // 获取公钥和私钥
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        // 将公钥和私钥编码为Base64格式
        String publicKeyBase64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        String privateKeyBase64 = Base64.getEncoder().encodeToString(privateKey.getEncoded());

        // 输出密钥对
        System.out.println("-----BEGIN RSA PRIVATE KEY-----\n" + privateKeyBase64 + "\n-----END RSA PRIVATE KEY-----");
        System.out.println("\n-----BEGIN RSA PUBLIC KEY-----\n" + publicKeyBase64 + "\n-----END RSA PUBLIC KEY-----");

        // 输出用于配置文件的格式
        System.out.println("\n# 配置文件格式");
        System.out.println("jwt:");
        System.out.println("  rsa:");
        System.out.println("    private-key: " + privateKeyBase64);
        System.out.println("    public-key: " + publicKeyBase64);
    }
}
