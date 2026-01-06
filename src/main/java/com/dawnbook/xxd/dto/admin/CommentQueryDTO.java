package com.dawnbook.xxd.dto.admin;

import com.dawnbook.xxd.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CommentQueryDTO extends PageRequest {

    /**
     * 文章id
     */
    private String articleTitle;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论状态
     */
    private Integer status;

    /**
     * 是否删除
     */
    private Integer deleted;

}
