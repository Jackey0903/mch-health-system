package com.mch.health.repository;

import com.mch.health.entity.HealthReminder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthReminderRepository extends JpaRepository<HealthReminder, Long> {

    List<HealthReminder> findByUserIdOrderByReminderTimeDesc(Long userId);

    Page<HealthReminder> findByUserId(Long userId, Pageable pageable);

    List<HealthReminder> findByUserIdAndIsReadOrderByReminderTimeDesc(Long userId, Integer isRead);

    long countByUserIdAndIsRead(Long userId, Integer isRead);
}
