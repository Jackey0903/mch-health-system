package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "consultation")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String consultationNo;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "doctor_id")
    private Long doctorId;

    private Integer consultationType;

    @Column(length = 50)
    private String category;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 2000)
    private String attachments;

    @Column(columnDefinition = "TEXT")
    private String reply;

    private LocalDateTime replyTime;

    private Integer status = 1;

    private Integer rating;

    @Column(length = 500)
    private String evaluation;

    private LocalDateTime evaluationTime;

    private LocalDateTime closeTime;

    @Column(length = 500)
    private String remark;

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
