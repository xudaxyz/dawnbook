package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.Tag;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 标签Mapper接口
 */
@Mapper
public interface TagMapper {
    /**
     * 根据ID查询标签
     * @param id 标签ID
     * @return 标签对象
     */
    Tag selectById(Long id);
    
    /**
     * 根据名称查询标签
     * @param name 标签名称
     * @return 标签对象
     */
    Tag selectByName(String name);
    
    /**
     * 查询所有标签
     * @return 标签列表
     */
    List<Tag> selectAll();
    
    /**
     * 新增标签
     * @param tag 标签对象
     * @return 影响行数
     */
    int insert(Tag tag);
    
    /**
     * 更新标签信息
     * @param tag 标签对象
     * @return 影响行数
     */
    int update(Tag tag);
    
    /**
     * 删除标签
     * @param id 标签ID
     * @return 影响行数
     */
    int deleteById(Long id);
    
    /**
     * 更新标签使用次数
     * @param id 标签ID
     * @return 影响行数
     */
    int updateUseCount(Long id);
    
    /**
     * 分页查询标签
     * @param offset 偏移量
     * @param pageSize 每页大小
     * @return 标签列表
     */
    List<Tag> selectByPage(int offset, int pageSize);
    
    /**
     * 查询标签总数
     * @return 标签总数
     */
    long countAll();
}