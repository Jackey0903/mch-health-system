package com.mch.health.repository;

import com.mch.health.entity.ServiceFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceFeedbackRepository extends JpaRepository<ServiceFeedback, Long> {

    Optional<ServiceFeedback> findByAppointmentId(Long appointmentId);

    boolean existsByAppointmentId(Long appointmentId);
}
