package com.mch.health.service;

import com.mch.health.dto.ServiceFeedbackReplyRequest;
import com.mch.health.dto.ServiceFeedbackRequest;
import com.mch.health.entity.Appointment;
import com.mch.health.entity.ServiceFeedback;
import com.mch.health.repository.AppointmentRepository;
import com.mch.health.repository.ServiceItemRepository;
import com.mch.health.repository.ServiceFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServiceFeedbackService {

    private final ServiceFeedbackRepository serviceFeedbackRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceItemRepository serviceItemRepository;

    public Optional<ServiceFeedback> getByAppointmentId(Long appointmentId) {
        return serviceFeedbackRepository.findByAppointmentId(appointmentId).map(this::fillDisplayFields);
    }

    public List<ServiceFeedback> getDoctorFeedbacks(Long doctorId) {
        List<ServiceFeedback> feedbacks = serviceFeedbackRepository.findVisibleForDoctor(doctorId);
        feedbacks.forEach(this::fillDisplayFields);
        return feedbacks;
    }

    @Transactional
    public ServiceFeedback createFeedback(Long userId, Long appointmentId, ServiceFeedbackRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        if (!appointment.getUserId().equals(userId)) {
            throw new RuntimeException("无权评价该预约");
        }
        if (appointment.getStatus() != 2) {
            throw new RuntimeException("仅已完成预约可评价");
        }
        if (serviceFeedbackRepository.existsByAppointmentId(appointmentId)) {
            throw new RuntimeException("该预约已评价");
        }

        ServiceFeedback feedback = new ServiceFeedback();
        feedback.setAppointmentId(appointmentId);
        feedback.setUserId(userId);
        feedback.setRating(request.getRating());
        feedback.setAttitudeRating(request.getAttitudeRating());
        feedback.setProfessionalRating(request.getProfessionalRating());
        feedback.setEnvironmentRating(request.getEnvironmentRating());
        feedback.setContent(request.getContent());
        feedback.setIsAnonymous(request.getIsAnonymous() == null ? 0 : request.getIsAnonymous());
        feedback.setStatus(1);
        return serviceFeedbackRepository.save(feedback);
    }

    @Transactional
    public ServiceFeedback replyFeedback(Long replyUserId, Long appointmentId, ServiceFeedbackReplyRequest request) {
        ServiceFeedback feedback = serviceFeedbackRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new RuntimeException("服务评价不存在"));
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        if (appointment.getDoctorId() != null && !appointment.getDoctorId().equals(replyUserId)) {
            throw new RuntimeException("无权回复该预约评价");
        }
        feedback.setReply(request.getReply());
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setReplyUserId(replyUserId);
        feedback.setStatus(2);
        return fillDisplayFields(serviceFeedbackRepository.save(feedback));
    }

    private ServiceFeedback fillDisplayFields(ServiceFeedback feedback) {
        appointmentRepository.findById(feedback.getAppointmentId()).ifPresent(appointment -> {
            feedback.setPatientName(appointment.getPatientName());
            feedback.setAppointmentTime(appointment.getAppointmentTime());
            if (appointment.getServiceId() != null) {
                serviceItemRepository.findById(appointment.getServiceId())
                        .ifPresent(service -> feedback.setServiceName(service.getName()));
            }
        });
        return feedback;
    }
}
