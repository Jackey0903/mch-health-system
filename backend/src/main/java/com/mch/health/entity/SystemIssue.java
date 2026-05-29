package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统运维与故障反馈记录
 */
@Data
@Entity
@Table(name = "system_issue")
public class SystemIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 50)
    private String category;

    @Column(length = 20)
    private String severity = "普通";

    /**
     * 0-待处理，1-处理中，2-已处理，3-已忽略
     */
    private Integer status = 0;

    @Column(length = 4000)
    private String detail;

    @Column(length = 4000)
    private String stackTrace;

    @Column(length = 200)
    private String requestUri;

    @Column(length = 20)
    private String requestMethod;

    @Column(length = 120)
    private String exceptionType;

    private Long userId;

    private Long handlerId;

    @Column(length = 1000)
    private String handleResult;

    private LocalDateTime handleTime;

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
