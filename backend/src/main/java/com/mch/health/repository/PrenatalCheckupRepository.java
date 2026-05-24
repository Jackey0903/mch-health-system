package com.mch.health.repository;

import com.mch.health.entity.PrenatalCheckup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 产检记录数据访问层
 */
@Repository
public interface PrenatalCheckupRepository extends JpaRepository<PrenatalCheckup, Long> {

    /**
     * 根据档案ID查找产检记录
     */
    List<PrenatalCheckup> findByProfileIdOrderByCheckupDateDesc(Long profileId);

    /**
     * 分页查询产检记录
     */
    Page<PrenatalCheckup> findByProfileId(Long profileId, Pageable pageable);

    /**
     * 根据档案ID和日期范围查询
     */
    @Query("SELECT p FROM PrenatalCheckup p WHERE p.profileId = :profileId " +
           "AND p.checkupDate BETWEEN :startDate AND :endDate " +
           "ORDER BY p.checkupDate DESC")
    List<PrenatalCheckup> findByProfileIdAndDateRange(@Param("profileId") Long profileId,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);

    /**
     * 获取最近一次产检记录
     */
    PrenatalCheckup findFirstByProfileIdOrderByCheckupDateDesc(Long profileId);

    /**
     * 统计某档案的产检次数
     */
    long countByProfileId(Long profileId);
}
