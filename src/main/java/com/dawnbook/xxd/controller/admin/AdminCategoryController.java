package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类Controller(后台)
 */
@Slf4j
@RestController
@RequestMapping("/admin/category")
@RequireAdmin  // 整个控制器都需要管理员权限
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    /**
     * 获取所有分类(后台, 管理员专用)
     *
     * @param pageNum 页码, 默认1
     * @param pageSize 每页大小, 默认10
     * @return 标签列表
     */
    @GetMapping
    public Result<PageResult<Category>> getAdminCategories(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Category> categories = categoryService.getCategoriesByPage(pageNum, pageSize);
        long total = categoryService.getCategoryCount();
        // 使用PageResult包装分页结果
        PageResult<Category> pageResult = PageResult.build(categories, total, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 创建分类(后台, 管理员专用)
     *
     * @param category 分类信息
     * @return 创建结果
     */
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        boolean success = categoryService.createCategory(category);
        if (success) {
            return Result.success(category);
        } else {
            return Result.error(ResponseCode.CATEGORY_CREATE_FAILED);
        }
    }

    /**
     * 更新分类(后台, 管理员专用)
     *
     * @param id       分类ID
     * @param category 分类信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        // 检查分类是否存在
        Category existingCategory = categoryService.getCategoryById(id);
        if (existingCategory == null) {
            return Result.error(ResponseCode.CATEGORY_NOT_FOUND);
        }

        category.setId(id);
        boolean success = categoryService.updateCategory(category);
        if (success) {
            return Result.success(category);
        } else {
            return Result.error(ResponseCode.CATEGORY_UPDATE_FAILED);
        }
    }

    /**
     * 删除分类(后台, 管理员专用)
     *
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        // 检查分类是否存在
        Category existingCategory = categoryService.getCategoryById(id);
        if (existingCategory == null) {
            return Result.error(ResponseCode.CATEGORY_NOT_FOUND);
        }

        boolean success = categoryService.deleteCategory(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.CATEGORY_DELETE_FAILED);
        }
    }
}
