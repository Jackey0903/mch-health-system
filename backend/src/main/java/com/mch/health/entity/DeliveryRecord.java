package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "delivery_record")
public class DeliveryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "maternal_id", nullable = false)
    private Long maternalId;

    @Column(nullable = false)
    private LocalDate deliveryDate;

    private LocalDateTime deliveryTime;

    private Integer gestationalWeeks;

    private Long hospitalId;

    private Long doctorId;

    @Column(length = 50)
    private String doctorName;

    private Integer deliveryType;

    private Integer deliveryPlace;

    private Double laborDuration;

    private Integer postpartumBleeding;

    private Integer perineumCondition;

    private Integer placentaCondition;

    private Integer membraneCondition;

    private Integer babyGender;

    private Integer babyWeight;

    private Double babyLength;

    private Integer apgar1Min;

    private Integer apgar5Min;

    private Integer babyHealthStatus;

    @Column(length = 500)
    private String babyAbnormality;

    @Column(length = 500)
    private String complications;

    @Column(length = 500)
    private String maternalCondition;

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
