package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.ArticleStatus;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.converter.ArticleDetailVOConverter;
import com.dawnbook.xxd.converter.ArticleManageVOConverter;
import com.dawnbook.xxd.converter.ArticleUserVOConverter;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleMapper;
import com.dawnbook.xxd.mapper.ArticleTagMapper;
import com.dawnbook.xxd.mapper.CategoryMapper;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.service.ArticleTagService;
import com.dawnbook.xxd.service.FileUrlService;
import com.dawnbook.xxd.service.UserService;
import com.dawnbook.xxd.util.RedisUtil;
import com.dawnbook.xxd.vo.ArticleDetailVO;
import com.dawnbook.xxd.vo.ArticleManageVO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.vo.PendingArticleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 文章Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final CategoryMapper categoryMapper;

    private final UserService userService;
    private final ArticleTagService articleTagService;
    private final FileUrlService fileUrlService;

    private final RedisUtil redisUtil;
    private final ArticleDetailVOConverter articleDetailVOConverter;
    private final ArticleUserVOConverter ArticleUserVOConverter;
    private final ArticleManageVOConverter articleManageVOConverter;

    // 缓存键前缀
    private static final String ARTICLE_CACHE_PREFIX = "article:";
    private static final String ARTICLE_LIST_CACHE_PREFIX = "article_list:";
    private static final String USER_ARTICLE_LIST_CACHE_PREFIX = "article_list:user:";
    private static final String LATEST_ARTICLE_LIST_CACHE_PREFIX = "article_list:latest:";
    private static final String USER_LATEST_ARTICLE_LIST_CACHE_PREFIX = "article_list:user_latest:";
    private static final String USER_POPULAR_ARTICLE_LIST_CACHE_PREFIX = "article_list:user_popular:";
    private static final String POPULAR_ARTICLE_LIST_CACHE_PREFIX = "article_list:popular:";
    private static final String SEARCH_ARTICLE_LIST_CACHE_PREFIX = "article_list:search:";
    private static final String HOT_ARTICLES_CACHE_KEY = "hot_articles";
    private static final String INDEX_ARTICLE_LIST_CACHE_PREFIX = "index_article_list:";
    private final UserMapper userMapper;

    /**
     * 根据文章ID获取文章全部内容
     *
     * @param id 文章ID
     * @return 文章实体类
     */
    @Override
    public Article getArticleById(Long id) {
        if (id == null) {
            return null;
        }

        String cacheKey = ARTICLE_CACHE_PREFIX + id;

        // 先从缓存中获取
        Article article = redisUtil.get(cacheKey, Article.class);
        if (article != null) {
            // 确保封面图片URL是完整的
            fileUrlService.ensureArticleCoverIsFullUrl(article);
            return article;
        }

        // 缓存未命中, 从数据库查询
        article = articleMapper.selectById(id);
        if (article != null) {
            // 确保封面图片URL是完整的
            fileUrlService.ensureArticleCoverIsFullUrl(article);
            // 设置缓存, 过期时间1天
            redisUtil.set(cacheKey, article, 1, TimeUnit.DAYS);
        }
        return article;
    }


    /**
     * 获取文章详情内容,包括文章详情, 文章作者信息, 文章标签信息, 文章分类信息
     *
     * @param articleId 文章ID, 用于标识需要获取的具体文章
     * @return 文章详情VO
     */
    @Override
    public ArticleDetailVO getArticleDetail(Long articleId) {
        if (articleId == null) {
            return null;
        }

        // 获取文章详情
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return null;
        }

        try {
            // 确保封面图片URL是完整的
            fileUrlService.ensureArticleCoverIsFullUrl(article);

            // 转换为ArticleDetailVO
            ArticleDetailVO articleDetailVO = articleDetailVOConverter.toArticleDetailVO(article);

            // 获取文章分类信息
            if (article.getCategoryId() != null) {
                Category category = categoryMapper.selectById(article.getCategoryId());
                if (category != null) {
                    articleDetailVO.setCategoryName(category.getName());
                }
            }

            // 获取文章作者信息, 并更新到ArticleDetailVO中
            Long userId = article.getUserId();
            User user = userService.getUserById(userId);
            articleDetailVOConverter.updateUserInfo(articleDetailVO, user);

            // 获取文章标签
            List<Tag> tags = articleTagMapper.selectByArticleId(articleId);
            if (tags != null && !tags.isEmpty()) {
                articleDetailVO.setTagList(tags);
            }

            return articleDetailVO;
        } catch (Exception e) {
            log.error("获取文章详情失败, 文章ID: {}", articleId, e);
            throw new BusinessException(ResponseCode.ARTICLE_DETAIL_GET_FAILED);
        }
    }


    /**
     * 获取文章数量
     *
     * @param queryDTO 查询条件
     * @return 文章数量
     */
    @Override
    public int countArticles(ArticleQueryDTO queryDTO) {
        try {
            // 获取文章总数
            return articleMapper.selectTotalByQuery(queryDTO);
        } catch (Exception e) {
            log.error("统计文章数量失败, 查询条件: {}", queryDTO, e);
            throw new BusinessException(ResponseCode.ARTICLE_COUNT_FAILED);
        }
    }

    /**
     * 创建文章
     *
     * @param article 文章对象
     * @param tagList 文章标签列表
     * @return 是否创建成功
     */
    @Override
    @Transactional
    public boolean createArticle(Article article, List<Tag> tagList) {
        if (article == null) {
            throw new BusinessException(ResponseCode.ARTICLE_CREATE_FAILED);
        }

        // 设置默认值
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setCommentCount(0L);
        article.setCollectCount(0L);
        article.setShareCount(0L);
        article.setDeleted(DawnConstant.NOT_DELETED);
        LocalDateTime now = LocalDateTime.now();
        article.setCreateTime(now);
        article.setUpdateTime(now);
        article.setLastEditTime(now);

        // 文章状态为已发布时才设置发布日期
        if (ArticleStatus.PUBLISHED.equals(article.getStatus())) {
            article.setPublishTime(now);
        }

        // 插入文章
        int result = articleMapper.insert(article);
        if (result <= 0) {
            return false;
        }

        // 更新用户的文章数量
        userService.updateUserArticleCount(article.getUserId(), 1);

        // 处理标签关联
        if (tagList != null && !tagList.isEmpty()) {
            articleTagService.createArticleTags(article.getId(), article.getUserId(), tagList);
        }

        // 清除相关缓存：文章列表、热门文章、最新文章、用户文章等
        clearArticleListCache();
        clearUserArticleCache(article.getUserId());

        return true;
    }

    @Override
    @Transactional
    public boolean updateArticle(Article article, List<Tag> tagList) {
        // 获取当前文章状态
        Article existingArticle = articleMapper.selectById(article.getId());
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 更新时间相关字段
        LocalDateTime now = LocalDateTime.now();
        article.setUpdateTime(now);
        article.setLastEditTime(now);

        // 如果文章状态从草稿变为已发布, 设置发布时间
        if (!ArticleStatus.PUBLISHED.equals(existingArticle.getStatus())
                && ArticleStatus.PUBLISHED.equals(article.getStatus())
                && article.getPublishTime() == null) {
            article.setPublishTime(now);
        }

        // 更新文章基本信息
        int result = articleMapper.update(article);
        if (result <= 0) {
            return false;
        }

        // ArticleTagService处理标签关联
        articleTagService.updateArticleTags(article.getId(), article.getUserId(), tagList);

        // 清除相关缓存: 文章详情、文章列表、热门文章、最新文章、用户文章等
        clearArticleCache(article.getId(), article.getUserId());

        return true;
    }

    /**
     * 删除文章(逻辑删除)
     *
     * @param articleId 文章ID
     * @return 删除结果
     */
    @Override
    @Transactional
    public boolean deleteArticle(Long articleId) {
        // 获取文章信息, 用于更新用户文章数量和清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }

        // 更新文章状态为:移至回收站
        int result = articleMapper.updateArticleStatus(articleId, ArticleStatus.RECYCLE);
        if (result <= 0) {
            return false;
        }

        // 更新用户的文章数量
        userService.updateUserArticleCount(existingArticle.getUserId(), -1);

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        return true;
    }

    @Override
    @Transactional
    public boolean permanentlyDeleteArticle(Long articleId) {
        // 获取文章信息, 用于更新用户文章数量和清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }

        // 彻底删除文章(物理删除)
        int result = articleMapper.permanentlyDelete(articleId);
        if (result <= 0) {
            return false;
        }

        // 删除文章标签关联
        articleTagMapper.deleteByArticleId(articleId);

        // 更新用户的文章数量
        userMapper.updateArticleCount(existingArticle.getUserId(), -1);

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        return true;
    }


    @Override
    @Transactional
    public boolean setArticleTop(Long articleId, boolean top) {
        // 获取文章信息, 用于清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }
        int isTop = top ? 1 : 0;
        int result = articleMapper.setArticleTop(articleId, isTop);
        if (result <= 0) {
            return false;
        }

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        return true;
    }

    @Override
    public void increaseViewCount(Long articleId) {
        // 增加文章浏览量
        articleMapper.updateViewCount(articleId);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE_PREFIX + articleId);
    }

    @Override
    public void updateLikeCount(Long articleId, int increment) {
        // 更新文章点赞数
        articleMapper.updateLikeCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE_PREFIX + articleId);
    }

    @Override
    public void updateCommentCount(Long articleId, int increment) {
        // 更新文章评论数
        articleMapper.updateCommentCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE_PREFIX + articleId);
    }

    @Override
    public void updateShareCount(Long articleId, int increment) {
        // 更新文章分享数
        articleMapper.updateShareCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE_PREFIX + articleId);
    }


    @Override
    public List<Article> getArticlesByQuery(ArticleQueryDTO queryDTO) {
        // TODO 暂时这样写
        return getArticlesByQuery(queryDTO, false);
    }


    @Override
    public boolean existsArticleById(Long articleId) {
        if (articleId == null) {
            return false;
        }
        return articleMapper.existsById(articleId);
    }

    @Override
    public boolean restoreArticle(Long articleId) {
        int result = articleMapper.updateArticleStatus(articleId, ArticleStatus.PUBLISHED);
        return result > 0;
    }

    @Override
    public List<ArticleUserVO> getArticlesByType(String articleType, int pageSize, int pageNum) {
        ArticleQueryDTO articleQueryDTO = new ArticleQueryDTO();
        if (articleType != null) {
            // TODO 补充查询条件
            articleQueryDTO.setArticleType(articleType);
            if (articleType.equals("recommend") || articleType.equals("hot")) {
                return getArticleUserVOByQuery(articleQueryDTO, true);
            }
        }
        return getArticleUserVOByQuery(articleQueryDTO, false);
    }

    @Override
    public List<ArticleUserVO> getArticleUsersByCategory(Long categoryId, int pageSize, int pageNum) {
        ArticleQueryDTO articleQueryDTO = new ArticleQueryDTO();
        // 如果categoryId为0, 则表示查询所有文章
        if (categoryId == 0) {
            categoryId = null;
        }
        articleQueryDTO.setCategoryId(categoryId);
        articleQueryDTO.setPageSize(pageSize);
        articleQueryDTO.setPageNum(pageNum);
        return getArticleUserVOByQuery(articleQueryDTO, true);
    }

    @Override
    public List<ArticleUserVO> getArticleUsersByTag(Long tagId, int pageSize, int pageNum) {
        // TODO 待实现
        return List.of();
    }

    @Override
    public List<ArticleUserVO> getArticlesList(ArticleQueryDTO queryDTO) {
        return getArticleUserVOByQuery(queryDTO, false);
    }

    @Override
    public List<ArticleManageVO> getArticleManageList(ArticleQueryDTO queryDTO) {
        if (queryDTO == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }
        Integer pageSize = queryDTO.getPageSize();
        int offset = (queryDTO.getPageNum() - 1) * pageSize;
        List<Article> articles = articleMapper.selectByQueryWithPagination(queryDTO, offset, pageSize);
        List<Long> userIdList = articles.stream().map(Article::getUserId).distinct().toList();
        List<User> users = userMapper.selectByIds(userIdList);

        List<ArticleManageVO> articleManageVOList = articleManageVOConverter.articleToList(articles);
        // 将users转换为map
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, user -> user));
        articleManageVOList.forEach(articleManageVO -> {
            User user = userMap.get(articleManageVO.getUserId());
            // 确保用户头像
            fileUrlService.ensureUserAvatarIsFullUrl(user);
            articleManageVOConverter.updateUser(articleManageVO, user);
        });

        List<Long> categoryIds = articles.stream().map(Article::getCategoryId).distinct().toList();
        List<Category> categories = categoryMapper.selectByIds(categoryIds);

        Map<Long, Category> categoryMap = categories.stream().collect(Collectors.toMap(Category::getId, category -> category));
        articleManageVOList.forEach(articleManageVO -> {
            Category category = categoryMap.get(articleManageVO.getCategoryId());
            articleManageVOConverter.updateCategory(articleManageVO, category);
        });

        return articleManageVOList;
    }

    @Override
    public List<PendingArticleVO> getPendingArticles(AuditArticleQueryDTO auditArticleQueryDTO) {

        Integer pageNum = auditArticleQueryDTO.getPageNum();
        Integer pageSize = auditArticleQueryDTO.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        return articleMapper.selectPendingArticles(auditArticleQueryDTO, offset, pageSize);
    }

    @Override
    public int getPendingArticlesCount(AuditArticleQueryDTO auditArticleQueryDTO) {
        return articleMapper.selectPendingArticlesCount(auditArticleQueryDTO);
    }

    @Override
    public List<ArticleUserVO> searchArticles(ArticleQueryDTO articleQueryDto) {
        return getArticleUserVOByQuery(articleQueryDto, false);
    }


    @Override
    public int getTotalArticlesByQuery(ArticleQueryDTO queryDTO) {
        return countArticles(queryDTO);
    }


    @Override
    public List<Article> getArticlesByUserId(Long userId) {
        return articleMapper.selectByUserId(userId);
    }

    /**
     * 根据查询条件获取文章列表
     *
     * @param articleQueryDTO 查询条件
     * @param useCache        是否使用缓存
     * @return 文章列表
     */
    private List<Article> getArticlesByQuery(ArticleQueryDTO articleQueryDTO, boolean useCache) {
        if (articleQueryDTO == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }

        Integer pageSize = articleQueryDTO.getPageSize();
        int offset = (articleQueryDTO.getPageNum() - 1) * pageSize;

        // 如果不使用缓存, 直接查询数据库
        if (!useCache) {
            return articleMapper.selectByQueryWithPagination(articleQueryDTO, offset, pageSize);
        }

        String articleType = articleQueryDTO.getArticleType();
        Long categoryId = articleQueryDTO.getCategoryId();
        Long userId = articleQueryDTO.getUserId();
        Integer status = articleQueryDTO.getStatus();
        Boolean top = articleQueryDTO.getTop();

        // 使用缓存
        String cacheKey = "";
        if (articleType != null) {
            cacheKey += "articleType:" + articleType;
        }
        if (categoryId != null) {
            cacheKey += "categoryId:" + categoryId;
        }
        if (userId != null) {
            cacheKey += "userId:" + userId;
        }
        if (status != null) {
            cacheKey += "status:" + status;
        }
        if (top != null) {
            cacheKey += "top:" + top;
        }
        if (userId != null) {
            cacheKey += "userId:" + userId;
        }
        cacheKey += articleQueryDTO.getPageNum() + articleQueryDTO.getPageSize();

        // 先从缓存中获取
        List<Article> data = redisUtil.get(cacheKey, new TypeReference<>() {
        });
        if (data != null) {
            return data;
        }

        data = articleMapper.selectByQueryWithPagination(articleQueryDTO, offset, pageSize);

        if (data != null) {
            // 设置缓存
            redisUtil.set(cacheKey, data, 5L, TimeUnit.MINUTES);
        }
        return data;
    }

    private List<ArticleUserVO> getArticleUserVOByQuery(ArticleQueryDTO articleQueryDTO, boolean useCache) {
        if (articleQueryDTO == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }

        // 如果不使用缓存, 直接查询数据库
        if (!useCache) {
            return getArticleUserVOList(articleQueryDTO);
        }

        String articleType = articleQueryDTO.getArticleType();
        Long categoryId = articleQueryDTO.getCategoryId();
        Long userId = articleQueryDTO.getUserId();
        Integer status = articleQueryDTO.getStatus();
        Boolean top = articleQueryDTO.getTop();

        // 使用缓存
        String cacheKey = "";
        if (articleType != null) {
            cacheKey += "articleType:" + articleType;
        }
        if (categoryId != null) {
            cacheKey += "categoryId:" + categoryId;
        }
        if (userId != null) {
            cacheKey += "userId:" + userId;
        }
        if (status != null) {
            cacheKey += "status:" + status;
        }
        if (top != null) {
            cacheKey += "top:" + top;
        }
        if (userId != null) {
            cacheKey += "userId:" + userId;
        }
        cacheKey += articleQueryDTO.getPageNum() + articleQueryDTO.getPageSize();

        // 先从缓存中获取
        List<ArticleUserVO> data = redisUtil.get(cacheKey, new TypeReference<>() {
        });
        if (data != null) {
            return data;
        }

        data = getArticleUserVOList(articleQueryDTO);

        if (data != null) {
            // 设置缓存
            redisUtil.set(cacheKey, data, 5L, TimeUnit.MINUTES);
        }
        return data;
    }

    private List<ArticleUserVO> getArticleUserVOList(ArticleQueryDTO articleQueryDTO) {
        int offset = (articleQueryDTO.getPageNum() - 1) * articleQueryDTO.getPageSize();
        List<Article> articles = articleMapper.selectByQueryWithPagination(articleQueryDTO, offset, articleQueryDTO.getPageSize());
        if (articles == null || articles.isEmpty()) {
            return null;
        }
        List<Long> userIdList = articles.stream().map(Article::getUserId).distinct().toList();
        List<User> users = userMapper.selectByIds(userIdList);

        List<ArticleUserVO> ArticleUserVOList = ArticleUserVOConverter.toArticleList(articles);
        // 将users转换为map
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, user -> user));
        ArticleUserVOList.forEach(ArticleUserVO -> {
            User user = userMap.get(ArticleUserVO.getUserId());
            ArticleUserVOConverter.updateArticleUser(ArticleUserVO, user);

        });
        // 确保用户头像
        fileUrlService.ensureUserAvatarsAreFullUrl(ArticleUserVOList);

        return ArticleUserVOList;
    }


    /**
     * 清除文章相关缓存(更精确的缓存清除)
     *
     * @param articleId 文章ID
     * @param userId    作者ID
     */
    private void clearArticleCache(Long articleId, Long userId) {
        // 清除单个文章缓存
        redisUtil.delete(ARTICLE_CACHE_PREFIX + articleId);
        // 清除文章列表相关缓存
        clearArticleListCache();
        // 清除用户相关文章缓存
        if (userId != null) {
            clearUserArticleCache(userId);
        }
    }

    /**
     * 清除文章列表相关缓存
     */
    private void clearArticleListCache() {
        redisUtil.delete(HOT_ARTICLES_CACHE_KEY);
        redisUtil.deletePattern(ARTICLE_LIST_CACHE_PREFIX + "*");
        redisUtil.deletePattern(LATEST_ARTICLE_LIST_CACHE_PREFIX + "*");
        redisUtil.deletePattern(POPULAR_ARTICLE_LIST_CACHE_PREFIX + "*");
        redisUtil.deletePattern(SEARCH_ARTICLE_LIST_CACHE_PREFIX + "*");
        redisUtil.deletePattern(INDEX_ARTICLE_LIST_CACHE_PREFIX + "*");
    }

    /**
     * 清除用户相关文章缓存
     *
     * @param userId 用户ID
     */
    private void clearUserArticleCache(Long userId) {
        redisUtil.deletePattern(USER_ARTICLE_LIST_CACHE_PREFIX + userId + ":*");
        redisUtil.deletePattern(USER_LATEST_ARTICLE_LIST_CACHE_PREFIX + userId + ":*");
        redisUtil.deletePattern(USER_POPULAR_ARTICLE_LIST_CACHE_PREFIX + userId + ":*");
    }

}