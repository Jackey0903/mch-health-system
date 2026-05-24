package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 产检记录实体类
 */
@Data
@Entity
@Table(name = "prenatal_checkup")
public class PrenatalCheckup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_id", nullable = false)
    private Long profileId;

    @Column(name = "maternal_id")
    private Long maternalId;

    @Column(nullable = false)
    private LocalDate checkupDate;

    @Column(nullable = false)
    private Integer gestationalWeeks;

    private Long hospitalId;

    private Long doctorId;

    @Column(length = 50)
    private String doctorName;

    private Double weight;

    private Integer systolicPressure;

    private Integer diastolicPressure;

    @Column(length = 20)
    private String bloodPressure;

    private Double fundalHeight;

    private Double abdominalCircumference;

    private Integer fetalHeartRate;

    @Column(length = 20)
    private String fetalPosition;

    @Column(length = 20)
    private String fetalPresentation;

    private Double hemoglobin;

    @Column(length = 20)
    private String urineProtein;

    private Double bloodGlucose;

    @Column(length = 1000)
    private String ultrasoundResult;

    @Column(length = 1000)
    private String otherExaminations;

    @Column(length = 500)
    private String diagnosis;

    @Column(length = 1000)
    private String guidance;

    private LocalDate nextCheckupDate;

    private Integer isHighRisk = 0;

    @Column(length = 500)
    private String highRiskFactors;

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
