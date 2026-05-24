package com.mch.health.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ServiceFeedbackRequest {

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分不能小于1")
    @Max(value = 5, message = "评分不能大于5")
    private Integer rating;

    private Integer attitudeRating;

    private Integer professionalRating;

    private Integer environmentRating;

    private String content;

    private Integer isAnonymous;
}
