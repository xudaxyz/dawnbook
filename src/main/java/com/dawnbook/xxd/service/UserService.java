package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.dto.UserQueryDTO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Service接口
 */
public interface UserService {
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     */
    User getUserById(Long id);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User getUserByUsername(String username);
    
    /**
     * 获取所有用户
     * @return 用户列表
     */
    List<User> getAllUsers();
    
    /**
     * 分页获取用户列表(支持搜索和筛选)
     * @param queryDTO 查询参数
     * @return 包含用户列表和总数的分页结果
     */
    List<User> getUsersWithPagination(UserQueryDTO queryDTO);
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 更新结果
     */
    boolean updateUser(User user);
    
    /**
     * 更新用户角色
     * @param userId 用户ID
     * @param role 新角色
     * @return 更新结果
     */
    boolean updateUserRole(Long userId, Integer role);
    
    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 新状态(0:禁用, 1:启用)
     * @return 更新结果
     */
    boolean updateUserStatus(Long userId, int status);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 删除结果
     */
    boolean deleteUser(Long id);
    
    /**
     * 更新用户的文章数
     * @param userId 作者ID
     * @param i 增加的文章数
     */
    void updateUserArticleCount(Long userId, int i);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 更新结果
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param avatar 头像文件
     * @return 头像访问URL
     */
    String uploadAvatar(Long userId, MultipartFile avatar);

    /**
     * 更新用户登录信息
     * @param userId 用户ID
     * @param loginIp 登录IP
     * @param loginTime 登录时间
     */
    void updateLoginInfo(Long userId, String loginIp, LocalDateTime loginTime);

    /**
     * 根据用户ID列表查询用户
     * @param userIdList 用户ID列表
     * @return 用户列表
     */
    List<User> getUsersById(List<Long> userIdList);
    
    /**
     * 重置用户密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 重置结果
     */
    boolean resetUserPassword(Long userId, String newPassword);
    
    /**
     * 批量更新用户状态
     * @param userIds 用户ID列表
     * @param status 新状态
     * @return 更新结果
     */
    boolean batchUpdateUserStatus(List<Long> userIds, Integer status);
    
    /**
     * 批量删除用户
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    boolean batchDeleteUsers(List<Long> userIds);

    /**
     * 统计用户数量
     * @param queryDTO 查询参数
     * @return 用户数量
     */
    long getUsersCount(UserQueryDTO queryDTO);
    
    /**
     * 获取用户统计数据
     * @param days 统计天数
     * @return 用户统计数据
     */
    long getTotalUsers();
    
    /**
     * 获取今日新增用户数
     * @return 今日新增用户数
     */
    long getTodayNewUsers();
    
    /**
     * 获取昨日新增用户数
     * @return 昨日新增用户数
     */
    long getYesterdayNewUsers();

    /**
     * 检查昵称是否存在
     * @param nickname 昵称
     * @return 是否存在
     */
    boolean isNicknameExists(String nickname);

    /**
     * 更新用户收藏数
     * @param userId 用户ID
     * @param increment 增加的收藏数
     */
    void updateCollectCount(Long userId, int increment);
}