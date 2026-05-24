package com.mch.health.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 咨询请求 DTO
 */
@Data
public class ConsultationRequest {

    @NotBlank(message = "咨询标题不能为空")
    private String title;

    @NotBlank(message = "咨询内容不能为空")
    private String content;

    private Integer consultationType;

    private String category;

    private String attachments;
}
