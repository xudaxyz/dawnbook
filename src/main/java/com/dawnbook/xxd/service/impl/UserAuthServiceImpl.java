package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.UserAuthConstant;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.RegisterDTO;
import com.dawnbook.xxd.dto.ResetPasswordDTO;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.entity.model.UserAuth;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.UserAuthMapper;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.security.UserDetailsImpl;
import com.dawnbook.xxd.service.UserAuthService;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.util.IPUtil;
import com.dawnbook.xxd.util.NicknameUtil;
import com.dawnbook.xxd.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户认证Service实现类
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserAuthServiceImpl implements UserAuthService {

    private final UserAuthMapper userAuthMapper;

    private final RedisUtil redisUtil;

    private final PasswordEncoder passwordEncoder;

    private final UserMapper userMapper;

    private final UserService userService;

    private final JwtDecoder jwtDecoder;

    public static final String USER_AUTH_TYPE_KEY = "userAuth:typeAndKey:";


    @Override
    public UserAuth getUserAuthByTypeAndKey(String authType, String authKey) {
        if (!StringUtils.hasText(authType) || !StringUtils.hasText(authKey)) {
            return null;
        }

        // 先从缓存获取
        String key = USER_AUTH_TYPE_KEY + authType + ":" + authKey;
        UserAuth userAuth = redisUtil.get(key, UserAuth.class);
        if (userAuth != null) {
            return userAuth;
        }

        // 缓存未命中, 从数据库查询
        userAuth = userAuthMapper.selectByAuthTypeAndKey(authType, authKey);

        // 查询结果不为空则存入缓存, 设置过期时间为1小时
        if (userAuth != null) {
            redisUtil.set(key, userAuth, 1, TimeUnit.DAYS);
        }

        return userAuth;
    }

    @Override
    @Transactional
    public boolean createUser(RegisterDTO registerDto) {
        if (registerDto == null) {
            return false;
        }
        String username = registerDto.getUsername();
        // 创建User对象
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(registerDto.getEmail());
        // 设置默认值
        newUser.setStatus(DawnConstant.ENABLED);
        newUser.setGender(DawnConstant.GENDER_UNKNOWN);
        newUser.setRole(UserRoleConstant.USER); // 默认角色
        newUser.setFansCount(0L); // 粉丝数
        newUser.setArticleCount(0L); // 文章数
        newUser.setFollowCount(0L); // 关注数
        newUser.setCollectCount(0L); // 收藏数
        newUser.setDraftCount(0L); // 文章草稿数
        newUser.setDeleted(1); // 用户是否已删除
        newUser.setAvatar(DawnConstant.DEFAULT_AVATAR_URL); // 用户默认头像地址
        LocalDateTime now = LocalDateTime.now();
        newUser.setCreateTime(now);
        newUser.setUpdateTime(now);
        newUser.setRegisterTime(now);
        // 设置用户注册ip
        newUser.setRegisterIp(IPUtil.getClientIp());
        String password = registerDto.getPassword();
        log.info("password: {}", password);
        // 对密码进行BCrypt加密
        String encodePassword = passwordEncoder.encode(password);
        log.info("encode password: {}", encodePassword);
        newUser.setPassword(encodePassword);
        
        // 生成随机昵称
        String randomNickname = NicknameUtil.generateNickname();
        log.info("Generated random nickname: {}", randomNickname);
        newUser.setNickname(randomNickname);

        // 创建UserAuth对象
        UserAuth newUserAuth = new UserAuth();
        // 设置创建时间和更新时间
        newUserAuth.setCreateTime(now);
        newUserAuth.setUpdateTime(now);
        newUserAuth.setDeleted(DawnConstant.NOT_DELETED);

        // 根据注册类型进行不同处理
        String authType = registerDto.getAuthType();
        // 用户名注册
        if (UserAuthConstant.USERNAME.equals(authType)) {
            newUserAuth.setAuthType(authType);
            newUserAuth.setAuthKey(registerDto.getUsername());
            // 检查用户名是否已存在
            User existingUser = userService.getUserByUsername(username);
            if (existingUser != null) {
                throw new BusinessException(ResponseCode.USERNAME_EXIST);
            }

            // 检查认证信息是否已存在
            UserAuth existingAuth = getUserAuthByTypeAndKey(authType, username);
            if (existingAuth != null) {
                throw new BusinessException(ResponseCode.USERNAME_EXIST);
            }

        } else if (UserAuthConstant.EMAIL.equals(authType)) {
            newUserAuth.setAuthType(authType);
            newUserAuth.setAuthKey(registerDto.getEmail());
            // 邮箱注册
            String email = registerDto.getEmail();
            if (email == null || email.trim().isEmpty()) {
                throw new BusinessException(ResponseCode.EMAIL_EMPTY);
            }
            // 检查邮箱格式
            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                throw new BusinessException(ResponseCode.EMAIL_FORMAT_ERROR);
            }

            // 检查认证信息是否已存在
            UserAuth existingAuth = getUserAuthByTypeAndKey(authType, email);
            if (existingAuth != null) {
                throw new BusinessException(ResponseCode.EMAIL_EXIST);
            }
        } else {
            // 不支持的注册类型
            throw new BusinessException(ResponseCode.REGISTER_TYPE_NOT_SUPPORTED);
        }

        int userResult = userMapper.insert(newUser);
        if (userResult <= 0) {
            return false;
        }

        //用户注册成功后会生成userId, 然后赋值给newUserAuth
        newUserAuth.setUserId(newUser.getId());
        newUserAuth.setAuthCredential(encodePassword);
        int authResult = userAuthMapper.insert(newUserAuth);
        if (authResult <= 0) {
            // 如果创建认证信息失败, 需要回滚用户创建
            userMapper.deleteById(newUser.getId());
            return false;
        }

        // 创建成功后更新缓存
        if (newUserAuth.getId() != null) {
            // 更新单个记录缓存
            String key = "userAuth:id:" + newUserAuth.getId();
            redisUtil.set(key, newUserAuth, 1, TimeUnit.HOURS);

            // 更新用户ID对应的认证信息列表缓存
            if (newUserAuth.getUserId() != null) {
                String userKey = "userAuths:userId:" + newUserAuth.getUserId();
                redisUtil.delete(userKey);
            }

            // 更新认证类型和标识对应的缓存
            if (newUserAuth.getAuthType() != null && StringUtils.hasText(newUserAuth.getAuthKey())) {
                String typeKey = USER_AUTH_TYPE_KEY + newUserAuth.getAuthType() + ":" + newUserAuth.getAuthKey();
                redisUtil.set(typeKey, newUserAuth, 1, TimeUnit.HOURS);
            }
        }

        return true;
    }

    @Override
    public boolean updateUserAuth(UserAuth userAuth) {
        if (userAuth == null || userAuth.getId() == null) {
            return false;
        }

        // 设置更新时间
        userAuth.setUpdateTime(LocalDateTime.now());

        // 获取原始数据, 用于清除旧缓存
        UserAuth oldUserAuth = userAuthMapper.selectById(userAuth.getId());

        boolean result = userAuthMapper.update(userAuth) > 0;

        // 更新成功后清除相关缓存
        if (result) {
            // 清除ID对应的缓存
            redisUtil.delete("userAuth:id:" + userAuth.getId());

            // 清除用户ID对应的认证信息列表缓存
            if (userAuth.getUserId() != null) {
                redisUtil.delete("userAuths:userId:" + userAuth.getUserId());
            }
            if (oldUserAuth != null && oldUserAuth.getUserId() != null && !oldUserAuth.getUserId().equals(userAuth.getUserId())) {
                redisUtil.delete("userAuths:userId:" + oldUserAuth.getUserId());
            }

            // 清除认证类型和标识对应的缓存
            if (userAuth.getAuthType() != null && userAuth.getAuthKey() != null && StringUtils.hasText(userAuth.getAuthKey())) {
                redisUtil.delete("userAuth:typeAndKey:" + userAuth.getAuthType() + ":" + userAuth.getAuthKey());
            }
            if (oldUserAuth != null &&
                    oldUserAuth.getAuthType() != null && oldUserAuth.getAuthKey() != null && StringUtils.hasText(oldUserAuth.getAuthKey()) &&
                    (!userAuth.getAuthType().equals(oldUserAuth.getAuthType()) || !userAuth.getAuthKey().equals(oldUserAuth.getAuthKey()))) {
                redisUtil.delete("userAuth:typeAndKey:" + oldUserAuth.getAuthType() + ":" + oldUserAuth.getAuthKey());
            }
        }

        return result;
    }

    @Override
    public boolean deleteUserAuth(Long id) {
        if (id == null) {
            return false;
        }

        // 删除前获取认证信息, 用于清除缓存
        UserAuth userAuth = userAuthMapper.selectById(id);

        boolean result = userAuthMapper.deleteById(id) > 0;

        // 删除成功后清除相关缓存
        if (result) {
            // 清除ID对应的缓存
            redisUtil.delete("userAuth:id:" + id);

            // 清除用户ID对应的认证信息列表缓存
            if (userAuth != null && userAuth.getUserId() != null) {
                redisUtil.delete("userAuths:userId:" + userAuth.getUserId());
            }

            // 清除认证类型和标识对应的缓存
            if (userAuth != null &&
                    userAuth.getAuthType() != null && StringUtils.hasText(userAuth.getAuthKey())) {
                redisUtil.delete("userAuth:typeAndKey:" + userAuth.getAuthType() + ":" + userAuth.getAuthKey());
            }
        }

        return result;
    }

    @Override
    public boolean deleteUserAuthsByUserId(Long userId) {
        if (userId == null) {
            return false;
        }

        // 删除前获取认证信息列表, 用于清除缓存
        List<UserAuth> userAuths = userAuthMapper.selectByUserId(userId);

        boolean result = userAuthMapper.deleteByUserId(userId) > 0;

        // 删除成功后清除相关缓存
        if (result) {
            // 清除用户ID对应的认证信息列表缓存
            redisUtil.delete("userAuths:userId:" + userId);

            // 清除每个认证信息对应的缓存
            if (userAuths != null) {
                for (UserAuth userAuth : userAuths) {
                    if (userAuth.getId() != null) {
                        redisUtil.delete("userAuth:id:" + userAuth.getId());
                    }
                    if (userAuth.getAuthType() != null && userAuth.getAuthKey() != null && StringUtils.hasText(userAuth.getAuthKey())) {
                        redisUtil.delete("userAuth:typeAndKey:" + userAuth.getAuthType() + ":" + userAuth.getAuthKey());
                    }
                }
            }
        }

        return result;
    }

    @Override
    public UserDetailsImpl verifyRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            return null;
        }

        try {
            // 解析RefreshToken
            Jwt jwt = jwtDecoder.decode(refreshToken);
            
            // 验证token类型
            String tokenType = jwt.getClaimAsString("token_type");
            if (!"refresh".equals(tokenType)) {
                log.warn("Invalid token type: {}", tokenType);
                return null;
            }
            
            // 从token中获取用户名
            String username = jwt.getSubject();
            if (username == null || username.isEmpty()) {
                log.warn("Invalid username in refresh token");
                return null;
            }
            
            // 验证token是否在黑名单中
            String blacklistKey = "token:blacklist:" + refreshToken;
            if (redisUtil.hasKey(blacklistKey)) {
                log.warn("Refresh token is in blacklist");
                return null;
            }
            
            // 获取用户详情
            User user = userService.getUserByUsername(username);
            if (user == null) {
                log.warn("User not found for username: {}", username);
                return null;
            }
            
            // 获取用户认证信息
            UserAuth userAuth = getUserAuthByTypeAndKey(UserAuthConstant.USERNAME, username);
            if (userAuth == null) {
                log.warn("User auth not found for username: {}", username);
                return null;
            }
            
            // 构建UserDetailsImpl对象
            return new UserDetailsImpl(user);
        } catch (Exception e) {
            log.error("Failed to verify refresh token: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public boolean resetPasswordByEmail(ResetPasswordDTO resetPasswordDto) {
        if (resetPasswordDto == null) {
            return false;
        }

        String email = resetPasswordDto.getEmail();
        // 根据邮箱查找用户
        User user = userMapper.selectByEmail(email);
        if (user == null) {
            return false;
        }

        // 对新密码进行BCrypt加密
        String encodePassword = passwordEncoder.encode(resetPasswordDto.getNewPassword());
        user.setPassword(encodePassword);
        user.setUpdateTime(LocalDateTime.now());

        // 更新用户密码
        int rows = userMapper.update(user);
        return rows > 0;
    }
}
