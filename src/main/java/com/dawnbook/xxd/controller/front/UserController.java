package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.PasswordUpdateDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.service.UserFollowService;
import com.dawnbook.xxd.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 前台用户Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final UserFollowService userFollowService;

    /**
     * 根据ID获取用户信息
     *
     * @param id          用户ID
     * @param currentUser 当前登录用户
     * @return 用户信息
     */
    @GetMapping("/{id}")
    @RequireAuth
    public Result<User> getUserById(@PathVariable Long id, @CurrentUser User currentUser) {
        // 检查权限: 用户只能查看自己的信息, 管理员可以查看所有用户
        if (currentUser.getId().equals(id) || UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            User user = userService.getUserById(id);
            if (user != null) {
                // 安全处理: 不返回密码等敏感信息
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error(ResponseCode.USER_NOT_FOUND);
            }
        }
        return Result.error(ResponseCode.FORBIDDEN);
    }

    /**
     * 获取当前登录用户信息
     *
     * @param currentUser 当前登录用户
     * @return 用户信息
     */
    @GetMapping("/me")
    @RequireAuth
    public Result<User> getCurrentUser(@CurrentUser User currentUser) {
        // 从数据库获取最新的用户信息, 而不是使用SecurityContext中的旧信息
        User user = userService.getUserById(currentUser.getId());
        log.info("user: {}", user);
        if (user != null) {
            // 安全处理: 不返回密码等敏感信息
            user.setPassword(null);
            return Result.success(user);
        } else {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }
    }

    /**
     * 更新用户信息
     *
     * @param id          用户ID
     * @param user        用户信息
     * @param currentUser 当前登录用户
     * @return 更新结果
     */
    @PutMapping("/update/{id}")
    @RequireAuth
    public Result<User> updateUser(@PathVariable Long id,
                                   @RequestBody User user,
                                   @CurrentUser User currentUser) {
        // 检查权限: 用户只能更新自己的信息, 管理员可以更新所有用户
        if (currentUser.getId().equals(id) || UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            // 确保ID一致
            user.setId(id);
            boolean success = userService.updateUser(user);
            if (!success) {
                return Result.error(ResponseCode.USER_UPDATE_FAILED);
            }
            // 更新成功后, 从数据库重新加载最新的用户信息
            User updatedUser = userService.getUserById(id);
            if (updatedUser == null) {
                return Result.error(ResponseCode.USER_NOT_FOUND);
            }
            updatedUser.setPassword(null);
            return Result.success(updatedUser);
        }
        return Result.error(ResponseCode.FORBIDDEN);
    }

    /**
     * 修改用户密码
     *
     * @param id                用户ID
     * @param passwordUpdateDTO 密码修改请求体
     * @param currentUser       当前登录用户
     * @return 修改结果
     */
    @PutMapping("/{id}/password")
    @RequireAuth
    public Result<?> updatePassword(@PathVariable Long id,
                                    @RequestBody PasswordUpdateDTO passwordUpdateDTO,
                                    @CurrentUser User currentUser) {
        // 检查权限: 用户只能修改自己的密码, 管理员可以修改所有用户密码
        if (!currentUser.getId().equals(id) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            return Result.error(ResponseCode.FORBIDDEN);
        }
        String oldPassword = passwordUpdateDTO.getOldPassword();
        String newPassword = passwordUpdateDTO.getNewPassword();
        String confirmPassword = passwordUpdateDTO.getConfirmPassword();

        // 1. 验证新密码格式
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error(ResponseCode.PASSWORD_FORMAT_ERROR);
        }

        // 2. 验证两次密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            return Result.error(ResponseCode.PASSWORD_NOT_MATCH);
        }
        // 3. 验证旧密码并更新用户密码
        boolean success = userService.updatePassword(id, oldPassword, newPassword);
        if (!success) {
            return Result.error(ResponseCode.PASSWORD_INCORRECT);
        }

        // 3. 密码修改成功
        return Result.success();
    }

    /**
     * 更新当前用户资料
     *
     * @param user        用户信息
     * @param currentUser 当前登录用户
     * @return 更新结果
     */
    @PutMapping("/me/profile")
    @RequireAuth
    public Result<User> updateUserProfile(@RequestBody User user, @CurrentUser User currentUser) {
        // 确保ID一致
        user.setId(currentUser.getId());

        // 非管理员不能修改角色
        user.setRole(currentUser.getRole());

        boolean success = userService.updateUser(user);
        if (success) {
            // 更新成功后, 从数据库重新加载最新的用户信息
            User updatedUser = userService.getUserById(currentUser.getId());
            if (updatedUser != null) {
                updatedUser.setPassword(null); // 不返回密码
                return Result.success(updatedUser);
            }
            return Result.success(user);
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }


    /**
     * 绑定手机号
     *
     * @param data        包含手机号的请求体
     * @param currentUser 当前登录用户
     * @return 绑定结果
     */
    @PutMapping("/me/phone")
    @RequireAuth
    public Result<?> bindPhone(@RequestBody User data, @CurrentUser User currentUser) {
        // 确保ID一致
        User user = new User();
        user.setId(currentUser.getId());
        user.setPhone(data.getPhone());

        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 更新用户头像
     *
     * @param avatar      头像
     * @param currentUser 当前登录用户
     * @return 更新结果
     */
    @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireAuth
    public Result<User> updateAvatar(
            @RequestPart("avatar") MultipartFile avatar,
            @CurrentUser User currentUser) {
        try {
            String result = userService.uploadAvatar(currentUser.getId(), avatar);
            log.info("updated user: [{}] avatar result: {}", currentUser.getUsername(), result);
            // 从数据库重新获取最新的用户信息
            User updatedUser = userService.getUserById(currentUser.getId());
            if (updatedUser != null) {
                updatedUser.setPassword(null); // 不返回密码
                return Result.success(updatedUser);
            }
            return Result.error(ResponseCode.USER_NOT_FOUND);
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            return Result.error(ResponseCode.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 关注用户
     *
     * @param followingId 被关注者ID
     * @param currentUser 当前登录用户
     * @return 关注结果
     */
    @PostMapping("/follow/{followingId}")
    @RequireAuth
    public Result<?> followUser(@PathVariable Long followingId, @CurrentUser User currentUser) {
        // 不能关注自己
        if (currentUser.getId().equals(followingId)) {
            return Result.error(ResponseCode.CANNOT_FOLLOW_YOURSELF);
        }

        // 检查被关注者是否存在
        User followingUser = userService.getUserById(followingId);
        if (followingUser == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }

        // 执行关注操作
        userFollowService.followUser(currentUser.getId(), followingId);
        return Result.success();
    }

    /**
     * 取消关注用户
     *
     * @param followingId 被关注者ID
     * @param currentUser 当前登录用户
     * @return 取消关注结果
     */
    @DeleteMapping("/follow/{followingId}")
    @RequireAuth
    public Result<?> unfollowUser(@PathVariable Long followingId, @CurrentUser User currentUser) {
        // 执行取消关注操作
        userFollowService.unfollowUser(currentUser.getId(), followingId);
        return Result.success();
    }

    /**
     * 检查是否已关注用户
     *
     * @param followingId 被关注者ID
     * @param currentUser 当前登录用户
     * @return 是否已关注
     */
    @GetMapping("/follow/{followingId}/status")
    @RequireAuth
    public Result<Boolean> checkFollowStatus(@PathVariable Long followingId, @CurrentUser User currentUser) {
        boolean isFollowing = userFollowService.isFollowing(currentUser.getId(), followingId);
        return Result.success(isFollowing);
    }

    /**
     * 获取用户的关注数量
     *
     * @param userId 用户ID
     * @return 关注数量
     */
    @GetMapping("/{userId}/following/count")
    public Result<Long> getFollowingCount(@PathVariable Long userId) {
        // 检查用户是否存在
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }

        long followingCount = userFollowService.getFollowingCount(userId);
        return Result.success(followingCount);
    }

    /**
     * 获取用户的粉丝数量
     *
     * @param userId 用户ID
     * @return 粉丝数量
     */
    @GetMapping("/{userId}/followers/count")
    public Result<Long> getFollowerCount(@PathVariable Long userId) {
        // 检查用户是否存在
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }

        long followerCount = userFollowService.getFollowerCount(userId);
        return Result.success(followerCount);
    }

    /**
     * 获取用户的关注列表
     *
     * @param userId   用户ID
     * @param page     页码, 默认1
     * @param pageSize 每页数量, 默认10
     * @return 关注列表
     */
    @GetMapping("/{userId}/following")
    public Result<PageResult<User>> getFollowingList(@PathVariable Long userId,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
        // 检查用户是否存在
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }

        // 获取用户的关注列表
        List<User> followingList = userFollowService.getFollowingList(userId, page, pageSize);
        // 获取关注数量
        long total = userFollowService.getFollowingCount(userId);

        // 构建分页响应
        PageResult<User> pageResponse = PageResult.build(
                followingList,
                total,
                page,
                pageSize
        );

        return Result.success(pageResponse);
    }

    /**
     * 获取用户的粉丝列表
     *
     * @param userId   用户ID
     * @param page     页码, 默认1
     * @param pageSize 每页数量, 默认10
     * @return 粉丝列表
     */
    @GetMapping("/{userId}/followers")
    public Result<PageResult<User>> getFollowersList(@PathVariable Long userId,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
        // 检查用户是否存在
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }

        // 获取用户的粉丝列表
        List<User> followersList = userFollowService.getFollowerList(userId, page, pageSize);
        // 获取粉丝数量
        long total = userFollowService.getFollowerCount(userId);

        // 构建分页响应
        PageResult<User> pageResponse = PageResult.build(
                followersList,
                total,
                page,
                pageSize
        );

        return Result.success(pageResponse);
    }

    /**
     * 获取当前用户收藏的文章列表
     *
     * @param page        页码, 默认1
     * @param pageSize    每页数量, 默认10
     * @param currentUser 当前登录用户
     * @return 文章列表
     */

}