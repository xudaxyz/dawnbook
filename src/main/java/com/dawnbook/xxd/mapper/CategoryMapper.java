package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类Mapper接口
 */
@Mapper
public interface CategoryMapper {
    /**
     * 根据ID查询分类
     * @param id 分类ID
     * @return 分类对象
     */
    Category selectById(Long id);


    /**
     * 根据ID列表查询分类列表
     * @param categoryIds 分类ID列表
     * @return 分类列表
     */
    List<Category> selectByIds(@Param("categoryIds") List<Long> categoryIds);
    
    /**
     * 查询所有分类
     * @return 分类列表
     */
    List<Category> selectAll();
    
    /**
     * 根据父分类ID查询子分类
     * @param parentId 父分类ID
     * @return 分类列表
     */
    List<Category> selectByParentId(Long parentId);
    
    /**
     * 新增分类
     * @param category 分类对象
     * @return 影响行数
     */
    int insert(Category category);
    
    /**
     * 更新分类信息
     * @param category 分类对象
     * @return 影响行数
     */
    int update(Category category);
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 影响行数
     */
    int deleteById(Long id);
    
    /**
     * 分页查询分类
     * @param offset 偏移量
     * @param pageSize 每页大小
     * @return 分类列表
     */
    List<Category> selectByPage(int offset, int pageSize);
    
    /**
     * 查询分类总数
     * @return 分类总数
     */
    long countAll();
    
    /**
     * 更新分类的文章数量
     * @param id 分类ID
     * @param increment 增量 (正数或负数) 
     * @return 影响行数
     */
    int updateArticleCount(@Param("id") Long id, @Param("increment") Integer increment);
}