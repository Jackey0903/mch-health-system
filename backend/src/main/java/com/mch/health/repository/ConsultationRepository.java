package com.mch.health.repository;

import com.mch.health.entity.Consultation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    List<Consultation> findByUserIdOrderByCreateTimeDesc(Long userId);

    Page<Consultation> findByUserId(Long userId, Pageable pageable);

    @Query("""
            SELECT c FROM Consultation c
            WHERE c.status = 1 AND (c.doctorId = :doctorId OR c.doctorId IS NULL)
            ORDER BY c.createTime
            """)
    List<Consultation> findPendingByDoctorId(@Param("doctorId") Long doctorId);

    Page<Consultation> findByDoctorId(Long doctorId, Pageable pageable);
}
