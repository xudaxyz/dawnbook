package com.dawnbook.xxd.controller;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Category;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.service.CategoryService;
import com.dawnbook.xxd.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 首页控制器, 处理首页请求, 加载文章列表、标签和分类列表
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/index")
public class IndexController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final TagService tagService;

    /**
     * 获取首页轮播图
     *
     * @return 轮播图数据
     */
    @GetMapping("/banner")
    public Result<List<?>> getBannerList() {
        log.info("获取首页轮播图");
        return Result.success();
    }

    /**
     * 获取推荐文章列表
     *
     * @param queryDTO 查询参数 {pageNum, pageSize, articleType, categoryId, tagId, keyword}
     * @return 文章列表
     */
    @GetMapping("/articleList")
    public Result<PageResult<ArticleUserVO>> getArticleList(ArticleQueryDTO queryDTO) {
        log.info("获取文章列表, 查询参数:{}", queryDTO);
        PageResult<ArticleUserVO> result = articleService.getArticleList(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取热门文章列表
     *
     * @param limit 数量
     * @return 热门文章列表
     */
    @GetMapping("/hot")
    public Result<List<ArticleUserVO>> getHotArticles(@RequestParam int limit) {
        log.info("获取热门文章列表");
        List<ArticleUserVO> articleUserVOS = articleService.getHotArticles(limit);
        return Result.success(articleUserVOS);
    }

    /**
     * 获取最新文章列表
     *
     * @param limit 数量
     * @return 最新文章列表
     */
    @GetMapping("/latest")
    public Result<List<Article>> getLatestArticles(@RequestParam int limit) {
        log.info("获取最新文章列表");
        List<Article> articles = articleService.getLatestArticles(limit);
        return Result.success(articles);
    }


    /**
     * 搜索文章 <p/>
     * 后续要支持根据关键词搜索, 用户id搜索, 分类名称搜索, 标签名称搜索等等
     *
     * @param articleQueryDto 查询参数
     * @return 文章搜索结果
     */
    @GetMapping("/search")
    public Result<PageResult<ArticleUserVO>> searchArticles(@RequestParam ArticleQueryDTO articleQueryDto) {
        log.info("搜索文章, 关键词:{}, 页码:{}, 每页大小:{}", articleQueryDto.getKeyword(), articleQueryDto.getPageNum(), articleQueryDto.getPageSize());

        PageResult<ArticleUserVO> result = articleService.getArticleList(articleQueryDto);
        return Result.success(result);
    }

    /**
     * 获取所有分类
     *
     * @return 分类列表
     */
    @GetMapping("/categories")
    public Result<List<Category>> getAllCategories() {
        log.info("获取所有分类列表");
        List<Category> categories = categoryService.getAllCategories();
        log.info("所有分类列表: {}", categories);
        return Result.success(categories);
    }

    /**
     * 获取所有标签
     *
     * @return 标签列表
     */
    @GetMapping("/tags")
    public Result<List<Tag>> getAllTags() {
        log.info("获取所有标签列表");
        List<Tag> tags = tagService.getAllTags();
        log.info("所有标签列表: {}", tags);
        return Result.success(tags);
    }
}