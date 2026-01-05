package com.dawnbook.xxd.converter;

import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.vo.ArticleManageVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 文章管理视图对象转换器
 */
@Mapper(componentModel = "spring")
public interface ArticleManageVOConverter {


    @Mapping(source = "status", target = "articleStatus")
    @Mapping(source = "collectCount", target = "articleCollectCount")
    ArticleManageVO articleTo(Article article);


    List<ArticleManageVO> articleToList(List<Article> articles);


    @Mapping(source = "id", target = "userId")
    ArticleManageVO userTo(User user);


    @Mapping(source = "id", target = "userId")
    void updateUser(@MappingTarget ArticleManageVO articleManageVO, User user);

    @Mapping(source = "id", target = "categoryId")
    @Mapping(source = "name", target = "categoryName")
    ArticleManageVO categoryTo(Category category);

    @Mapping(source = "id", target = "categoryId")
    @Mapping(source = "name", target = "categoryName")
    void updateCategory(@MappingTarget ArticleManageVO articleManageVO, Category category);


}
