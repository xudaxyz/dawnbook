package com.dawnbook.xxd.dto.admin;

import com.dawnbook.xxd.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AuditArticleQueryDTO extends PageRequest {
    /**
     * 文章标题
     */
    private String title;
    /**
     * 用户名
     */
    private String username;
    /**
     * 用户昵称
     */
    private String nickname;
}
