package com.mch.health.repository;

import com.mch.health.entity.MaternalProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaternalProfileRepository extends JpaRepository<MaternalProfile, Long> {

    Optional<MaternalProfile> findByUserId(Long userId);

    List<MaternalProfile> findByIsHighRisk(Integer isHighRisk);

    List<MaternalProfile> findByExpectedDueDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT m FROM MaternalProfile m WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR m.name LIKE %:keyword% OR m.phone LIKE %:keyword%) " +
           "AND (:highRisk IS NULL OR m.isHighRisk = :highRisk)")
    Page<MaternalProfile> searchMaternalProfiles(@Param("keyword") String keyword,
                                                   @Param("highRisk") Integer highRisk,
                                                   Pageable pageable);

    @Query("SELECT COUNT(m) FROM MaternalProfile m WHERE m.isHighRisk = 1")
    Long countByIsHighRisk(Integer isHighRisk);
}
