package com.mch.health.repository;

import com.mch.health.entity.ServiceFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceFeedbackRepository extends JpaRepository<ServiceFeedback, Long> {

    Optional<ServiceFeedback> findByAppointmentId(Long appointmentId);

    boolean existsByAppointmentId(Long appointmentId);

    @Query("""
            SELECT f FROM ServiceFeedback f
            JOIN Appointment a ON f.appointmentId = a.id
            WHERE a.doctorId = :doctorId OR a.doctorId IS NULL
            ORDER BY f.createTime DESC
            """)
    List<ServiceFeedback> findVisibleForDoctor(@Param("doctorId") Long doctorId);
}
