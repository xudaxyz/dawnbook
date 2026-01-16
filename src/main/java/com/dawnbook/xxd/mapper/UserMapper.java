package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.dto.UserQueryDTO;
import com.dawnbook.xxd.entity.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     */
    User selectById(Long id);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User selectByUsername(String username);
    
    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户对象
     */
    User selectByEmail(String email);
    
    /**
     * 根据昵称查询用户
     * @param nickname 昵称
     * @return 用户对象
     */
    User selectByNickname(String nickname);
    
    /**
     * 查询所有用户
     * @return 用户列表
     */
    List<User> selectAll();
    
    /**
     * 分页查询用户列表, 支持搜索和筛选
     * @param userQueryDTO 查询参数
     * @param offset 偏移量
     * @param limit 限制数量
     * @param deleted 是否删除
     * @return 用户列表
     */
    List<User> selectUsersWithPagination(@Param("query") UserQueryDTO userQueryDTO, @Param("offset") int offset, @Param("limit") int limit, @Param("deleted") int deleted);
    
    /**
     * 统计用户数量, 支持搜索和筛选
     * @param userQueryDTO 查询参数
     * @return 用户数量
     */
    int countUsers(@Param("query") UserQueryDTO userQueryDTO, @Param("deleted") int deleted);
    
    /**
     * 新增用户
     * @param user 用户对象
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 影响行数
     */
    int update(User user);
    
    /**
     * 更新用户角色
     * @param userId 用户ID
     * @param userRole 新角色
     * @return 影响行数
     */
    int updateUserRole(@Param("userId") Long userId, @Param("role") Integer userRole);
    
    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateUserStatus(@Param("userId") Long userId, @Param("status") int status);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新用户的文章数
     * @param userId 用户ID
     * @param increment 增加或减少的数量
     */
    void updateArticleCount(@Param("userId") Long userId, @Param("increment") int increment);

    /**
     * 更新用户的关注数
     * @param userId 用户ID
     * @param increment 增加或减少的数量
     */
    void updateFollowingCount(@Param("userId") Long userId, @Param("increment") int increment);

    /**
     * 更新用户的粉丝数
     * @param userId 用户ID
     * @param increment 增加或减少的数量
     */
    void updateFollowerCount(@Param("userId") Long userId, @Param("increment") int increment);

    /**
     * 更新用户登录信息
     * @param userId 用户ID
     * @param loginIp 登录IP
     * @param loginTime 登录时间
     * @return 影响行数
     */
    int updateLoginInfo(@Param("userId") Long userId, @Param("lastLoginIp") String loginIp, @Param("lastLoginTime") LocalDateTime loginTime);

    /**
     * 根据ID列表查询用户
     * @param userIds 用户ID列表
     * @return 用户列表
     */
    List<User> selectByIds(@Param("userIds") List<Long> userIds);

    /**
     * 更新文章收藏数
     *
     * @param userId        用户ID
     * @param increment 增加或减少的数量
     */
    void updateCollectCount(@Param("userId") Long userId, @Param("increment") int increment);
    
    /**
     * 批量更新用户状态
     * @param userIds 用户ID列表
     * @param status 新状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("userIds") List<Long> userIds, @Param("status") Integer status);
    
    /**
     * 批量删除用户
     * @param userIds 用户ID列表
     * @return 影响行数
     */
    int batchDelete(@Param("userIds") List<Long> userIds);
    
    /**
     * 获取总用户数
     * @return 总用户数
     */
    long countTotalUsers();
    
    /**
     * 获取今日新增用户数
     * @return 今日新增用户数
     */
    long countTodayNewUsers();
    
    /**
     * 获取昨日新增用户数
     * @return 昨日新增用户数
     */
    long countYesterdayNewUsers();
}