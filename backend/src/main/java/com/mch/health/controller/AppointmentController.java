package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.PageResponse;
import com.mch.health.dto.ServiceFeedbackReplyRequest;
import com.mch.health.dto.ServiceFeedbackRequest;
import com.mch.health.entity.Appointment;
import com.mch.health.entity.ServiceItem;
import com.mch.health.entity.ServiceFeedback;
import com.mch.health.service.AppointmentService;
import com.mch.health.service.ServiceFeedbackService;
import com.mch.health.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final ServiceFeedbackService serviceFeedbackService;
    private final UserService userService;

    public AppointmentController(AppointmentService appointmentService, ServiceFeedbackService serviceFeedbackService, UserService userService) {
        this.appointmentService = appointmentService;
        this.serviceFeedbackService = serviceFeedbackService;
        this.userService = userService;
    }

    @GetMapping("/services")
    public ApiResponse<List<ServiceItem>> getServices() {
        List<ServiceItem> services = appointmentService.getAvailableServices();
        return ApiResponse.success(services);
    }

    @GetMapping("/services/{category}")
    public ApiResponse<List<ServiceItem>> getServicesByCategory(@PathVariable String category) {
        List<ServiceItem> services = appointmentService.getServicesByCategory(category);
        return ApiResponse.success(services);
    }

    @GetMapping("/doctors")
    public ApiResponse<List<DoctorOption>> getDoctors() {
        List<DoctorOption> doctors = userService.getDoctors().stream()
                .map(user -> new DoctorOption(user.getId(), user.getRealName(), user.getPhone()))
                .toList();
        return ApiResponse.success(doctors);
    }

    @PostMapping
    public ApiResponse<Appointment> createAppointment(
            @AuthenticationPrincipal Long userId,
            @RequestBody AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setServiceId(request.serviceId);
        appointment.setUserId(userId);
        if (request.appointmentTime != null && !request.appointmentTime.isEmpty()) {
            LocalDateTime dateTime = LocalDateTime.parse(request.appointmentTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            appointment.setAppointmentTime(dateTime);
            appointment.setAppointmentDate(dateTime.toLocalDate());
            appointment.setStartTime(dateTime.toLocalTime());
            appointment.setEndTime(dateTime.toLocalTime().plusHours(1));
        }
        appointment.setNotes(request.notes);
        appointment.setDoctorId(request.doctorId);
        appointment.setMaternalId(request.maternalId);
        appointment.setChildId(request.childId);
        appointment.setPatientName(request.patientName);
        appointment.setPatientPhone(request.patientPhone);
        appointment.setStatus(0); // 待确认
        Appointment saved = appointmentService.createAppointment(userId, request.serviceId, appointment);
        return ApiResponse.success("预约成功", saved);
    }

    @GetMapping("/list")
    public ApiResponse<List<Appointment>> getMyAppointments(@AuthenticationPrincipal Long userId) {
        List<Appointment> appointments = appointmentService.getAppointmentsByUserId(userId);
        return ApiResponse.success(appointments);
    }

    @GetMapping("/{id}")
    public ApiResponse<Appointment> getAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentById(id);
        return ApiResponse.success(appointment);
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancelAppointment(@PathVariable Long id, @RequestParam(required = false) String reason) {
        appointmentService.cancelAppointment(id, reason);
        return ApiResponse.success("取消成功", null);
    }

    @GetMapping("/{id}/feedback")
    public ApiResponse<ServiceFeedback> getFeedback(@PathVariable Long id) {
        return ApiResponse.success(serviceFeedbackService.getByAppointmentId(id).orElse(null));
    }

    @PostMapping("/{id}/feedback")
    public ApiResponse<ServiceFeedback> createFeedback(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody ServiceFeedbackRequest request) {
        ServiceFeedback feedback = serviceFeedbackService.createFeedback(userId, id, request);
        return ApiResponse.success("评价成功", feedback);
    }

    @PostMapping("/{id}/feedback/reply")
    public ApiResponse<ServiceFeedback> replyFeedback(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody ServiceFeedbackReplyRequest request) {
        ServiceFeedback feedback = serviceFeedbackService.replyFeedback(userId, id, request);
        return ApiResponse.success("回复成功", feedback);
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<Appointment>> getAppointmentPage(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Appointment> response = appointmentService.getAppointmentPage(userId, page, size);
        return ApiResponse.success(response);
    }

    public static class AppointmentRequest {
        public Long serviceId;
        public Long doctorId;
        public Long maternalId;
        public Long childId;
        public String appointmentTime;
        public String patientName;
        public String patientPhone;
        public String notes;
    }

    public record DoctorOption(Long id, String realName, String phone) {}
}
