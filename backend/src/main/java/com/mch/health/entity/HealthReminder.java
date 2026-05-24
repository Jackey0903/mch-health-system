package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_reminder")
public class HealthReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "maternal_id")
    private Long maternalId;

    @Column(name = "child_id")
    private Long childId;

    private Integer reminderType;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(length = 500)
    private String videoUrl;

    @Column(nullable = false)
    private LocalDate reminderDate;

    private LocalDateTime reminderTime;

    private Long businessId;

    private Integer isSent = 0;

    private LocalDateTime sentTime;

    private Integer isRead = 0;

    private LocalDateTime readTime;

    private Integer status = 1;

    @Column(updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
