package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 疫苗接种记录实体类
 */
@Data
@Entity
@Table(name = "vaccination_record")
public class VaccinationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "child_id", nullable = false)
    private Long childId;

    @Column(nullable = false, length = 100)
    private String vaccineName;

    @Column(length = 50)
    private String vaccineCode;

    @Column(length = 50)
    private String batchNo;

    private Integer doseNumber;

    private Integer totalDoses;

    @Column(length = 50)
    private String vaccineType;

    @Column(length = 50)
    private String vaccineBatch;

    @Column(nullable = false)
    private LocalDate vaccinationDate;

    private LocalDate nextDate;

    @Column(length = 50)
    private String vaccinationSite;

    @Column(length = 50)
    private String vaccinationRoute;

    private Double dosage;

    private Long hospitalId;

    @Column(length = 100)
    private String hospital;

    private Long doctorId;

    @Column(length = 50)
    private String doctorName;

    @Column(length = 500)
    private String reaction;

    @Column(length = 100)
    private String manufacturer;

    private LocalDate validUntil;

    private Integer status = 1;

    @Column(length = 500)
    private String contraindicationReason;

    @Column(length = 500)
    private String adverseReaction;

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
