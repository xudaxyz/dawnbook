package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.UserQueryDTO;
import com.dawnbook.xxd.dto.admin.UserModifyDTO;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台用户Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/user")
@RequireAdmin
public class AdminUserController {

    private final UserService userService;

    /**
     * 获取所有用户
     *
     * @return 用户列表
     */
    @GetMapping("/allUsers")
    public Result<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        // 安全处理: 不返回密码等敏感信息
        if (users == null || users.isEmpty()) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }
        users.forEach(user -> user.setPassword(null));
        return Result.success(users);
    }

    /**
     * 管理员获取用户列表(支持分页、搜索和筛选)
     *
     * @param queryDTO 查询参数
     * @return 用户列表和分页信息
     */
    @GetMapping("/all")
    public Result<PageResult<User>> getAllUsers(@ModelAttribute UserQueryDTO queryDTO) {
        // 调用服务层获取用户相关信息
        List<User> userList = userService.getUsersWithPagination(queryDTO);

        if (userList != null && !userList.isEmpty()) {
            userList.forEach(user -> user.setPassword(null));
        }
        long total = userService.getUsersCount(queryDTO);

        // 安全处理: 不返回密码等敏感信息

        PageResult<User> pageResult = PageResult.build(userList, total, queryDTO.getPageNum(), queryDTO.getPageSize());

        return Result.success(pageResult);
    }

    /**
     * 管理员更新用户角色
     *
     * @param userId        用户ID
     * @param userModifyDTO 用户修改信息
     * @param currentUser   当前登录用户
     * @return 更新结果
     */
    @PutMapping("/{userId}/role")
    public Result<?> updateUserRole(@PathVariable Long userId, @RequestBody UserModifyDTO userModifyDTO, @CurrentUser User currentUser) {
        // 不能修改自己的角色: 例如无法将自己的管理员身份修改成非管理员身份
        if (currentUser.getId().equals(userId)) {
            return Result.error(ResponseCode.CANNOT_MODIFY_OWN_ROLE);
        }

        // 如果当前用户不是管理员则不能修改用户角色
        if (!UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            return Result.error(ResponseCode.CANNOT_MODIFY_USER_ROLE);
        }

        Integer userRole = userModifyDTO.getRole();

        if (userRole == null || userRole < 0 || (!userRole.equals(UserRoleConstant.ADMIN) && !userRole.equals(UserRoleConstant.USER))) {
            return Result.error(ResponseCode.INVALID_ROLE);
        }

        boolean success = userService.updateUserRole(userId, userRole);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 管理员更新用户状态
     *
     * @param userId        用户ID
     * @param userModifyDTO 用户修改信息
     * @param currentUser   当前登录用户
     * @return 更新结果
     */
    @PutMapping("/{userId}/status")
    public Result<?> updateUserStatus(@PathVariable Long userId, @RequestBody UserModifyDTO userModifyDTO, @CurrentUser User currentUser) {
        // 不能禁用自己的账号
        if (currentUser.getId().equals(userId)) {
            return Result.error(ResponseCode.CANNOT_DISABLE_OWN_ACCOUNT);
        }

        Integer newStatus = userModifyDTO.getStatus();
        if (newStatus == null || (!newStatus.equals(DawnConstant.ENABLED) && !newStatus.equals(DawnConstant.DISABLED))) {
            return Result.error(ResponseCode.INVALID_STATUS);
        }

        boolean success = userService.updateUserStatus(userId, newStatus);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 管理员删除用户
     *
     * @param userId      用户ID
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @DeleteMapping("/{userId}")
    public Result<?> deleteUser(@PathVariable Long userId, @CurrentUser User currentUser) {
        // 不能删除自己
        if (currentUser.getId().equals(userId)) {
            return Result.error(ResponseCode.CANNOT_DELETE_CURRENT_USER);
        }

        boolean success = userService.deleteUser(userId);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_DELETE_FAILED);
        }
    }

    /**
     * 管理员重置用户密码
     *
     * @param userId      用户ID
     * @param currentUser 当前登录用户
     * @return 重置结果
     */
    @PutMapping("/{userId}/password/reset")
    public Result<?> resetUserPassword(@PathVariable Long userId, @CurrentUser User currentUser) {
        // 不能重置自己的密码(应该使用个人中心的密码修改功能)
        if (currentUser.getId().equals(userId)) {
            return Result.error(ResponseCode.CANNOT_RESET_OWN_PASSWORD);
        }

        // 生成随机密码
        String randomPassword = PasswordUtil.generateRandomPassword(8);
        boolean success = userService.resetUserPassword(userId, randomPassword);

        if (success) {
            return Result.success(ResponseCode.RESET_PASSWORD_SUCCESS, randomPassword);
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 获取用户详情
     *
     * @param userId 用户ID
     * @return 用户详情
     */
    @GetMapping("/{userId}/detail")
    public Result<User> getUserDetail(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(ResponseCode.USER_NOT_FOUND);
        }
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }

    /**
     * 更新用户信息
     *
     * @param userId      用户ID
     * @param user        用户信息
     * @param currentUser 当前登录用户
     * @return 更新结果
     */
    @PutMapping("/{userId}/update")
    public Result<?> updateUser(@PathVariable Long userId, @RequestBody User user, @CurrentUser User currentUser) {
        // 不能修改自己的角色
        if (currentUser.getId().equals(userId)) {
            user.setRole(currentUser.getRole());
        }

        user.setId(userId);
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 批量更新用户状态
     *
     * @param userIds     用户ID列表
     * @param status      新状态
     * @param currentUser 当前登录用户
     * @return 更新结果
     */
    @PutMapping("/batch/status")
    public Result<?> batchUpdateUserStatus(@RequestParam List<Long> userIds, @RequestParam Integer status, @CurrentUser User currentUser) {
        // 移除当前用户ID, 防止禁用自己
        userIds.remove(currentUser.getId());

        if (userIds.isEmpty()) {
            return Result.error(ResponseCode.WRONG_ARGUMENT);
        }

        boolean success = userService.batchUpdateUserStatus(userIds, status);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_UPDATE_FAILED);
        }
    }

    /**
     * 批量删除用户
     *
     * @param userIds     用户ID列表
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public Result<?> batchDeleteUsers(@RequestParam List<Long> userIds, @CurrentUser User currentUser) {
        // 移除当前用户ID, 防止删除自己
        userIds.remove(currentUser.getId());

        if (userIds.isEmpty()) {
            return Result.error(ResponseCode.WRONG_ARGUMENT);
        }

        boolean success = userService.batchDeleteUsers(userIds);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.USER_DELETE_FAILED);
        }
    }

}