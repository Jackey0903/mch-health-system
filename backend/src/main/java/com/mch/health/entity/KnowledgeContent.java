package com.mch.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康知识内容实体类
 */
@Data
@Entity
@Table(name = "knowledge_content")
public class KnowledgeContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    private String category;

    private Integer targetGroup;

    @Column(length = 500)
    private String coverImage;

    @Column(length = 500)
    private String videoUrl;

    @Column(length = 50)
    private String author;

    @Column(length = 100)
    private String source;

    @Column(length = 200)
    private String tags;

    private Integer viewCount = 0;

    private Integer likeCount = 0;

    private Integer collectCount = 0;

    private Integer isTop = 0;

    private Integer isRecommend = 0;

    private Integer publishStatus = 0;

    private LocalDateTime publishTime;

    private Long createUserId;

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
