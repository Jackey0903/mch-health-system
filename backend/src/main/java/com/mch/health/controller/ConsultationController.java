package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.ConsultationReplyRequest;
import com.mch.health.dto.ConsultationRequest;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.Consultation;
import com.mch.health.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 在线咨询控制器
 */
@RestController
@RequestMapping("/consultation")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    /**
     * 用户发起咨询
     */
    @PostMapping
    public ApiResponse<Consultation> createConsultation(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ConsultationRequest request) {
        Consultation consultation = consultationService.createConsultation(userId, request);
        return ApiResponse.success("咨询提交成功", consultation);
    }

    /**
     * 医生回复咨询
     */
    @PostMapping("/{id}/reply")
    public ApiResponse<Consultation> replyConsultation(
            @PathVariable Long id,
            @AuthenticationPrincipal Long doctorId,
            @Valid @RequestBody ConsultationReplyRequest request) {
        Consultation consultation = consultationService.replyConsultation(id, doctorId, request);
        return ApiResponse.success("回复成功", consultation);
    }

    /**
     * 获取用户的咨询列表
     */
    @GetMapping("/my")
    public ApiResponse<PageResponse<Consultation>> getMyConsultations(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Consultation> result = consultationService.getUserConsultations(userId, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 获取医生待处理的咨询列表
     */
    @GetMapping("/pending")
    public ApiResponse<List<Consultation>> getPendingConsultations(
            @AuthenticationPrincipal Long doctorId) {
        List<Consultation> consultations = consultationService.getDoctorPendingConsultations(doctorId);
        return ApiResponse.success(consultations);
    }

    /**
     * 获取医生的咨询列表
     */
    @GetMapping("/doctor")
    public ApiResponse<PageResponse<Consultation>> getDoctorConsultations(
            @AuthenticationPrincipal Long doctorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Consultation> result = consultationService.getDoctorConsultations(doctorId, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 获取咨询详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Consultation> getConsultationDetail(@PathVariable Long id) {
        Consultation consultation = consultationService.getConsultationDetail(id);
        return ApiResponse.success(consultation);
    }

    /**
     * 用户评价咨询
     */
    @PostMapping("/{id}/evaluate")
    public ApiResponse<Consultation> evaluateConsultation(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String evaluation) {
        Consultation consultation = consultationService.evaluateConsultation(id, userId, rating, evaluation);
        return ApiResponse.success("评价成功", consultation);
    }

    /**
     * 关闭咨询
     */
    @PostMapping("/{id}/close")
    public ApiResponse<Void> closeConsultation(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        consultationService.closeConsultation(id, userId);
        return ApiResponse.success("咨询已关闭", null);
    }

    /**
     * 获取所有咨询列表（管理员）
     */
    @GetMapping("/all")
    public ApiResponse<PageResponse<Consultation>> getAllConsultations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Consultation> result = consultationService.getAllConsultations(page, size);
        return ApiResponse.success(result);
    }
}
