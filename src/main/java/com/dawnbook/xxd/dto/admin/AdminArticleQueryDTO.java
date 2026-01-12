package com.dawnbook.xxd.dto.admin;

import com.dawnbook.xxd.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminArticleQueryDTO extends PageRequest {
    /**
     * 文章标题
     */
    private String title;
    /**
     * 用户昵称
     */
    private String nickname;
    /**
     * 文章状态
     */
    private List<Integer> statusList;
    /**
     * 文章置顶 0 - 未置顶, 1 - 已置顶
     */
    private Integer top;
}
