package com.dawnbook.xxd.converter;

import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.vo.ArticleDetailVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * 文章详情查询对象到文章详情VO的转换器
 */
@Mapper(componentModel = "spring")
public interface ArticleDetailVOConverter {

    /**
     * 将Integer转换为Boolean
     * 0表示false，1表示true
     *
     * @param value Integer值
     * @return Boolean值
     */
    default Boolean map(Integer value) {
        return value != null ? (value == 1) : null;
    }
    
    /**
     * 将Boolean转换为Integer
     * 0表示false，1表示true
     *
     * @param value Boolean值
     * @return Integer值
     */
    default Integer map(Boolean value) {
        return value != null ? (value ? 1 : 0) : null;
    }

    /**
     * 将ArticleDetailDTO转换为ArticleDetailVO
     *
     * @param article 文章实体对象
     * @return 文章详情VO
     */
    @Mapping(source = "status", target = "articleStatus")
    @Mapping(source = "collectCount", target = "articleCollectCount")
    ArticleDetailVO toArticleDetailVO(Article article);

    /**
     * 将User实体对象转换为ArticleDetailVO
     *
     * @param user 用户实体对象
     * @return 文章详情VO
     */
    @Mapping(source = "id", target = "userId")
    ArticleDetailVO toArticleDetailVO(User user);


    /**
     * 更新文章详情VO中的用户信息
     * @param articleDetailVO 文章详情VO
     * @param user 用户实体对象
     */
    @Mapping(source = "id", target = "userId")
    void updateUserInfo(@MappingTarget ArticleDetailVO articleDetailVO, User user);

    /**
     * 更新文章详情VO中的文章信息
     * @param articleDetailVO 文章详情VO
     * @param article 文章实体对象
     */
    @Mapping(source = "status", target = "articleStatus")
    void updateArticleInfo(@MappingTarget ArticleDetailVO articleDetailVO, Article article);
}