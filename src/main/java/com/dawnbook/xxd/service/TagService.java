package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.Tag;
import java.util.List;

/**
 * 标签Service接口
 */
public interface TagService {
    /**
     * 根据ID查询标签
     * @param id 标签ID
     * @return 标签对象
     */
    Tag getTagById(Long id);
    
    /**
     * 根据名称查询标签
     * @param name 标签名称
     * @return 标签对象
     */
    Tag getTagByName(String name);
    
    /**
     * 获取所有标签
     * @return 标签列表
     */
    List<Tag> getAllTags();
    
    /**
     * 创建标签
     * @param tag 标签对象
     * @return 创建结果
     */
    boolean createTag(Tag tag);
    
    /**
     * 更新标签
     * @param tag 标签对象
     * @return 更新结果
     */
    boolean updateTag(Tag tag);
    
    /**
     * 删除标签
     * @param id 标签ID
     * @return 删除结果
     */
    boolean deleteTag(Long id);
    
    /**
     * 批量获取标签
     * @param ids 标签ID列表
     * @return 标签列表
     */
    List<Tag> getTagsByIds(List<Long> ids);

    /**
     * 根据文章ID获取标签列表
     * @param articleId 文章ID
     * @return 标签列表
     */
    List<Tag> listArticleTagsByArticleId(Long articleId);
    
    /**
     * 分页获取标签
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 标签列表
     */
    List<Tag> getTagsByPage(int pageNum, int pageSize);
    
    /**
     * 获取标签总数
     * @return 标签总数
     */
    long getTagCount();

}