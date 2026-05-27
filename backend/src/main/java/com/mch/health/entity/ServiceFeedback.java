package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "service_feedback")
public class ServiceFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_id")
    private Long appointmentId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Integer rating;

    private Integer attitudeRating;

    private Integer professionalRating;

    private Integer environmentRating;

    @Column(length = 1000)
    private String content;

    private Integer isAnonymous = 0;

    @Column(length = 500)
    private String reply;

    private LocalDateTime replyTime;

    private Long replyUserId;

    private Integer status = 1;

    @Transient
    private String serviceName;

    @Transient
    private String patientName;

    @Transient
    private LocalDateTime appointmentTime;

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
