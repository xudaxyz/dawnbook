package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.dto.CommentDTO;
import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.CommentService;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论Controller(前台)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    /**
     * 根据ID获取评论(前台)
     */
    @GetMapping("/{id}")
    public Result<Comment> getCommentById(@PathVariable Long id) {
        log.info("用户查询评论: id: {}", id);
        Comment comment = commentService.getCommentById(id);
        if (comment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }
        return Result.success(comment);
    }

    /**
     * 分页获取文章评论
     *
     * @param articleId 文章ID
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return 分页评论数据
     */
    @GetMapping("/article/{articleId}")
    public Result<List<ArticleCommentVO>> getArticleCommentsByPage(
            @PathVariable("articleId") Long articleId,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        log.info("用户分页查询文章评论: articleId: {}, pageNum: {}, pageSize: {}", articleId, pageNum, pageSize);
        List<ArticleCommentVO> comments = commentService.getCommentsByArticleId(articleId, pageNum, pageSize);
        return Result.success(comments);
    }

    /**
     * 根据用户ID获取评论列表(前台)
     */
    @GetMapping("/user/{userId}")
    public Result<List<Comment>> getCommentsByUserId(@PathVariable Long userId) {
        log.info("用户查询自己的评论: userId: {}", userId);
        List<Comment> comments = commentService.getCommentsByUserId(userId);
        return Result.success(comments);
    }

    /**
     * 获取评论的回复列表(前台)
     */
    @GetMapping("/replies/{parentId}")
    public Result<List<Comment>> getRepliesByParentId(@PathVariable Long parentId) {
        log.info("用户获取评论回复: parentId: {}", parentId);
        List<Comment> replies = commentService.getRepliesByParentId(parentId);
        return Result.success(replies);
    }

    /**
     * 提交评论
     */
    @RequireAuth
    @PostMapping("/add/{articleId}")
    public Result<?> submitComment(@PathVariable Long articleId, @RequestBody CommentDTO commentDTO, @CurrentUser User currentUser) {
        log.info("用户提交评论: userId: {}, articleId: {}, content: {}", currentUser.getId(), articleId, commentDTO.getContent());
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setContent(commentDTO.getContent());
        comment.setUserId(currentUser.getId());
        comment.setParentId(commentDTO.getParentCommentId());
        boolean success = commentService.createComment(comment);
        if (success) {
            return Result.success(ResponseCode.SUCCESS);
        } else {
            return Result.error(ResponseCode.COMMENT_CREATE_FAILED);
        }
    }

    /**
     * 更新评论
     */
    @RequireAuth
    @PutMapping("/update/{id}")
    public Result<?> updateComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO, @CurrentUser User currentUser) {
        log.info("用户更新评论: userId: {}, commentId: {}, content: {}", currentUser.getId(), id, commentDTO.getContent());
        Comment comment = commentService.getCommentById(id);
        if (comment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }
        if (!comment.getUserId().equals(currentUser.getId())) {
            return Result.error(ResponseCode.FORBIDDEN);
        }
        comment.setContent(commentDTO.getContent());
        boolean success = commentService.updateComment(comment);
        if (success) {
            return Result.success(ResponseCode.SUCCESS);
        } else {
            return Result.error(ResponseCode.COMMENT_UPDATE_FAILED);
        }
    }

    /**
     * 删除评论
     */
    @RequireAuth
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteComment(@PathVariable Long id, @CurrentUser User currentUser) {
        log.info("用户删除评论: userId: {}, commentId: {}", currentUser.getId(), id);
        Comment comment = commentService.getCommentById(id);
        if (comment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }
        if (!comment.getUserId().equals(currentUser.getId())) {
            return Result.error(ResponseCode.FORBIDDEN);
        }
        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success(ResponseCode.SUCCESS);
        } else {
            return Result.error(ResponseCode.COMMENT_DELETE_FAILED);
        }
    }

    /**
     * 回复评论
     */
    @RequireAuth
    @PostMapping("/{articleId}/reply/{commentId}")
    public Result<?> replyToComment(@PathVariable Long articleId, @PathVariable Long commentId, @RequestBody CommentDTO commentDTO, @CurrentUser User currentUser) {
        log.info("用户回复评论: userId: {}, articleId: {}, commentId: {}, content: {}", currentUser.getId(), articleId, commentId, commentDTO.getContent());
        Comment parentComment = commentService.getCommentById(commentId);
        if (parentComment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }
        Comment reply = new Comment();
        reply.setArticleId(articleId);
        reply.setContent(commentDTO.getContent());
        reply.setUserId(currentUser.getId());
        reply.setParentId(commentId);
        boolean success = commentService.createComment(reply);
        if (success) {
            return Result.success(ResponseCode.SUCCESS);
        } else {
            return Result.error(ResponseCode.COMMENT_CREATE_FAILED);
        }
    }

    /**
     * 评论点赞
     */
    @RequireAuth
    @PostMapping("/like/{commentId}")
    public Result<?> likeComment(@PathVariable Long commentId, @CurrentUser User currentUser) {
        log.info("用户点赞评论: userId: {}, commentId: {}", currentUser.getId(), commentId);
        boolean success = commentService.likeComment(commentId, currentUser.getId());
        if (success) {
            return Result.success(ResponseCode.LIKE_SUCCESS);
        } else {
            return Result.error(ResponseCode.LIKE_FAILED);
        }
    }

    /**
     * 取消评论点赞
     */
    @RequireAuth
    @PostMapping("/unlike/{commentId}")
    public Result<?> unlikeComment(@PathVariable Long commentId, @CurrentUser User currentUser) {
        log.info("用户取消点赞评论: userId: {}, commentId: {}", currentUser.getId(), commentId);
        commentService.likeComment(commentId, currentUser.getId());
        return Result.success(ResponseCode.UNLIKE_SUCCESS);
    }
}