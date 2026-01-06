package com.dawnbook.xxd.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.filter.CorsFilter;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.UUID;

/**
 * Spring Security配置类
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CorsFilter corsFilter;
    private final JwtConfig jwtConfig;

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) {
        try {
            return authenticationConfiguration.getAuthenticationManager();
        } catch (Exception e) {
            log.error("认证管理器初始化失败", e);
            throw e;
        }
    }

    /**
     * 安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                // 启用CORS
                .addFilterBefore(corsFilter, UsernamePasswordAuthenticationFilter.class)
                // 关闭CSRF
                .csrf(AbstractHttpConfigurer::disable)
                // 不通过Session获取SecurityContext
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 配置资源服务器
                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                        )
                )
                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 允许所有用户访问的接口
                        .requestMatchers("/auth/**", "/admin/auth/**").permitAll()
                        // 允许所有用户访问的静态资源
                        .requestMatchers("/static/**", "/public/**").permitAll()
                        // 允许所有用户访问的首页相关接口
                        .requestMatchers("/index/**").permitAll()
                        // 允许所有用户访问的文章列表接口
                        .requestMatchers("/article/**").permitAll()
                        // 允许所有用户访问的分类和标签接口
                        .requestMatchers("/category/**").permitAll()
                        .requestMatchers("/tag/**").permitAll()
                        // 允许所有用户访问的评论接口
                        .requestMatchers("/comment/**").permitAll()
                        // 允许所有用户访问的Swagger相关接口(不包含/api前缀)
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/swagger-ui/index.html",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/configuration/**",
                                "/webjars/**",
                                "/swagger-ui/favicon.ico",
                                "/api/swagger-ui.html",
                                "/api/swagger-ui/**",
                                "/api/swagger-ui/index.html",
                                "/api/v3/api-docs/**",
                                "/api/swagger-resources/**",
                                "/api/configuration/**",
                                "/api/webjars/**",
                                "/api/swagger-ui/favicon.ico"
                        ).permitAll()
                        // 其他所有请求都需要认证
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    /**
     * JWT认证转换器
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }

    /**
     * 从PEM文件或配置中获取RSA密钥对
     */
    @Bean
    public KeyPair keyPair() {
        try {
            // 优先从文件中读取密钥
            if (jwtConfig.getRsa().getPrivateKeyFile() != null && jwtConfig.getRsa().getPublicKeyFile() != null) {
                return getKeyPairFromFile(
                        jwtConfig.getRsa().getPrivateKeyFile(),
                        jwtConfig.getRsa().getPublicKeyFile()
                );
            }

            // 从配置文件中获取Base64编码的公钥和私钥
            String publicKeyBase64 = jwtConfig.getRsa().getPublicKey();
            String privateKeyBase64 = jwtConfig.getRsa().getPrivateKey();

            // 解码Base64编码的公钥
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBase64);
            X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(publicKeySpec);

            // 解码Base64编码的私钥
            byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyBase64);
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(privateKeySpec);

            // 创建并返回KeyPair对象
            return new KeyPair(publicKey, privateKey);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load RSA key pair from configuration", e);
        }
    }

    /**
     * 从PEM文件中读取RSA密钥对
     *
     * @param privateKeyFile 私钥文件路径
     * @param publicKeyFile  公钥文件路径
     * @return RSA密钥对
     * @throws Exception 读取或解析密钥异常
     */
    private KeyPair getKeyPairFromFile(String privateKeyFile, String publicKeyFile) throws Exception {
        // 读取私钥文件
        String privateKeyPem = readPemFile(privateKeyFile);
        // 读取公钥文件
        String publicKeyPem = readPemFile(publicKeyFile);

        // 解析PEM格式的私钥
        RSAPrivateKey privateKey = parsePrivateKey(privateKeyPem);
        // 解析PEM格式的公钥
        RSAPublicKey publicKey = parsePublicKey(publicKeyPem);

        // 创建并返回KeyPair对象
        return new KeyPair(publicKey, privateKey);
    }

    /**
     * 读取PEM格式的密钥文件
     *
     * @param filePath 文件路径
     * @return PEM格式的密钥字符串
     * @throws IOException 文件读取异常
     */
    private String readPemFile(String filePath) throws IOException {
        // 支持classpath:前缀
        if (filePath.startsWith("classpath:")) {
            String resourcePath = filePath.substring("classpath:".length());
            Resource resource = new ClassPathResource(resourcePath);
            byte[] bytes = FileCopyUtils.copyToByteArray(resource.getInputStream());
            return new String(bytes, StandardCharsets.UTF_8);
        } else {
            // 直接从文件系统读取
            java.io.File file = new java.io.File(filePath);
            byte[] bytes = FileCopyUtils.copyToByteArray(new java.io.FileInputStream(file));
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    /**
     * 解析PEM格式的私钥
     *
     * @param privateKeyPem PEM格式的私钥字符串
     * @return RSAPrivateKey对象
     * @throws Exception 解析异常
     */
    private RSAPrivateKey parsePrivateKey(String privateKeyPem) throws Exception {
        // 去除PEM格式的首尾标记
        String privateKeyBase64 = privateKeyPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        // 解码Base64编码的私钥
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyBase64);
        PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) keyFactory.generatePrivate(privateKeySpec);
    }

    /**
     * 解析PEM格式的公钥
     *
     * @param publicKeyPem PEM格式的公钥字符串
     * @return RSAPublicKey对象
     * @throws Exception 解析异常
     */
    private RSAPublicKey parsePublicKey(String publicKeyPem) throws Exception {
        // 去除PEM格式的首尾标记
        String publicKeyBase64 = publicKeyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        // 解码Base64编码的公钥
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBase64);
        X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) keyFactory.generatePublic(publicKeySpec);
    }

    /**
     * JWT解码器
     */
    @Bean
    public JwtDecoder jwtDecoder(KeyPair keyPair) {
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    /**
     * JWT编码器
     */
    @Bean
    public JwtEncoder jwtEncoder(KeyPair keyPair) {
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        JWK jwk = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(UUID.randomUUID().toString())
                .build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }
}