package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.Category;
import java.util.List;

/**
 * 分类Service接口
 */
public interface CategoryService {
    /**
     * 根据ID查询分类
     * @param id 分类ID
     * @return 分类对象
     */
    Category getCategoryById(Long id);
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<Category> getAllCategories();
    
    /**
     * 分页获取分类
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分类列表
     */
    List<Category> getCategoriesByPage(int pageNum, int pageSize);
    
    /**
     * 获取分类总数
     * @return 分类总数
     */
    long getCategoryCount();
    
    /**
     * 根据父分类ID获取子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<Category> getSubCategories(Long parentId);
    
    /**
     * 创建分类
     * @param category 分类对象
     * @return 创建结果
     */
    boolean createCategory(Category category);
    
    /**
     * 更新分类
     * @param category 分类对象
     * @return 更新结果
     */
    boolean updateCategory(Category category);
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    boolean deleteCategory(Long id);
    
    /**
     * 更新分类的文章数量
     * @param id 分类ID
     * @param increment 增量 (正数或负数) 
     * @return 更新结果
     */
    boolean updateArticleCount(Long id, Integer increment);
}