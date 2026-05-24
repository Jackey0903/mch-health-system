package com.mch.health.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康知识 DTO
 */
@Data
public class KnowledgeDTO {

    private Long id;
    private String title;
    private String summary;
    private String content;
    private String category;
    private Integer targetGroup;
    private String coverImage;
    private String author;
    private String source;
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer isTop;
    private Integer isRecommend;
    private Integer publishStatus;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
}
