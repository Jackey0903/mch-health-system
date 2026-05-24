package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约记录实体类
 */
@Data
@Entity
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String appointmentNo;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "appointment_time")
    private LocalDateTime appointmentTime;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "maternal_id")
    private Long maternalId;

    @Column(name = "child_id")
    private Long childId;

    @Column(nullable = false)
    private LocalDate appointmentDate;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    private Long hospitalId;

    private Long doctorId;

    @Column(length = 50)
    private String doctorName;

    @Transient
    private String serviceName;

    @Transient
    private String userName;

    private Integer status = 1;

    @Column(length = 200)
    private String cancelReason;

    private LocalDateTime cancelTime;

    @Column(length = 50)
    private String patientName;

    @Column(length = 20)
    private String patientPhone;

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
