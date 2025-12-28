package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类Controller(前台)
 */
@Slf4j
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 根据ID获取分类(前台)
     *
     * @param id 分类 ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.error(ResponseCode.CATEGORY_NOT_FOUND);
        }
        return Result.success(category);
    }

    /**
     * 获取所有分类(前台)
     *
     * @return 分类列表
     */
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 根据父分类ID获取子分类(前台)
     *
     * @param parentId 父分类 ID
     * @return 子分类列表
     */
    @GetMapping("/sub/{parentId}")
    public Result<List<Category>> getSubCategories(@PathVariable Long parentId) {
        List<Category> categories = categoryService.getSubCategories(parentId);
        return Result.success(categories);
    }
}
