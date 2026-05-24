package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 儿童生长发育记录实体类
 * 记录儿童体格发育和健康状况
 */
@Data
@Entity
@Table(name = "growth_record")
public class GrowthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联儿童档案ID */
    @Column(name = "child_id", nullable = false)
    private Long childId;

    /** 检查日期 */
    @Column(nullable = false)
    private LocalDate recordDate;

    /** 月龄 */
    private Integer ageMonths;

    /** 身高/身长(cm) */
    private Double height;

    /** 体重(kg) */
    private Double weight;

    /** 头围(cm) */
    private Double headCircumference;

    /** 胸围(cm) */
    private Double chestCircumference;

    /** BMI指数 */
    private Double bmi;

    /** 前囟(cm) */
    private Double anteriorFontanelle;

    /** 牙齿数 */
    private Integer teethCount;

    /** 视力-左眼 */
    private String visionLeft;

    /** 视力-右眼 */
    private String visionRight;

    /** 听力：1-正常，2-异常 */
    private Integer hearing;

    /** 血红蛋白(g/L) */
    private Double hemoglobin;

    /** 营养评价：1-正常，2-营养不良，3-超重，4-肥胖 */
    private Integer nutritionStatus;

    /** 体重评价 */
    @Column(length = 20)
    private String weightEvaluation;

    /** 身高评价 */
    @Column(length = 20)
    private String heightEvaluation;

    /** 发育评估 */
    @Column(length = 500)
    private String developmentAssessment;

    /** 指导建议 */
    @Column(length = 1000)
    private String guidance;

    /** 检查医院ID */
    private Long hospitalId;

    /** 检查医生ID */
    private Long doctorId;

    /** 检查医生姓名 */
    @Column(length = 50)
    private String doctorName;

    /** 备注 */
    @Column(length = 500)
    private String remark;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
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
