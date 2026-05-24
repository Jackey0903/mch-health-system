package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 儿童档案实体类
 */
@Data
@Entity
@Table(name = "child_profile")
public class ChildProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "maternal_id")
    private Long maternalId;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private Integer gender;

    @Column(nullable = false)
    private LocalDate birthDate;

    private Integer birthWeight;

    private Double birthLength;

    private Integer gestationalWeeks;

    @Column(unique = true, length = 18)
    private String idCard;

    @Column(length = 20)
    private String nationality;

    @Column(length = 50)
    private String fatherName;

    @Column(length = 20)
    private String fatherPhone;

    @Column(length = 50)
    private String motherName;

    @Column(length = 20)
    private String motherPhone;

    @Column(length = 500)
    private String homeAddress;

    @Column(length = 500)
    private String registeredAddress;

    @Column(length = 10)
    private String bloodType;

    private Integer isPremature = 0;

    private Integer isLowBirthWeight = 0;

    @Column(length = 500)
    private String birthDefects;

    @Column(length = 500)
    private String allergyHistory;

    @Column(length = 500)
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
