package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.DoctorReminderRequest;
import com.mch.health.dto.HealthReminderRequest;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.Appointment;
import com.mch.health.entity.ChildProfile;
import com.mch.health.entity.HealthReminder;
import com.mch.health.entity.MaternalProfile;
import com.mch.health.entity.DeliveryRecord;
import com.mch.health.entity.PrenatalCheckup;
import com.mch.health.entity.ServiceFeedback;
import com.mch.health.entity.User;
import com.mch.health.service.AppointmentService;
import com.mch.health.service.HealthReminderService;
import com.mch.health.service.MaternalProfileService;
import com.mch.health.service.ChildProfileService;
import com.mch.health.service.DeliveryRecordService;
import com.mch.health.service.PrenatalCheckupService;
import com.mch.health.service.ServiceFeedbackService;
import com.mch.health.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

    private final MaternalProfileService maternalService;
    private final ChildProfileService childService;
    private final AppointmentService appointmentService;
    private final DeliveryRecordService deliveryRecordService;
    private final HealthReminderService healthReminderService;
    private final ServiceFeedbackService serviceFeedbackService;
    private final PrenatalCheckupService prenatalCheckupService;
    private final UserService userService;

    public DoctorController(MaternalProfileService maternalService, ChildProfileService childService, AppointmentService appointmentService, DeliveryRecordService deliveryRecordService, HealthReminderService healthReminderService, ServiceFeedbackService serviceFeedbackService, PrenatalCheckupService prenatalCheckupService, UserService userService) {
        this.maternalService = maternalService;
        this.childService = childService;
        this.appointmentService = appointmentService;
        this.deliveryRecordService = deliveryRecordService;
        this.healthReminderService = healthReminderService;
        this.serviceFeedbackService = serviceFeedbackService;
        this.prenatalCheckupService = prenatalCheckupService;
        this.userService = userService;
    }

    @GetMapping("/maternal/list")
    public ApiResponse<PageResponse<MaternalProfile>> getMaternalList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer highRisk,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<MaternalProfile> response = maternalService.searchProfiles(keyword, highRisk, page, size);
        return ApiResponse.success(response);
    }

    @GetMapping("/parents")
    public ApiResponse<List<ParentOption>> getParents() {
        List<ParentOption> parents = userService.getParents().stream()
                .map(user -> new ParentOption(user.getId(), user.getRealName(), user.getPhone()))
                .toList();
        return ApiResponse.success(parents);
    }

    @PostMapping("/maternal")
    public ApiResponse<MaternalProfile> createMaternalProfile(
            @AuthenticationPrincipal Long doctorId,
            @RequestBody MaternalProfile profile) {
        fillDoctor(profile, doctorId);
        MaternalProfile saved = maternalService.createProfileByDoctor(profile);
        return ApiResponse.success("档案已创建", saved);
    }

    @PutMapping("/maternal/{id}")
    public ApiResponse<MaternalProfile> updateMaternalProfile(
            @AuthenticationPrincipal Long doctorId,
            @PathVariable Long id,
            @RequestBody MaternalProfile profile) {
        fillDoctor(profile, doctorId);
        MaternalProfile saved = maternalService.updateProfileByDoctor(id, profile);
        return ApiResponse.success("档案已更新", saved);
    }

    @PutMapping("/maternal/{id}/bind-parent")
    public ApiResponse<MaternalProfile> bindParent(@PathVariable Long id, @RequestParam Long userId) {
        MaternalProfile saved = maternalService.bindParent(id, userId);
        return ApiResponse.success("家长已绑定", saved);
    }

    @PutMapping("/maternal/{id}/unbind-parent")
    public ApiResponse<MaternalProfile> unbindParent(@PathVariable Long id) {
        MaternalProfile saved = maternalService.unbindParent(id);
        return ApiResponse.success("家长已解绑", saved);
    }

    @GetMapping("/maternal/{maternalId}/checkups")
    public ApiResponse<List<PrenatalCheckup>> getMaternalCheckups(@PathVariable Long maternalId) {
        return ApiResponse.success(prenatalCheckupService.getCheckupsByProfileId(maternalId));
    }

    @PostMapping("/maternal/{maternalId}/checkup")
    public ApiResponse<PrenatalCheckup> addMaternalCheckup(
            @AuthenticationPrincipal Long doctorId,
            @PathVariable Long maternalId,
            @RequestBody PrenatalCheckup checkup) {
        fillCheckupDoctor(checkup, doctorId);
        checkup.setProfileId(maternalId);
        checkup.setMaternalId(maternalId);
        PrenatalCheckup saved = prenatalCheckupService.addCheckup(checkup);
        return ApiResponse.success("产检记录已创建", saved);
    }

    @PutMapping("/maternal/{maternalId}/checkup/{id}")
    public ApiResponse<PrenatalCheckup> updateMaternalCheckup(
            @AuthenticationPrincipal Long doctorId,
            @PathVariable Long maternalId,
            @PathVariable Long id,
            @RequestBody PrenatalCheckup checkup) {
        ensureCheckupBelongsToMaternal(maternalId, id);
        fillCheckupDoctor(checkup, doctorId);
        PrenatalCheckup saved = prenatalCheckupService.updateCheckup(id, checkup);
        return ApiResponse.success("产检记录已更新", saved);
    }

    @DeleteMapping("/maternal/{maternalId}/checkup/{id}")
    public ApiResponse<Void> deleteMaternalCheckup(@PathVariable Long maternalId, @PathVariable Long id) {
        ensureCheckupBelongsToMaternal(maternalId, id);
        prenatalCheckupService.deleteCheckup(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/maternal/high-risk")
    public ApiResponse<List<MaternalProfile>> getHighRiskMaternal() {
        List<MaternalProfile> profiles = maternalService.getHighRiskProfiles();
        return ApiResponse.success(profiles);
    }

    @GetMapping("/maternal/upcoming-due")
    public ApiResponse<List<MaternalProfile>> getUpcomingDueDates() {
        List<MaternalProfile> profiles = maternalService.getUpcomingDueDates();
        return ApiResponse.success(profiles);
    }

    @PutMapping("/maternal/{id}/high-risk")
    public ApiResponse<Void> updateHighRiskStatus(
            @PathVariable Long id,
            @RequestParam Integer highRisk,
            @RequestParam(required = false) String riskFactors) {
        maternalService.updateHighRiskStatus(id, highRisk, riskFactors);
        return ApiResponse.success("更新成功", null);
    }

    @GetMapping("/child/list")
    public ApiResponse<PageResponse<ChildProfile>> getChildList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ChildProfile> response = childService.searchChildren(keyword, page, size);
        return ApiResponse.success(response);
    }

    @GetMapping("/appointments")
    public ApiResponse<PageResponse<Appointment>> getDoctorAppointments(
            @AuthenticationPrincipal Long doctorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Appointment> response = appointmentService.getDoctorAppointments(doctorId, page, size);
        return ApiResponse.success(response);
    }

    @GetMapping("/feedbacks")
    public ApiResponse<List<ServiceFeedback>> getDoctorFeedbacks(@AuthenticationPrincipal Long doctorId) {
        return ApiResponse.success(serviceFeedbackService.getDoctorFeedbacks(doctorId));
    }

    @PutMapping("/appointment/{id}/confirm")
    public ApiResponse<Void> confirmAppointment(@AuthenticationPrincipal Long doctorId, @PathVariable Long id) {
        appointmentService.confirmAppointment(doctorId, id);
        return ApiResponse.success("确认成功", null);
    }

    @PutMapping("/appointment/{id}/complete")
    public ApiResponse<Void> completeAppointment(@PathVariable Long id) {
        appointmentService.completeAppointment(id);
        return ApiResponse.success("已完成", null);
    }

    @GetMapping("/statistics")
    public ApiResponse<Statistics> getStatistics() {
        Statistics stats = new Statistics();
        stats.maternalCount = maternalService.countTotal();
        stats.highRiskCount = maternalService.countHighRisk();
        stats.childCount = childService.countTotal();
        stats.appointmentCount = appointmentService.countTotal();
        return ApiResponse.success(stats);
    }

    @GetMapping("/maternal/{maternalId}/delivery")
    public ApiResponse<List<DeliveryRecord>> getDeliveryRecords(@PathVariable Long maternalId) {
        return ApiResponse.success(deliveryRecordService.getRecordsByMaternalId(maternalId));
    }

    @PostMapping("/maternal/{maternalId}/delivery")
    public ApiResponse<DeliveryRecord> saveDeliveryRecord(@PathVariable Long maternalId, @RequestBody DeliveryRecord record) {
        DeliveryRecord saved = deliveryRecordService.saveRecord(maternalId, record);
        return ApiResponse.success("保存成功", saved);
    }

    @PutMapping("/maternal/{maternalId}/delivery/{id}")
    public ApiResponse<DeliveryRecord> updateDeliveryRecord(
            @PathVariable Long maternalId,
            @PathVariable Long id,
            @RequestBody DeliveryRecord record) {
        DeliveryRecord saved = deliveryRecordService.updateRecord(maternalId, id, record);
        return ApiResponse.success("更新成功", saved);
    }

    @PostMapping("/maternal/{maternalId}/reminder")
    public ApiResponse<HealthReminder> createMaternalReminder(
            @PathVariable Long maternalId,
            @Valid @RequestBody DoctorReminderRequest request) {
        HealthReminderRequest reminderRequest = new HealthReminderRequest();
        reminderRequest.setReminderType(request.getReminderType());
        reminderRequest.setTitle(request.getTitle());
        reminderRequest.setContent(request.getContent());
        reminderRequest.setVideoUrl(request.getVideoUrl());
        reminderRequest.setReminderDate(request.getReminderDate());
        reminderRequest.setReminderTime(request.getReminderTime());
        reminderRequest.setMaternalId(maternalId);
        HealthReminder reminder = healthReminderService.createDoctorReminderForMaternal(maternalId, reminderRequest);
        return ApiResponse.success("提醒已推送", reminder);
    }

    @PostMapping("/child/{childId}/reminder")
    public ApiResponse<HealthReminder> createChildReminder(
            @PathVariable Long childId,
            @Valid @RequestBody DoctorReminderRequest request) {
        HealthReminderRequest reminderRequest = new HealthReminderRequest();
        reminderRequest.setReminderType(request.getReminderType());
        reminderRequest.setTitle(request.getTitle());
        reminderRequest.setContent(request.getContent());
        reminderRequest.setVideoUrl(request.getVideoUrl());
        reminderRequest.setReminderDate(request.getReminderDate());
        reminderRequest.setReminderTime(request.getReminderTime());
        reminderRequest.setChildId(childId);
        HealthReminder reminder = healthReminderService.createDoctorReminderForChild(childId, reminderRequest);
        return ApiResponse.success("提醒已推送", reminder);
    }

    @DeleteMapping("/maternal/{maternalId}/delivery/{id}")
    public ApiResponse<Void> deleteDeliveryRecord(@PathVariable Long maternalId, @PathVariable Long id) {
        deliveryRecordService.deleteRecord(maternalId, id);
        return ApiResponse.success("删除成功", null);
    }

    @lombok.Data
    public static class Statistics {
        public long maternalCount;
        public long highRiskCount;
        public long childCount;
        public long appointmentCount;
    }

    public record ParentOption(Long id, String realName, String phone) {}

    private void fillDoctor(MaternalProfile profile, Long doctorId) {
        if (doctorId == null) {
            return;
        }
        profile.setDoctorId(doctorId);
    }

    private void fillCheckupDoctor(PrenatalCheckup checkup, Long doctorId) {
        if (doctorId == null) {
            return;
        }
        User doctor = userService.getUserById(doctorId);
        checkup.setDoctorId(doctorId);
        checkup.setDoctorName(doctor.getRealName());
    }

    private void ensureCheckupBelongsToMaternal(Long maternalId, Long checkupId) {
        PrenatalCheckup existing = prenatalCheckupService.getCheckupById(checkupId);
        if (!maternalId.equals(existing.getProfileId())) {
            throw new RuntimeException("产检记录不属于当前孕妇档案");
        }
    }
}
