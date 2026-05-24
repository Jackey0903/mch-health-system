package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户实体类
 * 存储系统用户基本信息
 */
@Data
@Entity
@Table(name = "sys_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户名 */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /** 密码（加密存储） */
    @Column(nullable = false)
    private String password;

    /** 真实姓名 */
    @Column(nullable = false, length = 50)
    private String realName;

    /** 手机号码 */
    @Column(unique = true, nullable = false, length = 20)
    private String phone;

    /** 身份证号 */
    @Column(unique = true, length = 18)
    private String idCard;

    /** 邮箱 */
    @Column(length = 100)
    private String email;

    /** 用户角色 */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "sys_user_role",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    /** 账号状态：0-禁用，1-启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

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
