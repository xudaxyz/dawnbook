package com.dawnbook.xxd.dto;

import com.dawnbook.xxd.entity.model.Tag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章标签请求体
 */
@Data
public class ArticleTagDTO {
    /**
     * 文章ID
     */
    private Long id;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章内容
     */
    private String content;

    /**
     * 文章摘要
     */
    private String summary;

    /**
     * 文章封面图
     */
    private String coverImage;

    /**
     * 作者ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 文章状态
     */
    private Integer articleStatus;

    /**
     * 是否置顶
     */
    private Boolean top;

    /**
     * 可见性(私有/公开)
     */
    private Boolean visible;

    /**
     * 是否允许转发
     */
    private Boolean allowForward;

    /**
     * 是否原创
     */
    private Boolean original;

    /**
     * 是否删除
     */
    private Boolean deleted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 当前文章的标签列表
     */
    private List<Tag> tagList;

    @Override
    public String toString() {
        return "ArticleTagDTO{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", summary='" + summary + '\'' +
                ", coverImage='" + coverImage + '\'' +
                ", userId=" + userId +
                ", categoryId=" + categoryId +
                ", articleStatus=" + articleStatus +
                ", top=" + top +
                ", visible=" + visible +
                ", allowForward=" + allowForward +
                ", original=" + original +
                ", deleted=" + deleted +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", publishTime=" + publishTime +
                ", tagList=" + tagList +
                '}';
    }
}
