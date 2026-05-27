package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.KnowledgeContent;
import com.mch.health.service.KnowledgeContentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康知识控制器
 */
@RestController
@RequestMapping("/knowledge")
public class KnowledgeContentController {

    private final KnowledgeContentService knowledgeService;

    public KnowledgeContentController(KnowledgeContentService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    /**
     * 获取知识列表（分页）
     */
    @GetMapping("/list")
    public ApiResponse<PageResponse<KnowledgeContent>> getKnowledgeList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<KnowledgeContent> result = knowledgeService.getKnowledgeList(page, size);
        return ApiResponse.success(result);
    }

    /**
     * 根据分类获取知识列表
     */
    @GetMapping("/category/{category}")
    public ApiResponse<PageResponse<KnowledgeContent>> getKnowledgeByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<KnowledgeContent> result = knowledgeService.getKnowledgeListByCategory(category, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 搜索知识
     */
    @GetMapping("/search")
    public ApiResponse<PageResponse<KnowledgeContent>> searchKnowledge(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<KnowledgeContent> result = knowledgeService.searchKnowledge(keyword, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 获取知识详情
     */
    @GetMapping("/{id}")
    public ApiResponse<KnowledgeContent> getKnowledgeDetail(@PathVariable Long id) {
        KnowledgeContent knowledge = knowledgeService.getKnowledgeDetail(id);
        return ApiResponse.success(knowledge);
    }

    /**
     * 获取热门知识
     */
    @GetMapping("/hot")
    public ApiResponse<List<KnowledgeContent>> getHotKnowledge(
            @RequestParam(defaultValue = "10") int limit) {
        List<KnowledgeContent> knowledgeList = knowledgeService.getHotKnowledge(limit);
        return ApiResponse.success(knowledgeList);
    }

    /**
     * 获取推荐知识
     */
    @GetMapping("/recommend")
    public ApiResponse<List<KnowledgeContent>> getRecommendKnowledge(
            @RequestParam(defaultValue = "10") int limit) {
        List<KnowledgeContent> knowledgeList = knowledgeService.getRecommendKnowledge(limit);
        return ApiResponse.success(knowledgeList);
    }

    @GetMapping("/manage/list")
    public ApiResponse<PageResponse<KnowledgeContent>> getManageList(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<KnowledgeContent> result = knowledgeService.getManageList(userId, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 创建知识内容（管理后台）
     */
    @PostMapping
    public ApiResponse<KnowledgeContent> createKnowledge(
            @AuthenticationPrincipal Long userId,
            @RequestBody KnowledgeContent knowledge) {
        KnowledgeContent saved = knowledgeService.createKnowledge(userId, knowledge);
        return ApiResponse.success("创建成功", saved);
    }

    /**
     * 更新知识内容（管理后台）
     */
    @PutMapping("/{id}")
    public ApiResponse<KnowledgeContent> updateKnowledge(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody KnowledgeContent knowledge) {
        KnowledgeContent saved = knowledgeService.updateKnowledge(userId, id, knowledge);
        return ApiResponse.success("更新成功", saved);
    }

    /**
     * 发布知识内容（管理后台）
     */
    @PostMapping("/{id}/publish")
    public ApiResponse<KnowledgeContent> publishKnowledge(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        KnowledgeContent saved = knowledgeService.publishKnowledge(userId, id);
        return ApiResponse.success("发布成功", saved);
    }

    @PostMapping("/{id}/unpublish")
    public ApiResponse<KnowledgeContent> unpublishKnowledge(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        KnowledgeContent saved = knowledgeService.unpublishKnowledge(userId, id);
        return ApiResponse.success("已下架", saved);
    }

    /**
     * 删除知识内容（管理后台）
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteKnowledge(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        knowledgeService.deleteKnowledge(userId, id);
        return ApiResponse.success("删除成功", null);
    }
}
