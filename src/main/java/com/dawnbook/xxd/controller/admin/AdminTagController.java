package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签Controller(后台)
 */
@Slf4j
@RestController
@RequireAdmin  // 整个控制器都需要管理员权限
@RequiredArgsConstructor
@RequestMapping("/admin/tag")
public class AdminTagController {

    private final TagService tagService;

    /**
     * 获取所有标签
     *
     * @param pageNum  页码, 默认1
     * @param pageSize 每页大小, 默认10
     * @return 标签列表
     */
    @GetMapping
    public Result<PageResult<Tag>> getAdminTags(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Tag> tags = tagService.getTagsByAdmin(pageNum, pageSize);
        long total = tagService.getTagCount(DawnConstant.ALL);
        // 使用PageResult包装分页结果
        PageResult<Tag> pageResult = PageResult.build(tags, total, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 创建标签
     *
     * @param tag 标签信息
     * @return 创建结果
     */
    @PostMapping
    public Result<Tag> createTag(@RequestBody Tag tag, @CurrentUser User currentUser) {
        log.info("创建标签: {}", tag);
        // 设置标签创建者ID
        tag.setCreateUserId(currentUser.getId());
        boolean success = tagService.createTag(tag);
        if (success) {
            return Result.success(tag);
        } else {
            return Result.error(ResponseCode.TAG_CREATE_FAILED);
        }
    }

    /**
     * 更新标签
     *
     * @param id  标签ID
     * @param tag 标签信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<Tag> updateTag(@PathVariable Long id, @RequestBody Tag tag) {
        // 检查标签是否存在
        Tag existingTag = tagService.getTagById(id, DawnConstant.ALL);
        if (existingTag == null) {
            return Result.error(ResponseCode.TAG_NOT_FOUND);
        }

        tag.setId(id);
        boolean success = tagService.updateTag(tag);
        if (success) {
            return Result.success(tag);
        } else {
            return Result.error(ResponseCode.TAG_UPDATE_FAILED);
        }
    }

    /**
     * 更新标签状态
     *
     * @param id     标签ID
     * @param status 标签状态
     * @return 更新结果
     */
    @PutMapping("/update/{id}/status")
    public Result<?> updateTagStatus(@PathVariable Long id, @RequestParam int status) {
        log.info("更新标签状态: id={}, status={}", id, status);
        boolean success = tagService.updateTagStatus(id, status);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.TAG_STATUS_UPDATE_FAILED);
        }
    }

    /**
     * 删除标签
     *
     * @param id 标签ID
     * @return 删除结果
     */
    @PostMapping("/delete/{id}")
    public Result<?> deleteTag(@PathVariable Long id) {
        boolean success = tagService.deleteTag(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.TAG_DELETE_FAILED);
        }
    }

    /**
     * 删除标签
     *
     * @param id 标签ID
     * @return 删除结果
     */
    @PostMapping("/permanent/delete/{id}")
    public Result<?> permanentDeleteTag(@PathVariable Long id) {
        boolean success = tagService.permanentDeleteTag(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.TAG_DELETE_FAILED);
        }
    }

    /**
     * 恢复已删除标签
     *
     * @param id 标签ID
     * @return 恢复结果
     */
    @PostMapping("/restore/{id}")
    public Result<?> restoreTag(@PathVariable Long id) {
        boolean success = tagService.restoreTag(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.TAG_DELETE_FAILED);
        }
    }
}
