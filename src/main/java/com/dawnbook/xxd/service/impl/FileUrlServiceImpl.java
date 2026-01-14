package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.vo.ArticleDetailVO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.FileUrlService;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import com.dawnbook.xxd.config.MinioProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件URL服务实现类
 * 处理所有类型文件的URL转换逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUrlServiceImpl implements FileUrlService {

    private final MinioProperties minioProperties;

    public static final String PREFIX_URL = "http://";
    public static final String PREFIX_URLS = "https://";

    @Override
    public String convertToFullUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return fileUrl;
        }

        // 如果已经是完整URL, 直接返回
        if (fileUrl.startsWith(PREFIX_URL) || fileUrl.startsWith(PREFIX_URLS)) {
            return fileUrl;
        }

        // 构建完整的Minio访问URL
        // 格式: <minio-endpoint>/<bucket-name>/<file-url>
        return minioProperties.getEndpoint() + "/" + minioProperties.getBucketName() + "/" + fileUrl;
    }

    @Override
    public void ensureUserAvatarIsFullUrl(User user) {
        if (user == null) {
            return;
        }

        String fullAvatarUrl = convertToFullUrl(user.getAvatar());
        user.setAvatar(fullAvatarUrl);
    }

    @Override
    public void ensureCommentAvatarsAreFullUrl(List<ArticleCommentVO> comments) {
        if (comments == null || comments.isEmpty()) {
            return;
        }

        for (ArticleCommentVO comment : comments) {
            if (comment == null) {
                continue;
            }
            // 转换当前评论的头像
            String fullAvatarUrl = convertToFullUrl(comment.getAvatar());
            comment.setAvatar(fullAvatarUrl);

            // 递归处理回复评论的头像
            if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
                ensureCommentAvatarsAreFullUrl(comment.getReplies());
            }
        }
    }

    @Override
    public void ensureImagesAreFullUrl(List<ArticleUserVO> ArticleUserVOList) {
        if (ArticleUserVOList == null || ArticleUserVOList.isEmpty()) {
            return;
        }
        for (ArticleUserVO ArticleUserVO : ArticleUserVOList) {
            if (ArticleUserVO == null) {
                continue;
            }
            // 转换当前评论的头像
            String fullAvatarUrl = convertToFullUrl(ArticleUserVO.getAvatar());
            String coverImageUrl = convertToFullUrl(ArticleUserVO.getCoverImage());
            ArticleUserVO.setAvatar(fullAvatarUrl);
            ArticleUserVO.setCoverImage(coverImageUrl);
        }
    }

    @Override
    public void ensureArticleCoverIsFullUrl(Article article) {
        if (article == null) {
            return;
        }

        String fullCoverUrl = convertToFullUrl(article.getCoverImage());
        article.setCoverImage(fullCoverUrl);
    }

    @Override
    public void ensureArticleDetailCoverIsFullUrl(ArticleDetailVO articleDetailVO) {
        if (articleDetailVO == null) {
            return;
        }

        String fullCoverUrl = convertToFullUrl(articleDetailVO.getCoverImage());
        articleDetailVO.setCoverImage(fullCoverUrl);
    }

    @Override
    public void ensureArticleDetailUserAvatarIsFullUrl(ArticleDetailVO articleDetailVO) {
        if (articleDetailVO == null) {
            return;
        }

        String fullCoverUrl = convertToFullUrl(articleDetailVO.getAvatar());
        articleDetailVO.setAvatar(fullCoverUrl);
    }
}