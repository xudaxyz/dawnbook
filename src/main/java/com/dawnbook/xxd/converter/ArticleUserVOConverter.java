package com.dawnbook.xxd.converter;

import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 文章用户查询对象到文章对象的转换器
 */
@Mapper(componentModel = "spring")
public interface ArticleUserVOConverter {

    /**
     * 将Article转换为ArticleTagDTO
     *
     * @param article 文章对象
     * @return 文章标签查询对象
     */
    @Mapping(source = "id", target = "articleId")
    @Mapping(source = "status", target = "articleStatus")
    ArticleUserVO toArticle(Article article);

    /**
     * 将Article转换为ArticleTagDTO
     *
     * @param articles 文章对象列表
     * @return 文章标签查询对象
     */
    List<ArticleUserVO> toArticleList(List<Article> articles);

    /**
     * 将User转换为ArticleUserVO
     *
     * @param user 用户对象
     * @return 文章用户查询对象
     */
    @Mapping(source = "id", target = "userId")
    ArticleUserVO toUser(User user);

    /**
     * 将User信息更新到ArticleUserVO中
     *
     * @param ArticleUserVO 文章用户查询对象
     * @param user           用户对象
     */
    void updateArticleUser(@MappingTarget ArticleUserVO ArticleUserVO, User user);

}
