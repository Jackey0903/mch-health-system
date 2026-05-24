package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 孕产妇档案实体类
 */
@Data
@Entity
@Table(name = "maternal_profile")
public class MaternalProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", unique = true)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(unique = true, length = 18)
    private String idCard;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(length = 20)
    private String nationality;

    private Integer maritalStatus;

    @Column(length = 20)
    private String education;

    @Column(length = 50)
    private String occupation;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 500)
    private String currentAddress;

    @Column(length = 500)
    private String registeredAddress;

    @Column(length = 50)
    private String husbandName;

    @Column(length = 20)
    private String husbandPhone;

    private LocalDate lastMenstrualPeriod;

    private LocalDate expectedDueDate;

    private Integer gravidity = 0;

    private Integer parity = 0;

    private Integer abortionCount = 0;

    private Integer gestationalWeeks;

    @Column(length = 10)
    private String bloodType;

    private Double height;

    private Double prePregnancyWeight;

    private Integer isHighRisk = 0;

    @Column(length = 1000)
    private String highRiskFactors;

    @Column(length = 500)
    private String allergyHistory;

    @Column(length = 1000)
    private String medicalHistory;

    @Column(length = 500)
    private String familyHistory;

    private Long hospitalId;

    private Long doctorId;

    private LocalDate registrationDate;

    private Integer status = 1;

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
