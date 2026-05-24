package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 权限实体类
 * 定义系统操作权限
 */
@Data
@Entity
@Table(name = "sys_permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 权限名称 */
    @Column(nullable = false, length = 50)
    private String name;

    /** 权限编码 */
    @Column(unique = true, nullable = false, length = 100)
    private String code;

    /** 权限类型：menu-菜单，button-按钮，api-接口 */
    @Column(nullable = false, length = 20)
    private String type;

    /** 父级权限ID */
    private Long parentId;

    /** 接口路径 */
    @Column(length = 200)
    private String path;

    /** 请求方法 */
    @Column(length = 20)
    private String method;

    /** 权限描述 */
    @Column(length = 200)
    private String description;

    /** 排序 */
    private Integer sort = 0;

    /** 状态：0-禁用，1-启用 */
    @Column(nullable = false)
    private Integer status = 1;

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
