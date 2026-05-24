package com.mch.health.repository;

import com.mch.health.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByUserIdOrderByCreateTimeDesc(Long userId);

    Page<Appointment> findByUserId(Long userId, Pageable pageable);

    List<Appointment> findByStatus(Integer status);

    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.doctorId = :doctorId OR a.doctorId IS NULL
            ORDER BY a.createTime DESC
            """)
    Page<Appointment> findVisibleForDoctor(@Param("doctorId") Long doctorId, Pageable pageable);
}
