package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.KnowledgeContent;
import com.mch.health.repository.KnowledgeContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康知识服务
 */
@Service
@RequiredArgsConstructor
public class KnowledgeContentService {

    private final KnowledgeContentRepository knowledgeRepository;

    /**
     * 获取知识列表（分页）
     */
    public PageResponse<KnowledgeContent> getKnowledgeList(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<KnowledgeContent> knowledgePage = knowledgeRepository.findByPublishStatusOrderByPublishTimeDesc(1, pageable);
        return PageResponse.from(knowledgePage);
    }

    /**
     * 根据分类获取知识列表
     */
    public PageResponse<KnowledgeContent> getKnowledgeListByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<KnowledgeContent> knowledgePage = knowledgeRepository
                .findByCategoryAndPublishStatusOrderByPublishTimeDesc(category, 1, pageable);
        return PageResponse.from(knowledgePage);
    }

    /**
     * 搜索知识
     */
    public PageResponse<KnowledgeContent> searchKnowledge(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<KnowledgeContent> knowledgePage = knowledgeRepository.search(keyword, pageable);
        return PageResponse.from(knowledgePage);
    }

    /**
     * 获取知识详情
     */
    @Transactional
    public KnowledgeContent getKnowledgeDetail(Long id) {
        KnowledgeContent knowledge = knowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("知识内容不存在"));
        
        // 增加浏览量
        knowledge.setViewCount(knowledge.getViewCount() + 1);
        knowledgeRepository.save(knowledge);
        
        return knowledge;
    }

    /**
     * 获取热门知识
     */
    public List<KnowledgeContent> getHotKnowledge(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return knowledgeRepository.findTopByViewCount(pageable);
    }

    /**
     * 获取推荐知识
     */
    public List<KnowledgeContent> getRecommendKnowledge(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return knowledgeRepository.findByIsRecommendAndPublishStatusOrderByPublishTimeDesc(1, 1, pageable);
    }

    /**
     * 创建知识内容（管理后台用）
     */
    @Transactional
    public KnowledgeContent createKnowledge(KnowledgeContent knowledge) {
        knowledge.setViewCount(0);
        knowledge.setLikeCount(0);
        knowledge.setCollectCount(0);
        return knowledgeRepository.save(knowledge);
    }

    /**
     * 发布知识内容
     */
    @Transactional
    public KnowledgeContent publishKnowledge(Long id) {
        KnowledgeContent knowledge = knowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("知识内容不存在"));
        knowledge.setPublishStatus(1);
        knowledge.setPublishTime(LocalDateTime.now());
        return knowledgeRepository.save(knowledge);
    }

    /**
     * 更新知识内容
     */
    @Transactional
    public KnowledgeContent updateKnowledge(Long id, KnowledgeContent knowledgeInfo) {
        KnowledgeContent knowledge = knowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("知识内容不存在"));
        
        if (knowledgeInfo.getTitle() != null) knowledge.setTitle(knowledgeInfo.getTitle());
        if (knowledgeInfo.getSummary() != null) knowledge.setSummary(knowledgeInfo.getSummary());
        if (knowledgeInfo.getContent() != null) knowledge.setContent(knowledgeInfo.getContent());
        if (knowledgeInfo.getCategory() != null) knowledge.setCategory(knowledgeInfo.getCategory());
        if (knowledgeInfo.getTargetGroup() != null) knowledge.setTargetGroup(knowledgeInfo.getTargetGroup());
        if (knowledgeInfo.getCoverImage() != null) knowledge.setCoverImage(knowledgeInfo.getCoverImage());
        if (knowledgeInfo.getVideoUrl() != null) knowledge.setVideoUrl(knowledgeInfo.getVideoUrl());
        if (knowledgeInfo.getAuthor() != null) knowledge.setAuthor(knowledgeInfo.getAuthor());
        if (knowledgeInfo.getSource() != null) knowledge.setSource(knowledgeInfo.getSource());
        if (knowledgeInfo.getTags() != null) knowledge.setTags(knowledgeInfo.getTags());
        
        return knowledgeRepository.save(knowledge);
    }

    /**
     * 删除知识内容
     */
    @Transactional
    public void deleteKnowledge(Long id) {
        knowledgeRepository.deleteById(id);
    }
}
