package com.mch.health.repository;

import com.mch.health.entity.KnowledgeContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeContentRepository extends JpaRepository<KnowledgeContent, Long> {

    Page<KnowledgeContent> findByPublishStatusOrderByPublishTimeDesc(Integer publishStatus, Pageable pageable);

    Page<KnowledgeContent> findByCategoryAndPublishStatusOrderByPublishTimeDesc(String category, Integer publishStatus, Pageable pageable);

    List<KnowledgeContent> findByCategoryAndPublishStatusOrderByPublishTimeDesc(String category, Integer publishStatus);

    Page<KnowledgeContent> findByCreateUserIdOrderByCreateTimeDesc(Long createUserId, Pageable pageable);

    @Query("SELECT k FROM KnowledgeContent k WHERE k.publishStatus = 1 " +
           "AND (:keyword IS NULL OR :keyword = '' OR k.title LIKE %:keyword% OR k.tags LIKE %:keyword%)")
    Page<KnowledgeContent> search(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT k FROM KnowledgeContent k WHERE k.publishStatus = 1 ORDER BY k.viewCount DESC")
    List<KnowledgeContent> findTopByViewCount(Pageable pageable);

    List<KnowledgeContent> findByIsRecommendAndPublishStatusOrderByPublishTimeDesc(Integer isRecommend, Integer publishStatus, Pageable pageable);
}
