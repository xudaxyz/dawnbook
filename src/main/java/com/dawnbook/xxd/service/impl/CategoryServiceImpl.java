package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.mapper.CategoryMapper;
import com.dawnbook.xxd.service.CategoryService;
import com.dawnbook.xxd.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 分类Service实现类
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    private final RedisUtils redisUtils;

    @Override
    public Category getCategoryById(Long id) {
        // 生成缓存键
        String key = "category:" + id;
        // 先从缓存中获取
        Category category = redisUtils.get(key, new TypeReference<>() {});
        if (category != null) {
            return category;
        }
        // 缓存不存在，从数据库查询
        category = categoryMapper.selectById(id);
        // 将查询到的数据放入缓存
        if (category != null) {
            redisUtils.set(key, category, 7, TimeUnit.DAYS);
        }
        return category;
    }

    @Override
    public List<Category> getAllCategories() {
        //先从缓存中获取
        String key = "allCategories";
        List<Category> categories = redisUtils.get(key, new TypeReference<>() {});
        if (categories != null && !categories.isEmpty()) {
            return categories;
        }
        categories = categoryMapper.selectAll();
        // 将查询到的数据放入缓存中
        if (categories != null && !categories.isEmpty()) {
            redisUtils.set(key, categories, 30, TimeUnit.DAYS);
        }

        return categories;
    }

    @Override
    public List<Category> getSubCategories(Long parentId) {
        // 生成缓存键
        String key = "subCategories:" + parentId;
        // 先从缓存中获取
        List<Category> categories = redisUtils.get(key, new TypeReference<>() {});
        if (categories != null) {
            return categories;
        }
        // 缓存不存在，从数据库查询
        categories = categoryMapper.selectByParentId(parentId);
        // 将查询到的数据放入缓存
        if (categories != null) {
            redisUtils.set(key, categories, 7, TimeUnit.DAYS);
        }
        return categories;
    }

    @Override
    public boolean createCategory(Category category) {
        // 设置默认值
        category.setStatus(DawnConstant.ENABLED);
        category.setArticleCount(0L);
        category.setParentId(0L);
        category.setSort(0);
        category.setDeleted(DawnConstant.NOT_DELETED);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        
        boolean result = categoryMapper.insert(category) > 0;
        if (result) {
            // 创建分类后清除相关缓存, 确保数据一致性
            redisUtils.delete("allCategories");
            redisUtils.delete("categoryCount");
            // 如果是子分类，清除对应父分类的子分类缓存
            if (category.getParentId() != null && category.getParentId() > 0) {
                redisUtils.delete("subCategories:" + category.getParentId());
            }
        }
        return result;
    }

    @Override
    public boolean updateCategory(Category category) {
        category.setUpdateTime(LocalDateTime.now());
        
        boolean result = categoryMapper.update(category) > 0;
        if (result) {
            // 更新分类后清除相关缓存, 确保数据一致性
            redisUtils.delete("allCategories");
            redisUtils.delete("categoryCount");
            // 清除该分类的缓存
            redisUtils.delete("category:" + category.getId());
            // 清除该分类的子分类缓存
            redisUtils.delete("subCategories:" + category.getId());
            // 如果是子分类，清除对应父分类的子分类缓存
            if (category.getParentId() != null && category.getParentId() > 0) {
                redisUtils.delete("subCategories:" + category.getParentId());
            }
            // 清除分页缓存
            redisUtils.deletePattern("categories:page:*");
        }
        return result;
    }

    @Transactional
    @Override
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        List<Category> subCategories = categoryMapper.selectByParentId(id);
        if (subCategories != null && !subCategories.isEmpty()) {
            // 可以选择级联删除或抛出异常
            // 这里选择抛出异常, 提示用户先删除子分类
            throw new RuntimeException("该分类下存在子分类, 请先删除子分类");
        }
        
        // 执行软删除
        Category updateCategory = new Category();
        updateCategory.setId(id);
        updateCategory.setDeleted(0);
        updateCategory.setUpdateTime(LocalDateTime.now());
        boolean result = categoryMapper.update(updateCategory) > 0;
        
        if (result) {
            // 删除分类后清除相关缓存, 确保数据一致性
            redisUtils.delete("allCategories");
            redisUtils.delete("categoryCount");
            // 清除该分类的缓存
            redisUtils.delete("category:" + id);
            // 清除该分类的子分类缓存
            redisUtils.delete("subCategories:" + id);
            // 获取分类信息，检查是否为子分类
            Category category = categoryMapper.selectById(id);
            if (category != null && category.getParentId() != null && category.getParentId() > 0) {
                // 如果是子分类，清除对应父分类的子分类缓存
                redisUtils.delete("subCategories:" + category.getParentId());
            }
            // 清除分页缓存
            redisUtils.deletePattern("categories:page:*");
        }
        return result;
    }

    @Override
    public List<Category> getCategoriesByPage(int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 生成缓存键
        String key = "categories:page:" + pageNum + ":size:" + pageSize;
        // 先从缓存中获取
        List<Category> categories = redisUtils.get(key, new TypeReference<>() {});
        if (categories != null) {
            return categories;
        }
        // 缓存不存在，从数据库查询
        categories = categoryMapper.selectByPage(offset, pageSize);
        // 将查询到的数据放入缓存，缓存时间1小时
        if (categories != null) {
            redisUtils.set(key, categories, 1, TimeUnit.HOURS);
        }
        return categories;
    }

    @Override
    public long getCategoryCount() {
        // 生成缓存键
        String key = "categoryCount";
        // 先从缓存中获取
        Long count = redisUtils.get(key, new TypeReference<>() {});
        if (count != null) {
            return count;
        }
        // 缓存不存在，从数据库查询
        count = categoryMapper.countAll();
        // 将查询到的数据放入缓存，缓存时间1小时
        redisUtils.set(key, count, 1, TimeUnit.HOURS);
        return count;
    }

    @Override
    public boolean updateArticleCount(Long id, Integer increment) {
        // 验证参数
        if (id == null || increment == null) {
            return false;
        }
        // 执行更新
        int result = categoryMapper.updateArticleCount(id, increment);
        // 清除相关缓存
        redisUtils.delete("allCategories");
        redisUtils.delete("category:" + id);
        redisUtils.delete("subCategories:*");
        redisUtils.delete("categoryCount");
        redisUtils.deletePattern("categories:page:*");
        return result > 0;
    }
}