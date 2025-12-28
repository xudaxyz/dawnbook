package com.dawnbook.xxd.converter;

import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 评论查询对象到评论VO的转换器
 */
@Mapper(componentModel = "spring")
public interface CommentVOConverter {

    /**
     * 将Comment实体对象转换为ArticleCommentVO
     * *****重要:由于mapStruct对列表的转换时无法获取映射字段的信息, 因此需要显式定义单个对象的转换的字段映射*****
     *
     * @param comment 评论实体对象
     * @return 文章评论VO
     */
    @Mapping(source = "id", target = "commentId")
    @Mapping(source = "status", target = "commentStatus")
    @Mapping(source = "createTime", target = "commentCreateTime")
    @Mapping(source = "updateTime", target = "commentUpdateTime")
    ArticleCommentVO toArticleCommentVO(Comment comment);

    /**
     * 将Comment列表转换为ArticleCommentVO列表
     *
     * @param comments 评论对象列表
     * @return 文章评论VO列表
     */
    @Mapping(source = "id", target = "commentId")
    @Mapping(source = "status", target = "commentStatus")
    @Mapping(source = "createTime", target = "commentCreateTime")
    @Mapping(source = "updateTime", target = "commentUpdateTime")
    List<ArticleCommentVO> toArticleCommentVOList(List<Comment> comments);

    /**
     * 更新ArticleCommentVO中的评论信息
     *
     * @param articleCommentVO 文章评论VO对象
     * @param comment          评论对象
     */
    @Mapping(source = "id", target = "commentId")
    @Mapping(source = "status", target = "commentStatus")
    @Mapping(source = "createTime", target = "commentCreateTime")
    @Mapping(source = "updateTime", target = "commentUpdateTime")
    void updateCommentsInfo(@MappingTarget ArticleCommentVO articleCommentVO, Comment comment);


    /**
     * 将User对象转换为ArticleCommentVO对象
     *
     * @param user 用户对象
     * @return 文章评论VO对象
     */
    @Mapping(source = "id", target = "userId")
    @Mapping(source = "status", target = "userStatus")
    ArticleCommentVO toArticleCommentVO(User user);

    /**
     * 更新ArticleCommentVO中的用户信息
     *
     * @param articleCommentVO 文章评论VO对象
     * @param user             用户对象
     */
    @Mapping(source = "id", target = "userId")
    @Mapping(source = "status", target = "userStatus")
    void updateUserInfo(@MappingTarget ArticleCommentVO articleCommentVO, User user);


}