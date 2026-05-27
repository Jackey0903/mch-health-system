package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.Appointment;
import com.mch.health.entity.ServiceItem;
import com.mch.health.entity.User;
import com.mch.health.repository.AppointmentRepository;
import com.mch.health.repository.ServiceItemRepository;
import com.mch.health.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    @Transactional
    public Appointment createAppointment(Long userId, Long serviceId, Appointment appointment) {
        ServiceItem service = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("服务项目不存在"));

        if (service.getStatus() != 1) throw new RuntimeException("该服务已下架");

        appointment.setUserId(userId);
        appointment.setServiceId(serviceId);
        appointment.setAppointmentNo("APT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        appointment.setStatus(0);
        appointment.setServiceName(service.getName());
        fillDoctorName(appointment);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment updateAppointment(Long id, Appointment appointmentInfo) {
        Appointment appointment = getAppointmentById(id);
        if (appointment.getStatus() == 4) throw new RuntimeException("已取消的预约不能修改");
        if (appointmentInfo.getAppointmentDate() != null)
            appointment.setAppointmentDate(appointmentInfo.getAppointmentDate());
        if (appointmentInfo.getDoctorId() != null)
            appointment.setDoctorId(appointmentInfo.getDoctorId());
        fillDoctorName(appointment);
        if (appointmentInfo.getRemark() != null)
            appointment.setRemark(appointmentInfo.getRemark());
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public void cancelAppointment(Long id, String reason) {
        Appointment appointment = getAppointmentById(id);
        if (appointment.getStatus() == 2) throw new RuntimeException("已完成的预约不能取消");
        appointment.setStatus(3);
        appointment.setCancelReason(reason);
        appointment.setCancelTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void confirmAppointment(Long doctorId, Long id) {
        Appointment appointment = getAppointmentById(id);
        if (appointment.getDoctorId() == null) {
            appointment.setDoctorId(doctorId);
        }
        appointment.setStatus(1);
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void completeAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(2);
        appointmentRepository.save(appointment);
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
    }

    public List<Appointment> getAppointmentsByUserId(Long userId) {
        List<Appointment> appointments = appointmentRepository.findByUserIdOrderByCreateTimeDesc(userId);
        appointments.forEach(this::fillDisplayFields);
        return appointments;
    }

    public PageResponse<Appointment> getAppointmentPage(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Appointment> appointmentPage = appointmentRepository.findByUserId(userId, pageable);
        appointmentPage.getContent().forEach(this::fillDisplayFields);
        return PageResponse.from(appointmentPage);
    }

    public PageResponse<Appointment> getDoctorAppointments(Long doctorId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Appointment> appointmentPage = appointmentRepository.findVisibleForDoctor(doctorId, pageable);
        appointmentPage.getContent().forEach(this::fillDisplayFields);
        return PageResponse.from(appointmentPage);
    }

    public List<ServiceItem> getAvailableServices() {
        return serviceItemRepository.findByStatusOrderBySortAsc(1);
    }

    public List<ServiceItem> getServicesByCategory(String category) {
        return serviceItemRepository.findByCategoryAndStatusOrderBySortAsc(category, 1);
    }

    public long countTotal() {
        return appointmentRepository.count();
    }

    private void fillDisplayFields(Appointment appointment) {
        if (appointment.getServiceId() != null && (appointment.getServiceName() == null || appointment.getServiceName().isBlank())) {
            serviceItemRepository.findById(appointment.getServiceId()).ifPresent(service -> appointment.setServiceName(service.getName()));
        }
        fillDoctorName(appointment);
    }

    private void fillDoctorName(Appointment appointment) {
        if (appointment.getDoctorId() == null) {
            return;
        }
        User doctor = userRepository.findById(appointment.getDoctorId())
                .orElseThrow(() -> new RuntimeException("选择的医生不存在"));
        boolean doctorRole = doctor.getRoles().stream().anyMatch(role -> "doctor".equals(role.getRoleKey()));
        if (!doctorRole) {
            throw new RuntimeException("请选择有效医生");
        }
        appointment.setDoctorName(doctor.getRealName());
    }
}
