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
    public Result<PageResult<User>> getAllUsers(UserQueryDTO queryDTO) {
        // 调用服务层直接获取分页结果
        PageResult<User> pageResult = userService.getUsersWithPagination(
                queryDTO.getPageNum(),
                queryDTO.getPageSize(),
                queryDTO
        );

        // 安全处理: 不返回密码等敏感信息
        List<User> users = pageResult.getRecord();
        if (users != null && !users.isEmpty()) {
            users.forEach(user -> user.setPassword(null));
        }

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
     * @param userId      用户ID
     * @param userModifyDTO   用户修改信息
     * @param currentUser 当前登录用户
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
}