package com.mch.health.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DoctorReminderRequest {

    @NotNull(message = "提醒类型不能为空")
    private Integer reminderType;

    @NotBlank(message = "提醒标题不能为空")
    private String title;

    @NotBlank(message = "提醒内容不能为空")
    private String content;

    private String videoUrl;

    @NotNull(message = "提醒日期不能为空")
    private LocalDate reminderDate;

    private LocalDateTime reminderTime;
}
