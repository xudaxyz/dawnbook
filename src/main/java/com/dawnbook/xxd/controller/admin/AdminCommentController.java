package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.CommentStatus;
import com.dawnbook.xxd.dto.admin.CommentQueryDTO;
import com.dawnbook.xxd.service.CommentService;
import com.dawnbook.xxd.vo.CommentUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台评论Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/comment")
@RequireAdmin
public class AdminCommentController {

    private final CommentService commentService;

    /**
     * 获取评论列表
     *
     * @param commentQueryDTO 评论查询条件
     * @return 评论列表
     */
    @GetMapping("/all")
    public Result<PageResult<CommentUserVO>> getAdminComments(@ModelAttribute CommentQueryDTO commentQueryDTO) {
        List<CommentUserVO> commentUserVOList = commentService.getCommentsByAdmin(commentQueryDTO);
        long total = commentService.getCommentCount(commentQueryDTO);

        PageResult<CommentUserVO> pageResult = PageResult.build(commentUserVOList, total, commentQueryDTO.getPageNum(), commentQueryDTO.getPageSize());
        return Result.success(pageResult);
    }

    /**
     * 审核通过评论
     */
    @PutMapping("/approve/{id}")
    public Result<?> approveComment(@PathVariable Long id) {
        boolean success = commentService.approveComment(id, CommentStatus.PUBLISHED);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_APPROVE_FAILED);
        }
    }

    /**
     * 删除评论
     */
    @PostMapping("/delete/{id}")
    public Result<?> deleteComment(@PathVariable Long id) {
        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.COMMENT_DELETE_FAILED);
        }
    }

    /**
     * 批量删除评论
     */
    @PostMapping("/batch-delete")
    public Result<?> batchDeleteComments(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(ResponseCode.ILLEGAL_ARGUMENT);
        }

        int successCount = 0;
        for (Long id : ids) {
            if (commentService.deleteComment(id)) {
                successCount++;
            }
        }
        return Result.success(ResponseCode.COMMENT_DELETED_SUCCESS, successCount);
    }

}
