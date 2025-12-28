package com.dawnbook.xxd.converter;

import com.dawnbook.xxd.dto.ArticleTagDTO;
import com.dawnbook.xxd.entity.model.Article;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 文章标签查询对象到文章对象的转换器
 */
@Mapper(componentModel = "spring")
public interface ArticleTagDTOConverter {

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
     * 将ArticleTagDTO转换为Article
     *
     * @param articleTagDTO 文章标签查询对象
     * @return 文章对象
     */
    @Mapping(source = "articleStatus", target = "status")
    Article toArticle(ArticleTagDTO articleTagDTO);
}
