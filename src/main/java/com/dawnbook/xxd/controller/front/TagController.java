package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 标签Controller(前台)
 */
@Slf4j
@RestController
@RequestMapping("/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    /**
     * 根据ID获取标签(前台)
     *
     * @param id 标签ID
     * @return 标签信息
     */
    @GetMapping("/{id}")
    public Result<Tag> getTagById(@PathVariable Long id) {
        Tag tag = tagService.getTagById(id, DawnConstant.NOT_DELETED);
        if (tag == null) {
            return Result.error(ResponseCode.TAG_NOT_FOUND);
        }
        return Result.success(tag);
    }

    /**
     * 获取所有标签(前台)
     *
     * @return 标签列表
     */
    @GetMapping("/all")
    public Result<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.getAllTags();
        return Result.success(tags);
    }

    /**
     * 批量获取标签(前台)
     *
     * @param ids 标签ID列表
     * @return 标签列表
     */
    @PostMapping("/batch")
    public Result<List<Tag>> getTagsByIds(@RequestBody List<Long> ids) {
        List<Tag> tags = tagService.getTagsByIds(ids);
        return Result.success(tags);
    }
}
