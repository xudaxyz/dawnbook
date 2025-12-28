package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.CommentDTO;
import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 后台评论Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/comment")
public class AdminCommentController {

    private final CommentService commentService;

    /**
     * 提交文章评论(需要登录)
     */
    @PostMapping("/add/{articleId}")
    @RequireAuth
    public Result<?> submitComment(@PathVariable Long articleId, @RequestBody CommentDTO commentDTO, @CurrentUser User currentUser) {
        log.debug("currentUser: {}", currentUser.getUsername());

        // 创建评论对象
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(currentUser.getId());
        comment.setContent(commentDTO.getContent());
        comment.setParentId(commentDTO.getParentCommentId());

        // 调用评论服务创建评论
        boolean success = commentService.createComment(comment);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_CREATE_FAILED);
        }
    }

    /**
     * 更新评论(需要登录且是作者或管理员)
     */
    @PutMapping("/update/{id}")
    @RequireAuth
    public Result<Comment> updateComment(@PathVariable Long id, @RequestBody Comment comment, @CurrentUser User currentUser) {
        // 检查评论是否存在
        Comment existingComment = commentService.getCommentById(id);
        if (existingComment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }

        // 检查权限：只有评论作者或管理员可以更新评论
        if (!existingComment.getUserId().equals(currentUser.getId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            return Result.error(ResponseCode.COMMENT_UPDATE_FORBIDDEN);
        }

        comment.setId(id);
        // 确保评论作者不能被修改
        comment.setUserId(existingComment.getUserId());
        boolean success = commentService.updateComment(comment);
        if (success) {
            return Result.success(comment);
        } else {
            return Result.error(ResponseCode.COMMENT_UPDATE_FAILED);
        }
    }

    /**
     * 删除评论(需要登录且是作者或管理员)
     */
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public Result<?> deleteComment(@PathVariable Long id, @CurrentUser User currentUser) {
        // 检查评论是否存在
        Comment existingComment = commentService.getCommentById(id);
        if (existingComment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }

        // 检查权限: 只有评论作者或管理员可以删除评论
        if (!UserRoleConstant.ADMIN.equals(currentUser.getRole()) && !existingComment.getUserId().equals(currentUser.getId())) {
            return Result.error(ResponseCode.COMMENT_DELETE_FORBIDDEN);
        }

        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_DELETE_FAILED);
        }
    }

    /**
     * 评论点赞(需要登录)
     */
    @PostMapping("/like/{commentId}")
    @RequireAuth
    public Result<?> likeComment(@PathVariable Long commentId, @CurrentUser User currentUser) {
        boolean success = commentService.likeComment(commentId, currentUser.getId());
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_LIKE_FAILED);
        }
    }

    /**
     * 回复评论(需要登录)
     */
    @RequireAuth
    @PostMapping("/{articleId}/reply/{commentId}")
    public Result<?> replyToComment(@PathVariable Long articleId, @PathVariable Long commentId, @RequestBody CommentDTO commentDTO, @CurrentUser User currentUser) {
        // 检查被回复的评论是否存在
        Comment parentComment = commentService.getCommentById(commentId);
        if (parentComment == null) {
            return Result.error(ResponseCode.COMMENT_NOT_FOUND);
        }

        // 创建回复评论对象
        Comment reply = new Comment();
        reply.setArticleId(articleId);
        reply.setUserId(currentUser.getId());
        reply.setContent(commentDTO.getContent());
        reply.setParentId(commentId);

        // 调用评论服务创建回复
        boolean success = commentService.createComment(reply);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_CREATE_FAILED);
        }
    }

    /**
     * 取消评论点赞(需要登录)
     */
    @PostMapping("/unlike/{commentId}")
    @RequireAuth
    public Result<?> unlikeComment(@PathVariable Long commentId, @CurrentUser User currentUser) {
        boolean success = commentService.likeComment(commentId, currentUser.getId());
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_LIKE_FAILED);
        }
    }
}
