package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.CommentStatus;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.converter.CommentVOConverter;
import com.dawnbook.xxd.dto.admin.CommentQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleMapper;
import com.dawnbook.xxd.mapper.CommentMapper;
import com.dawnbook.xxd.mapper.UserMapper;
import com.dawnbook.xxd.service.CommentService;
import com.dawnbook.xxd.service.FileUrlService;
import com.dawnbook.xxd.util.RedisUtils;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import com.dawnbook.xxd.vo.CommentUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * 评论Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    // 缓存键常量
    private static final String COMMENT_ARTICLE_PREFIX = "comment:article:";
    private static final String COMMENT_LIKE_PREFIX = "comment:like:";
    private static final long COMMENT_CACHE_TTL = 300; // 评论列表缓存5分钟
    private static final long COMMENT_LIKE_TTL = 86400; // 点赞记录缓存24小时

    private final CommentMapper commentMapper;
    private final RedisUtils redisUtils;
    private final FileUrlService fileUrlService;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;
    private final CommentVOConverter commentVOConverter;


    @Override
    public Comment getCommentById(Long id) {
        return commentMapper.selectById(id);
    }

    @Override
    public List<ArticleCommentVO> getCommentsByArticleId(Long articleId) {
        if (articleId == null) {
            return null;
        }

        // 构建缓存键
        String cacheKey = COMMENT_ARTICLE_PREFIX + articleId;

        // 尝试从Redis获取缓存
        List<ArticleCommentVO> articleCommentVOList = redisUtils.get(cacheKey, new TypeReference<>() {
        });
        if (articleCommentVOList != null) {
            return articleCommentVOList;
        }

        // 从数据库获取评论列表
        List<Comment> commentList = commentMapper.selectByArticleId(articleId);
        if (commentList == null || commentList.isEmpty()) {
            return null;
        }
        // 使用MapStruct转换为ArticleCommentVO列表
        articleCommentVOList = commentVOConverter.toArticleCommentVOList(commentList);

        Map<Long, User> userMap = extractUserMap(commentList);

        articleCommentVOList = articleCommentVOList.stream().peek(commentVO -> {
            User user = userMap.get(commentVO.getUserId());
            commentVOConverter.updateUserInfo(commentVO, user);
        }).toList();

        // 将扁平评论列表转换为树形结构
        articleCommentVOList = buildCommentTree(articleCommentVOList);

        // 确保返回的数据中头像URL是完整的
        fileUrlService.ensureCommentAvatarsAreFullUrl(articleCommentVOList);

        // 将结果存入Redis, 设置5分钟过期时间
        redisUtils.set(cacheKey, articleCommentVOList, COMMENT_CACHE_TTL, TimeUnit.SECONDS);

        return articleCommentVOList;
    }

    /**
     * 将扁平的评论列表转换为树形结构
     *
     * @param comments 扁平评论列表
     * @return 树形评论列表
     */
    private List<ArticleCommentVO> buildCommentTree(List<ArticleCommentVO> comments) {
        if (comments == null || comments.isEmpty()) {
            return comments;
        }

        // 存储所有评论的Map, 用于快速查找
        Map<Long, ArticleCommentVO> commentMap = new HashMap<>();
        // 存储顶级评论
        List<ArticleCommentVO> topLevelComments = new ArrayList<>();

        // 第一步: 将所有评论放入Map, 并初始化回复列表
        for (ArticleCommentVO comment : comments) {
            comment.setReplies(new ArrayList<>());
            commentMap.put(comment.getCommentId(), comment);
        }

        // 第二步: 构建评论树
        for (ArticleCommentVO comment : comments) {
            Long parentId = comment.getParentId();
            if (parentId == null || parentId == 0) {
                // 顶级评论
                topLevelComments.add(comment);
            } else {
                // 回复评论, 添加到父评论的回复列表中
                ArticleCommentVO parentComment = commentMap.get(parentId);
                if (parentComment != null) {
                    parentComment.getReplies().add(comment);
                }
            }
        }

        return topLevelComments;
    }

    @Override
    public List<Comment> getCommentsByUserId(Long userId) {
        return commentMapper.selectByUserId(userId);
    }

    @Override
    public List<Comment> getRepliesByParentId(Long parentId) {
        return commentMapper.selectByParentId(parentId);
    }

    @Transactional
    @Override
    public boolean createComment(Comment comment) {
        // 先检查文章是否存在
        Article existingArticle = articleMapper.selectById(comment.getArticleId());
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }
        // 设置默认值
        comment.setLikeCount(0L);
        comment.setStatus(CommentStatus.PUBLISHED);
        comment.setDeleted(DawnConstant.NOT_DELETED);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        // 如果没有指定父评论ID, 则默认为0(顶级评论)
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }

        boolean result = commentMapper.insert(comment) > 0;

        if (result) {
            // 增加文章评论数
            articleMapper.updateCommentCount(comment.getArticleId(), 1);
            // 删除文章评论列表缓存, 确保数据一致性
            String cacheKey = COMMENT_ARTICLE_PREFIX + comment.getArticleId();
            redisUtils.delete(cacheKey);
        }

        return result;
    }

    @Override
    public boolean updateComment(Comment comment) {
        comment.setUpdateTime(LocalDateTime.now());

        // 先获取原评论, 以便获取文章ID
        Comment oldComment = commentMapper.selectById(comment.getId());
        boolean result = commentMapper.update(comment) > 0;

        if (result && oldComment != null) {
            // 删除文章评论列表缓存, 确保数据一致性
            String cacheKey = COMMENT_ARTICLE_PREFIX + oldComment.getArticleId();
            redisUtils.delete(cacheKey);
        }

        return result;
    }

    @Transactional
    @Override
    public boolean deleteComment(Long id) {
        // 先获取原评论, 以便获取文章ID
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return false;
        }

        // 删除评论及其所有回复
        // 使用循环方式删除, 避免递归深度过大导致栈溢出
        deleteCommentAndReplies(id);

        // 减少文章评论数
        articleMapper.updateCommentCount(comment.getArticleId(), -1);
        // 删除文章评论列表缓存, 确保数据一致性
        String cacheKey = COMMENT_ARTICLE_PREFIX + comment.getArticleId();
        redisUtils.delete(cacheKey);

        return true;
    }

    /**
     * 删除评论及其所有回复(非递归方式)
     *
     * @param commentId 评论ID
     */
    private void deleteCommentAndReplies(Long commentId) {
        // 使用队列存储待删除的评论ID
        Queue<Long> commentQueue = new LinkedList<>();
        commentQueue.offer(commentId);

        while (!commentQueue.isEmpty()) {
            Long currentId = commentQueue.poll();

            // 获取当前评论的所有直接回复
            List<Comment> replies = commentMapper.selectByParentId(currentId);

            // 将所有回复添加到队列中
            for (Comment reply : replies) {
                commentQueue.offer(reply.getId());
            }

            commentMapper.deleteById(currentId);
        }
    }

    @Override
    public void increaseLikeCount(Long id) {
        commentMapper.updateLikeCount(id);
    }

    @Transactional
    @Override
    public boolean likeComment(Long id, Long userId) {
        if (id == null || userId == null) {
            return false;
        }

        // 检查评论是否存在
        Comment existingComment = commentMapper.selectById(id);
        if (existingComment == null) {
            throw new BusinessException(ResponseCode.COMMENT_NOT_FOUND);
        }
        // 构建点赞记录的Redis键
        String likeKey = COMMENT_LIKE_PREFIX + id;

        // 检查用户是否已经点赞
        boolean hasLiked = redisUtils.sIsMember(likeKey, userId);
        if (hasLiked) {
            // 用户已经点赞, 取消点赞
            // 从Redis集合中移除用户ID
            redisUtils.sRemove(likeKey, userId);

            // 减少数据库中的点赞数
            Comment comment = commentMapper.selectById(id);
            if (comment != null && comment.getLikeCount() > 0) {
                comment.setLikeCount(comment.getLikeCount() - 1);
                comment.setUpdateTime(LocalDateTime.now());
                commentMapper.update(comment);
            }
        } else {
            // 用户未点赞, 添加点赞
            // 将用户ID添加到Redis集合
            redisUtils.sAdd(likeKey, userId);
            // 设置过期时间
            redisUtils.expire(likeKey, COMMENT_LIKE_TTL, TimeUnit.SECONDS);

            // 增加数据库中的点赞数
            commentMapper.updateLikeCount(id);
        }

        // 获取评论, 以便获取文章ID
        Comment comment = commentMapper.selectById(id);
        if (comment != null) {
            // 删除文章评论列表缓存, 确保数据一致性
            String cacheKey = COMMENT_ARTICLE_PREFIX + comment.getArticleId();
            redisUtils.delete(cacheKey);
        }

        // 返回当前点赞状态: true表示已点赞, false表示取消点赞
        return !hasLiked;
    }

    @Override
    public List<CommentUserVO> getCommentsByAdmin(CommentQueryDTO commentQueryDTO) {
        int offset = (commentQueryDTO.getPageNum() - 1) * commentQueryDTO.getPageSize();
        return commentMapper.selectByAdminQuery(commentQueryDTO, offset, commentQueryDTO.getPageSize());
    }


    @Override
    public long getCommentCount(CommentQueryDTO commentQueryDTO) {
        return commentMapper.countByAdmin(commentQueryDTO, DawnConstant.ALL);
    }

    @Override
    public boolean approveComment(Long id, int status) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setStatus(status);
        comment.setUpdateTime(LocalDateTime.now());

        boolean result = commentMapper.update(comment) > 0;

        if (result) {
            // 清除相关缓存
            Comment updatedComment = commentMapper.selectById(id);
            if (updatedComment != null) {
                String cacheKey = COMMENT_ARTICLE_PREFIX + updatedComment.getArticleId();
                redisUtils.delete(cacheKey);
            }
        }

        return result;
    }


    private Map<Long, User> extractUserMap(List<Comment> commentList) {
        if (commentList == null || commentList.isEmpty()) {
            return null;
        }
        List<Long> userIdList = commentList.stream().map(Comment::getUserId).distinct().toList();
        List<User> userList = userMapper.selectByIds(userIdList);
        return userList.stream().collect(Collectors.toMap(User::getId, user -> user));
    }

}