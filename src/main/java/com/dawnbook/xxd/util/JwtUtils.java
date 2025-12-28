package com.dawnbook.xxd.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT工具类, 用于生成、解析和验证token
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtils {

    private final JwtEncoder jwtEncoder;

    /**
     * Access Token过期时间(秒)
     * 获取AccessToken过期时间(秒)
     */
    @Getter
    @Value("${jwt.expiration:3600}")
    private long accessTokenExpirationTime;

    /**
     * Refresh Token过期时间(秒)
     * 获取RefreshToken过期时间(秒)
     */
    @Getter
    @Value("${jwt.refresh-expiration:604800}")
    private long refreshTokenExpirationTime;

    /**
     * 生成AccessToken
     */
    public String generateAccessToken(Authentication authentication) {

        String scope = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));

        return generateAccessToken(authentication.getName(), scope);
    }

    /**
     * 生成RefreshToken
     */
    public String generateRefreshToken(Authentication authentication) {
        return generateRefreshToken(authentication.getName());
    }

    /**
     * 生成AccessToken
     */
    public String generateAccessToken(UserDetails userDetails) {

        String scope = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));

        return generateAccessToken(userDetails.getUsername(), scope);
    }

    /**
     * 生成RefreshToken
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return generateRefreshToken(userDetails.getUsername());
    }

    private String generateAccessToken(String name, String scope) {
        log.info("Generating AccessToken for user: {}", name);

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://localhost:8080")
                .subject(name)
                .audience(List.of("dawnbook-frontend"))
                .issuedAt(now)
                .expiresAt(now.plus(accessTokenExpirationTime, ChronoUnit.SECONDS))
                .claim("roles", scope)
                .claim("token_type", "access")
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        log.info("AccessToken generated successfully for user: {}", name);
        return token;
    }


    private String generateRefreshToken(String name) {
        log.info("Generating RefreshToken for user: {}", name);

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://localhost:8080")
                .subject(name)
                .audience(List.of("dawnbook-frontend"))
                .issuedAt(now)
                .expiresAt(now.plus(refreshTokenExpirationTime, ChronoUnit.SECONDS))
                .claim("token_type", "refresh")
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        log.info("RefreshToken generated successfully for user: {}", token);
        return token;
    }

}
