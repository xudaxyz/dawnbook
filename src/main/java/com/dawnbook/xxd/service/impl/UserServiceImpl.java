package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.UserQueryDTO;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.service.FileUrlService;
import com.dawnbook.xxd.service.MinioService;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户Service实现类
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    private final RedisUtil redisUtil;

    private final MinioService minioService;

    private final FileUrlService fileUrlService;

    public static final String USER_ID_KEY = "user:id:";
    public static final String USERNAME_KEY = "user:username:";

    @Override
    public User getUserById(Long id) {
        // 先从缓存获取
        String key = USER_ID_KEY + id;
        User user = redisUtil.get(key, User.class);
        if (user != null) {
            // 从缓存获取后, 动态生成新的预签名URL
            fileUrlService.ensureUserAvatarIsFullUrl(user);
            return user;
        }

        // 缓存未命中, 从数据库查询
        user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }

        // 保存原始用户信息到缓存(不包含预签名URL)
        User userForCache = copyUserForCache(user);

        // 存入缓存
        redisUtil.set(key, userForCache, 7, TimeUnit.DAYS);

        // 确保返回的user对象的avatar是完整URL
        fileUrlService.ensureUserAvatarIsFullUrl(user);
        return user;
    }


    @Override
    public User getUserByUsername(String username) {
        // 先从缓存获取
        String key = USERNAME_KEY + username;
        User user = redisUtil.get(key, User.class);
        if (user != null) {
            // 从缓存获取后, 动态生成新的预签名URL
            fileUrlService.ensureUserAvatarIsFullUrl(user);
            return user;
        }

        // 缓存未命中, 从数据库查询
        user = userMapper.selectByUsername(username);

        // 查询结果不为空则存入缓存, 设置过期时间为7天
        if (user != null) {
            // 保存原始用户信息到缓存(不包含预签名URL)
            User userForCache = copyUserForCache(user);
            // 存入缓存
            redisUtil.set(key, userForCache, 7, TimeUnit.DAYS);

            // 确保返回的user对象的avatar是完整URL
            fileUrlService.ensureUserAvatarIsFullUrl(user);
        }

        return user;
    }

    /**
     * 复制用户对象用于缓存
     * <p>
     * 该方法创建一个新的User对象, 并将原始用户对象的属性值复制到新对象中
     * 主要用于缓存场景, 避免直接引用原始对象
     *
     * @param user 原始用户对象, 需要被复制的用户数据
     * @return 返回一个新的User对象, 包含原始用户的所有属性值
     */
    private User copyUserForCache(User user) {
        // 检查输入参数是否为null, 如果是则直接返回null
        if (user == null) {
            return null;
        }
        // 创建新的User对象, 用于存储复制的属性值
        User userForCache = new User();
        userForCache.setId(user.getId());
        userForCache.setUsername(user.getUsername());
        userForCache.setPassword(user.getPassword());
        userForCache.setEmail(user.getEmail());
        userForCache.setPhone(user.getPhone());
        userForCache.setAvatar(user.getAvatar()); // 用户头像这里是原始的相对路径
        userForCache.setNickname(user.getNickname());
        userForCache.setGender(user.getGender());
        userForCache.setBirthDate(user.getBirthDate());
        userForCache.setRole(user.getRole());
        userForCache.setStatus(user.getStatus());
        userForCache.setDeleted(user.getDeleted());
        userForCache.setCreateTime(user.getCreateTime());
        userForCache.setUpdateTime(user.getUpdateTime());
        userForCache.setLastLoginIp(user.getLastLoginIp());
        userForCache.setLastLoginTime(user.getLastLoginTime());
        userForCache.setRegisterIp(user.getRegisterIp());
        userForCache.setRegisterTime(user.getRegisterTime());
        userForCache.setArticleCount(user.getArticleCount());
        userForCache.setFansCount(user.getFansCount());
        userForCache.setFollowCount(user.getFollowCount());
        userForCache.setCollectCount(user.getCollectCount());
        userForCache.setDraftCount(user.getDraftCount());
        userForCache.setProfile(user.getProfile());
        userForCache.setFansCount(user.getFansCount());
        userForCache.setFollowCount(user.getFollowCount());
        userForCache.setCollectCount(user.getCollectCount());
        userForCache.setDraftCount(user.getDraftCount());
        userForCache.setWebsite(user.getWebsite());
        userForCache.setSignature(user.getSignature());
        userForCache.setLocation(user.getLocation());
        userForCache.setRegisterIp(user.getRegisterIp());
        userForCache.setRegisterTime(user.getRegisterTime());
        userForCache.setPrivacy(user.getPrivacy());
        return userForCache;
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    @Override
    public boolean updateUser(User user) {
        // 检查用户是否存在
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // 非管理员不能修改角色
        if (!UserRoleConstant.ADMIN.equals(existingUser.getRole())) {
            user.setRole(existingUser.getRole());
        }
        user.setUpdateTime(LocalDateTime.now());

        // 如果密码有更新, 则进行BCrypt加密
        String password = user.getPassword();
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        } else {
            // 避免将密码置空
            user.setPassword(existingUser.getPassword());
        }

        boolean result = userMapper.update(user) > 0;

        // 更新成功后清除缓存
        if (result && user.getId() != null) {
            redisUtil.delete(USER_ID_KEY + user.getId());
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }
        }

        return result;
    }

    @Override
    @Transactional
    public boolean deleteUser(Long id) {
        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // 执行软删除
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setDeleted(0);
        updateUser.setUpdateTime(LocalDateTime.now());
        boolean result = userMapper.update(updateUser) > 0;

        // 删除成功后清除缓存
        if (result) {
            redisUtil.delete(USER_ID_KEY + id);
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }
        }

        return result;
    }

    @Override
    public void updateUserArticleCount(Long userId, int i) {
        userMapper.updateArticleCount(userId, i);
        // 更新用户文章数量后清除缓存, 确保数据一致性
        redisUtil.delete(USER_ID_KEY + userId);
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        log.info("用户更新密码, 用户ID：{}", userId);
        // 1. 验证新密码格式 (至少6位)
        if (newPassword == null || newPassword.length() < 6) {
            log.warn("密码格式不正确, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.PASSWORD_FORMAT_ERROR);
        }

        // 2. 获取用户信息
        User user = userMapper.selectById(userId);
        log.info("用户信息：{}", user);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // 3. 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            log.warn("旧密码不正确, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.PASSWORD_INCORRECT);
        }

        // 4. 加密新密码并更新
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(newPassword));
        updateUser.setUpdateTime(LocalDateTime.now());

        boolean result = userMapper.update(updateUser) > 0;
        if (!result) {
            log.warn("用户密码更新失败, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.USER_UPDATE_FAILED);

        }
        log.info("用户密码更新成功, 用户ID：{}", userId);
        // 更新成功后清除缓存
        redisUtil.delete(USER_ID_KEY + userId);
        if (user.getUsername() != null) {
            redisUtil.delete(USERNAME_KEY + user.getUsername());
        }
        return true;
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile avatar) {
        log.info("用户上传头像, 用户ID：{}", userId);
        // 检查文件是否为空
        if (avatar.isEmpty()) {
            log.warn("上传头像文件为空, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.FILE_EMPTY);
        }

        // 检查文件大小, 限制为5MB
        if (avatar.getSize() > 5 * 1024 * 1024) {
            log.warn("上传头像文件过大, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.FILE_TOO_LARGE);
        }

        // 检查文件类型, 只允许图片
        String contentType = avatar.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            log.warn("上传头像文件类型不允许, 用户ID：{}", userId);
            throw new BusinessException(ResponseCode.FILE_TYPE_NOT_ALLOWED);
        }

        try {
            // 生成唯一的文件名
            String originalFilename = avatar.getOriginalFilename();
            String fileExtension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String objectName = "avatars/" + UUID.randomUUID() + fileExtension;
            log.debug("生成头像文件名：{}", objectName);

            // 上传文件到Minio
            String avatarUrl = minioService.uploadFile(avatar, objectName);
            log.debug("头像上传到Minio成功, URL：{}", avatarUrl);

            // 获取用户信息
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在, 用户ID：{}", userId);
                throw new BusinessException(ResponseCode.USER_NOT_FOUND);
            }

            // 删除旧头像(如果存在且不是默认头像)
            if (user.getAvatar() != null && user.getAvatar().startsWith("avatars/") && !DawnConstant.DEFAULT_AVATAR_URL.equals(user.getAvatar())) {
                try {
                    minioService.deleteFile(user.getAvatar());
                    log.info("删除旧头像成功：{}", user.getAvatar());
                } catch (Exception e) {
                    log.warn("删除旧头像失败：{}", e.getMessage());
                }
            }

            // 更新用户头像
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setAvatar(avatarUrl);
            updateUser.setUpdateTime(LocalDateTime.now());

            boolean updateSuccess = userMapper.update(updateUser) > 0;
            if (!updateSuccess) {
                log.warn("更新用户头像失败, 用户ID：{}", userId);
                throw new BusinessException(ResponseCode.USER_UPDATE_FAILED);
            }

            // 更新成功后清除缓存
            redisUtil.delete(USER_ID_KEY + userId);
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }

            log.info("用户头像更新成功：{}, 用户ID：{}", avatarUrl, userId);
            return avatarUrl;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("头像上传失败：{}", e.getMessage(), e);
            throw new BusinessException(ResponseCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public List<User> getUsersWithPagination(UserQueryDTO queryDTO) {
        Integer pageSize = queryDTO.getPageSize();
        Integer pageNum = queryDTO.getPageNum();
        int offset = (pageNum - 1) * pageSize;

        return userMapper.selectUsersWithPagination(queryDTO, offset, pageSize, DawnConstant.ALL);
    }

    @Override
    public boolean updateUserRole(Long userId, Integer userRole) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // 更新角色
        boolean result = userMapper.updateUserRole(userId, userRole) > 0;

        // 更新成功后清除缓存
        if (result) {
            redisUtil.delete(USER_ID_KEY + userId);
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }
        }

        return result;
    }

    @Override
    public boolean updateUserStatus(Long userId, int status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        // 更新状态
        boolean result = userMapper.updateUserStatus(userId, status) > 0;

        // 更新成功后清除缓存
        if (result) {
            redisUtil.delete(USER_ID_KEY + userId);
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }
        }

        return result;
    }

    @Override
    public List<User> getUsersById(List<Long> userIdList) {
        return userMapper.selectByIds(userIdList);
    }

    @Override
    public void updateLoginInfo(Long userId, String loginIp, LocalDateTime loginTime) {
        userMapper.updateLoginInfo(userId, loginIp, loginTime);
    }

    @Override
    public boolean resetUserPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND);
        }

        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(newPassword));
        updateUser.setUpdateTime(LocalDateTime.now());

        boolean result = userMapper.update(updateUser) > 0;

        if (result) {
            redisUtil.delete(USER_ID_KEY + userId);
            if (user.getUsername() != null) {
                redisUtil.delete(USERNAME_KEY + user.getUsername());
            }
        }

        return result;
    }

    @Override
    public boolean batchUpdateUserStatus(List<Long> userIds, Integer status) {
        if (userIds == null || userIds.isEmpty()) {
            return false;
        }

        int result = userMapper.batchUpdateStatus(userIds, status);

        // 清除redis缓存
        List<User> users = userMapper.selectByIds(userIds);
        batchClearUserCache(users);

        return result > 0;
    }

    @Override
    public boolean batchDeleteUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return false;
        }

        int result = userMapper.batchDelete(userIds);

        // 清除redis缓存
        List<User> users = userMapper.selectByIds(userIds);
        batchClearUserCache(users);
        return result > 0;
    }

    @Override
    public long getUsersCount(UserQueryDTO queryDTO) {
        return userMapper.countUsers(queryDTO, DawnConstant.ALL);
    }
    
    @Override
    public long getTotalUsers() {
        // 尝试从缓存获取
        String cacheKey = "admin:user:total";
        Long totalUsers = redisUtil.get(cacheKey, Long.class);
        if (totalUsers != null) {
            return totalUsers;
        }
        
        // 从数据库查询
        totalUsers = userMapper.countTotalUsers();
        
        // 设置缓存, 过期时间1小时
        redisUtil.set(cacheKey, totalUsers, 1, TimeUnit.HOURS);
        
        return totalUsers;
    }
    
    @Override
    public long getTodayNewUsers() {
        // 尝试从缓存获取
        String cacheKey = "admin:user:today";
        Long todayUsers = redisUtil.get(cacheKey, Long.class);
        if (todayUsers != null) {
            return todayUsers;
        }
        
        // 从数据库查询
        todayUsers = userMapper.countTodayNewUsers();
        
        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, todayUsers, 10, TimeUnit.MINUTES);
        
        return todayUsers;
    }
    
    @Override
    public long getYesterdayNewUsers() {
        // 尝试从缓存获取
        String cacheKey = "admin:user:yesterday";
        Long yesterdayUsers = redisUtil.get(cacheKey, Long.class);
        if (yesterdayUsers != null) {
            return yesterdayUsers;
        }
        
        // 从数据库查询
        yesterdayUsers = userMapper.countYesterdayNewUsers();
        
        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, yesterdayUsers, 10, TimeUnit.MINUTES);
        
        return yesterdayUsers;
    }

    @Override
    public boolean isNicknameExists(String nickname) {
        User user = userMapper.selectByNickname(nickname);
        return user != null;
    }

    @Override
    public void updateCollectCount(Long userId, int increment) {
        userMapper.updateCollectCount(userId, increment);
        redisUtil.delete(USER_ID_KEY + userId);
    }

    private void batchClearUserCache(List<User> users) {
        if (users != null && !users.isEmpty()) {
            for (User user : users) {
                clearUserCache(user);
            }
        }
    }

    private void clearUserCache(User user) {
        if (user != null && user.getUsername() != null) {
            redisUtil.delete(USERNAME_KEY + user.getUsername());
        }
    }
}