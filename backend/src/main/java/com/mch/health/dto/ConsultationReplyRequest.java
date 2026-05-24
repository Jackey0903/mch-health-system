package com.mch.health.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 医生回复咨询 DTO
 */
@Data
public class ConsultationReplyRequest {

    @NotBlank(message = "回复内容不能为空")
    private String reply;
}
