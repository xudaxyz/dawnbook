package com.dawnbook.xxd.service;

import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import com.dawnbook.xxd.vo.ArticleDetailVO;

import java.util.List;

/**
 * 文件URL服务接口
 * 处理所有类型文件的URL转换逻辑
 */
public interface FileUrlService {
    /**
     * 将单个文件URL转换为完整的预签名URL
     * @param fileUrl 文件URL(可能是短路径或完整URL)
     * @return 完整的预签名URL
     */
    String convertToFullUrl(String fileUrl);

    /**
     * 确保User对象中的头像字段是完整的预签名URL
     * @param user 用户对象
     */
    void ensureUserAvatarIsFullUrl(User user);

    /**
     * 确保评论列表中所有评论(包括递归的回复)的头像都是完整的预签名URL
     * @param articleCommentVOList 评论列表
     */
    void ensureCommentAvatarsAreFullUrl(List<ArticleCommentVO> articleCommentVOList);

    /**
     * 确保ArticleUserVO中User对象中的头像字段是完整的预签名URL
     * @param ArticleUserVOList 文章用户查询对象列表
     */
    void ensureUserAvatarsAreFullUrl(List<ArticleUserVO> ArticleUserVOList);

    /**
     * 确保Article对象中的封面图字段是完整的预签名URL
     * @param article 文章对象
     */
    void ensureArticleCoverIsFullUrl(Article article);

    /**
     * 确保ArticleDetailVO中的封面图字段是完整的预签名URL
     * @param articleDetailVO 文章详情VO
     */
    void ensureArticleDetailCoverIsFullUrl(ArticleDetailVO articleDetailVO);

    /**
     * 确保ArticleDetailVO中的用户头像字段是完整的预签名URL
     * @param articleDetailVO 文章详情VO
     */
    void ensureArticleDetailUserAvatarIsFullUrl(ArticleDetailVO articleDetailVO);
}