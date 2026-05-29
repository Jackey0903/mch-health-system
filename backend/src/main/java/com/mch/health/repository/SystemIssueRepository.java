package com.mch.health.repository;

import com.mch.health.entity.SystemIssue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemIssueRepository extends JpaRepository<SystemIssue, Long> {

    @Query("SELECT s FROM SystemIssue s WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR s.title LIKE %:keyword% OR s.detail LIKE %:keyword% OR s.requestUri LIKE %:keyword%) " +
            "AND (:status IS NULL OR s.status = :status) " +
            "AND (:category IS NULL OR :category = '' OR s.category = :category) " +
            "ORDER BY s.createTime DESC")
    Page<SystemIssue> searchIssues(@Param("keyword") String keyword,
                                   @Param("status") Integer status,
                                   @Param("category") String category,
                                   Pageable pageable);
}
