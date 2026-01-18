package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.ArticleStatus;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.ArticleTagDTO;
import com.dawnbook.xxd.dto.admin.AdminArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleMapper;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.service.*;
import com.dawnbook.xxd.constant.NotificationType;
import com.dawnbook.xxd.util.RedisUtil;
import com.dawnbook.xxd.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 文章Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {


    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;

    private final UserService userService;
    private final FileUrlService fileUrlService;
    private final ArticleTagService articleTagService;
    private final NotificationService notificationService;

    private final RedisUtil redisUtil;

    // 缓存键前缀
    private static final String ARTICLE_CACHE = "article:";
    private static final String ARTICLES_CACHE = "articles:";
    private static final String HOT_ARTICLES_CACHE = "articles:hot:";
    private static final String LATEST_ARTICLES_CACHE = "articles:latest:";
    private static final String USER_ARTICLES_CACHE = "user:articles:";
    private static final String USER_ARTICLE_STATS_CACHE = "user:article:stats:";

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

        String cacheKey = ARTICLE_CACHE + id;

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
     * 获取文章列表(支持分页、多条件查询)
     *
     * @param queryDTO 查询条件
     * @return 文章列表
     */
    @Override
    public PageResult<ArticleUserVO> getArticleList(ArticleQueryDTO queryDTO) {
        if (queryDTO == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }

        // 处理状态查询逻辑
        handleStatusQuery(queryDTO);

        // 构建缓存键
        String cacheKey = buildArticleCacheKey(queryDTO);

        // 尝试从缓存获取
        PageResult<ArticleUserVO> cachedResult = redisUtil.get(cacheKey, new TypeReference<>() {
        });
        if (cachedResult != null) {
            return cachedResult;
        }

        // 计算分页参数
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();

        // 直接查询VO列表(使用连表查询)
        List<ArticleUserVO> articleUserVOs = articleMapper.selectArticleUsers(queryDTO, offset, queryDTO.getPageSize());

        // 查询文章总数
        int total = articleMapper.countByQuery(queryDTO);

        // 确保用户头像
        fileUrlService.ensureImagesAreFullUrl(articleUserVOs);

        // 构建分页结果
        PageResult<ArticleUserVO> result = PageResult.build(
                articleUserVOs,
                (long) total,
                queryDTO.getPageNum(),
                queryDTO.getPageSize()
        );

        // 设置缓存
        redisUtil.set(cacheKey, result, 5, TimeUnit.MINUTES);

        return result;
    }

    /**
     * 处理状态查询逻辑
     *
     * @param queryDTO 查询条件
     */
    private void handleStatusQuery(ArticleQueryDTO queryDTO) {
        // 如果 statusList 为空, 默认查询待审核和已发布状态
        if (queryDTO.getStatusList() == null) {
            List<Integer> defaultStatus = new ArrayList<>();
            defaultStatus.add(ArticleStatus.PENDING);
            defaultStatus.add(ArticleStatus.PUBLISHED);
            queryDTO.setStatusList(defaultStatus);
        }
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

        String cacheKey = ARTICLE_CACHE + articleId;

        // 先从缓存中获取
        ArticleDetailVO articleDetailVO = redisUtil.get(cacheKey, ArticleDetailVO.class);
        if (articleDetailVO != null) {
            // 确保URL是完整的
            fileUrlService.ensureArticleDetailCoverIsFullUrl(articleDetailVO);
            fileUrlService.ensureArticleDetailUserAvatarIsFullUrl(articleDetailVO);
            // 确保标签列表存在
            if (articleDetailVO.getTagList() == null) {
                List<Tag> tags = articleTagService.listArticleTagsByArticleId(articleId);
                articleDetailVO.setTagList(tags);
            }
            return articleDetailVO;
        }

        // 缓存未命中, 从数据库查询
        articleDetailVO = articleMapper.selectArticleDetailById(articleId);
        if (articleDetailVO != null) {
            // 确保URL是完整的
            fileUrlService.ensureArticleDetailCoverIsFullUrl(articleDetailVO);
            fileUrlService.ensureArticleDetailUserAvatarIsFullUrl(articleDetailVO);
            // 获取标签列表并设置到返回结果中
            List<Tag> tags = articleTagService.listArticleTagsByArticleId(articleId);
            articleDetailVO.setTagList(tags);
            // 检查用户互动状态
            // 设置缓存, 过期时间1天
            redisUtil.set(cacheKey, articleDetailVO, 1, TimeUnit.DAYS);
        }

        return articleDetailVO;
    }

    /**
     * 获取用户文章列表
     *
     * @param userId   用户ID
     * @param queryDTO 查询条件
     * @return 文章列表
     */
    @Override
    public PageResult<Article> getUserArticles(Long userId, ArticleQueryDTO queryDTO) {
        if (userId == null || queryDTO == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }

        // 设置用户ID
        queryDTO.setUserId(userId);

        // 构建缓存键, 包含分页参数, 确保不同页码返回不同结果
    String cacheKey = USER_ARTICLES_CACHE + userId + ":status:" + queryDTO.getStatusList() + ":page:" + queryDTO.getPageNum() + ":size:" + queryDTO.getPageSize();

    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
        cacheKey += ":keyword" + queryDTO.getKeyword();
    }

        // 尝试从缓存获取
        PageResult<Article> cachedResult = redisUtil.get(cacheKey, new TypeReference<>() {
        });

        if (cachedResult != null) {
            return cachedResult;
        }

        // 计算分页参数
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();

        // 直接查询VO列表(使用连表查询)
        List<Article> articles = articleMapper.selectUserArticles(queryDTO, offset, queryDTO.getPageSize());

        // 查询文章总数
        int total = articleMapper.countByQuery(queryDTO);

        // 构建分页结果
        PageResult<Article> result = PageResult.build(
                articles,
                (long) total,
                queryDTO.getPageNum(),
                queryDTO.getPageSize()
        );
        if (articles != null && !articles.isEmpty()) {
            // 设置缓存
            redisUtil.set(cacheKey, result, 5, TimeUnit.MINUTES);
        }

        return result;
    }

    /**
     * 获取用户文章统计数据
     *
     * @param userId 用户ID
     * @param days   统计天数
     * @return 统计数据
     */
    @Override
    public ArticleStatResultVO getUserArticleStats(Long userId, Integer days) {
        if (userId == null) {
            throw new BusinessException(ResponseCode.QUERY_CONDITION_EMPTY);
        }

        // 验证days参数
        if (days != null && days < 0) {
            throw new BusinessException(ResponseCode.WRONG_ARGUMENT);
        }

        // 构建缓存键
        String cacheKey = USER_ARTICLE_STATS_CACHE + userId + ":" + (days != null ? days : "all");

        // 尝试从缓存获取
        ArticleStatResultVO cachedStats = redisUtil.get(cacheKey, ArticleStatResultVO.class);
        if (cachedStats != null) {
            return cachedStats;
        }

        // 计算统计开始时间
        LocalDateTime startTime = null;
        if (days != null && days > 0) {
            startTime = LocalDateTime.now().minusDays(days);
        }

        // 查询用户文章统计数据
        ArticleStatResultVO stats = articleMapper.selectUserArticleStats(userId, startTime);

        // 确保返回对象不为null
        if (stats == null) {
            stats = new ArticleStatResultVO();
            stats.setTotalArticles(0L);
            stats.setTotalViews(0L);
            stats.setTotalLikes(0L);
            stats.setTotalComments(0L);
            stats.setTotalCollects(0L);
            stats.setTotalShares(0L);
            stats.setAvgViews(0L);
            stats.setAvgLikes(0L);
            stats.setAvgComments(0L);
            stats.setAvgCollects(0L);
            stats.setAvgShares(0L);
            stats.setTrends(new ArrayList<>());
        }

        // 确保趋势数据不为null
        if (stats.getTrends() == null) {
            // 查询趋势数据
            List<ArticleStatVO> trends = articleMapper.selectUserArticleTrends(userId, startTime);
            stats.setTrends(trends != null ? trends : new ArrayList<>());
        }

        // 计算平均值(避免除零错误)
        if (stats.getTotalArticles() != null && stats.getTotalArticles() > 0) {
            long totalArticles = stats.getTotalArticles();
            if (stats.getTotalViews() != null) {
                stats.setAvgViews(stats.getTotalViews() / totalArticles);
            }
            if (stats.getTotalLikes() != null) {
                stats.setAvgLikes(stats.getTotalLikes() / totalArticles);
            }
            if (stats.getTotalComments() != null) {
                stats.setAvgComments(stats.getTotalComments() / totalArticles);
            }
            if (stats.getTotalCollects() != null) {
                stats.setAvgCollects(stats.getTotalCollects() / totalArticles);
            }
            if (stats.getTotalShares() != null) {
                stats.setAvgShares(stats.getTotalShares() / totalArticles);
            }
        } else {
            // 确保所有平均值为0
            stats.setAvgViews(0L);
            stats.setAvgLikes(0L);
            stats.setAvgComments(0L);
            stats.setAvgCollects(0L);
            stats.setAvgShares(0L);
        }

        // 设置缓存
        redisUtil.set(cacheKey, stats, 1, TimeUnit.HOURS);

        return stats;
    }


    @Override
    public long getTodayNewArticles() {
        // 尝试从缓存获取
        String cacheKey = "admin:article:today";
        Long todayCount = redisUtil.get(cacheKey, Long.class);
        if (todayCount != null) {
            return todayCount;
        }

        // 从数据库查询
        todayCount = articleMapper.countTodayNewArticles();

        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, todayCount, 10, TimeUnit.MINUTES);

        return todayCount;
    }

    @Override
    public long getYesterdayNewArticles() {
        // 尝试从缓存获取
        String cacheKey = "admin:article:yesterday";
        Long yesterdayCount = redisUtil.get(cacheKey, Long.class);
        if (yesterdayCount != null) {
            return yesterdayCount;
        }

        // 从数据库查询
        yesterdayCount = articleMapper.countYesterdayNewArticles();

        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, yesterdayCount, 10, TimeUnit.MINUTES);

        return yesterdayCount;
    }

    @Override
    public long getTotalArticles() {
        // 尝试从缓存获取
        String cacheKey = "admin:article:total";
        Long totalCount = redisUtil.get(cacheKey, Long.class);
        if (totalCount != null) {
            return totalCount;
        }

        // 从数据库查询
        totalCount = articleMapper.countTotalArticles();

        // 设置缓存, 过期时间1小时
        redisUtil.set(cacheKey, totalCount, 1, TimeUnit.HOURS);

        return totalCount;
    }

    @Override
    public long getTotalLikes() {
        // 尝试从缓存获取
        String cacheKey = "admin:likes:total";
        Long totalLikes = redisUtil.get(cacheKey, Long.class);
        if (totalLikes != null) {
            return totalLikes;
        }

        // 从数据库查询
        totalLikes = articleMapper.countTotalLikes();
        // 处理null值, 返回0
        totalLikes = totalLikes == null ? 0L : totalLikes;

        // 设置缓存, 过期时间1小时
        redisUtil.set(cacheKey, totalLikes, 1, TimeUnit.HOURS);

        return totalLikes;
    }

    @Override
    public long getTodayNewLikes() {
        // 尝试从缓存获取
        String cacheKey = "admin:likes:today";
        Long todayLikes = redisUtil.get(cacheKey, Long.class);
        if (todayLikes != null) {
            return todayLikes;
        }

        // 从数据库查询
        todayLikes = articleMapper.countTodayNewLikes();
        // 处理null值, 返回0
        todayLikes = todayLikes == null ? 0L : todayLikes;

        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, todayLikes, 10, TimeUnit.MINUTES);

        return todayLikes;
    }

    @Override
    public long getYesterdayNewLikes() {
        // 尝试从缓存获取
        String cacheKey = "admin:likes:yesterday";
        Long yesterdayLikes = redisUtil.get(cacheKey, Long.class);
        if (yesterdayLikes != null) {
            return yesterdayLikes;
        }

        // 从数据库查询
        yesterdayLikes = articleMapper.countYesterdayNewLikes();
        // 处理null值, 返回0
        yesterdayLikes = yesterdayLikes == null ? 0L : yesterdayLikes;

        // 设置缓存, 过期时间10分钟
        redisUtil.set(cacheKey, yesterdayLikes, 10, TimeUnit.MINUTES);

        return yesterdayLikes;
    }

    /**
     * 创建文章
     *
     * @param articleTagDTO 文章标签DTO
     * @return 文章ID
     */
    @Override
    @Transactional
    public Long createArticle(ArticleTagDTO articleTagDTO) {
        if (articleTagDTO == null) {
            throw new BusinessException(ResponseCode.ARTICLE_CREATE_FAILED);
        }
        Article article = copyToArticle(articleTagDTO);

        // 设置文章状态, 默认为待审核
        if (articleTagDTO.getStatus() == null) {
            article.setStatus(ArticleStatus.PENDING);
        } else {
            article.setStatus(articleTagDTO.getStatus());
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
        if (ArticleStatus.PENDING.equals(article.getStatus())) {
            article.setPublishTime(now);
        }

        // 插入文章
        int result = articleMapper.insert(article);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.ARTICLE_CREATE_FAILED);
        }

        // 更新文章标签
        List<Tag> tagList = articleTagDTO.getTagList();
        if (tagList != null && !tagList.isEmpty()) {
            articleTagService.updateArticleTags(article.getId(), article.getUserId(), tagList);
        }

        // 更新用户的文章数量
        userService.updateUserArticleCount(article.getUserId(), 1);

        // 清除相关缓存: 文章列表、用户文章等(新发布的文章没有缓存)
        clearArticleCache(null, article.getUserId());
        clearUserStatsCache(article.getUserId());

        return article.getId();
    }

    /**
     * 更新文章
     *
     * @param articleTagDTO 文章标签DTO
     * @return 更新结果
     */
    @Override
    @Transactional
    public boolean updateArticle(ArticleTagDTO articleTagDTO) {
        if (articleTagDTO == null || articleTagDTO.getId() == null) {
            throw new BusinessException(ResponseCode.ARTICLE_UPDATE_FAILED);
        }

        // 获取当前文章状态
        Article existingArticle = articleMapper.selectById(articleTagDTO.getId());
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }
        Article article = copyToArticle(articleTagDTO);

        // 更新时间相关字段
        LocalDateTime now = LocalDateTime.now();
        article.setUpdateTime(now);
        article.setLastEditTime(now);

        // 如果文章状态从草稿变为已发布, 设置发布时间
        if (!ArticleStatus.PUBLISHED.equals(existingArticle.getStatus())
                && ArticleStatus.PUBLISHED.equals(articleTagDTO.getStatus())
                && articleTagDTO.getPublishTime() == null) {
            articleTagDTO.setPublishTime(now);
        }

        // 确保作者信息不能被修改
        article.setUserId(existingArticle.getUserId());

        // 更新文章基本信息
        int result = articleMapper.update(article);
        if (result <= 0) {
            return false;
        }

        // 更新文章标签
        List<Tag> tagList = articleTagDTO.getTagList();
        if (tagList != null) {
            articleTagService.updateArticleTags(article.getId(), existingArticle.getUserId(), tagList);
        }

        // 清除相关缓存: 文章详情、文章列表、用户文章等
        clearArticleCache(article.getId(), existingArticle.getUserId());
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

    /**
     * 彻底删除文章
     *
     * @param articleId 文章ID
     * @return 删除结果
     */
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

        // 更新用户的文章数量
        userMapper.updateArticleCount(existingArticle.getUserId(), -1);

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        return true;
    }

    /**
     * 恢复文章
     *
     * @param articleId 文章ID
     * @return 恢复结果
     */
    @Override
    @Transactional
    public boolean restoreArticle(Long articleId) {
        // 获取文章信息, 用于清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }

        int result = articleMapper.updateArticleStatus(articleId, ArticleStatus.PUBLISHED);
        if (result <= 0) {
            return false;
        }

        // 更新用户的文章数量
        userService.updateUserArticleCount(existingArticle.getUserId(), 1);

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        return true;
    }

    /**
     * 设置文章置顶
     *
     * @param articleId 文章ID
     * @param top       是否置顶
     * @return 设置结果
     */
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

    /**
     * 增加文章浏览量
     *
     * @param articleId 文章ID
     */
    @Override
    public void increaseViewCount(Long articleId) {
        // 增加文章浏览量
        articleMapper.updateViewCount(articleId);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE + articleId);
    }

    /**
     * 更新文章点赞数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    @Override
    public void updateLikeCount(Long articleId, int increment) {
        // 更新文章点赞数
        articleMapper.updateLikeCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE + articleId);
    }

    /**
     * 更新文章评论数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    @Override
    public void updateCommentCount(Long articleId, int increment) {
        // 更新文章评论数
        articleMapper.updateCommentCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE + articleId);
    }

    /**
     * 更新文章转发数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    @Override
    public void updateShareCount(Long articleId, int increment) {
        // 更新文章分享数
        articleMapper.updateShareCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE + articleId);
    }

    @Override
    public void updateCollectCount(Long articleId, int increment) {
        // 更新文章收藏数
        articleMapper.updateCollectCount(articleId, increment);
        // 只清除该文章的缓存, 不影响其他缓存
        redisUtil.delete(ARTICLE_CACHE + articleId);
    }

    @Override
    public PageResult<ArticleManageVO> getArticleManageList(AdminArticleQueryDTO adminArticleQueryDTO) {
        // 计算偏移量
        int offset = (adminArticleQueryDTO.getPageNum() - 1) * adminArticleQueryDTO.getPageSize();
        // 获取查询条件中的文章状态
        List<Integer> statusList = adminArticleQueryDTO.getStatusList();
        if (statusList == null || statusList.isEmpty()) {
            List<Integer> status = new ArrayList<>();
            status.add(ArticleStatus.PENDING);
            status.add(ArticleStatus.PUBLISHED);
            status.add(ArticleStatus.OFFLINE);
            adminArticleQueryDTO.setStatusList(status);
        }
        // 查询文章管理VO列表
        List<ArticleManageVO> articleManageVOS = articleMapper.selectArticleManageList(adminArticleQueryDTO, offset, adminArticleQueryDTO.getPageSize());
        // 查询总数
        int total = articleMapper.countByAdminQuery(adminArticleQueryDTO);
        // 构建并返回分页结果
        return PageResult.build(articleManageVOS, (long) total, adminArticleQueryDTO.getPageNum(), adminArticleQueryDTO.getPageSize());
    }

    @Override
    public PageResult<PendingArticleVO> getPendingArticles(AuditArticleQueryDTO auditArticleQueryDTO) {
        // 计算偏移量
        int offset = (auditArticleQueryDTO.getPageNum() - 1) * auditArticleQueryDTO.getPageSize();
        // 查询待审核文章VO列表
        List<PendingArticleVO> pendingArticleVOS = articleMapper.selectPendingArticles(auditArticleQueryDTO, offset, auditArticleQueryDTO.getPageSize());
        // 查询总数
        int total = articleMapper.countPendingArticles(auditArticleQueryDTO);
        // 构建并返回分页结果
        return PageResult.build(pendingArticleVOS, (long) total, auditArticleQueryDTO.getPageNum(), auditArticleQueryDTO.getPageSize());
    }

    /**
     * 审核文章(通过)
     *
     * @param articleId 文章ID
     * @return 审核结果
     */
    @Override
    @Transactional
    public boolean auditArticlePass(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResponseCode.ARTICLE_ID_EMPTY);
        }

        // 获取文章信息, 用于清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }

        // 更新文章状态为已发布
        int result = articleMapper.updateArticleStatus(articleId, ArticleStatus.PUBLISHED);
        if (result <= 0) {
            return false;
        }

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        // 发送审核通过通知
        notificationService.sendNotification(
                existingArticle.getUserId(), // 接收者ID(文章作者)
                0L, // 发送者ID(系统消息, 用0表示)
                NotificationType.SYSTEM, // 通知类型：系统通知
                articleId, // 相关对象ID(文章ID)
                "文章审核通过通知", // 通知标题
                String.format("您的文章《%s》审核通过了!", existingArticle.getTitle()) // 个性化通知内容
        );

        return true;
    }

    @Override
    public List<Article> getLatestArticles(int limit) {
        if (limit <= 0) {
            limit = 5;
        }
        String cacheKey = LATEST_ARTICLES_CACHE + limit;
        List<Article> latestArticles = redisUtil.get(cacheKey, new TypeReference<>() {
        });

        if (latestArticles != null && !latestArticles.isEmpty()) {
            return latestArticles;
        }
        latestArticles = articleMapper.selectLatestArticles(limit);
        redisUtil.set(cacheKey, latestArticles, 1, TimeUnit.MINUTES);
        return latestArticles;
    }

    @Override
    public List<ArticleUserVO> getHotArticles(int limit) {
        limit = limit <= 0 ? 20 : limit;
        String cacheKey = HOT_ARTICLES_CACHE + limit;
        List<ArticleUserVO> hotArticles = redisUtil.get(cacheKey, new TypeReference<>() {
        });

        if (hotArticles != null && !hotArticles.isEmpty()) {
            fileUrlService.ensureImagesAreFullUrl(hotArticles);
            return hotArticles;
        }
        hotArticles = articleMapper.selectHotArticles(limit);
        fileUrlService.ensureImagesAreFullUrl(hotArticles);
        redisUtil.set(cacheKey, hotArticles, 1, TimeUnit.HOURS);
        return hotArticles;
    }

    /**
     * 审核文章(拒绝)
     *
     * @param articleId 文章ID
     * @param reason    拒绝原因
     * @return 审核结果
     */
    @Override
    @Transactional
    public boolean auditArticleReject(Long articleId, String reason) {
        if (articleId == null) {
            throw new BusinessException(ResponseCode.ARTICLE_ID_EMPTY);
        }

        // 获取文章信息, 用于清除缓存
        Article existingArticle = articleMapper.selectById(articleId);
        if (existingArticle == null) {
            return false;
        }

        // 更新文章状态为下架
        int result = articleMapper.updateArticleStatus(articleId, ArticleStatus.OFFLINE);
        if (result <= 0) {
            return false;
        }

        // 这里可以添加拒绝原因的存储逻辑, 例如保存到审核日志表
        // 暂时省略, 可根据实际需求添加

        // 清除相关缓存
        clearArticleCache(articleId, existingArticle.getUserId());

        // 发送审核拒绝通知
        notificationService.sendNotification(
                existingArticle.getUserId(), // 接收者ID(文章作者)
                0L, // 发送者ID(系统消息, 用0表示)
                NotificationType.SYSTEM, // 通知类型：系统通知
                articleId, // 相关对象ID(文章ID)
                "文章审核不通过通知", // 通知标题
                String.format("您的文章《%s》审核不通过, 原因: %s", existingArticle.getTitle(), reason) // 个性化通知内容
        );

        return true;
    }

    /**
     * 构建文章列表缓存键
     */
    private String buildArticleCacheKey(ArticleQueryDTO queryDTO) {
        StringBuilder cacheKey = new StringBuilder();
        // 使用统一的前缀, 与常量定义保持一致
        cacheKey.append(ARTICLES_CACHE);

        // 文章类型
        if (queryDTO.getArticleType() != null) {
            cacheKey.append(queryDTO.getArticleType()).append(":");
        } else {
            cacheKey.append("all:");
        }

        if (queryDTO.getCategoryId() != null) {
            cacheKey.append("category:").append(queryDTO.getCategoryId()).append(":");
        }

        if (queryDTO.getKeyword() != null) {
            cacheKey.append("keyword:").append(queryDTO.getKeyword()).append(":");
        }

        if (!queryDTO.getStatusList().isEmpty()) {
            cacheKey.append("status:").append(queryDTO.getStatusList().toString()).append(":");
        }

        // 分页信息
        cacheKey.append("page:").append(queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1).append(":");
        cacheKey.append("size:").append(queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10);

        return cacheKey.toString();
    }


    /**
     * 清除文章相关缓存(更精确的缓存清除)
     *
     * @param articleId 文章ID
     * @param userId    作者ID
     */
    private void clearArticleCache(Long articleId, Long userId) {
        // 清除单个文章缓存
        if (articleId != null) {
            redisUtil.delete(ARTICLE_CACHE + articleId);
        }
        // 清除文章列表相关缓存
        clearArticlesCache();
        // 清除用户相关文章缓存
        if (userId != null) {
            clearUserArticleCache(userId);
            clearUserStatsCache(userId);
        }
    }

    /**
     * 清除用户相关文章缓存
     *
     * @param userId 用户ID
     */
    private void clearUserArticleCache(Long userId) {
        redisUtil.deletePattern(USER_ARTICLES_CACHE + userId + ":*");
    }

    /**
     * 清除用户文章统计缓存
     *
     * @param userId 用户ID
     */
    private void clearUserStatsCache(Long userId) {
        redisUtil.deletePattern(USER_ARTICLE_STATS_CACHE + userId + ":*");
    }


    /**
     * 清除文章列表相关缓存
     */
    private void clearArticlesCache() {
        redisUtil.deletePattern(ARTICLES_CACHE + "*");
    }

    private Article copyToArticle(ArticleTagDTO articleTagDTO) {
        if (articleTagDTO == null) {
            return null;
        }

        Article article = new Article();
        article.setId(articleTagDTO.getId());
        article.setTitle(articleTagDTO.getTitle());
        article.setContent(articleTagDTO.getContent());
        article.setSummary(articleTagDTO.getSummary());
        // 当coverImage为空字符串时,设置为null, 避免数据库存储空字符串
        if (articleTagDTO.getCoverImage() != null && !articleTagDTO.getCoverImage().isEmpty()) {
            article.setCoverImage(articleTagDTO.getCoverImage());
        } else {
            article.setCoverImage("");
        }
        article.setUserId(articleTagDTO.getUserId());
        article.setCategoryId(articleTagDTO.getCategoryId());
        article.setStatus(articleTagDTO.getStatus());
        article.setTop(articleTagDTO.getTop());
        article.setVisible(articleTagDTO.getVisible());
        article.setAllowForward(articleTagDTO.getAllowForward());
        article.setOriginal(articleTagDTO.getOriginal());
        article.setCreateTime(articleTagDTO.getCreateTime());
        article.setUpdateTime(articleTagDTO.getUpdateTime());
        article.setPublishTime(articleTagDTO.getPublishTime());

        return article;
    }
}
